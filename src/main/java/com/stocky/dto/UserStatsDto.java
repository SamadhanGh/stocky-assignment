package com.stocky.dto;

import java.math.BigDecimal;
import java.util.Map;

public class UserStatsDto {
    
    private Map<String, BigDecimal> todaySharesBySymbol;
    private BigDecimal currentPortfolioValueInr;
    
    // Constructors
    public UserStatsDto() {}
    
    public UserStatsDto(Map<String, BigDecimal> todaySharesBySymbol, BigDecimal currentPortfolioValueInr) {
        this.todaySharesBySymbol = todaySharesBySymbol;
        this.currentPortfolioValueInr = currentPortfolioValueInr;
    }
    
    // Getters and Setters
    public Map<String, BigDecimal> getTodaySharesBySymbol() { return todaySharesBySymbol; }
    public void setTodaySharesBySymbol(Map<String, BigDecimal> todaySharesBySymbol) { 
        this.todaySharesBySymbol = todaySharesBySymbol; 
    }
    
    public BigDecimal getCurrentPortfolioValueInr() { return currentPortfolioValueInr; }
    public void setCurrentPortfolioValueInr(BigDecimal currentPortfolioValueInr) { 
        this.currentPortfolioValueInr = currentPortfolioValueInr; 
    }
}