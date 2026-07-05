package org.ahs.wallet.account;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    @Mapping(target = "cardNumber", ignore = true)
    Account toEntity(AccountRequest accountRequest);
    AccountRequest toDTO(Account account);
}
