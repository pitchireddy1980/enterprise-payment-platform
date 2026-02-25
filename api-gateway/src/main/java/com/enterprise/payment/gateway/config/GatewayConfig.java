package com.enterprise.payment.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

/**
 * Gateway routing configuration
 * Defines routes to downstream microservices with filters and predicates
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            // Payment Service Routes
            .route("payment-service", r -> r
                .path("/api/v1/payments/**")
                .and()
                .method(HttpMethod.POST, HttpMethod.GET, HttpMethod.PUT)
                .filters(f -> f
                    .stripPrefix(0)
                    .circuitBreaker(config -> config
                        .setName("paymentCircuitBreaker")
                        .setFallbackUri("forward:/fallback/payment"))
                    .retry(retryConfig -> retryConfig
                        .setRetries(3)
                        .setMethods(HttpMethod.GET))
                    .requestRateLimiter(config -> config
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(new KeyResolver()))
                )
                .uri("lb://payment-service")
            )
            // Account Service Routes
            .route("account-service", r -> r
                .path("/api/v1/accounts/**")
                .filters(f -> f
                    .stripPrefix(0)
                    .circuitBreaker(config -> config
                        .setName("accountCircuitBreaker")
                        .setFallbackUri("forward:/fallback/account"))
                )
                .uri("lb://account-service")
            )
            // Transaction Service Routes
            .route("transaction-service", r -> r
                .path("/api/v1/transactions/**")
                .filters(f -> f
                    .stripPrefix(0)
                    .circuitBreaker(config -> config
                        .setName("transactionCircuitBreaker")
                        .setFallbackUri("forward:/fallback/transaction"))
                )
                .uri("lb://transaction-service")
            )
            .build();
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter redisRateLimiter() {
        return new org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter(10, 20);
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.KeyResolver keyResolver() {
        return new KeyResolver();
    }

    /**
     * Custom key resolver for rate limiting based on user principal
     */
    private static class KeyResolver implements org.springframework.cloud.gateway.filter.ratelimit.KeyResolver {
        @Override
        public reactor.core.publisher.Mono<String> resolve(
                org.springframework.web.server.ServerWebExchange exchange) {
            return exchange.getPrincipal()
                .map(java.security.Principal::getName)
                .defaultIfEmpty("anonymous");
        }
    }
}
