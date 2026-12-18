package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.dto.MonthlyUsageResult;
import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

// TODO imports: let your IDE add them (Ctrl+Shift+O in Eclipse):
//   McpTool and McpToolParam

@Component
public class MonthlyUsageTools {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "getMonthlyUsage",
             description = "Returns an engineer's token consumption for the current calendar month: "
                         + "consumed tokens, monthly quota, remaining tokens and status "
                         + "(Normal, Near limit or Quota reached). Read-only.")
    public MonthlyUsageResult getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, e.g. 'Nour Ben Salem'",
                          required = true) String fullName) {

        Engineer engineer = engineerRepository.findByFullNameIgnoreCase(fullName.trim());

        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        long consumed = usageLogRepository.sumTokensBetween(engineer.getId(), start, end);
        long quota = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(0, quota - consumed);

        double percentage;
        if (quota > 0) {
            percentage = Math.round(consumed * 1000.0 / quota) / 10.0;
        } else {
            percentage = consumed > 0 ? 100.0 : 0.0;
        }

        String status;
        if (percentage >= 100) {
            status = "Quota reached";
        } else if (percentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new MonthlyUsageResult(engineer.getFullName(), consumed, quota,
                remaining, percentage, status);
    }
}