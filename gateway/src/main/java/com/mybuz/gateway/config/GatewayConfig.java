package com.mybuz.gateway.config;

import com.mybuz.gateway.filter.JwtAuthenticationFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator gatewayRoutes(
            RouteLocatorBuilder builder,
            JwtAuthenticationFilter jwtFilter
    ) {
        return builder.routes()

            // 🔓 AUTH SERVICE (PUBLIC)
            .route("auth-service", r -> r
                .path("/api/auth/**", "/api/security/**")
                .uri("lb://AUTH-SERVICE")
            )

            // 🔐 MYBUZ CRM (JWT PROTECTED)
            .route("mybuz-crm", r -> r
                .path("/api/**")
                .filters(f -> f.filter(
                    jwtFilter.apply(new JwtAuthenticationFilter.Config())
                ))
                .uri("lb://MYBUZ-CRM")
            )

            .build();
    }
}
