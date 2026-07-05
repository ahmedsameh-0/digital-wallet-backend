package org.ahs.wallet.security.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.function.Supplier;

@RequiredArgsConstructor
@Service
public class RateLimiterService {

    @Value("${rate-limit.allow-requests}")
    private static int REQUESTS_PER_MINUTE;

    private final ProxyManager<String> proxyManager;

    public Bucket handleBucket(String key) {
        Supplier<BucketConfiguration> configurationSupplier = this::getConfig;
        return proxyManager.builder().build(key, configurationSupplier);
    }

    private BucketConfiguration getConfig() {
        Bandwidth bandwidth = Bandwidth.
                classic(REQUESTS_PER_MINUTE, Refill.intervally(REQUESTS_PER_MINUTE, Duration.ofDays(1)));

        return BucketConfiguration.builder()
                .addLimit(bandwidth)
                .build();
    }
}
