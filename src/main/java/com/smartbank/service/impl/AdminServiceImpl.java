package com.smartbank.service.impl;

import com.smartbank.dto.AccountDto;
import com.smartbank.dto.TransactionDto;
import com.smartbank.dto.UserDto;
import com.smartbank.entity.AccountStatus;
import com.smartbank.entity.User;
import com.smartbank.repository.AccountRepository;
import com.smartbank.repository.TransactionRepository;
import com.smartbank.repository.UserRepository;
import com.smartbank.service.AccountService;
import com.smartbank.service.AdminService;
import com.smartbank.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public AdminServiceImpl(
            UserRepository userRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AccountService accountService,
            TransactionService transactionService) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAllWithRoleAndAccount();
        return users.stream().map(this::mapUserToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @Override
    @Transactional
    public AccountDto updateAccountStatus(Long accountId, AccountStatus status) {
        return accountService.updateAccountStatus(accountId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAdminStats() {
        long totalUsers = userRepository.count();
        long totalAccounts = accountRepository.count();
        long activeAccounts = accountRepository.findAll().stream()
                .filter(a -> a.getStatus() == AccountStatus.ACTIVE)
                .count();
        long totalTransactions = transactionRepository.count();

        BigDecimal totalDeposited = accountRepository.findAll().stream()
                .map(a -> a.getBalance() != null ? a.getBalance() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalAccounts", totalAccounts);
        stats.put("activeAccounts", activeAccounts);
        stats.put("inactiveAccounts", totalAccounts - activeAccounts);
        stats.put("totalTransactions", totalTransactions);
        stats.put("totalBankBalance", totalDeposited);

        return stats;
    }

    private UserDto mapUserToDto(User user) {
        AccountDto accountDto = null;
     
        if (user.getAccount() != null) {

            accountDto = new AccountDto();

            accountDto.setId(user.getAccount().getId());
            accountDto.setAccountNumber(user.getAccount().getAccountNumber());
            accountDto.setBalance(user.getAccount().getBalance());
            accountDto.setStatus(user.getAccount().getStatus().name());
            accountDto.setCreatedAt(user.getAccount().getCreatedAt());
            accountDto.setOwnerName(user.getFirstName() + " " + user.getLastName());
            accountDto.setOwnerEmail(user.getEmail());
        }

        UserDto userDto = new UserDto();

        userDto.setId(user.getId());
        userDto.setFirstName(user.getFirstName());
        userDto.setLastName(user.getLastName());
        userDto.setEmail(user.getEmail());
        userDto.setPhone(user.getPhone());
        userDto.setRole(user.getRole() != null ? user.getRole().getName() : null);
        userDto.setCreatedAt(user.getCreatedAt());
        userDto.setAccount(accountDto);

        return userDto;
        
    }
}
