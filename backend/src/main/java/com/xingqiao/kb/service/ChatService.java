package com.xingqiao.kb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xingqiao.kb.dto.*;
import com.xingqiao.kb.entity.Conversation;
import com.xingqiao.kb.entity.Feedback;
import com.xingqiao.kb.entity.Message;
import com.xingqiao.kb.mapper.ConversationMapper;
import com.xingqiao.kb.mapper.FeedbackMapper;
import com.xingqiao.kb.mapper.MessageMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final FeedbackMapper feedbackMapper;
    private final DifyService difyService;
    private final ObjectMapper objectMapper;

    public ChatService(ConversationMapper conversationMapper,
                       MessageMapper messageMapper,
                       FeedbackMapper feedbackMapper,
                       DifyService difyService,
                       ObjectMapper objectMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.feedbackMapper = feedbackMapper;
        this.difyService = difyService;
        this.objectMapper = objectMapper;
    }

    public ChatResponse sendMessage(ChatRequest request) {
        if (request == null || request.getQuery() == null || request.getQuery().isBlank()) {
            throw new IllegalArgumentException("问题不能为空");
        }

        String userCode = request.getUserCode() == null || request.getUserCode().isBlank()
                ? "demo_user"
                : request.getUserCode();

        Conversation conversation;
        if (request.getConversationId() != null) {
            conversation = conversationMapper.selectById(request.getConversationId());
            if (conversation == null) {
                throw new IllegalArgumentException("会话不存在");
            }
        } else {
            conversation = new Conversation();
            conversation.setUserCode(userCode);
            String q = request.getQuery().trim();
            conversation.setTitle(q.length() > 30 ? q.substring(0, 30) : q);
            conversationMapper.insert(conversation);
        }

        DifyService.DifyChatResult difyResult =
                difyService.chat(request.getQuery(), conversation.getDifyConversationId(), userCode);

        if (difyResult.conversationId != null && !difyResult.conversationId.isBlank()) {
            conversation.setDifyConversationId(difyResult.conversationId);
            conversationMapper.updateById(conversation);
        }

        Message userMessage = new Message();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getQuery());
        messageMapper.insert(userMessage);

        String referencesJson = null;
        try {
            referencesJson = objectMapper.writeValueAsString(
                    difyResult.references == null ? List.of() : difyResult.references);
        } catch (Exception ignored) {
        }

        Message assistantMessage = new Message();
        assistantMessage.setConversationId(conversation.getId());
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(difyResult.answer);
        assistantMessage.setReferencesJson(referencesJson);
        messageMapper.insert(assistantMessage);

        ChatResponse response = new ChatResponse();
        response.setConversationId(conversation.getId());
        response.setMessageId(assistantMessage.getId());
        response.setAnswer(difyResult.answer);
        response.setReferences(difyResult.references == null ? new ArrayList<>() : difyResult.references);
        return response;
    }

    public List<Conversation> listConversations(String userCode) {
        QueryWrapper<Conversation> wrapper = new QueryWrapper<>();
        if (userCode != null && !userCode.isBlank()) {
            wrapper.eq("user_code", userCode);
        }
        wrapper.orderByDesc("updated_at");
        return conversationMapper.selectList(wrapper);
    }

    public List<MessageVO> listMessages(Long conversationId) {
        QueryWrapper<Message> wrapper = new QueryWrapper<>();
        wrapper.eq("conversation_id", conversationId).orderByAsc("id");
        List<Message> messages = messageMapper.selectList(wrapper);
        List<MessageVO> result = new ArrayList<>();

        for (Message message : messages) {
            MessageVO vo = new MessageVO();
            vo.setId(message.getId());
            vo.setConversationId(message.getConversationId());
            vo.setRole(message.getRole());
            vo.setContent(message.getContent());
            vo.setCreatedAt(message.getCreatedAt());

            List<ReferenceItem> refs = new ArrayList<>();
            if (message.getReferencesJson() != null && !message.getReferencesJson().isBlank()) {
                try {
                    refs = objectMapper.readValue(message.getReferencesJson(), new TypeReference<List<ReferenceItem>>() {});
                } catch (Exception ignored) {
                }
            }
            vo.setReferences(refs);
            result.add(vo);
        }
        return result;
    }

    public void deleteConversation(Long conversationId) {
        QueryWrapper<Message> wrapper = new QueryWrapper<>();
        wrapper.eq("conversation_id", conversationId);
        messageMapper.delete(wrapper);
        conversationMapper.deleteById(conversationId);
    }

    public Feedback saveFeedback(Long messageId, FeedbackRequest request) {
        if (request == null || request.getRating() == null || request.getRating().isBlank()) {
            throw new IllegalArgumentException("rating 不能为空");
        }
        Feedback feedback = new Feedback();
        feedback.setMessageId(messageId);
        feedback.setRating(request.getRating());
        feedback.setReason(request.getReason());
        feedbackMapper.insert(feedback);
        return feedback;
    }
}