package org.example.Service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
public class OverviewCacheService {

    @CacheEvict(value = "overview", key = "#username")
    public void evictOverview(String username) {
    }
}