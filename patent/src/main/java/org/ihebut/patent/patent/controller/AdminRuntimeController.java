package org.ihebut.patent.patent.controller;

import lombok.RequiredArgsConstructor;
import org.ihebut.patent.patent.dto.ApiResponse;
import org.ihebut.patent.patent.security.CurrentUser;
import org.ihebut.patent.patent.service.AdminRuntimeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminRuntimeController {
    private final AdminRuntimeService adminRuntimeService;
    private final CurrentUser currentUser;

    @GetMapping("/patent-sources")
    public ApiResponse<List<Map<String, Object>>> listSources() {
        return ApiResponse.ok(adminRuntimeService.listSources());
    }

    @GetMapping("/patent-sources/{id}/tables")
    public ApiResponse<List<Map<String, Object>>> listTables(@PathVariable long id) {
        return ApiResponse.ok(adminRuntimeService.listTables(id));
    }

    @GetMapping("/patent-sources/{id}/tables/{tableName}/columns")
    public ApiResponse<List<Map<String, Object>>> listColumns(@PathVariable long id, @PathVariable String tableName) {
        return ApiResponse.ok(adminRuntimeService.listColumns(id, tableName));
    }

    @GetMapping("/patent-datasets")
    public ApiResponse<List<Map<String, Object>>> listDatasets() {
        return ApiResponse.ok(adminRuntimeService.listDatasets());
    }

    @PostMapping("/sql/execute")
    public ApiResponse<Map<String, Object>> executeSql(@RequestBody SqlExecuteRequest request) {
        long userId = currentUser.requireUserId();
        long sourceId = request.dataSourceId() == null ? 1L : request.dataSourceId();
        return ApiResponse.ok(adminRuntimeService.executeSql(userId, sourceId, request.sql()));
    }

    @GetMapping("/sql/history")
    public ApiResponse<List<Map<String, Object>>> getSqlHistory() {
        return ApiResponse.ok(adminRuntimeService.getSqlHistory());
    }

    public record SqlExecuteRequest(Long dataSourceId, String sql) {}
}
