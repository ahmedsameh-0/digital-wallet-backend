package org.ahs.wallet.security.filter;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.exception.ErrorResponse;
import org.ahs.wallet.security.service.RateLimiterService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Instant;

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
            long waitForRefill = tryConsume.getNanosToWaitForRefill() / 1_000_000_000;
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitForRefill));
            ErrorResponse errorResponse = ErrorResponse.builder()
                    .message("Too many request please wait " + String.valueOf(waitForRefill) + "s")
                    .timeStamp(Instant.now())
                    .statusCode(HttpStatus.TOO_MANY_REQUESTS.value())
                    .build();
            response.getWriter().write(errorResponse.toString());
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
