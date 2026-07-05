package org.ahs.wallet.transaction;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transaction/")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("transfer")
    public ResponseEntity<?> transfer(@Valid @RequestBody TransactionRequest transactionRequest){
        return new ResponseEntity<>(transactionService.transfer(transactionRequest), HttpStatus.ACCEPTED);
    }
}
