package org.ahs.wallet.transaction;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {

    @Size(min = 16, max = 16, message = "Card number must be 16 characters long")
    private String cardNumber;

    @Size(min = 11, max = 11, message = "Phone number must be 11 characters long")
    private String phoneNumber;

    @NotNull(message = "Amount must be not null")
    @DecimalMin(value = "10", message = "Amount must be greater than or equal to 10")
    @DecimalMax(value = "50000", message = "Amount must be not greater than 50,000 in transaction")
    private BigDecimal amount;

    @NotBlank(message = "Must be select transaction type")
    private TransactionType transactionType;
}
