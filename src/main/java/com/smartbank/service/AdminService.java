package com.smartbank.service;

import com.smartbank.dto.AccountDto;
import com.smartbank.dto.TransactionDto;
import com.smartbank.dto.UserDto;
import com.smartbank.entity.AccountStatus;

import java.util.List;
import java.util.Map;

public interface AdminService {
    List<UserDto> getAllUsers();
    List<AccountDto> getAllAccounts();
    AccountDto updateAccountStatus(Long accountId, AccountStatus status);
    List<TransactionDto> getAllTransactions();
    Map<String, Object> getAdminStats();
}
