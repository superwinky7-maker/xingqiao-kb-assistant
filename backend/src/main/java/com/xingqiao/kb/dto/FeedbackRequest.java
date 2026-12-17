package com.xingqiao.kb.dto;

public class FeedbackRequest {
    private String rating;
    private String reason;

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}