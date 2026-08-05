package com.korit.florographyapi.claudeai.service;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.korit.florographyapi.claudeai.dto.ClaudeRequest;
import com.korit.florographyapi.config.PromptConfig;
import com.korit.florographyapi.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
public class ClaudeService {

    private final AnthropicClient client;
    private final Map<String, List<MessageParam>> historyStore = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(ClaudeService.class);

    @Value("${anthropic.model:claude-sonnet-5}")
    private String model;

    public String getPost(ClaudeRequest dto){

        System.out.println("Claude: Start");
        System.out.println(dto);

        String fullContent;
        if (dto.moodIndex != null) {
            fullContent = dto.moodIndex + "라는 감정으로 다음을 기록했습니다: " + dto.meesage;
        } else {
            fullContent = dto.meesage;
        }

        System.out.println("Claude: C");
//        List<MessageParam> history = historyStore.computeIfAbsent(id -> new CopyOnWriteArrayList<>());
//        history.add(MessageParam.builder()
//                .role(MessageParam.Role.USER)
//                .content(dto.meesage)
//                .build());
        System.out.println("Claude: E");

//        MessageCreateParams.Builder paramsBuilder = MessageCreateParams.builder()
//                .model(model)
//                .maxTokens(1024L)
//                .system("당신은 친절하고 정확한 한국어 AI 어시스턴트입니다.");


        MessageCreateParams.Builder params =
                MessageCreateParams.builder()
                        .model(model)
                        .maxTokens(1024l)
                        .system(PromptConfig.MOOD_ANALYSIS_PROMPT)
                        .addMessage(MessageParam.builder()
                                .role(MessageParam.Role.USER)
                                .content(fullContent)
                                .build());
        // 기분도 넣어야 하는데.. 어떻게 넣을까...?

//        history.forEach(params::addMessage);

        Message response = client.messages().create(params.build());

        String replyText = response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .reduce("", String::concat);

//        history.add(MessageParam.builder()
//                .role(MessageParam.Role.ASSISTANT)
//                .content(replyText)
//                .build());

        System.out.println("AI의 한마디: " + replyText);
        return replyText;
//        return ApiResponse.success(replyText);
    }

    public ApiResponse<?> analyzeMoodEvaluation(String userId, String emotion, String moodContent){

        String fullContent = emotion + "라는 감정으로 다음을 기록했습니다: " + moodContent;

        MessageCreateParams params =
                MessageCreateParams.builder()
                        .model(model)
                        .maxTokens(1024l)
                        .system(PromptConfig.MOOD_ANALYSIS_PROMPT)
                        .addMessage(MessageParam.builder()
                                .role(MessageParam.Role.USER)
                                .content(fullContent)
                                .build())
                        .build();

        Message response = client.messages().create(params);
        String analysis = extractText(response);

        saveEvaluation(userId, emotion, moodContent, analysis);

        return ApiResponse.success(analysis);
    }

    private String extractText(Message response) {
        return response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .reduce("", String::concat);
    }

    private void saveEvaluation(String userId, String emotion, String moodContent, String analysis) {
        try {
            logger.info("감정 분석 결과 저장 - userId: {}, emotion: {}, timestamp: {}",
                    userId, emotion, LocalDateTime.now());
            logger.info("사용자 기록: {}", moodContent);
            logger.info("AI 분석: {}", analysis);

            // TODO: 데이터베이스에 저장하려면 아래를 구현하세요
            // evaluationRepository.save(Evaluation.builder()
            //         .userId(userId)
            //         .emotion(emotion)
            //         .moodContent(moodContent)
            //         .analysis(analysis)
            //         .createdAt(LocalDateTime.now())
            //         .build());
        } catch (Exception e) {
            logger.error("감정 평가 저장 실패 - userId: {}", userId, e);
        }
    }

}
