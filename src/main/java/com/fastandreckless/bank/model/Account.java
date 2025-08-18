package com.fastandreckless.bank.model;

import com.fastandreckless.bank.exceptions.AccountBalanceOverflowException;
import com.fastandreckless.bank.exceptions.InsufficientFundsException;

import java.util.ArrayList;
import java.util.List;

public final class Account {

    private static final int MAX_SIZE = 3;

    private long id;
    private User owner;
    private double balance;

    private final TransferRecord[] outgoingTransfers = new TransferRecord[MAX_SIZE];
    private int next = 0;
    private int size = 0;

    public Account(final long id, final User owner, final double balance) {
        this.id = id;
        this.owner = owner;
        this.balance = balance;
    }

    public void deposit(final double amount) {
        double newBalance = this.balance + amount;
        if (newBalance < this.balance) {
            throw new AccountBalanceOverflowException();
        }
        this.balance = newBalance;
    }

    public void withdraw(final double amount) {
        if (this.balance < amount) {
            throw new InsufficientFundsException();
        }
        this.balance -= amount;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void recordTransfer(TransferRecord tr) {
       outgoingTransfers[next] = tr;
       next = (next + 1) % MAX_SIZE;
       if (size < MAX_SIZE) {
           size++;
       }
    }

    public List<TransferRecord> listTransfers() {
        List<TransferRecord> list = new ArrayList<>();
        for (int i = next - 1; i >= 0; i--) {
            list.add(outgoingTransfers[i]);
        }
        for (int i = size - 1; i >= next; i--) {
            list.add(outgoingTransfers[i]);
        }
        return list;
    }
}
