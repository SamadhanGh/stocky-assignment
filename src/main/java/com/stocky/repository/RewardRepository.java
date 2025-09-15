//package com.stocky.repository;
//
//import com.stocky.model.Reward;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface RewardRepository extends JpaRepository<Reward, Long> {
//
//    Optional<Reward> findByEventId(String eventId);
//
//    List<Reward> findByUserIdAndTimestampBetween(String userId, LocalDateTime start, LocalDateTime end);
//
//    @Query("SELECT r FROM Reward r WHERE r.userId = :userId AND DATE(r.timestamp) = CURRENT_DATE")
//    List<Reward> findTodayRewardsByUserId(@Param("userId") String userId);
//
//    @Query("SELECT r.symbol, SUM(r.quantity) FROM Reward r " +
//           "WHERE r.userId = :userId AND DATE(r.timestamp) = CURRENT_DATE " +
//           "GROUP BY r.symbol")
//    List<Object[]> findTodayQuantityBySymbolForUser(@Param("userId") String userId);
//}


package com.stocky.repository;

import com.stocky.model.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {

    // Find a reward by its unique eventId
    Optional<Reward> findByEventId(String eventId);

    // Find rewards for a user within a time range
    List<Reward> findByUserIdAndTimestampBetween(String userId, LocalDateTime start, LocalDateTime end);

    // Find rewards for a user for today
    default List<Reward> findTodayRewardsByUserId(String userId) {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime end = start.plusDays(1).minusNanos(1);
        return findByUserIdAndTimestampBetween(userId, start, end);
    }

    // Get total quantity per symbol for a user for today
    @Query("SELECT r.symbol, SUM(r.quantity) FROM Reward r " +
            "WHERE r.userId = :userId " +
            "AND r.timestamp BETWEEN :start AND :end " +
            "GROUP BY r.symbol")
    List<Object[]> findTodayQuantityBySymbolForUser(
            @Param("userId") String userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    // Convenience default method to call the above query for today
    default List<Object[]> findTodayQuantityBySymbolForUser(String userId) {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime end = start.plusDays(1).minusNanos(1);
        return findTodayQuantityBySymbolForUser(userId, start, end);
    }
}
