package com.stocky.service;

import com.stocky.dto.RewardResponse;
import com.stocky.model.Reward;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class LedgerService {
    
    private static final Logger logger = LoggerFactory.getLogger(LedgerService.class);
    
    public List<RewardResponse.LedgerEntryDto> createRewardLedgerEntries(Reward reward) {
        logger.debug("Creating ledger entries for reward: {}", reward.getId());
        
        List<RewardResponse.LedgerEntryDto> entries = new ArrayList<>();
        
        // For simplicity, we're creating mock ledger entries
        // In a real system, this would interact with actual ledger tables
        
        BigDecimal estimatedValue = reward.getQuantity().multiply(new BigDecimal("100.00")); // Mock price
        
        // Debit: Stock Holdings (Asset increases)
        entries.add(new RewardResponse.LedgerEntryDto(
            "Stock Holdings", 
            estimatedValue, 
            BigDecimal.ZERO,
            "Stock reward - " + reward.getSymbol()
        ));
        
        // Credit: Stock Rewards Revenue (Revenue increases)
        entries.add(new RewardResponse.LedgerEntryDto(
            "Stock Rewards Revenue", 
            BigDecimal.ZERO, 
            estimatedValue,
            "Stock reward revenue - " + reward.getSymbol()
        ));
        
        logger.debug("Created {} ledger entries for reward: {}", entries.size(), reward.getId());
        
        return entries;
    }
}