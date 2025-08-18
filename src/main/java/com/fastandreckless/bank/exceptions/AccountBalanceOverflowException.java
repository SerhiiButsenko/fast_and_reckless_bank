package com.fastandreckless.bank.exceptions;

public class AccountBalanceOverflowException extends RuntimeException {
    public AccountBalanceOverflowException() {
        super("Balance overflow");
    }
}