package com.novastack.promptpulse.mcpserver.service;

import com.novastack.promptpulse.mcpserver.dto.EngineerResponse;
import com.novastack.promptpulse.mcpserver.dto.QuotaResponse;
import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public EngineerService(EngineerRepository engineerRepository,
                           UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional(readOnly = true)
    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll().stream()
                .map(e -> new EngineerResponse(
                        e.getId(),
                        e.getFullName(),
                        e.getTeam(),
                        e.getMonthlyTokenLimit(),
                        e.isActive()))
                .toList();
    }

    @Transactional(readOnly = true)
    public QuotaResponse getQuota(Long engineerId) {
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Engineer not found: " + engineerId));

        // Current calendar month: [first day 00:00, first day of next month 00:00)
        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        long consumed = usageLogRepository.sumTokensBetween(engineerId, start, end);
        long limit = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);

        double percentage;
        if (limit > 0) {
            percentage = Math.round(consumed * 1000.0 / limit) / 10.0; // 1 decimal
        } else {
            percentage = consumed > 0 ? 100.0 : 0.0; // avoid division by zero
        }

        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(engineer.getId(), engineer.getFullName(),
                limit, consumed, remaining, percentage, status);
    }
}