package com.mans.organ_donation_system.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate Limiting Filter для защиты REST API от злоупотреблений
 * Использует Token Bucket алгоритм (Bucket4j)
 * 
 * Лимиты:
 * - 100 запросов в минуту на IP для /api/**
 */
@Component
@Order(1)
public class RateLimitingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    // Кэш bucket'ов для каждого IP-адреса
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // Настройки лимитов
    private static final int REQUESTS_PER_MINUTE = 100;
    private static final Duration REFILL_DURATION = Duration.ofMinutes(1);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();

        // Применяем rate limiting только к API endpoints
        if (path.startsWith("/api/")) {
            String clientIp = getClientIP(httpRequest);
            Bucket bucket = buckets.computeIfAbsent(clientIp, this::createNewBucket);

            if (bucket.tryConsume(1)) {
                // Запрос разрешен
                chain.doFilter(request, response);
            } else {
                // Лимит превышен
                log.warn("Rate limit exceeded for IP: {}", clientIp);
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write(
                    "{\"error\": \"Too Many Requests\", " +
                    "\"message\": \"Rate limit exceeded. Please try again later.\", " +
                    "\"status\": 429}"
                );
            }
        } else {
            // Для не-API запросов пропускаем без лимитов
            chain.doFilter(request, response);
        }
    }

    private Bucket createNewBucket(String key) {
        Bandwidth limit = Bandwidth.classic(
            REQUESTS_PER_MINUTE, 
            Refill.greedy(REQUESTS_PER_MINUTE, REFILL_DURATION)
        );
        return Bucket.builder().addLimit(limit).build();
    }

    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
