package org.ahs.wallet.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.SystemException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.idempotency.IdempotencyService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {

    private final IdempotencyService idempotencyService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Idempotency-Key");

        if (!StringUtils.hasText(header)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Idempotency Key is required.");
            return;
        }
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request, 100);
        try {
            idempotencyService.validate(requestWrapper, header);
        } catch (SystemException e) {
            throw new RuntimeException("Failure on validate: " + e);
        }
        filterChain.doFilter(request, response);
    }
}
