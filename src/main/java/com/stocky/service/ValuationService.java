package com.stocky.service;

import com.stocky.model.DailyUserValuation;
import com.stocky.model.UserPosition;
import com.stocky.repository.DailyUserValuationRepository;
import com.stocky.repository.UserPositionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ValuationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ValuationService.class);
    
    @Autowired
    private UserPositionRepository userPositionRepository;
    
    @Autowired
    private DailyUserValuationRepository dailyUserValuationRepository;
    
    @Autowired
    private PriceService priceService;
    
    @Scheduled(cron = "${stocky.valuation.schedule:0 0 1 * * *}") // Daily at 1 AM
    public void performDailyValuation() {
        logger.info("Starting daily valuation job");
        
        try {
            LocalDate yesterday = LocalDate.now().minusDays(1);
            
            // Get all users with positions
            List<String> usersWithPositions = userPositionRepository.findAll()
                    .stream()
                    .map(UserPosition::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            
            logger.info("Found {} users with positions for valuation", usersWithPositions.size());
            
            for (String userId : usersWithPositions) {
                try {
                    calculateAndStoreDailyValuation(userId, yesterday);
                } catch (Exception e) {
                    logger.error("Failed to calculate daily valuation for user: {}", userId, e);
                }
            }
            
            logger.info("Completed daily valuation job");
            
        } catch (Exception e) {
            logger.error("Error during daily valuation job", e);
        }
    }
    
    @Transactional
    public void calculateAndStoreDailyValuation(String userId, LocalDate valuationDate) {
        logger.debug("Calculating daily valuation for user: {} on date: {}", userId, valuationDate);
        
        // Check if valuation already exists
        if (dailyUserValuationRepository.findByUserIdAndValuationDate(userId, valuationDate).isPresent()) {
            logger.debug("Valuation already exists for user: {} on date: {}", userId, valuationDate);
            return;
        }
        
        // Get user positions
        List<UserPosition> positions = userPositionRepository
                .findByUserIdAndTotalQuantityGreaterThan(userId, BigDecimal.ZERO);
        
        if (positions.isEmpty()) {
            logger.debug("No positions found for user: {}", userId);
            return;
        }
        
        // Get current prices for all symbols
        List<String> symbols = positions.stream()
                .map(UserPosition::getSymbol)
                .collect(Collectors.toList());
        
        Map<String, BigDecimal> currentPrices = priceService.getCurrentPrices(symbols);
        
        // Calculate total portfolio value
        BigDecimal totalValue = positions.stream()
                .map(position -> {
                    BigDecimal price = currentPrices.get(position.getSymbol());
                    return position.getTotalQuantity().multiply(price);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(4, RoundingMode.HALF_UP);
        
        // Store the valuation
        DailyUserValuation valuation = new DailyUserValuation(userId, valuationDate, totalValue);
        dailyUserValuationRepository.save(valuation);
        
        logger.debug("Stored daily valuation for user: {} on date: {}, value: {}", 
                    userId, valuationDate, totalValue);
    }
    
    // Method to update prices hourly
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void updateHourlyPrices() {
        logger.info("Starting hourly price update job");
        
        try {
            priceService.updatePricesForActiveSymbols();
            logger.info("Completed hourly price update job");
        } catch (Exception e) {
            logger.error("Error during hourly price update job", e);
        }
    }
}