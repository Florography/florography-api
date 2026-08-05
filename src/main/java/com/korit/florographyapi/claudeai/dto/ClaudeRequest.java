package com.korit.florographyapi.claudeai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaudeRequest {
    public String sessionId;
    public String meesage;
    public Integer moodIndex;
    public String userId;
}
