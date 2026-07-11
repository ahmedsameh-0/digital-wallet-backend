package org.ahs.wallet.account;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/account/")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("balance")
    public ResponseEntity<?> viewCurrentAccountBalance() {
        return ResponseEntity.ok(accountService.getAccountBalance());
    }

    @GetMapping("transactions")
    public ResponseEntity<?> getTransactions(
            @RequestParam(defaultValue = "0") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "true") boolean isDesc,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "") String search) {
        return ResponseEntity.ok(
                accountService.getTransactions(pageNum, pageSize, isDesc, sortBy, search)
        );
    }

    @GetMapping("account-details")
    public ResponseEntity<?> getAccountDetails() {
        return ResponseEntity.ok(accountService.getAccountDetails());
    }

    @PostMapping("register")
    public ResponseEntity<?> register(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.getAccountDetails());
    }
}
