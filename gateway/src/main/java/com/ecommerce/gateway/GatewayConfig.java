package com.ecommerce.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Configuration
public class GatewayConfig {

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(
                10,
                20,
                1
        );
    }

    @Bean
    public KeyResolver hostNameKeyResolver() {
        return exchange ->
                Mono.just(Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getHostName());
    }

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder
                .routes()
                .route("product-service", r -> r
                        .path("/api/v1/products/**")
                        .filters(f -> f
                                .rewritePath("/api/v1/products(?<segment>/?.*)",
                                        "/products${segment}")
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(hostNameKeyResolver()))
                                .circuitBreaker(config -> config
                                        .setName("ecommerceBreaker")
                                        .setFallbackUri("forward:/fallback/products"))
                        )
                        .uri("lb://PRODUCT-SERVICE")
                )
                .route("user-service", r -> r
                        .path("/api/v1/users/**")
                        .filters(f -> f.rewritePath("/api/v1/users(?<segment>/?.*)",
                                "/users${segment}"))
                        .uri("lb://USER-SERVICE")
                )
                .route("order-service", r -> r
                        .path("/api/v1/orders/**", "/api/v1/carts/**")
                        .filters(f -> f.rewritePath("/api/v1/(?<service>orders|carts)(?<segment>/?.*)",
                                "/${service}${segment}"))
                        .uri("lb://ORDER-SERVICE")
                )
                .route("eureka-server", r -> r
                        .path("/eureka/main")
                        .filters(f -> f.setPath("/"))
                        .uri("http://localhost:8761")
                )
                .route("eureka-server-static", r -> r
                        .path("/eureka/**")
                        .uri("http://localhost:8761")
                )
                .build();
    }
}
