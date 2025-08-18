package com.fastandreckless.bank;


import com.fastandreckless.bank.model.Account;
import com.fastandreckless.bank.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class AccountRepository {
    private final Logger logger = LoggerFactory.getLogger(AccountRepository.class);

    private final ConcurrentHashMap<Long, Account> accounts = new ConcurrentHashMap<>();

    private final AtomicLong SEQUENCE = new AtomicLong(1);

    public Account create(final User user, final double initialBalance) {
        final long id = SEQUENCE.getAndIncrement();
        final Account account = new Account(id, user, initialBalance);
        logger.info("New account created with assigned an id {}", id);

        accounts.put(id, account);
        return account;
    }

    public List<Account> list() {
        return new ArrayList<>(accounts.values());
    }

    public Account get(final long id) {
        return accounts.get(id);
    }

}