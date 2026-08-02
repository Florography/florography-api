package com.korit.florographyapi.claudai.controller;

import com.korit.florographyapi.claudai.dto.ClaudeRequest;
import com.korit.florographyapi.claudai.service.ClaudeService;
import com.korit.florographyapi.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/claud")
@RequiredArgsConstructor
public class ClaudeController {

    private final ClaudeService claudeService;

    @PostMapping
    public ResponseEntity<?> getPost(@RequestBody ClaudeRequest dto){
        return ResponseEntity.ok(ApiResponse.success(claudeService.getPost(dto)));
    }


}
