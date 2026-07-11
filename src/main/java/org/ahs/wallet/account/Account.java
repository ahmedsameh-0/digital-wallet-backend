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

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "card_number", unique = true, nullable = false)
    private String cardNumber;

    @Column(name = "phone_number",unique = true, nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private BigDecimal balance;

    @OneToMany(mappedBy = "account")
    private List<Transaction> transactions;
}
