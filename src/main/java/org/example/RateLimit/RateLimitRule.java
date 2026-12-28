package org.example.RateLimit;


import org.springframework.http.HttpMethod;

import java.time.Duration;

public record RateLimitRule(
        String id,
        String path,
        HttpMethod method,
        int limit,
        Duration duration
) {}
