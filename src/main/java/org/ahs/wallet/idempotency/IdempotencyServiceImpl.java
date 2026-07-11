package org.ahs.wallet.idempotency;

import jakarta.transaction.SystemException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class IdempotencyServiceImpl implements IdempotencyService {

    private final IdempotencyRepository idempotencyRepository;

    @Override
    @Transactional
    public String validate(ContentCachingRequestWrapper request, String key) throws SystemException {

        Optional<Idempotency> idempotencyKey = idempotencyRepository.findByIdempotencyKey(key);

        if (idempotencyKey.isPresent()) {
            throw new SystemException("Request in processing");
        }
        String requestHash = request.getRemoteUser() + "_" + request.getRemoteAddr() + "_" + request.getContentAsString();
        Idempotency idempotency = Idempotency.builder()
                .idempotencyKey(key)
                .requestHash(requestHash)
                .build();
        idempotencyRepository.save(idempotency);
        return "SUCCESS";
    }
}
