package com.xingqiao.kb.dto;

public class ReferenceItem {
    private String documentName;
    private String content;
    private Double score;

    public ReferenceItem() {}

    public ReferenceItem(String documentName, String content, Double score) {
        this.documentName = documentName;
        this.content = content;
        this.score = score;
    }

    public String getDocumentName() { return documentName; }
    public void setDocumentName(String documentName) { this.documentName = documentName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
}