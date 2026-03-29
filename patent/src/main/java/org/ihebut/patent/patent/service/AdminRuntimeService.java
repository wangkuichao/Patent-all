package org.ihebut.patent.patent.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class AdminRuntimeService {
    private static final long PRIMARY_SOURCE_ID = 1L;
    private static final int SQL_PREVIEW_LIMIT = 200;
    private static final Pattern READ_ONLY_SQL_PATTERN =
            Pattern.compile("^(SELECT|SHOW|DESC|DESCRIBE|EXPLAIN)\\b", Pattern.CASE_INSENSITIVE);

    private final DataSource dataSource;
    private final Environment environment;

    private final AtomicLong sqlHistoryId = new AtomicLong(1);
    private final Deque<Map<String, Object>> sqlHistory = new ConcurrentLinkedDeque<>();

    private List<Map<String, Object>> datasetCatalog;

    @PostConstruct
    void initCatalog() {
        datasetCatalog = List.of(
                buildDataset(101L, "wind", "风能专利库", "patent_wind"),
                buildDataset(102L, "solar", "光伏专利库", "patent_solar"),
                buildDataset(103L, "biomass", "生物质专利库", "patent_biomass"),
                buildDataset(104L, "hydrogen", "氢能专利库", "patent_hydrogen"),
                buildDataset(105L, "lilon", "锂电专利库", "patent_lilon")
        );
    }

    public List<Map<String, Object>> listSources() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            String jdbcUrl = firstNonBlank(metaData.getURL(), environment.getProperty("spring.datasource.url"));
            String username = firstNonBlank(metaData.getUserName(), environment.getProperty("spring.datasource.username"));

            Map<String, Object> source = new LinkedHashMap<>();
            source.put("id", PRIMARY_SOURCE_ID);
            source.put("code", "primary-local");
            source.put("name", "本地专利业务库");
            source.put("sourceType", "PRIMARY");
            source.put("jdbcUrl", jdbcUrl);
            source.put("databaseName", extractDatabaseName(jdbcUrl));
            source.put("username", username);
            source.put("enabled", true);
            source.put("builtIn", true);
            source.put("remarks", "当前应用正在使用的主业务数据库");
            return List.of(source);
        } catch (Exception ex) {
            throw new ResponseStatusException(BAD_REQUEST, "读取数据源信息失败: " + ex.getMessage(), ex);
        }
    }

    public List<Map<String, Object>> listTables(long sourceId) {
        assertPrimarySource(sourceId);
        try (Connection connection = dataSource.getConnection()) {
            String catalog = connection.getCatalog();
            List<Map<String, Object>> tables = new ArrayList<>();
            String sql = """
                    SELECT TABLE_NAME, TABLE_TYPE
                    FROM information_schema.TABLES
                    WHERE TABLE_SCHEMA = ?
                    ORDER BY TABLE_NAME
                    """;
            try (var statement = connection.prepareStatement(sql)) {
                statement.setString(1, catalog);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("name", rs.getString("TABLE_NAME"));
                        item.put("type", rs.getString("TABLE_TYPE"));
                        item.put("remarks", "");
                        tables.add(item);
                    }
                }
            }
            tables.sort(Comparator.comparing(item -> String.valueOf(item.get("name")), String.CASE_INSENSITIVE_ORDER));
            return tables;
        } catch (Exception ex) {
            throw new ResponseStatusException(BAD_REQUEST, "读取数据表列表失败: " + ex.getMessage(), ex);
        }
    }

    public List<Map<String, Object>> listColumns(long sourceId, String tableName) {
        assertPrimarySource(sourceId);
        if (tableName == null || tableName.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "表名不能为空");
        }

        try (Connection connection = dataSource.getConnection()) {
            String catalog = connection.getCatalog();
            List<Map<String, Object>> columns = new ArrayList<>();
            String sql = """
                    SELECT COLUMN_NAME, COLUMN_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE, COLUMN_COMMENT
                    FROM information_schema.COLUMNS
                    WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?
                    ORDER BY ORDINAL_POSITION
                    """;
            try (var statement = connection.prepareStatement(sql)) {
                statement.setString(1, catalog);
                statement.setString(2, tableName);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("name", rs.getString("COLUMN_NAME"));
                        item.put("type", rs.getString("COLUMN_TYPE"));
                        item.put("size", rs.getObject("CHARACTER_MAXIMUM_LENGTH"));
                        item.put("nullable", "YES".equalsIgnoreCase(rs.getString("IS_NULLABLE")));
                        item.put("remarks", rs.getString("COLUMN_COMMENT"));
                        columns.add(item);
                    }
                }
            }

            if (columns.isEmpty()) {
                throw new ResponseStatusException(NOT_FOUND, "未找到数据表: " + tableName);
            }

            return columns;
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(BAD_REQUEST, "读取字段信息失败: " + ex.getMessage(), ex);
        }
    }

    public List<Map<String, Object>> listDatasets() {
        List<Map<String, Object>> datasets = new ArrayList<>();
        for (Map<String, Object> item : datasetCatalog) {
            datasets.add(new LinkedHashMap<>(item));
        }
        return datasets;
    }

    public Map<String, Object> executeSql(long adminId, long sourceId, String sql) {
        assertPrimarySource(sourceId);
        String normalizedSql = normalizeSql(sql);
        String statementType = detectStatementType(normalizedSql);
        if (!READ_ONLY_SQL_PATTERN.matcher(statementType).find()) {
            throw new ResponseStatusException(BAD_REQUEST, "SQL 控制台仅允许执行 SELECT、SHOW、DESC、DESCRIBE、EXPLAIN 语句");
        }

        long startedAt = System.currentTimeMillis();
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.setMaxRows(SQL_PREVIEW_LIMIT);
            boolean hasResultSet = statement.execute(normalizedSql);
            if (!hasResultSet) {
                throw new ResponseStatusException(BAD_REQUEST, "当前 SQL 没有返回结果集");
            }

            try (ResultSet resultSet = statement.getResultSet()) {
                ResultSetMetaData metaData = resultSet.getMetaData();
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    columns.add(metaData.getColumnLabel(i));
                }
                while (resultSet.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (String column : columns) {
                        row.put(column, resultSet.getObject(column));
                    }
                    rows.add(row);
                }
            }
        } catch (ResponseStatusException ex) {
            appendHistory(adminId, sourceId, statementType, normalizedSql, false, null, ex.getReason(), 0);
            throw ex;
        } catch (Exception ex) {
            appendHistory(adminId, sourceId, statementType, normalizedSql, false, null, ex.getMessage(), 0);
            throw new ResponseStatusException(BAD_REQUEST, "SQL 执行失败: " + ex.getMessage(), ex);
        }

        long durationMs = System.currentTimeMillis() - startedAt;
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("statementType", statementType);
        response.put("affectedRows", rows.size());
        response.put("columns", columns);
        response.put("rows", rows);
        response.put("durationMs", durationMs);

        appendHistory(adminId, sourceId, statementType, normalizedSql, true, rows.size(),
                "返回 " + rows.size() + " 行记录", durationMs);
        return response;
    }

    public List<Map<String, Object>> getSqlHistory() {
        return sqlHistory.stream().toList();
    }

    private void assertPrimarySource(long sourceId) {
        if (sourceId != PRIMARY_SOURCE_ID) {
            throw new ResponseStatusException(NOT_FOUND, "未找到指定的数据源");
        }
    }

    private Map<String, Object> buildDataset(long id, String code, String name, String tableName) {
        Map<String, Object> dataset = new LinkedHashMap<>();
        dataset.put("id", id);
        dataset.put("dataSourceId", PRIMARY_SOURCE_ID);
        dataset.put("code", code);
        dataset.put("name", name);
        dataset.put("category", code);
        dataset.put("tableName", tableName);
        dataset.put("primaryKeyColumn", "id");
        dataset.put("publicNumColumn", "public_num");
        dataset.put("titleColumn", "title");
        dataset.put("abstractColumn", "abstract_text");
        dataset.put("applicantColumn", "applicant");
        dataset.put("inventorColumn", "inventor");
        dataset.put("ipcColumn", "ipc");
        dataset.put("cpcColumn", "cpc");
        dataset.put("appliDateColumn", "appli_date");
        dataset.put("publicDateColumn", "public_date");
        dataset.put("legalStatusColumn", "legal_status");
        dataset.put("statusColumn", "status");
        dataset.put("defaultSortColumn", "public_date");
        dataset.put("defaultSortDirection", "DESC");
        dataset.put("searchFieldsJson", "[\"public_num\",\"title\",\"abstract_text\",\"applicant\",\"inventor\"]");
        dataset.put("enabled", true);
        dataset.put("builtIn", true);
        dataset.put("remarks", "系统内置专利数据集");
        return dataset;
    }

    private String extractDatabaseName(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            return "未知数据库";
        }
        int slashIndex = jdbcUrl.lastIndexOf('/');
        if (slashIndex < 0 || slashIndex == jdbcUrl.length() - 1) {
            return "未知数据库";
        }
        String tail = jdbcUrl.substring(slashIndex + 1);
        int queryIndex = tail.indexOf('?');
        return queryIndex >= 0 ? tail.substring(0, queryIndex) : tail;
    }

    private String normalizeSql(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "SQL 不能为空");
        }
        String normalized = sql.trim();
        if (normalized.endsWith(";")) {
            normalized = normalized.substring(0, normalized.length() - 1).trim();
        }
        if (normalized.contains(";")) {
            throw new ResponseStatusException(BAD_REQUEST, "一次只允许执行一条 SQL 语句");
        }
        return normalized;
    }

    private String detectStatementType(String sql) {
        String upper = sql.toUpperCase(Locale.ROOT);
        if (upper.startsWith("DESCRIBE ")) {
            return "DESCRIBE";
        }
        if (upper.startsWith("DESC ")) {
            return "DESC";
        }
        int blank = upper.indexOf(' ');
        return blank > 0 ? upper.substring(0, blank) : upper;
    }

    private void appendHistory(long adminId,
                               long sourceId,
                               String statementType,
                               String sqlText,
                               boolean success,
                               Integer affectedRows,
                               String preview,
                               long durationMs) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", sqlHistoryId.getAndIncrement());
        item.put("adminId", adminId);
        item.put("dataSourceId", sourceId);
        item.put("statementType", statementType);
        item.put("sqlText", sqlText);
        item.put("successFlag", success);
        item.put("affectedRows", affectedRows);
        item.put("resultPreview", success ? preview : null);
        item.put("errorMessage", success ? null : preview);
        item.put("durationMs", durationMs);
        item.put("executedAt", OffsetDateTime.now().toString());
        sqlHistory.addFirst(item);
        while (sqlHistory.size() > 20) {
            sqlHistory.removeLast();
        }
    }

    private String firstNonBlank(String first, String fallback) {
        return (first != null && !first.isBlank()) ? first : Objects.toString(fallback, "");
    }
}
