package com.novastack.promptpulse.mcpserver.dto;


public record QuotaResponse(
        Long engineerId,
        String fullName,
        long monthlyLimit,
        long consumedTokens,
        long remainingTokens,
        double usagePercentage,
        String status) {
}
