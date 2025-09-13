package com.lumen.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

@Entity
@Table(name = "plans")
public class Plan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long planId;
    
    @NotBlank(message = "Plan name is required")
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 50)
    private String quota;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @NotNull(message = "Duration is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Duration duration;
    
    @Column(columnDefinition = "TEXT")
    private String features;
    
    // Constructors
    public Plan() {}
    
    public Plan(String name, String quota, BigDecimal price, Duration duration, String features) {
        this.name = name;
        this.quota = quota;
        this.price = price;
        this.duration = duration;
        this.features = features;
    }
    
    // Getters and Setters
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getQuota() { return quota; }
    public void setQuota(String quota) { this.quota = quota; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public Duration getDuration() { return duration; }
    public void setDuration(Duration duration) { this.duration = duration; }
    
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    
    // Duration enum
    public enum Duration {
        MONTHLY, YEARLY
    }
}
