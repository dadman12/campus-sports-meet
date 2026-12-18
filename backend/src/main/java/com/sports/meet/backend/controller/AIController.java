package com.sports.meet.backend.controller;

import com.sports.meet.backend.dto.ApiResponse;
import com.sports.meet.backend.dto.ChatRequest;
import com.sports.meet.backend.service.AIService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chat(@RequestBody ChatRequest request) {
        try {
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("消息内容不能为空"));
            }

            String reply = aiService.getReply(request.getMessage(), request.getHistory());
            return ResponseEntity.ok(ApiResponse.success(reply));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("AI服务暂时不可用"));
        }
    }
}
