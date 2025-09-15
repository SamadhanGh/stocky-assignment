package com.stocky.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rewards")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", unique = true, nullable = false)
    private String eventId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false)
    private String symbol;

    @Column(nullable = false, precision = 18, scale = 6)
    private BigDecimal quantity;

    private String reason;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    // Fix: Use TEXT instead of jsonb
    @Column(columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "is_reversal", nullable = false)
    private Boolean isReversal = false;

    @Column(name = "reversal_of_event_id")
    private String reversalOfEventId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Auto-set createdAt when inserting new record
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // ---------------- Constructors ----------------
    public Reward() {}

    public Reward(String eventId, String userId, String symbol,
                  BigDecimal quantity, String reason, LocalDateTime timestamp) {
        this.eventId = eventId;
        this.userId = userId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.reason = reason;
        this.timestamp = timestamp;
    }

    // ---------------- Getters & Setters ----------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }

    public Boolean getIsReversal() { return isReversal; }
    public void setIsReversal(Boolean isReversal) { this.isReversal = isReversal; }

    public String getReversalOfEventId() { return reversalOfEventId; }
    public void setReversalOfEventId(String reversalOfEventId) { this.reversalOfEventId = reversalOfEventId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
