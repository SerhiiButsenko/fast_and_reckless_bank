package com.fastandreckless.bank.exceptions;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(final long accountId) {
        super("Account not found: " + accountId);
    }
}