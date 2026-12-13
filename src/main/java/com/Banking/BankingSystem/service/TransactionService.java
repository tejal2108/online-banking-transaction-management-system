package com.Banking.BankingSystem.service;

import com.Banking.BankingSystem.dto.TransactionRequest;
import com.Banking.BankingSystem.dto.TransactionResponse;
import com.Banking.BankingSystem.dto.TransferRequest;
import com.Banking.BankingSystem.entity.Account;
import com.Banking.BankingSystem.entity.AccountStatus;
import com.Banking.BankingSystem.entity.Transaction;
import com.Banking.BankingSystem.entity.TransactionStatus;
import com.Banking.BankingSystem.entity.TransactionType;
import com.Banking.BankingSystem.entity.User;
import com.Banking.BankingSystem.exception.BadRequestException;
import com.Banking.BankingSystem.exception.NotFoundException;
import com.Banking.BankingSystem.repository.AccountRepository;
import com.Banking.BankingSystem.repository.TransactionRepository;
import com.Banking.BankingSystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TransactionResponse deposit(TransactionRequest request, String email) {
        Account account = findOwnedActiveAccount(request.getAccountId(), email);
        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = saveTransaction(request.getAmount(), account, TransactionType.DEPOSIT);
        return toResponse(transaction);
    }

    @Transactional
    public TransactionResponse withdraw(TransactionRequest request, String email) {
        Account account = findOwnedActiveAccount(request.getAccountId(), email);

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = saveTransaction(request.getAmount(), account, TransactionType.WITHDRAWAL);
        return toResponse(transaction);
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request, String email) {
        Account fromAccount = findOwnedActiveAccount(request.getFromAccountId(), email);

        if (fromAccount.getAccountNumber().equalsIgnoreCase(request.getToAccountNumber())) {
            throw new BadRequestException("Source and destination accounts must be different");
        }

        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new NotFoundException("Destination account not found"));

        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Destination account is not active");
        }

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction transaction = saveTransaction(request.getAmount(), fromAccount, TransactionType.TRANSFER_OUT);
        saveTransaction(request.getAmount(), toAccount, TransactionType.TRANSFER_IN);
        return toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getHistory(Long accountId, String email) {
        findOwnedActiveAccount(accountId, email);

        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Account findOwnedActiveAccount(Long accountId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new NotFoundException("Account not found");
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Account is not active");
        }

        return account;
    }

    private Transaction saveTransaction(BigDecimal amount,
                                        Account account,
                                        TransactionType type) {
        Transaction transaction = Transaction.builder()
                .amount(amount)
                .transactionType(type)
                .status(TransactionStatus.SUCCESS)
                .referenceNumber("TXN" + UUID.randomUUID().toString().replace("-", "").toUpperCase())
                .transactionDate(LocalDateTime.now())
                .account(account)
                .build();

        return transactionRepository.save(transaction);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getStatus(),
                transaction.getReferenceNumber(),
                transaction.getTransactionDate(),
                transaction.getAccount().getId()
        );
    }
}
