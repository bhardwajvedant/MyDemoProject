package com.vedant.demoProject.controller;

import com.vedant.demoProject.dto.ChatRequest;
import com.vedant.demoProject.dto.ChatResponse;
import com.vedant.demoProject.service.ChatService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String sessionId = (request.getSessionId() != null && !request.getSessionId().isBlank())
                ? request.getSessionId()
                : UUID.randomUUID().toString();

        String reply = chatService.chat(sessionId, request.getMessage());

        return ChatResponse.builder()
                .sessionId(sessionId)
                .reply(reply)
                .build();
    }

    @DeleteMapping("/{sessionId}")
    public void clearSession(@PathVariable String sessionId) {
        chatService.clearSession(sessionId);
    }
}