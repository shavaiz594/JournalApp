package org.example.RateLimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import org.springframework.stereotype.Service;
import io.github.bucket4j.Bandwidth;

import java.time.Duration;

@Service
public class RateLimitService {
    private final Cache<String, Bucket>buckets;
    public RateLimitService(){
        this.buckets= Caffeine.newBuilder()
                .maximumSize(100_000)
                .expireAfterAccess(Duration.ofMinutes(2))
                .build();
    }
    private Bucket createBucket(int limit,Duration duration){
        Bandwidth bandwidth=Bandwidth.builder()
                .capacity(limit)
                .refillGreedy(limit,duration)
                .build();
        return Bucket.builder()
                .addLimit(bandwidth)
                .build();
    }
    public ConsumptionProbe consume(
            String key,
            int limit,
            Duration duration
    ){
        Bucket bucket=buckets.get(
                key,
                k->createBucket(limit,duration)
        );
        return bucket.tryConsumeAndReturnRemaining(1);
    }
}
