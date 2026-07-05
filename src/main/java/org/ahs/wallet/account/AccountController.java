package org.ahs.wallet.account;

import lombok.RequiredArgsConstructor;
import org.ahs.wallet.transaction.TransactionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/account/")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("balance")
    public ResponseEntity<?> viewCurrentAccountBalance(){
        return new ResponseEntity<>(accountService.getAccountBalance(), HttpStatus.OK);
    }

    @GetMapping("transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(){
        return new ResponseEntity<>(accountService.getTransactions(), HttpStatus.OK);
    }

    @GetMapping("account-details")
    public ResponseEntity<?> getAccountDetails(){
        return ResponseEntity.ok(accountService.getAccountDetails());
    }
}
