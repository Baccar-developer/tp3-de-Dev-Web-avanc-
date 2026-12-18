package com.novastack.promptpulse.mcpserver.controller;

import com.novastack.promptpulse.mcpserver.dto.UsageRequest;
import com.novastack.promptpulse.mcpserver.dto.UsageResponse;
import com.novastack.promptpulse.mcpserver.model.UsageLog;
import com.novastack.promptpulse.mcpserver.service.UsageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping
    public List<UsageResponse> getAll() {
        return usageService.getAllUsages();
    }

    @PostMapping
    public ResponseEntity<UsageResponse> create(@RequestBody UsageRequest request) {
        UsageLog saved = usageService.recordUsage(
                request.engineerId(),
                request.modelId(),
                request.inputTokens(),
                request.outputTokens(),
                request.purpose());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usageService.toResponse(saved));
    }
    
    
}