package com.xingqiao.kb.controller;

import com.xingqiao.kb.dto.FeedbackRequest;
import com.xingqiao.kb.entity.Feedback;
import com.xingqiao.kb.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FeedbackController {

    private final ChatService chatService;

    public FeedbackController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/messages/{messageId}/feedback")
    public Feedback submitFeedback(@PathVariable Long messageId,
                                   @RequestBody FeedbackRequest request) {
        return chatService.saveFeedback(messageId, request);
    }
}