package com.novastack.promptpulse.mcpserver.dto;

public record AiAskRequest(
        String question,
        String conversationId) {
}