package com.novastack.promptpulse.mcpserver.controller;

import com.novastack.promptpulse.mcpserver.dto.EngineerResponse;
import com.novastack.promptpulse.mcpserver.dto.QuotaResponse;
import com.novastack.promptpulse.mcpserver.service.EngineerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/engineers")
public class EngineerController {

    private final EngineerService engineerService;

    public EngineerController(EngineerService engineerService) {
        this.engineerService = engineerService;
    }

    @GetMapping
    public List<EngineerResponse> getAll() {
        return engineerService.getAllEngineers();
    }

    @GetMapping("/{id}/quota")
    public QuotaResponse getQuota(@PathVariable Long id) {
        return engineerService.getQuota(id);
    }
}