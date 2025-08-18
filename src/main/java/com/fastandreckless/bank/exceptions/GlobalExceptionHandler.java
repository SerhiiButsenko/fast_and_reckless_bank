package com.fastandreckless.bank.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InsufficientFundsException.class)
    @ResponseStatus(HttpStatus.CONFLICT) // 409
    public ProblemDetail onInsufficientFunds(InsufficientFundsException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Insufficient funds");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(AccountBalanceOverflowException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail onBalanceOverflow(AccountBalanceOverflowException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Account balance overflow");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(InvalidAmountException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail onInvalidAmount(InvalidAmountException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Invalid amount");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail onAccountNotFound(AccountNotFoundException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Account not found");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(SelfTransferException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ProblemDetail onSelfTransfer(SelfTransferException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Self-transfer");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ProblemDetail onGeneric(Exception ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setTitle("Internal server error");
        pd.setDetail(ex.getMessage());
        return pd;
    }
}