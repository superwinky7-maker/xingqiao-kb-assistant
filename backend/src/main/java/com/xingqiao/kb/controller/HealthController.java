package com.xingqiao.kb.controller;

import com.xingqiao.kb.config.DifyProperties;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final DifyProperties difyProperties;

    public HealthController(JdbcTemplate jdbcTemplate, DifyProperties difyProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.difyProperties = difyProperties;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "ok");

        try {
            Integer dbResult = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            result.put("mysql", dbResult != null && dbResult == 1 ? "connected" : "unknown");
        } catch (Exception e) {
            result.put("status", "degraded");
            result.put("mysql", "error: " + e.getMessage());
        }

        result.put("difyEndpoint", difyProperties.getEndpoint());
        result.put("difyKeyConfigured",
                difyProperties.getApiKey() != null && !difyProperties.getApiKey().isBlank());
        return result;
    }

    @PostMapping("/dify/test")
    public Map<String, Object> testDify(
            @RequestParam(defaultValue = "忘记打卡后应在几个工作日内提交补卡申请？") String query) {

        Map<String, Object> result = new LinkedHashMap<>();

        if (difyProperties.getApiKey() == null || difyProperties.getApiKey().isBlank()) {
            result.put("success", false);
            result.put("message", "DIFY_API_KEY 未配置");
            return result;
        }

        try {
            RestClient client = RestClient.builder()
                    .baseUrl(difyProperties.getEndpoint())
                    .defaultHeader("Authorization", "Bearer " + difyProperties.getApiKey())
                    .build();

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("inputs", Map.of());
            payload.put("query", query);
            payload.put("response_mode", "blocking");
            payload.put("user", difyProperties.getUserId());
            payload.put("conversation_id", "");

            Map<String, Object> response = client.post()
                    .uri("/chat-messages")
                    .body(payload)
                    .retrieve()
                    .body(Map.class);

            result.put("success", true);
            result.put("answer", response != null ? response.get("answer") : null);
            result.put("conversation_id", response != null ? response.get("conversation_id") : null);
            result.put("metadata", response != null ? response.get("metadata") : null);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return result;
    }
}