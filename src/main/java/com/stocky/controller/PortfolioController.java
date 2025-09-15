package com.stocky.controller;

import com.stocky.dto.HistoricalInrDto;
import com.stocky.dto.PortfolioDto;
import com.stocky.dto.TodayStockDto;
import com.stocky.dto.UserStatsDto;
import com.stocky.service.PortfolioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PortfolioController {
    
    private static final Logger logger = LoggerFactory.getLogger(PortfolioController.class);
    
    @Autowired
    private PortfolioService portfolioService;
    
    @GetMapping("/today-stocks/{userId}")
    public ResponseEntity<List<TodayStockDto>> getTodayStocks(@PathVariable String userId) {
        logger.info("Getting today's stocks for user: {}", userId);
        
        try {
            List<TodayStockDto> todayStocks = portfolioService.getTodayStocks(userId);
            return ResponseEntity.ok(todayStocks);
        } catch (Exception e) {
            logger.error("Error getting today's stocks for user: {}", userId, e);
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/historical-inr/{userId}")
    public ResponseEntity<List<HistoricalInrDto>> getHistoricalInr(@PathVariable String userId) {
        logger.info("Getting historical INR valuations for user: {}", userId);
        
        try {
            List<HistoricalInrDto> historicalData = portfolioService.getHistoricalInr(userId);
            return ResponseEntity.ok(historicalData);
        } catch (Exception e) {
            logger.error("Error getting historical INR for user: {}", userId, e);
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/stats/{userId}")
    public ResponseEntity<UserStatsDto> getUserStats(@PathVariable String userId) {
        logger.info("Getting user stats for user: {}", userId);
        
        try {
            UserStatsDto stats = portfolioService.getUserStats(userId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Error getting user stats for user: {}", userId, e);
            return ResponseEntity.status(500).build();
        }
    }
    
    @GetMapping("/portfolio/{userId}")
    public ResponseEntity<PortfolioDto> getPortfolio(@PathVariable String userId) {
        logger.info("Getting portfolio for user: {}", userId);
        
        try {
            PortfolioDto portfolio = portfolioService.getPortfolio(userId);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            logger.error("Error getting portfolio for user: {}", userId, e);
            return ResponseEntity.status(500).build();
        }
    }
}