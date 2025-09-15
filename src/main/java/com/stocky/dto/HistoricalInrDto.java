package com.stocky.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class HistoricalInrDto {
    
    private LocalDate date;
    private BigDecimal totalInrValue;
    
    // Constructors
    public HistoricalInrDto() {}
    
    public HistoricalInrDto(LocalDate date, BigDecimal totalInrValue) {
        this.date = date;
        this.totalInrValue = totalInrValue;
    }
    
    // Getters and Setters
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public BigDecimal getTotalInrValue() { return totalInrValue; }
    public void setTotalInrValue(BigDecimal totalInrValue) { this.totalInrValue = totalInrValue; }
}