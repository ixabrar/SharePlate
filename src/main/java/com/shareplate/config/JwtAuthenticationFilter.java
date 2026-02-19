package com.shareplate.config;

import com.shareplate.service.JwtService;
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
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String requestPath = request.getServletPath();

        log.debug("Processing request: {} {}", request.getMethod(), requestPath);

        // CRITICAL: Skip filter for ALL public endpoints
        if (requestPath.startsWith("/api/auth/") ||
                requestPath.startsWith("/api/test/") ||
                requestPath.startsWith("/api/db-test/") ||
                requestPath.equals("/") ||
                requestPath.endsWith(".html") ||
                requestPath.endsWith(".css") ||
                requestPath.endsWith(".js")) {

            log.debug("✅ Public path accessed: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // For other paths, check JWT token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("❌ No Bearer token found for secured path: {}", requestPath);

            // IMPORTANT: Don't just return, continue the filter chain
            // The security config will handle the unauthorized access
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = authHeader.substring(7);
            String userEmail = jwtService.extractUsername(jwt);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("✅ User authenticated successfully: {}", userEmail);
                } else {
                    log.debug("❌ Invalid JWT token for user: {}", userEmail);
                }
            }
        } catch (Exception e) {
            log.error("❌ JWT validation failed: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}