package com.stocky.repository;

import com.stocky.model.PriceSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceSnapshotRepository extends JpaRepository<PriceSnapshot, Long> {
    
    @Query("SELECT p FROM PriceSnapshot p WHERE p.symbol = :symbol " +
           "ORDER BY p.snapshotAt DESC LIMIT 1")
    Optional<PriceSnapshot> findLatestBySymbol(@Param("symbol") String symbol);
    
    @Query("SELECT p FROM PriceSnapshot p WHERE p.symbol IN :symbols " +
           "AND p.snapshotAt = (SELECT MAX(p2.snapshotAt) FROM PriceSnapshot p2 WHERE p2.symbol = p.symbol)")
    List<PriceSnapshot> findLatestBySymbols(@Param("symbols") List<String> symbols);
    
    List<PriceSnapshot> findBySymbolAndSnapshotAtBetween(String symbol, LocalDateTime start, LocalDateTime end);
}