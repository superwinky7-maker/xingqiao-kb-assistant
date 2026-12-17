package com.xingqiao.kb.service;

import com.xingqiao.kb.config.DifyProperties;
import com.xingqiao.kb.dto.ReferenceItem;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DifyService {

    private final DifyProperties difyProperties;

    public DifyService(DifyProperties difyProperties) {
        this.difyProperties = difyProperties;
    }

    public DifyChatResult chat(String query, String difyConversationId, String userId) {
        if (difyProperties.getApiKey() == null || difyProperties.getApiKey().isBlank()) {
            throw new IllegalStateException("DIFY_API_KEY 未配置");
        }

        RestClient client = RestClient.builder()
                .baseUrl(difyProperties.getEndpoint())
                .defaultHeader("Authorization", "Bearer " + difyProperties.getApiKey())
                .build();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("inputs", Map.of());
        payload.put("query", query);
        payload.put("response_mode", "blocking");
        payload.put("user", userId == null || userId.isBlank() ? difyProperties.getUserId() : userId);
        payload.put("conversation_id", difyConversationId == null ? "" : difyConversationId);

        Map<String, Object> response = client.post()
                .uri("/chat-messages")
                .body(payload)
                .retrieve()
                .body(Map.class);

        if (response == null) {
            throw new IllegalStateException("Dify 返回为空");
        }

        DifyChatResult result = new DifyChatResult();
        result.answer = response.get("answer") == null ? "" : response.get("answer").toString();
        result.conversationId = response.get("conversation_id") == null ? null : response.get("conversation_id").toString();

        List<ReferenceItem> references = new ArrayList<>();
        Object metadataObj = response.get("metadata");
        if (metadataObj instanceof Map<?, ?> metadata) {
            Object resourcesObj = metadata.get("retriever_resources");
            if (resourcesObj instanceof List<?> resources) {
                for (Object item : resources) {
                    if (item instanceof Map<?, ?> resource) {
                        String documentName = resource.get("document_name") == null
                                ? null
                                : resource.get("document_name").toString();
                        String content = resource.get("content") == null
                                ? ""
                                : resource.get("content").toString();
                        Double score = null;
                        Object scoreObj = resource.get("score");
                        if (scoreObj instanceof Number number) {
                            score = number.doubleValue();
                        }
                        references.add(new ReferenceItem(documentName, content, score));
                    }
                }
            }
        }
        result.references = references;
        return result;
    }

    public static class DifyChatResult {
        public String answer;
        public String conversationId;
        public List<ReferenceItem> references;
    }
}