package com.fastandreckless.bank.exceptions;

public class SelfTransferException extends RuntimeException {
    public SelfTransferException() {
        super("The sender and recipient accounts must be different");
    }
}