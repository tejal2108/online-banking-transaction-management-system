package com.Banking.BankingSystem.controller;

import com.Banking.BankingSystem.dto.AdminAccountResponse;
import com.Banking.BankingSystem.dto.UpdateAccountStatusRequest;
import com.Banking.BankingSystem.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AdminAccountResponse>> getAccounts() {
        return ResponseEntity.ok(adminService.getAllAccounts());
    }

    @PatchMapping("/accounts/{accountId}/status")
    public ResponseEntity<AdminAccountResponse> updateAccountStatus(
            @PathVariable Long accountId,
            @Valid @RequestBody UpdateAccountStatusRequest request) {
        return ResponseEntity.ok(adminService.updateAccountStatus(accountId, request));
    }
}
