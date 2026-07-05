package org.ahs.wallet.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ahs.wallet.account.AccountRepository;
import org.ahs.wallet.account.Account;
import org.ahs.wallet.exception.ConflictException;
import org.ahs.wallet.account.AccountMapper;
import org.ahs.wallet.account.AccountRequest;
import org.ahs.wallet.auth.model.AuthenticationRequest;
import org.ahs.wallet.auth.model.AuthenticationResponse;
import org.ahs.wallet.security.service.JWTService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final JWTService jwtService;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;
    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest) {
        log.info("user wants to login with this credentials {}", authenticationRequest);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authenticationRequest.getEmail(),
                        authenticationRequest.getPassword()
                )
        );

        Account userAccount = accountRepository.findByEmail(authenticationRequest.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

        var jwtToken = jwtService.generateToken(authentication);
        log.info("The user has login successfully");
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .id(userAccount.getId())
                .email(userAccount.getEmail())
                .name(userAccount.getName())
                .build();
    }

    @Override
    public AuthenticationResponse register(AccountRequest accountRequest) {
        Account userAccount = accountMapper.toEntity(accountRequest);
        String cardNumber = generateCardNumber();
        userAccount.setCardNumber(cardNumber);
        log.info("This Card Number for The new Account {}", cardNumber);
        userAccount.setPassword(passwordEncoder.encode(userAccount.getPassword()));
        log.info("This is UserAccount {}", userAccount);

        if(accountRepository.findByEmail(accountRequest.getEmail()).isPresent()){
            log.error("this Account already exist");
            throw new ConflictException("this Account already exist");
        }

        accountRepository.save(userAccount);
        log.info("Account Added Successfully {}", userAccount);
        return authenticate(new AuthenticationRequest(accountRequest.getEmail(), accountRequest.getPassword()));
    }

    private static String generateCardNumber() {
        UUID uuid = UUID.randomUUID();
        String cardNumber = String.valueOf(Math.abs(uuid.getMostSignificantBits()));

        int firstDigit = Character.getNumericValue(cardNumber.charAt(0));
        int newFirstDigit = (firstDigit % 9) + 1;
        cardNumber = newFirstDigit + cardNumber.substring(1);

        if (cardNumber.startsWith("-")) {
            cardNumber = cardNumber.substring(1); // Remove leading '-'
        }

        return cardNumber.substring(0, 16);
    }
}
