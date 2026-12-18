package com.novastack.promptpulse.mcpserver.controller;

import com.novastack.promptpulse.mcpserver.dto.AiAskRequest;
import com.novastack.promptpulse.mcpserver.dto.AiAskResponse;
import com.novastack.promptpulse.mcpserver.service.AiAssistantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService aiAssistantService;
    

    public AiController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest request) {
        if (request.question() == null || request.question().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
        }
        // conversationId is accepted now and used for memory in step 4
        String answer = aiAssistantService.ask(request.question());
        return new AiAskResponse(answer);
    }
    
    
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question,
                               @RequestParam String conversationId) {
        // conversationId is used for memory in step 4
        return aiAssistantService.stream(question);
    }
}