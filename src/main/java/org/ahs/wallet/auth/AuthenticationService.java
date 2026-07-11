package org.ahs.wallet.auth;

import org.ahs.wallet.account.AccountRequest;

public interface AuthenticationService {
    AuthenticationResponse authenticate(AuthenticationRequest authenticationRequest);

    AuthenticationResponse register(AccountRequest accountRequest);
}
