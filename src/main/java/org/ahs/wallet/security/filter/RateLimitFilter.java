package org.ahs.wallet.security.filter;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.security.service.RateLimiterService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiterService limiterService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String ip = getIp(request);
        Bucket getBucket = limiterService.handleBucket(ip);
        var tryConsume = getBucket.tryConsumeAndReturnRemaining(1);
        if (tryConsume.isConsumed()) {
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(tryConsume.getRemainingTokens()));
            filterChain.doFilter(request, response);
        } else {

        }


    }

    private String getIp(HttpServletRequest request) {
        // get X-Forward-For
        String header = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(header))
            return request.getRemoteAddr();
        return header.split(",")[0].trim();
    }
}
