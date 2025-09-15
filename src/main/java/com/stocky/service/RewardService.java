package com.stocky.service;

import com.stocky.dto.RewardRequest;
import com.stocky.dto.RewardResponse;
import com.stocky.model.Reward;
import com.stocky.model.User;
import com.stocky.repository.RewardRepository;
import com.stocky.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

@Service
public class RewardService {

    private static final Logger logger = LoggerFactory.getLogger(RewardService.class);

    @Autowired
    private RewardRepository rewardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LedgerService ledgerService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public RewardResponse processReward(RewardRequest request) {
        logger.info("Processing reward for eventId: {}", request.getEventId());

        try {
            // Check for duplicate event ID (idempotency)
            Optional<Reward> existingReward = rewardRepository.findByEventId(request.getEventId());
            if (existingReward.isPresent()) {
                logger.info("Duplicate reward event detected: {}", request.getEventId());
                Reward reward = existingReward.get();
                return new RewardResponse(reward.getId(), reward.getEventId(),
                        "DUPLICATE", "Reward already processed");
            }

            // Ensure user exists
            ensureUserExists(request.getUserId());

            // Create reward entity
            Reward reward = createReward(request);
            reward = rewardRepository.save(reward);

            // Create ledger entries
            List<RewardResponse.LedgerEntryDto> ledgerEntries =
                    ledgerService.createRewardLedgerEntries(reward);

            // Update user positions
            positionService.updatePosition(request.getUserId(), request.getSymbol(),
                    request.getQuantity(), reward.getIsReversal());

            logger.info("Successfully processed reward: {}", reward.getId());

            RewardResponse response = new RewardResponse(reward.getId(), reward.getEventId(),
                    "SUCCESS", "Reward processed successfully");
            response.setUserId(reward.getUserId());
            response.setSymbol(reward.getSymbol());
            response.setQuantity(reward.getQuantity());
            response.setReason(reward.getReason());
            response.setTimestamp(reward.getTimestamp());
            response.setLedgerEntries(ledgerEntries);

            return response;

        } catch (DataIntegrityViolationException e) {
            logger.error("Data integrity violation for eventId: {}", request.getEventId(), e);
            return new RewardResponse(null, request.getEventId(),
                    "ERROR", "Data integrity violation - possibly duplicate event");
        } catch (Exception e) {
            logger.error("Error processing reward for eventId: {}", request.getEventId(), e);
            return new RewardResponse(null, request.getEventId(),
                    "ERROR", "Failed to process reward: " + e.getMessage());
        }
    }

    private void ensureUserExists(String userId) {
        if (!userRepository.existsByUserId(userId)) {
            User user = new User(userId, null, null);
            userRepository.save(user);
            logger.info("Created new user: {}", userId);
        }
    }

    private Reward createReward(RewardRequest request) {
        Reward reward = new Reward();
        reward.setEventId(request.getEventId());
        reward.setUserId(request.getUserId());
        reward.setSymbol(request.getSymbol());
        reward.setQuantity(request.getQuantity());
        reward.setReason(request.getReason());
        reward.setTimestamp(request.getTimestamp());
        reward.setIsReversal(request.isReversal()); // ✅ Correct setter
        reward.setReversalOfEventId(request.getReversalOfEventId());

        if (request.getMetadata() != null) {
            try {
                reward.setMetadata(objectMapper.writeValueAsString(request.getMetadata()));
            } catch (JsonProcessingException e) {
                logger.warn("Failed to serialize metadata for eventId: {}", request.getEventId(), e);
            }
        }

        return reward;
    }
}
