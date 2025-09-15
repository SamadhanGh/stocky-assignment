//package com.stocky.dto;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.List;
//
//public class RewardResponse {
//
//    private Long rewardId;
//    private String eventId;
//    private String status;
//    private String userId;
//    private String symbol;
//    private BigDecimal quantity;
//    private String reason;
//
//    // Format LocalDateTime for JSON
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private LocalDateTime timestamp;
//
//    private List<LedgerEntryDto> ledgerEntries;
//    private String message;
//
//    public static class LedgerEntryDto {
//        private String accountName;
//        private BigDecimal debitAmount;
//        private BigDecimal creditAmount;
//        private String description;
//
//        // ✅ No-arg constructor required by Jackson
//        public LedgerEntryDto() {}
//
//        public LedgerEntryDto(String accountName, BigDecimal debitAmount,
//                              BigDecimal creditAmount, String description) {
//            this.accountName = accountName;
//            this.debitAmount = debitAmount;
//            this.creditAmount = creditAmount;
//            this.description = description;
//        }
//
//        // Getters and Setters
//        public String getAccountName() { return accountName; }
//        public void setAccountName(String accountName) { this.accountName = accountName; }
//
//        public BigDecimal getDebitAmount() { return debitAmount; }
//        public void setDebitAmount(BigDecimal debitAmount) { this.debitAmount = debitAmount; }
//
//        public BigDecimal getCreditAmount() { return creditAmount; }
//        public void setCreditAmount(BigDecimal creditAmount) { this.creditAmount = creditAmount; }
//
//        public String getDescription() { return description; }
//        public void setDescription(String description) { this.description = description; }
//    }
//
//    // Constructors
//    public RewardResponse() {}
//
//    public RewardResponse(Long rewardId, String eventId, String status, String message) {
//        this.rewardId = rewardId;
//        this.eventId = eventId;
//        this.status = status;
//        this.message = message;
//    }
//
//    // Getters and Setters
//    public Long getRewardId() { return rewardId; }
//    public void setRewardId(Long rewardId) { this.rewardId = rewardId; }
//
//    public String getEventId() { return eventId; }
//    public void setEventId(String eventId) { this.eventId = eventId; }
//
//    public String getStatus() { return status; }
//    public void setStatus(String status) { this.status = status; }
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
//    public List<LedgerEntryDto> getLedgerEntries() { return ledgerEntries; }
//    public void setLedgerEntries(List<LedgerEntryDto> ledgerEntries) { this.ledgerEntries = ledgerEntries; }
//
//    public String getMessage() { return message; }
//    public void setMessage(String message) { this.message = message; }
//}


package com.stocky.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class RewardResponse {

    private Long rewardId;
    private String eventId;
    private String status;
    private String userId;
    private String symbol;
    private BigDecimal quantity;
    private String reason;

    // ✅ JSON friendly format for LocalDateTime
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private List<LedgerEntryDto> ledgerEntries;
    private String message;

    // ---------------- LedgerEntryDto ----------------
    public static class LedgerEntryDto {
        private String accountName;
        private BigDecimal debitAmount;
        private BigDecimal creditAmount;
        private String description;

        // ✅ Needed by Jackson
        public LedgerEntryDto() {}

        public LedgerEntryDto(String accountName, BigDecimal debitAmount,
                              BigDecimal creditAmount, String description) {
            this.accountName = accountName;
            this.debitAmount = debitAmount;
            this.creditAmount = creditAmount;
            this.description = description;
        }

        // Getters & Setters
        public String getAccountName() { return accountName; }
        public void setAccountName(String accountName) { this.accountName = accountName; }

        public BigDecimal getDebitAmount() { return debitAmount; }
        public void setDebitAmount(BigDecimal debitAmount) { this.debitAmount = debitAmount; }

        public BigDecimal getCreditAmount() { return creditAmount; }
        public void setCreditAmount(BigDecimal creditAmount) { this.creditAmount = creditAmount; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // ---------------- Constructors ----------------
    public RewardResponse() {}

    public RewardResponse(Long rewardId, String eventId, String status, String message) {
        this.rewardId = rewardId;
        this.eventId = eventId;
        this.status = status;
        this.message = message;
    }

    // ---------------- Getters & Setters ----------------
    public Long getRewardId() { return rewardId; }
    public void setRewardId(Long rewardId) { this.rewardId = rewardId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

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

    public List<LedgerEntryDto> getLedgerEntries() { return ledgerEntries; }
    public void setLedgerEntries(List<LedgerEntryDto> ledgerEntries) { this.ledgerEntries = ledgerEntries; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
