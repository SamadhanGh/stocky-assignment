//package com.stocky.controller;
//
//import com.stocky.dto.RewardRequest;
//import com.stocky.dto.RewardResponse;
//import com.stocky.service.RewardService;
//import jakarta.validation.Valid;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api")
//public class RewardController {
//
//    private static final Logger logger = LoggerFactory.getLogger(RewardController.class);
//
//    @Autowired
//    private RewardService rewardService;
//
//    @PostMapping("/reward")
//    public ResponseEntity<RewardResponse> createReward(@Valid @RequestBody RewardRequest request) {
//        logger.info("Received reward request for eventId: {}", request.getEventId());
//
//        try {
//            RewardResponse response = rewardService.processReward(request);
//
//            if ("SUCCESS".equals(response.getStatus())) {
//                return ResponseEntity.ok(response);
//            } else if ("DUPLICATE".equals(response.getStatus())) {
//                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
//            } else {
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//        } catch (Exception e) {
//            logger.error("Unexpected error processing reward", e);
//            RewardResponse errorResponse = new RewardResponse(null, request.getEventId(),
//                                                            "ERROR", "Internal server error");
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
//        }
//    }
//}


package com.stocky.controller;

import com.stocky.dto.RewardRequest;
import com.stocky.dto.RewardResponse;
import com.stocky.service.RewardService;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private static final Logger logger = LoggerFactory.getLogger(RewardController.class);

    private final RewardService rewardService;

    @Autowired
    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @PostMapping
    public ResponseEntity<RewardResponse> createReward(@Valid @RequestBody RewardRequest request) {
        logger.info("📩 Received reward request for eventId: {}", request.getEventId());
        try {
            RewardResponse response = rewardService.processReward(request);

            switch (response.getStatus()) {
                case "SUCCESS":
                    return ResponseEntity.ok(response);
                case "DUPLICATE":
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                default:
                    return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            logger.error("❌ Unexpected error processing reward", e);
            RewardResponse errorResponse = new RewardResponse(
                    null,
                    request.getEventId(),
                    "ERROR",
                    "Internal server error"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
