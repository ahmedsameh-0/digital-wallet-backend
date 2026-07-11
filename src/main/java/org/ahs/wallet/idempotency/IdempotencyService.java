package org.ahs.wallet.idempotency;

import jakarta.transaction.SystemException;
import org.springframework.web.util.ContentCachingRequestWrapper;

public interface IdempotencyService {
    String validate(ContentCachingRequestWrapper request, String key) throws SystemException;
}
