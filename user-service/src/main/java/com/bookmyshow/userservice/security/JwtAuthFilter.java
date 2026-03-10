package com.bookmyshow.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthFilter — intercepts every HTTP request before the controller.
 *
 * HOW THE SPRING SECURITY FILTER CHAIN WORKS:
 *   Client Request → [Filter 1] → [Filter 2] → [JwtAuthFilter] → [Controller]
 *
 *   Filters run in order. JwtAuthFilter is added BEFORE UsernamePasswordAuthenticationFilter.
 *   This means we authenticate via JWT token, not form login.
 *
 * OncePerRequestFilter ensures this filter runs exactly ONCE per request
 * (Spring's dispatcher may forward requests internally, this prevents double-execution).
 *
 * FLOW:
 *   1. Read "Authorization" header → expect "Bearer <token>"
 *   2. Extract token → validate it with JwtUtil
 *   3. If valid → load UserDetails → set Authentication in SecurityContext
 *   4. If invalid → do nothing (Spring Security will reject the request later)
 *   5. Call chain.doFilter() to pass request to the next filter
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // If no Authorization header or not Bearer → skip JWT processing
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract token (strip "Bearer " prefix — 7 chars)
        final String jwt = authHeader.substring(7);
        final String userEmail;

        try {
            userEmail = jwtUtil.extractUsername(jwt);
        } catch (Exception e) {
            log.warn("Failed to extract username from JWT: {}", e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        // Only authenticate if user email found AND not already authenticated
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            if (jwtUtil.isTokenValid(jwt, userDetails)) {
                // Create authentication token and set it in SecurityContext
                // After this line, the request is considered "authenticated"
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("Authenticated user: {}", userEmail);
            }
        }

        filterChain.doFilter(request, response);
    }
}
