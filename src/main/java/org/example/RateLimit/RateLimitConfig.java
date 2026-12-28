package org.example.RateLimit;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import java.time.Duration;
import java.util.List;

@Configuration
public class RateLimitConfig {

    @Bean
    public List<RateLimitRule> rateLimitRules() {

        return List.of(
                new RateLimitRule("KEEPER_POST","/chat/**",HttpMethod.POST,10,Duration.ofMinutes(1)),
                new RateLimitRule("JOURNAL_GET","/journal/**",HttpMethod.GET,20,Duration.ofMinutes(1)),
                new RateLimitRule("JOURNAL_POST","/journal/**",HttpMethod.POST,20,Duration.ofMinutes(1)),
                new RateLimitRule("JOURNAL_PUT","/journal/**",HttpMethod.PUT,20,Duration.ofMinutes(1)),
                new RateLimitRule("JOURNAL_DELETE","/journal/**",HttpMethod.DELETE,20,Duration.ofMinutes(1)),
                new RateLimitRule("LOGIN_POST","/login",HttpMethod.POST,15,Duration.ofMinutes(1)),
                new RateLimitRule("SIGNUP_POST","/signup", HttpMethod.POST, 10,Duration.ofMinutes(1)),
                new RateLimitRule("USER_LOGOUT","/User/auth/logout", HttpMethod.POST, 15, Duration.ofMinutes(1)),
                new RateLimitRule("USER_UPDATE_PROFILE","/User/update/profile", HttpMethod.POST, 10, Duration.ofMinutes(1)),
                new RateLimitRule("USER_UPDATE_PASSWORD","/User/update/password", HttpMethod.POST, 10, Duration.ofMinutes(1)),
                new RateLimitRule("USER_DELETE","/User", HttpMethod.DELETE, 10, Duration.ofMinutes(1)),
                new RateLimitRule("USER_ME","/User/auth/me", HttpMethod.GET, 30, Duration.ofMinutes(1)),
                new RateLimitRule("USER_OVERVIEW","/User/overview", HttpMethod.GET, 20, Duration.ofMinutes(1)),
                new RateLimitRule("USER_PROFILE","/User/getProfile", HttpMethod.GET, 20, Duration.ofMinutes(1)),
                new RateLimitRule("USER_ENABLE","/User/enable/sentimentAnalysis", HttpMethod.GET, 10, Duration.ofMinutes(1)),
                new RateLimitRule("USER_DISABLE","/User/disable/sentimentAnalysis", HttpMethod.GET, 10, Duration.ofMinutes(1)),
                new RateLimitRule("USER_MONTHLY","/User/monthlyReflectionPreference", HttpMethod.GET, 20, Duration.ofMinutes(1))
        );
    }
}

