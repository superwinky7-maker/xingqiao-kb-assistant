package com.xingqiao.kb.dto;

public class ChatRequest {
    private Long conversationId;
    private String userCode;
    private String query;

    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }

    public String getUserCode() { return userCode; }
    public void setUserCode(String userCode) { this.userCode = userCode; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
}