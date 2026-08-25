package com.smartbank.service.impl;

import com.smartbank.dto.AccountDto;
import com.smartbank.entity.Account;
import com.smartbank.entity.AccountStatus;
import com.smartbank.entity.User;
import com.smartbank.exception.AccountNotFoundException;
import com.smartbank.exception.UserNotFoundException;
import com.smartbank.repository.AccountRepository;
import com.smartbank.repository.UserRepository;
import com.smartbank.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountServiceImpl(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getAccountByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        Account account = user.getAccount();
        if (account == null) {
            throw new AccountNotFoundException("No bank account found for user: " + email);
        }

        return mapToDto(account, user.getFirstName() + " " + user.getLastName(), user.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalanceByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        Account account = user.getAccount();
        if (account == null) {
            throw new AccountNotFoundException("No bank account found for user: " + email);
        }

        return account.getBalance();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAllAccounts() {
        List<User> users = userRepository.findAllWithRoleAndAccount();
        return users.stream()
                .filter(u -> u.getAccount() != null)
                .map(u -> mapToDto(u.getAccount(), u.getFirstName() + " " + u.getLastName(), u.getEmail()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountDto updateAccountStatus(Long accountId, AccountStatus status) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with ID: " + accountId));

        account.setStatus(status);
        Account savedAccount = accountRepository.save(account);

        User user = userRepository.findByAccount_AccountNumber(savedAccount.getAccountNumber())
                .orElse(null);

        String ownerName = user != null ? user.getFirstName() + " " + user.getLastName() : "Unknown";
        String ownerEmail = user != null ? user.getEmail() : "Unknown";

        return mapToDto(savedAccount, ownerName, ownerEmail);
    }

    private AccountDto mapToDto(Account account, String ownerName, String ownerEmail) {
    	AccountDto dto = new AccountDto();

    	dto.setId(account.getId());
    	dto.setAccountNumber(account.getAccountNumber());
    	dto.setBalance(account.getBalance());
    	dto.setStatus(account.getStatus().name());
    	dto.setCreatedAt(account.getCreatedAt());
    	dto.setOwnerName(ownerName);
    	dto.setOwnerEmail(ownerEmail);

    	return dto;   	
    	
 
    }
}
