package com.novastack.promptpulse.mcpserver.dto;

public record UsageRequest(
        Long engineerId,
        Long modelId,
        int inputTokens,
        int outputTokens,
        String purpose) {
}