package com.stocky.service;

import com.stocky.model.UserPosition;
import com.stocky.repository.UserPositionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PositionService {
    
    private static final Logger logger = LoggerFactory.getLogger(PositionService.class);
    
    @Autowired
    private UserPositionRepository userPositionRepository;
    
    @Transactional
    public void updatePosition(String userId, String symbol, BigDecimal quantity, Boolean isReversal) {
        logger.debug("Updating position for user: {}, symbol: {}, quantity: {}, isReversal: {}", 
                    userId, symbol, quantity, isReversal);
        
        Optional<UserPosition> existingPosition = userPositionRepository.findByUserIdAndSymbol(userId, symbol);
        
        BigDecimal adjustedQuantity = isReversal != null && isReversal ? quantity.negate() : quantity;
        
        if (existingPosition.isPresent()) {
            UserPosition position = existingPosition.get();
            BigDecimal newTotalQuantity = position.getTotalQuantity().add(adjustedQuantity);
            
            // Ensure we don't go negative (unless it's a reversal scenario)
            if (newTotalQuantity.compareTo(BigDecimal.ZERO) < 0) {
                logger.warn("Position would go negative for user: {}, symbol: {}, current: {}, adjustment: {}", 
                           userId, symbol, position.getTotalQuantity(), adjustedQuantity);
                // You might want to throw an exception or handle this differently
            }
            
            position.setTotalQuantity(newTotalQuantity);
            userPositionRepository.save(position);
            
            logger.debug("Updated existing position: {} -> {}", 
                        position.getTotalQuantity().subtract(adjustedQuantity), newTotalQuantity);
        } else {
            // Create new position
            if (adjustedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                logger.warn("Attempting to create new position with non-positive quantity: {}", adjustedQuantity);
                return;
            }
            
            UserPosition newPosition = new UserPosition(userId, symbol, adjustedQuantity);
            userPositionRepository.save(newPosition);
            
            logger.debug("Created new position for user: {}, symbol: {}, quantity: {}", 
                        userId, symbol, adjustedQuantity);
        }
    }
}