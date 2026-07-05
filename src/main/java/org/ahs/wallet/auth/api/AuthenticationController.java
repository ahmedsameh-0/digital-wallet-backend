package org.ahs.wallet.auth.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ahs.wallet.account.AccountRequest;
import org.ahs.wallet.auth.service.AuthenticationService;
import org.ahs.wallet.auth.model.AuthenticationRequest;
import org.ahs.wallet.auth.model.AuthenticationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4300"})
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody AuthenticationRequest authenticationRequest){
        AuthenticationResponse response = authenticationService.authenticate(authenticationRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody AccountRequest accountRequest){
        AuthenticationResponse response = authenticationService.register(accountRequest);
        return ResponseEntity.ok(response);
    }
}
