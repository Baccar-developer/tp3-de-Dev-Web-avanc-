package com.novastack.promptpulse.mcpserver.service;

import java.util.List;

import com.novastack.promptpulse.mcpserver.dto.UsageResponse;
import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.model.LlmModel;
import com.novastack.promptpulse.mcpserver.model.UsageLog;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.LlmModelRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class UsageService {

    private final EngineerRepository engineerRepository;
    private final LlmModelRepository modelRepository;
    private final UsageLogRepository usageLogRepository;

    // Constructor injection (no @Autowired needed with a single constructor)
    public UsageService(EngineerRepository engineerRepository,
                        LlmModelRepository modelRepository,
                        UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.modelRepository = modelRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public UsageLog recordUsage(Long engineerId, Long modelId,
                                int inputTokens, int outputTokens, String purpose) {

        // 1. Existence -> 404
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Engineer not found: " + engineerId));

        LlmModel model = modelRepository.findById(modelId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Model not found: " + modelId));

        // 2. Active status -> 400
        if (!engineer.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Engineer is not active");
        }
        if (!model.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model is not active");
        }

        // 3. Non-negative tokens -> 400
        if (inputTokens < 0 || outputTokens < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Token quantities must be non-negative");
        }

        // 4. Save
        UsageLog log = new UsageLog(engineer, model, inputTokens, outputTokens,
                purpose, LocalDateTime.now());
        return usageLogRepository.save(log);
    }
    
    @Transactional(readOnly=true)
    public List<UsageResponse> getAllUsages(){
            return usageLogRepository.findAll().stream()
                    .map(
                    		u-> new UsageResponse(
                                    u.getId(),
                                    u.getEngineer().getFullName(),
                                    u.getModel().getModelName(),
                                    u.getInputTokens(),
                                    u.getOutputTokens(),
                                    u.getPurpose(),
                                    u.getUsedAt())
                        )
                    .toList();
        }
    public UsageResponse toResponse(UsageLog u) {
        return new UsageResponse(
                u.getId(),
                u.getEngineer().getFullName(),
                u.getModel().getModelName(),
                u.getInputTokens(),
                u.getOutputTokens(),
                u.getPurpose(),
                u.getUsedAt());
    }
}