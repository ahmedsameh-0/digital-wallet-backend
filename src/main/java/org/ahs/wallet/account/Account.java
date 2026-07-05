package org.ahs.wallet.account;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.ahs.wallet.transaction.Transaction;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    @Size(min = 16, max = 16, message = "card number must be 16 characters long")
    private String cardNumber;

    @NotBlank(message = "Please provide a name")
    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    @Email(message = "Please provide a valid email address")
    private String email;

    @Column(nullable = false)
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    @PositiveOrZero(message = "balance must be positive or zero")
    private BigDecimal balance;

    @OneToMany(mappedBy = "account")
    private List<Transaction> transactions;

}
