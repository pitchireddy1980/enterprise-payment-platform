package com.enterprise.payment.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Global logging filter
 * Adds request ID and logs all incoming requests
 */
@Slf4j
@Component
public class GlobalLoggingFilter implements GlobalFilter, Ordered {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        String requestId = request.getHeaders().getFirst(REQUEST_ID_HEADER);
        if (requestId == null) {
            requestId = UUID.randomUUID().toString();
        }

        String finalRequestId = requestId;
        ServerHttpRequest modifiedRequest = request.mutate()
            .header(REQUEST_ID_HEADER, finalRequestId)
            .build();

        log.info("Request ID: {} | Method: {} | URI: {} | RemoteAddress: {}",
            finalRequestId,
            request.getMethod(),
            request.getURI(),
            request.getRemoteAddress());

        return chain.filter(exchange.mutate().request(modifiedRequest).build())
            .doOnSuccess(aVoid -> log.info("Request ID: {} | Completed successfully", finalRequestId))
            .doOnError(error -> log.error("Request ID: {} | Failed with error: {}", 
                finalRequestId, error.getMessage()));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
