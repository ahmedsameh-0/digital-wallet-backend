package org.ahs.wallet.account;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountRequest {

    @NotBlank(message = "Please provide a name")
    private String name;

    @Column(unique = true, nullable = false)
    @Size(min = 16, max = 16, message = "card number must be 16 characters long")
    private String cardNumber;

    @Column(unique = true, nullable = false)
    @Size(min = 11, max = 11, message = "Phone number must be 11 characters long")
    private String phoneNumber;

    @PositiveOrZero(message = "Balance must be positive or zero")
    private BigDecimal balance;

    @Email(message = "Please provide a valid email address")
    private String email;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
}
