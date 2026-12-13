package com.Banking.BankingSystem.service;

import com.Banking.BankingSystem.dto.AdminAccountResponse;
import com.Banking.BankingSystem.dto.UpdateAccountStatusRequest;
import com.Banking.BankingSystem.entity.Account;
import com.Banking.BankingSystem.exception.NotFoundException;
import com.Banking.BankingSystem.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final AccountRepository accountRepository;

    public AdminService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminAccountResponse> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(account -> new AdminAccountResponse(
                        account.getId(),
                        account.getAccountNumber(),
                        account.getAccountType(),
                        account.getBalance(),
                        account.getStatus(),
                        account.getUser().getEmail()
                ))
                .toList();
    }

    @Transactional
    public AdminAccountResponse updateAccountStatus(Long accountId, UpdateAccountStatusRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found"));

        account.setStatus(request.getStatus());
        Account savedAccount = accountRepository.save(account);

        return new AdminAccountResponse(
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                savedAccount.getAccountType(),
                savedAccount.getBalance(),
                savedAccount.getStatus(),
                savedAccount.getUser().getEmail()
        );
    }
}
