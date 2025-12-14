package com.config;

import com.filters.JwtValidationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final JwtValidationFilter jwtValidationFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r.path("/auth/**")
                        .filters(f -> f.filter(jwtValidationFilter))
                        .uri("http://auth-service:8081"))
                .route("order-service", r -> r.path("/item/**", "/order/**")
                        .filters(f -> f.filter(jwtValidationFilter))
                        .uri("http://order-service:8082"))
                .route("user-service", r -> r.path("/user/**", "/card/**")
                        .filters(f -> f.filter(jwtValidationFilter))
                        .uri("http://user-service:8083"))
                .build();
    }


}
