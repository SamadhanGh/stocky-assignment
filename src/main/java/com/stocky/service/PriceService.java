package com.stocky.service;

import com.stocky.model.PriceSnapshot;
import com.stocky.repository.PriceSnapshotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class PriceService {
    
    private static final Logger logger = LoggerFactory.getLogger(PriceService.class);
    
    @Autowired
    private PriceSnapshotRepository priceSnapshotRepository;
    
    @Value("${stocky.price-service.failure-rate:0.1}")
    private double failureRate;
    
    private final Random random = new Random();
    
    // Mock base prices for different stocks
    private final Map<String, BigDecimal> basePrices = Map.of(
        "AAPL", new BigDecimal("150.00"),
        "GOOGL", new BigDecimal("2500.00"),
        "MSFT", new BigDecimal("300.00"),
        "TSLA", new BigDecimal("800.00"),
        "AMZN", new BigDecimal("3200.00"),
        "RELIANCE", new BigDecimal("2400.00"),
        "TCS", new BigDecimal("3500.00"),
        "INFY", new BigDecimal("1400.00")
    );
    
    public BigDecimal getCurrentPrice(String symbol) {
        logger.debug("Getting current price for symbol: {}", symbol);
        
        // Simulate API failure
        if (random.nextDouble() < failureRate) {
            logger.warn("Mock price service failure for symbol: {}", symbol);
            return getLastKnownPrice(symbol).orElse(getDefaultPrice(symbol));
        }
        
        // Generate mock price with some volatility
        BigDecimal basePrice = basePrices.getOrDefault(symbol, new BigDecimal("100.00"));
        double volatility = 0.05; // 5% volatility
        double changePercent = (random.nextDouble() - 0.5) * 2 * volatility;
        BigDecimal price = basePrice.multiply(BigDecimal.ONE.add(BigDecimal.valueOf(changePercent)));
        price = price.setScale(4, RoundingMode.HALF_UP);
        
        // Store the price snapshot
        storePriceSnapshot(symbol, price, false);
        
        return price;
    }
    
    public Map<String, BigDecimal> getCurrentPrices(List<String> symbols) {
        logger.debug("Getting current prices for symbols: {}", symbols);
        
        return symbols.stream()
                .collect(Collectors.toMap(
                    symbol -> symbol,
                    this::getCurrentPrice
                ));
    }
    
    private Optional<BigDecimal> getLastKnownPrice(String symbol) {
        Optional<PriceSnapshot> latest = priceSnapshotRepository.findLatestBySymbol(symbol);
        if (latest.isPresent()) {
            // Mark as stale since we couldn't get fresh price
            PriceSnapshot stalePrice = latest.get();
            storePriceSnapshot(symbol, stalePrice.getPrice(), true);
            return Optional.of(stalePrice.getPrice());
        }
        return Optional.empty();
    }
    
    private BigDecimal getDefaultPrice(String symbol) {
        return basePrices.getOrDefault(symbol, new BigDecimal("100.00"));
    }
    
    private void storePriceSnapshot(String symbol, BigDecimal price, boolean isStale) {
        try {
            PriceSnapshot snapshot = new PriceSnapshot(symbol, price, LocalDateTime.now());
            snapshot.setIsStale(isStale);
            priceSnapshotRepository.save(snapshot);
            logger.debug("Stored price snapshot for {}: {} (stale: {})", symbol, price, isStale);
        } catch (Exception e) {
            logger.error("Failed to store price snapshot for symbol: {}", symbol, e);
        }
    }
    
    // Method for scheduled price updates
    public void updatePricesForActiveSymbols() {
        logger.info("Starting scheduled price update");
        
        // Get all unique symbols from recent rewards or positions
        List<String> activeSymbols = getActiveSymbols();
        
        for (String symbol : activeSymbols) {
            try {
                getCurrentPrice(symbol); // This will store the price
            } catch (Exception e) {
                logger.error("Failed to update price for symbol: {}", symbol, e);
            }
        }
        
        logger.info("Completed scheduled price update for {} symbols", activeSymbols.size());
    }
    
    private List<String> getActiveSymbols() {
        // This could be improved to get symbols from active positions
        return List.of("AAPL", "GOOGL", "MSFT", "TSLA", "AMZN", "RELIANCE", "TCS", "INFY");
    }
}