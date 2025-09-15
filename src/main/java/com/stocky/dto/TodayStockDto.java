package com.stocky.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TodayStockDto {
    
    private String eventId;
    private String symbol;
    private BigDecimal quantity;
    private String reason;
    private LocalDateTime timestamp;
    private BigDecimal currentPrice;
    private BigDecimal currentValue;
    
    // Constructors
    public TodayStockDto() {}
    
    public TodayStockDto(String eventId, String symbol, BigDecimal quantity, 
                        String reason, LocalDateTime timestamp) {
        this.eventId = eventId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.reason = reason;
        this.timestamp = timestamp;
    }
    
    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    
    public BigDecimal getCurrentValue() { return currentValue; }
    public void setCurrentValue(BigDecimal currentValue) { this.currentValue = currentValue; }
}