package com.Banking.BankingSystem.service;

import com.Banking.BankingSystem.dto.RegisterRequest;
import com.Banking.BankingSystem.exception.ConflictException;
import com.Banking.BankingSystem.repository.UserRepository;
import com.Banking.BankingSystem.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("customer@example.com");
        request.setName("Customer");
        request.setPassword("password123");
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(true);

        AuthService authService = new AuthService(
                userRepository,
                passwordEncoder,
                authenticationManager,
                jwtService
        );

        assertThrows(ConflictException.class, () -> authService.register(request));
        verifyNoInteractions(passwordEncoder);
    }
}
