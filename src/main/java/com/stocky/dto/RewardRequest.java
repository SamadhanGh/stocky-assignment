//package com.stocky.dto;
//
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
//import jakarta.validation.constraints.Positive;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.Map;
//
//public class RewardRequest {
//
//    @NotBlank(message = "Event ID is required")
//    private String eventId;
//
//    @NotBlank(message = "User ID is required")
//    private String userId;
//
//    @NotBlank(message = "Symbol is required")
//    private String symbol;
//
//    @NotNull(message = "Quantity is required")
//    @Positive(message = "Quantity must be positive")
//    private BigDecimal quantity;
//
//    private String reason;
//
//    @NotNull(message = "Timestamp is required")
//    private LocalDateTime timestamp;
//
//    private Map<String, Object> metadata;
//
//    private Boolean isReversal = false;
//    private String reversalOfEventId;
//
//    // Constructors
//    public RewardRequest() {}
//
//    // Getters and Setters
//    public String getEventId() { return eventId; }
//    public void setEventId(String eventId) { this.eventId = eventId; }
//
//    public String getUserId() { return userId; }
//    public void setUserId(String userId) { this.userId = userId; }
//
//    public String getSymbol() { return symbol; }
//    public void setSymbol(String symbol) { this.symbol = symbol; }
//
//    public BigDecimal getQuantity() { return quantity; }
//    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
//
//    public String getReason() { return reason; }
//    public void setReason(String reason) { this.reason = reason; }
//
//    public LocalDateTime getTimestamp() { return timestamp; }
//    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
//
//    public Map<String, Object> getMetadata() { return metadata; }
//    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
//
//    public Boolean getIsReversal() { return isReversal; }
//    public void setIsReversal(Boolean isReversal) { this.isReversal = isReversal; }
//
//    public String getReversalOfEventId() { return reversalOfEventId; }
//    public void setReversalOfEventId(String reversalOfEventId) { this.reversalOfEventId = reversalOfEventId; }
//}

package com.stocky.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class RewardRequest {

    @NotBlank(message = "Event ID is required")
    private String eventId;

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Symbol is required")
    private String symbol;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private BigDecimal quantity;

    private String reason;

    @NotNull(message = "Timestamp is required")
    private LocalDateTime timestamp;

    private Map<String, Object> metadata;

    private Boolean isReversal = false;
    private String reversalOfEventId;

    // Constructors
    public RewardRequest() {}

    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    // ✅ Java convention for boolean getter
    public Boolean isReversal() { return isReversal; }
    public void setReversal(Boolean isReversal) { this.isReversal = isReversal; }

    public String getReversalOfEventId() { return reversalOfEventId; }
    public void setReversalOfEventId(String reversalOfEventId) { this.reversalOfEventId = reversalOfEventId; }
}
