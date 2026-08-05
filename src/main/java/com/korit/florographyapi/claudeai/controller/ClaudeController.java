package com.korit.florographyapi.claudeai.controller;

import com.korit.florographyapi.claudeai.dto.ClaudeRequest;
import com.korit.florographyapi.claudeai.service.ClaudeService;
import com.korit.florographyapi.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claud")
@RequiredArgsConstructor
public class ClaudeController {

    private final ClaudeService claudeService;

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody ClaudeRequest dto){
        return ResponseEntity.ok(claudeService.getPost(dto));
    }

//    @PostMapping("/evaluation")
//    public ResponseEntity<?> analyzeMood(@RequestBody ClaudeRequest dto){
//        return ResponseEntity.ok(claudeService.analyzeMoodEvaluation(dto.userId, dto.moodIndex, dto.meesage));
//    }

}
