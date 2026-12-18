package com.novastack.promptpulse.mcpserver.service;

import com.novastack.promptpulse.mcpserver.dto.ModelResponse;
import com.novastack.promptpulse.mcpserver.repository.LlmModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModelService {

    private final LlmModelRepository modelRepository;

    public ModelService(LlmModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public List<ModelResponse> getAllModels() {
        return modelRepository.findAll().stream()
                .map(m -> new ModelResponse(
                        m.getId(),
                        m.getProvider(),
                        m.getModelName(),
                        m.isActive()))
                .toList();
    }
}