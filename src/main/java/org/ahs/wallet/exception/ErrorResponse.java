package org.ahs.wallet.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Builder
@Data
@AllArgsConstructor
public class ErrorResponse {
    private String message;
    private int statusCode;
    private Instant timeStamp;
}
