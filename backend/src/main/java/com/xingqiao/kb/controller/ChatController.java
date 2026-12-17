package com.xingqiao.kb.controller;

import com.xingqiao.kb.dto.ChatRequest;
import com.xingqiao.kb.dto.ChatResponse;
import com.xingqiao.kb.dto.MessageVO;
import com.xingqiao.kb.entity.Conversation;
import com.xingqiao.kb.service.ChatService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return chatService.sendMessage(request);
    }

    @GetMapping("/conversations")
    public List<Conversation> listConversations(@RequestParam(required = false) String userCode) {
        return chatService.listConversations(userCode);
    }

    @GetMapping("/conversations/{id}/messages")
    public List<MessageVO> listMessages(@PathVariable Long id) {
        return chatService.listMessages(id);
    }

    @DeleteMapping("/conversations/{id}")
    public void deleteConversation(@PathVariable Long id) {
        chatService.deleteConversation(id);
    }
}