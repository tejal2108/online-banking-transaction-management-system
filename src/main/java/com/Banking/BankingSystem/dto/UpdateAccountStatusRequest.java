package com.Banking.BankingSystem.dto;

import com.Banking.BankingSystem.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAccountStatusRequest {
    @NotNull(message = "Account status is required")
    private AccountStatus status;
}
