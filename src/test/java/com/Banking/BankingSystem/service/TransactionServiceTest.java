package com.Banking.BankingSystem.service;

import com.Banking.BankingSystem.dto.TransactionRequest;
import com.Banking.BankingSystem.dto.TransferRequest;
import com.Banking.BankingSystem.entity.Account;
import com.Banking.BankingSystem.entity.AccountStatus;
import com.Banking.BankingSystem.entity.Transaction;
import com.Banking.BankingSystem.entity.TransactionType;
import com.Banking.BankingSystem.entity.User;
import com.Banking.BankingSystem.exception.BadRequestException;
import com.Banking.BankingSystem.repository.AccountRepository;
import com.Banking.BankingSystem.repository.TransactionRepository;
import com.Banking.BankingSystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;

    private TransactionService transactionService;
    private User user;
    private Account source;
    private Account destination;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(
                accountRepository,
                transactionRepository,
                userRepository
        );

        user = new User();
        user.setId(1L);
        user.setEmail("customer@example.com");

        source = new Account();
        source.setId(10L);
        source.setAccountNumber("ACC-SOURCE");
        source.setBalance(new BigDecimal("500.00"));
        source.setStatus(AccountStatus.ACTIVE);
        source.setUser(user);

        destination = new Account();
        destination.setId(20L);
        destination.setAccountNumber("ACC-DESTINATION");
        destination.setBalance(new BigDecimal("100.00"));
        destination.setStatus(AccountStatus.ACTIVE);
        destination.setUser(user);

        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
    }

    @Test
    void withdrawRejectsInsufficientBalance() {
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        TransactionRequest request = new TransactionRequest();
        request.setAccountId(10L);
        request.setAmount(new BigDecimal("600.00"));

        assertThrows(BadRequestException.class,
                () -> transactionService.withdraw(request, "customer@example.com"));
    }

    @Test
    void transferUpdatesBothAccountsAndCreatesBothTransactionLegs() {
        when(accountRepository.findById(10L)).thenReturn(Optional.of(source));
        when(accountRepository.findByAccountNumber("ACC-DESTINATION"))
                .thenReturn(Optional.of(destination));
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransferRequest request = new TransferRequest();
        request.setFromAccountId(10L);
        request.setToAccountNumber("ACC-DESTINATION");
        request.setAmount(new BigDecimal("150.00"));

        transactionService.transfer(request, "customer@example.com");

        assertEquals(new BigDecimal("350.00"), source.getBalance());
        assertEquals(new BigDecimal("250.00"), destination.getBalance());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(2)).save(transactionCaptor.capture());
        assertEquals(TransactionType.TRANSFER_OUT,
                transactionCaptor.getAllValues().get(0).getTransactionType());
        assertEquals(TransactionType.TRANSFER_IN,
                transactionCaptor.getAllValues().get(1).getTransactionType());
    }
}
