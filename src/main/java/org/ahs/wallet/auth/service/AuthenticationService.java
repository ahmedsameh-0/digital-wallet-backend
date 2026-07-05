package org.ahs.wallet.auth.service;

import org.ahs.wallet.account.AccountRequest;
import org.ahs.wallet.auth.model.AuthenticationRequest;
import org.ahs.wallet.auth.model.AuthenticationResponse;

public interface AuthenticationService {
    AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest);

    AuthenticationResponse register(AccountRequest accountRequest);
}
