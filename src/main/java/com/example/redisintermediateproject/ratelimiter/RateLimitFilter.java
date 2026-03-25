package com.example.redisintermediateproject.ratelimiter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitFilter extends OncePerRequestFilter { // OncePerRequestFilter: http 요청당 한번만 수행

    private final RateLimiter rateLimiter;

    public RateLimitFilter(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader("USER-ID");
        if (userId == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!rateLimiter.allow(userId)) {
            response.setStatus(429); // 429 : too many request
            return;
        }

        filterChain.doFilter(request, response);
    }

}
