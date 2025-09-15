package com.stocky.repository;

import com.stocky.model.DailyUserValuation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyUserValuationRepository extends JpaRepository<DailyUserValuation, Long> {
    
    Optional<DailyUserValuation> findByUserIdAndValuationDate(String userId, LocalDate valuationDate);
    
    @Query("SELECT d FROM DailyUserValuation d WHERE d.userId = :userId " +
           "AND d.valuationDate < CURRENT_DATE ORDER BY d.valuationDate")
    List<DailyUserValuation> findHistoricalByUserId(@Param("userId") String userId);
    
    List<DailyUserValuation> findByUserIdAndValuationDateBetween(String userId, LocalDate start, LocalDate end);
}