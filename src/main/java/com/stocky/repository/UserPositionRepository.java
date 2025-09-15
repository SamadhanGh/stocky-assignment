package com.stocky.repository;

import com.stocky.model.UserPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPositionRepository extends JpaRepository<UserPosition, Long> {
    
    Optional<UserPosition> findByUserIdAndSymbol(String userId, String symbol);
    
    List<UserPosition> findByUserId(String userId);
    
    List<UserPosition> findByUserIdAndTotalQuantityGreaterThan(String userId, java.math.BigDecimal minQuantity);
}