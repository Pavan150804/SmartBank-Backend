package com.smartbank.service.impl;

import com.smartbank.dto.DepositRequest;
import com.smartbank.dto.TransactionDto;
import com.smartbank.dto.TransferRequest;
import com.smartbank.dto.WithdrawRequest;
import com.smartbank.entity.*;
import com.smartbank.exception.AccountInactiveException;
import com.smartbank.exception.AccountNotFoundException;
import com.smartbank.exception.InsufficientBalanceException;
import com.smartbank.exception.UserNotFoundException;
import com.smartbank.repository.AccountRepository;
import com.smartbank.repository.TransactionRepository;
import com.smartbank.repository.UserRepository;
import com.smartbank.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public TransactionDto deposit(String email, DepositRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        Account account = user.getAccount();
        if (account == null) {
            throw new AccountNotFoundException("Account not found for user: " + email);
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountInactiveException("Account is inactive. Cannot process deposit.");
        }

        BigDecimal depositAmount = request.getAmount();
        account.setBalance(account.getBalance().add(depositAmount));
        accountRepository.save(account);

        String desc = (request.getDescription() != null && !request.getDescription().trim().isEmpty())
                ? request.getDescription().trim()
                : "Self Cash Deposit";

        Transaction transaction = new Transaction();

        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setAmount(depositAmount);
        transaction.setDescription(desc);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setAccount(account);

        Transaction saved = transactionRepository.save(transaction);
        return mapToDto(saved, user.getFirstName() + " " + user.getLastName());
    }

    @Override
    @Transactional
    public TransactionDto withdraw(String email, WithdrawRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        Account account = user.getAccount();
        if (account == null) {
            throw new AccountNotFoundException("Account not found for user: " + email);
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountInactiveException("Account is inactive. Cannot process withdrawal.");
        }

        BigDecimal withdrawAmount = request.getAmount();
        if (account.getBalance().compareTo(withdrawAmount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient account balance. Available: $" + account.getBalance() + ", Requested: $" + withdrawAmount);
        }

        account.setBalance(account.getBalance().subtract(withdrawAmount));
        accountRepository.save(account);

        String desc = (request.getDescription() != null && !request.getDescription().trim().isEmpty())
                ? request.getDescription().trim()
                : "Self Cash Withdrawal";
        
        Transaction transaction = new Transaction();

        transaction.setTransactionType(TransactionType.WITHDRAW);
        transaction.setAmount(withdrawAmount);
        transaction.setDescription(desc);
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setAccount(account);



        Transaction saved = transactionRepository.save(transaction);
        return mapToDto(saved, user.getFirstName() + " " + user.getLastName());
    }

    @Override
    @Transactional
    public TransactionDto transfer(String email, TransferRequest request) {
        User senderUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Sender user not found with email: " + email));

        Account sourceAccount = senderUser.getAccount();
        if (sourceAccount == null) {
            throw new AccountNotFoundException("Sender account not found.");
        }

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountInactiveException("Your account is inactive. Cannot transfer funds.");
        }

        String targetAccNum = request.getTargetAccountNumber().trim();
        if (sourceAccount.getAccountNumber().equals(targetAccNum)) {
            throw new IllegalArgumentException("Cannot transfer funds to your own account.");
        }

        Account targetAccount = accountRepository.findByAccountNumber(targetAccNum)
                .orElseThrow(() -> new AccountNotFoundException("Recipient account not found with account number: " + targetAccNum));

        if (targetAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountInactiveException("Recipient account is inactive. Transfer cannot be completed.");
        }

        BigDecimal transferAmount = request.getAmount();
        if (sourceAccount.getBalance().compareTo(transferAmount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient account balance. Available: $" + sourceAccount.getBalance() + ", Requested: $" + transferAmount);
        }

        // Deduct from source and credit to target
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(transferAmount));
        targetAccount.setBalance(targetAccount.getBalance().add(transferAmount));

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        LocalDateTime now = LocalDateTime.now();
        String userNote = (request.getDescription() != null && !request.getDescription().trim().isEmpty())
                ? " (" + request.getDescription().trim() + ")"
                : "";
     // Record on source account
        Transaction sourceTx = new Transaction();
        sourceTx.setTransactionType(TransactionType.TRANSFER);
        sourceTx.setAmount(transferAmount);
        sourceTx.setDescription("Transfer to Acc #" + targetAccount.getAccountNumber() + userNote);
        sourceTx.setTransactionDate(now);
        sourceTx.setAccount(sourceAccount);
        Transaction savedSourceTx = transactionRepository.save(sourceTx);
        Transaction targetTx = new Transaction();

//      // Record on target account
        
        targetTx.setTransactionType(TransactionType.TRANSFER);
        targetTx.setAmount(transferAmount);
        targetTx.setDescription("Transfer from Acc #" + sourceAccount.getAccountNumber() + userNote);
        targetTx.setTransactionDate(now);
        targetTx.setAccount(targetAccount); 
        transactionRepository.save(targetTx);

        return mapToDto(savedSourceTx, senderUser.getFirstName() + " " + senderUser.getLastName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getCustomerTransactions(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        Account account = user.getAccount();
        if (account == null) {
            throw new AccountNotFoundException("Account not found for user: " + email);
        }

        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByTransactionDateDesc(account.getId());
        String ownerName = user.getFirstName() + " " + user.getLastName();

        return transactions.stream()
                .map(t -> mapToDto(t, ownerName))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAllTransactions() {
        List<Transaction> transactions = transactionRepository.findAllWithAccountOrderByTransactionDateDesc();
        return transactions.stream()
                .map(t -> {
                    String ownerName = "N/A";
                    if (t.getAccount() != null) {
                        User user = userRepository.findByAccount_AccountNumber(t.getAccount().getAccountNumber()).orElse(null);
                        if (user != null) {
                            ownerName = user.getFirstName() + " " + user.getLastName();
                        }
                    }
                    return mapToDto(t, ownerName);
                })
                .collect(Collectors.toList());
    }

    private TransactionDto mapToDto(Transaction t, String ownerName) {
    	

    	    TransactionDto dto = new TransactionDto();

    	    dto.setId(t.getId());
    	    dto.setTransactionType(t.getTransactionType().name());
    	    dto.setAmount(t.getAmount());
    	    dto.setDescription(t.getDescription());
    	    dto.setTransactionDate(t.getTransactionDate());
    	    dto.setAccountNumber(t.getAccount() != null ? t.getAccount().getAccountNumber() : null);
    	    dto.setOwnerName(ownerName);

    	    return dto;
    	}
}
    	

