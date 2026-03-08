package com.routeoptimizer.controller;

import com.routeoptimizer.dto.RouteDto;
import com.routeoptimizer.service.GeminiAiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@CrossOrigin(origins = "*")
public class AiChatController {

    private final GeminiAiService claudeAiService;

    public AiChatController(GeminiAiService geminiAiService) {
        this.claudeAiService = geminiAiService;
    }

    /**
     * POST /api/v1/ai/chat
     * Sends messages to Claude AI with live route/conflict data as context
     *
     * Request body:
     * {
     *   "messages": [
     *     {"role": "user", "content": "What's the safest route from Warsaw to Almaty?"}
     *   ]
     * }
     */
    @PostMapping("/chat")
    public ResponseEntity<RouteDto.ChatResponse> chat(
            @RequestBody RouteDto.ChatRequest request) {
        RouteDto.ChatResponse response = claudeAiService.chat(request);
        return ResponseEntity.ok(response);
    }
}
