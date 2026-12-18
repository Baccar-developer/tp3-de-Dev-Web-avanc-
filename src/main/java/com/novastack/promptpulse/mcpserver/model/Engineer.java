package com.novastack.promptpulse.mcpserver.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    private String team;

    @Column(name = "monthly_token_limit")
    private long monthlyTokenLimit;

    private boolean active;

    // Owning side of the many-to-many (the only @JoinTable)
    @ManyToMany
    @JoinTable(name = "engineer_models",
            joinColumns = @JoinColumn(name = "engineer_id"),
            inverseJoinColumns = @JoinColumn(name = "model_id"))
    private Set<LlmModel> models = new HashSet<>();

    @OneToMany(mappedBy = "engineer")
    private List<UsageLog> usageLogs = new ArrayList<>();

    public Engineer() {}

    public Engineer(String fullName, String team, long monthlyTokenLimit, boolean active) {
        this.fullName = fullName;
        this.team = team;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }

    public long getMonthlyTokenLimit() { return monthlyTokenLimit; }
    public void setMonthlyTokenLimit(long monthlyTokenLimit) { this.monthlyTokenLimit = monthlyTokenLimit; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Set<LlmModel> getModels() { return models; }
    public void setModels(Set<LlmModel> models) { this.models = models; }

    public List<UsageLog> getUsageLogs() { return usageLogs; }
    public void setUsageLogs(List<UsageLog> usageLogs) { this.usageLogs = usageLogs; }
}