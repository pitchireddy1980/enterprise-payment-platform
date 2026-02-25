package com.enterprise.payment.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Fallback controller for circuit breaker
 * Provides graceful degradation when services are unavailable
 */
@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/payment")
    public ResponseEntity<Map<String, Object>> paymentFallback() {
        log.warn("Payment service fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "message", "Payment service is temporarily unavailable. Please try again later.",
                "timestamp", LocalDateTime.now(),
                "service", "payment-service"
            ));
    }

    @GetMapping("/account")
    public ResponseEntity<Map<String, Object>> accountFallback() {
        log.warn("Account service fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "message", "Account service is temporarily unavailable. Please try again later.",
                "timestamp", LocalDateTime.now(),
                "service", "account-service"
            ));
    }

    @GetMapping("/transaction")
    public ResponseEntity<Map<String, Object>> transactionFallback() {
        log.warn("Transaction service fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "message", "Transaction service is temporarily unavailable. Please try again later.",
                "timestamp", LocalDateTime.now(),
                "service", "transaction-service"
            ));
    }
}
