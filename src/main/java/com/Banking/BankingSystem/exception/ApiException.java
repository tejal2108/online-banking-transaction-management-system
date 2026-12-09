package com.Banking.BankingSystem.exception;

public class ApiException extends RuntimeException {
    private final int status;

    protected ApiException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
