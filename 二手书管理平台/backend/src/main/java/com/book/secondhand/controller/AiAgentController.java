package com.book.secondhand.controller;

import com.book.secondhand.common.Result;
import com.book.secondhand.service.AiAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai-agent")
@RequiredArgsConstructor
public class AiAgentController {

    private final AiAgentService aiAgentService;

    @PostMapping("/query")
    public Result<Map<String, Object>> query(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            throw new RuntimeException("问题不能为空");
        }
        return Result.success(aiAgentService.query(question));
    }
}
