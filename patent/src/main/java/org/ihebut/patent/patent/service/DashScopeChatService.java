package org.ihebut.patent.patent.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.ihebut.patent.patent.dto.AiChatRequest;
import org.ihebut.patent.patent.dto.AiChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@Service
public class DashScopeChatService {
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String apiKey;
    private final String appId;
    private final String patentAppId;
    private final String baseUrl;
    private final String defaultModel;
    private final int timeoutMs;

    public DashScopeChatService(
            ObjectMapper objectMapper,
            @Value("${ai.dashscope.api-key:}") String apiKey,
            @Value("${ai.dashscope.app-id:}") String appId,
            @Value("${ai.dashscope.app-id-patent:}") String patentAppId,
            @Value("${ai.dashscope.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}") String baseUrl,
            @Value("${ai.dashscope.model:qwen-plus}") String defaultModel,
            @Value("${ai.dashscope.timeout-ms:30000}") int timeoutMs
    ) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.appId = appId == null ? "" : appId.trim();
        this.patentAppId = patentAppId == null ? "" : patentAppId.trim();
        this.baseUrl = baseUrl == null ? "" : baseUrl.trim();
        this.defaultModel = defaultModel == null ? "qwen-plus" : defaultModel.trim();
        this.timeoutMs = timeoutMs;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .build();
    }

    public AiChatResponse chat(AiChatRequest request) {
        return chatWithMessages(
                request == null ? null : request.getModel(),
                request == null ? null : request.getTemperature(),
                request == null ? null : request.getMaxTokens(),
                request == null ? List.of() : List.of(new Message("user", request.getQuestion()))
        );
    }

    public AiChatResponse chatWithMessages(String modelOverride, Double temperature, Integer maxTokens, List<Message> inputMessages) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("未配置通义千问 API Key，请检查 DASHSCOPE_API_KEY 或 ai.dashscope.api-key。");
        }
        if (baseUrl.isBlank()) {
            throw new IllegalStateException("未配置通义千问请求地址，请检查 ai.dashscope.base-url。");
        }
        if (inputMessages == null || inputMessages.isEmpty()) {
            throw new IllegalArgumentException("messages 不能为空");
        }

        String model = (modelOverride == null || modelOverride.isBlank()) ? defaultModel : modelOverride.trim();

        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("model", model);
        ArrayNode messagesNode = payload.putArray("messages");
        for (Message message : inputMessages) {
            if (message == null) {
                continue;
            }
            if (message.role() == null || message.role().isBlank()) {
                continue;
            }
            if (message.content() == null || message.content().isBlank()) {
                continue;
            }
            ObjectNode item = objectMapper.createObjectNode();
            item.put("role", message.role().trim());
            item.put("content", message.content().trim());
            messagesNode.add(item);
        }
        if (temperature != null) {
            payload.put("temperature", temperature);
        }
        if (maxTokens != null) {
            payload.put("max_tokens", maxTokens);
        }

        String body;
        try {
            body = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new IllegalStateException("请求序列化失败");
        }

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new IllegalStateException("调用通义千问失败: " + e.getMessage());
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String snippet = response.body() == null ? "" : response.body();
            if (snippet.length() > 500) {
                snippet = snippet.substring(0, 500);
            }
            throw new IllegalStateException("通义千问返回异常: HTTP " + response.statusCode() + ", body=" + snippet);
        }

        try {
            JsonNode root = objectMapper.readTree(response.body());
            String requestId = root.has("request_id") ? root.path("request_id").asText(null) : root.path("id").asText(null);
            String answer = null;
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).path("message");
                if (message.has("content")) {
                    answer = message.path("content").asText();
                }
            }
            if (answer == null || answer.isBlank()) {
                throw new IllegalStateException("通义千问返回内容为空");
            }
            return new AiChatResponse(answer, model, requestId);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("解析通义千问响应失败");
        }
    }

    public AiChatResponse chatWithApp(String prompt, String sessionId, boolean usePatentAppId) {
        String targetAppId = usePatentAppId ? patentAppId : appId;
        if (targetAppId == null || targetAppId.isBlank()) {
            String key = usePatentAppId ? "ai.dashscope.app-id-patent" : "ai.dashscope.app-id";
            throw new IllegalStateException("未配置通义千问 App ID，请检查 " + key + "。");
        }
        if (apiKey.isBlank()) {
            throw new IllegalStateException("未配置通义千问 API Key。");
        }

        ObjectNode payload = objectMapper.createObjectNode();
        ObjectNode input = payload.putObject("input");
        input.put("prompt", prompt);
        if (sessionId != null && !sessionId.isBlank()) {
            input.put("session_id", sessionId);
        }

        String appUrl = "https://dashscope.aliyuncs.com/api/v1/apps/" + targetAppId + "/completion";

        String body;
        try {
            body = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new IllegalStateException("请求序列化失败");
        }

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(appUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new IllegalStateException("调用通义千问 App API 失败: " + e.getMessage());
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String snippet = response.body() == null ? "" : response.body();
            if (snippet.length() > 500) {
                snippet = snippet.substring(0, 500);
            }
            throw new IllegalStateException("通义千问 App API 返回异常: HTTP " + response.statusCode() + ", body=" + snippet);
        }

        try {
            JsonNode root = objectMapper.readTree(response.body());
            String requestId = root.path("request_id").asText(null);
            String answer = null;
            JsonNode output = root.path("output");
            if (!output.isMissingNode()) {
                answer = output.path("text").asText();
            }
            if (answer == null || answer.isBlank()) {
                throw new IllegalStateException("通义千问 App API 返回内容为空");
            }
            return new AiChatResponse(answer, "app-" + targetAppId, requestId);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("解析通义千问 App API 响应失败");
        }
    }

    public AiChatResponse chatWithApp(String prompt, String sessionId) {
        return chatWithApp(prompt, sessionId, false);
    }

    public record Message(String role, String content) {
    }
}
