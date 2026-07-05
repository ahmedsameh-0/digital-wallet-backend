package org.ahs.wallet.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("${spring.data.redis}")
public record RedisProperties(String host, int port) {
}
