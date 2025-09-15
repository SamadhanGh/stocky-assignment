package com.stocky.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_user_valuation")
public class DailyUserValuation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "valuation_date", nullable = false)
    private LocalDate valuationDate;
    
    @Column(name = "total_inr_value", nullable = false, precision = 18, scale = 4)
    private BigDecimal totalInrValue = BigDecimal.ZERO;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Constructors
    public DailyUserValuation() {}
    
    public DailyUserValuation(String userId, LocalDate valuationDate, BigDecimal totalInrValue) {
        this.userId = userId;
        this.valuationDate = valuationDate;
        this.totalInrValue = totalInrValue;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public LocalDate getValuationDate() { return valuationDate; }
    public void setValuationDate(LocalDate valuationDate) { this.valuationDate = valuationDate; }
    
    public BigDecimal getTotalInrValue() { return totalInrValue; }
    public void setTotalInrValue(BigDecimal totalInrValue) { this.totalInrValue = totalInrValue; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}