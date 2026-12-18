package com.novastack.promptpulse.mcpserver.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private static final String SYSTEM_PROMPT = """
            You are the PromptPulse assistant for NovaStack.
            You help answer questions about AI model usage by engineers.
            Never invent database usage figures. If you do not have real data, say so.
            """;

    private final ChatClient chatClient;

    // Spring Boot auto-configures a ChatClient.Builder (Ollama model from application.properties)
    public AiAssistantService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
    
    public Flux<String> stream(String question) {
        return chatClient.prompt()
                .user(question)
                .stream()
                .content();
    }
}