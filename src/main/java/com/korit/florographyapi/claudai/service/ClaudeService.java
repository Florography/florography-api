package com.korit.florographyapi.claudai.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.korit.florographyapi.claudai.dto.ClaudeRequest;
import com.korit.florographyapi.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
public class ClaudeService {

    private final AnthropicClient client;
    private final Map<String, List<MessageParam>> historyStore = new ConcurrentHashMap<>();

    @Value("${anthropic.model:claude-sonnet-5}")
    private String model;

    public ApiResponse<?> getPost(ClaudeRequest dto){
        List<MessageParam> history = historyStore.computeIfAbsent(dto.sessionId, id -> new CopyOnWriteArrayList<>());
        history.add(MessageParam.builder()
                .role(MessageParam.Role.USER)
                .content(dto.meesage)
                .build());

        MessageCreateParams.Builder paramsBuilder = MessageCreateParams.builder()
                .model(model)
                .maxTokens(1024L)
                .system("당신은 친절하고 정확한 한국어 AI 어시스턴트입니다.");

        history.forEach(paramsBuilder::addMessage);

        Message response = client.messages().create(paramsBuilder.build());

        String replyText = response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .reduce("", String::concat);

        history.add(MessageParam.builder()
                .role(MessageParam.Role.ASSISTANT)
                .content(replyText)
                .build());

//        return replyText;
        return ApiResponse.success(replyText);
    }

}
