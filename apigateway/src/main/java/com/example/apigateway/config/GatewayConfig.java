package com.example.apigateway.config;

import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator dynamicRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(r -> r.path("/user/**")  // Match the user-service path
                        .uri("http://localhost:8081"))  // Use load balancing for service discovery
                .route(r -> r.path("/book/**")  // Match the order-service path
                        .uri("http://localhost:8082"))
                .route(r -> r.path("/borrow/**")  // Match the order-service path
                        .uri("http://localhost:8083"))  // Use load balancing and Eureka to resolve the service name
                .route(r -> r.path("/notification/**")  // Match the order-service path
                        .uri("http://localhost:8084"))  // Use load balancing and Eureka to resolve the service name
                .build();
    }


}
