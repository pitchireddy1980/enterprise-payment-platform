package com.enterprise.payment.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway Application
 * Central entry point for all microservices
 * Provides routing, load balancing, security, and rate limiting
 */
@SpringBootApplication(scanBasePackages = {
    "com.enterprise.payment.gateway",
    "com.enterprise.payment.common"
})
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
