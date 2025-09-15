package com.stocky.dto;

import java.math.BigDecimal;
import java.util.List;

public class PortfolioDto {
    
    private String userId;
    private BigDecimal totalValueInr;
    private List<HoldingDto> holdings;
    
    public static class HoldingDto {
        private String symbol;
        private BigDecimal quantity;
        private BigDecimal currentPrice;
        private BigDecimal currentValue;
        private BigDecimal avgCostBasis;
        private BigDecimal unrealizedGainLoss;
        
        public HoldingDto(String symbol, BigDecimal quantity, BigDecimal currentPrice, 
                         BigDecimal avgCostBasis) {
            this.symbol = symbol;
            this.quantity = quantity;
            this.currentPrice = currentPrice;
            this.avgCostBasis = avgCostBasis;
            this.currentValue = quantity.multiply(currentPrice);
            if (avgCostBasis != null) {
                this.unrealizedGainLoss = currentValue.subtract(quantity.multiply(avgCostBasis));
            }
        }
        
        // Getters and Setters
        public String getSymbol() { return symbol; }
        public void setSymbol(String symbol) { this.symbol = symbol; }
        
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
        
        public BigDecimal getCurrentPrice() { return currentPrice; }
        public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
        
        public BigDecimal getCurrentValue() { return currentValue; }
        public void setCurrentValue(BigDecimal currentValue) { this.currentValue = currentValue; }
        
        public BigDecimal getAvgCostBasis() { return avgCostBasis; }
        public void setAvgCostBasis(BigDecimal avgCostBasis) { this.avgCostBasis = avgCostBasis; }
        
        public BigDecimal getUnrealizedGainLoss() { return unrealizedGainLoss; }
        public void setUnrealizedGainLoss(BigDecimal unrealizedGainLoss) { this.unrealizedGainLoss = unrealizedGainLoss; }
    }
    
    // Constructors
    public PortfolioDto() {}
    
    public PortfolioDto(String userId, BigDecimal totalValueInr, List<HoldingDto> holdings) {
        this.userId = userId;
        this.totalValueInr = totalValueInr;
        this.holdings = holdings;
    }
    
    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public BigDecimal getTotalValueInr() { return totalValueInr; }
    public void setTotalValueInr(BigDecimal totalValueInr) { this.totalValueInr = totalValueInr; }
    
    public List<HoldingDto> getHoldings() { return holdings; }
    public void setHoldings(List<HoldingDto> holdings) { this.holdings = holdings; }
}