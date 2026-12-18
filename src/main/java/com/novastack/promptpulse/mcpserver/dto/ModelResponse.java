package com.novastack.promptpulse.mcpserver.dto;



public record ModelResponse(
        Long id,
        String provider,
        String modelName,
        boolean active) {
}