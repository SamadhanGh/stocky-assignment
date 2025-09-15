package com.stocky.service;

import com.stocky.dto.HistoricalInrDto;
import com.stocky.dto.PortfolioDto;
import com.stocky.dto.TodayStockDto;
import com.stocky.dto.UserStatsDto;
import com.stocky.model.DailyUserValuation;
import com.stocky.model.Reward;
import com.stocky.model.UserPosition;
import com.stocky.repository.DailyUserValuationRepository;
import com.stocky.repository.RewardRepository;
import com.stocky.repository.UserPositionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PortfolioService {
    
    private static final Logger logger = LoggerFactory.getLogger(PortfolioService.class);
    
    @Autowired
    private RewardRepository rewardRepository;
    
    @Autowired
    private UserPositionRepository userPositionRepository;
    
    @Autowired
    private DailyUserValuationRepository dailyUserValuationRepository;
    
    @Autowired
    private PriceService priceService;
    
    public List<TodayStockDto> getTodayStocks(String userId) {
        logger.debug("Getting today's stocks for user: {}", userId);
        
        List<Reward> todayRewards = rewardRepository.findTodayRewardsByUserId(userId);
        
        // Get unique symbols to fetch current prices
        List<String> symbols = todayRewards.stream()
                .map(Reward::getSymbol)
                .distinct()
                .collect(Collectors.toList());
        
        Map<String, BigDecimal> currentPrices = priceService.getCurrentPrices(symbols);
        
        return todayRewards.stream()
                .map(reward -> {
                    TodayStockDto dto = new TodayStockDto(
                        reward.getEventId(),
                        reward.getSymbol(),
                        reward.getQuantity(),
                        reward.getReason(),
                        reward.getTimestamp()
                    );
                    
                    BigDecimal currentPrice = currentPrices.get(reward.getSymbol());
                    dto.setCurrentPrice(currentPrice);
                    dto.setCurrentValue(reward.getQuantity().multiply(currentPrice));
                    
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    public List<HistoricalInrDto> getHistoricalInr(String userId) {
        logger.debug("Getting historical INR valuations for user: {}", userId);
        
        List<DailyUserValuation> historicalData = dailyUserValuationRepository.findHistoricalByUserId(userId);
        
        return historicalData.stream()
                .map(valuation -> new HistoricalInrDto(valuation.getValuationDate(), valuation.getTotalInrValue()))
                .collect(Collectors.toList());
    }
    
    public UserStatsDto getUserStats(String userId) {
        logger.debug("Getting user stats for user: {}", userId);
        
        // Get today's shares by symbol
        Map<String, BigDecimal> todaySharesBySymbol = getTodaySharesBySymbol(userId);
        
        // Get current portfolio value
        BigDecimal currentPortfolioValue = getCurrentPortfolioValue(userId);
        
        return new UserStatsDto(todaySharesBySymbol, currentPortfolioValue);
    }
    
    public PortfolioDto getPortfolio(String userId) {
        logger.debug("Getting full portfolio for user: {}", userId);
        
        List<UserPosition> positions = userPositionRepository
                .findByUserIdAndTotalQuantityGreaterThan(userId, BigDecimal.ZERO);
        
        if (positions.isEmpty()) {
            return new PortfolioDto(userId, BigDecimal.ZERO, List.of());
        }
        
        List<String> symbols = positions.stream()
                .map(UserPosition::getSymbol)
                .collect(Collectors.toList());
        
        Map<String, BigDecimal> currentPrices = priceService.getCurrentPrices(symbols);
        
        List<PortfolioDto.HoldingDto> holdings = positions.stream()
                .map(position -> {
                    BigDecimal currentPrice = currentPrices.get(position.getSymbol());
                    return new PortfolioDto.HoldingDto(
                        position.getSymbol(),
                        position.getTotalQuantity(),
                        currentPrice,
                        position.getAvgCostBasis()
                    );
                })
                .collect(Collectors.toList());
        
        BigDecimal totalValue = holdings.stream()
                .map(PortfolioDto.HoldingDto::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return new PortfolioDto(userId, totalValue, holdings);
    }
    
    private Map<String, BigDecimal> getTodaySharesBySymbol(String userId) {
        List<Object[]> results = rewardRepository.findTodayQuantityBySymbolForUser(userId);
        
        Map<String, BigDecimal> todayShares = new HashMap<>();
        for (Object[] result : results) {
            String symbol = (String) result[0];
            BigDecimal quantity = (BigDecimal) result[1];
            todayShares.put(symbol, quantity);
        }
        
        return todayShares;
    }
    
    private BigDecimal getCurrentPortfolioValue(String userId) {
        List<UserPosition> positions = userPositionRepository
                .findByUserIdAndTotalQuantityGreaterThan(userId, BigDecimal.ZERO);
        
        if (positions.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        List<String> symbols = positions.stream()
                .map(UserPosition::getSymbol)
                .collect(Collectors.toList());
        
        Map<String, BigDecimal> currentPrices = priceService.getCurrentPrices(symbols);
        
        return positions.stream()
                .map(position -> {
                    BigDecimal currentPrice = currentPrices.get(position.getSymbol());
                    return position.getTotalQuantity().multiply(currentPrice);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(4, RoundingMode.HALF_UP);
    }
}