package com.bookmyshow.apigateway.filter;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * JwtAuthenticationFilter — Gateway-level JWT validation.
 *
 * WHY JWT validation at the Gateway?
 *   Without gateway: every service (movie-service, booking-service) needs its own JWT validation.
 *   With gateway: validate ONCE here, forward only authenticated requests downstream.
 *   This is SRP at the architecture level:
 *   - Gateway: security, routing, rate limiting
 *   - Services: business logic only
 *
 * HOW IT WORKS:
 *   1. Check if the route is public (register, login) → skip validation
 *   2. Extract "Authorization: Bearer <token>" header
 *   3. Validate token signature using shared secret
 *   4. If valid → forward request to the downstream service
 *   5. If invalid → return 401 Unauthorized (request never reaches the service)
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Value("${app.jwt.secret}")
    private String secretKey;

    // Routes that don't require authentication
    private static final List<String> PUBLIC_ROUTES = Arrays.asList(
            "/api/users/register",
            "/api/users/login",
            "/api/movies",
            "/api/movies/"
    );

    public JwtAuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().toString();

            // Allow public routes through without token
            boolean isPublic = PUBLIC_ROUTES.stream().anyMatch(path::startsWith);
            if (isPublic || exchange.getRequest().getMethod().name().equals("GET") &&
                    (path.startsWith("/api/movies") || path.startsWith("/api/shows"))) {
                return chain.filter(exchange);
            }

            // Check Authorization header
            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String token = authHeader.substring(7);
            try {
                Jwts.parserBuilder()
                        .setSigningKey(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey)))
                        .build()
                        .parseClaimsJws(token);
                log.debug("JWT validated for path: {}", path);
                return chain.filter(exchange);
            } catch (JwtException e) {
                log.warn("Invalid JWT for path {}: {}", path, e.getMessage());
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
        };
    }

    public static class Config {}
}
