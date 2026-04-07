package com.vedant.demoProject.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.Model;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private final AnthropicClient client;
    private final Map<String, List<MessageParam>> conversations = new ConcurrentHashMap<>();

    @Value("${anthropic.system-prompt}")
    private String systemPrompt;

    public ChatService(AnthropicClient client) {
        this.client = client;
    }

    public String chat(String sessionId, String userMessage) {
        List<MessageParam> history = conversations.computeIfAbsent(sessionId, k -> new ArrayList<>());

        history.add(MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content(userMessage)
                .build());

        MessageCreateParams params = MessageCreateParams.builder()
                .model(Model.CLAUDE_OPUS_4_6)
                .maxTokens(1024L)
                .system(systemPrompt)
                .messages(history)
                .build();

        String reply = client.messages().create(params)
                .content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .findFirst()
                .orElse("I could not generate a response.");

        history.add(MessageParam.builder()
                .role(MessageParam.Role.ASSISTANT)
                .content(reply)
                .build());

        return reply;
    }

    public void clearSession(String sessionId) {
        conversations.remove(sessionId);
    }
}