package com.novastack.promptpulse.mcpserver.dto;


import java.time.LocalDateTime;

public record UsageResponse(
        Long id,
        String engineerName,
        String modelName,
        int inputTokens,
        int outputTokens,
        String purpose,
        LocalDateTime usedAt) {
}
