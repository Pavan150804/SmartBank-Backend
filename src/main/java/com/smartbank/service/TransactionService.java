package com.smartbank.service;

import com.smartbank.dto.DepositRequest;
import com.smartbank.dto.TransactionDto;
import com.smartbank.dto.TransferRequest;
import com.smartbank.dto.WithdrawRequest;

import java.util.List;

public interface TransactionService {
    TransactionDto deposit(String email, DepositRequest request);
    TransactionDto withdraw(String email, WithdrawRequest request);
    TransactionDto transfer(String email, TransferRequest request);
    List<TransactionDto> getCustomerTransactions(String email);
    List<TransactionDto> getAllTransactions();
}
