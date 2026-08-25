package com.smartbank.service;

import com.smartbank.dto.AccountDto;
import com.smartbank.entity.AccountStatus;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    AccountDto getAccountByEmail(String email);
    BigDecimal getBalanceByEmail(String email);
    List<AccountDto> getAllAccounts();
    AccountDto updateAccountStatus(Long accountId, AccountStatus status);
}
