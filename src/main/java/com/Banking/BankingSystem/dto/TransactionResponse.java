package com.Banking.BankingSystem.dto;

import com.Banking.BankingSystem.entity.TransactionStatus;
import com.Banking.BankingSystem.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TransactionResponse {

    private Long id;
    private BigDecimal amount;
    private TransactionType transactionType;
    private TransactionStatus status;
    private String referenceNumber;
    private LocalDateTime transactionDate;
    private Long accountId;
}
