package com.fastandreckless.bank;

import com.fastandreckless.bank.exceptions.AccountNotFoundException;
import com.fastandreckless.bank.exceptions.InvalidAmountException;
import com.fastandreckless.bank.exceptions.SelfTransferException;
import com.fastandreckless.bank.model.Account;
import com.fastandreckless.bank.model.TransferRecord;
import com.fastandreckless.bank.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    private final Logger logger = LoggerFactory.getLogger(AccountService.class);
    private final AccountRepository repo = new AccountRepository();

    public List<Account> listAccounts() {
        return repo.list();
    }

    public Account createAccount(final User user) {
        return repo.create(user, 0);
    }

    public Account getAccount(final long id) {
        final Account account = repo.get(id);
        if (account == null) {
            logger.error("No account found with id {}", id);
            throw new AccountNotFoundException(id);
        }
        return account;
    }

    public Account deposit(final long accountId, final double amount) {
        if (amount <= 0) {
            logger.error("Amount {} is not positive", amount);
            throw new InvalidAmountException();
        }

        final Account account = getAccount(accountId);
        account.deposit(amount);
        logger.info("Successfully deposited {} euros to account {}", amount, accountId);
        return account;
    }

    public Account withdraw(final long accountId, final double amount) {
        if (amount <= 0) {
            logger.error("Amount {} is not positive", amount);
            throw new InvalidAmountException();
        }

        final Account account = getAccount(accountId);
        account.withdraw(amount);
        logger.info("Successfully withdrew {} euros from account {}", amount, accountId);
        return account;
    }

    public TransferRecord transfer(final long fromId, final long toId, final double amount) {
        if (fromId == toId) {
            throw new SelfTransferException();
        }
        final Account senderAccount = getAccount(fromId);
        final Account recipientAccount = getAccount(toId);

        final double senderResetBalanceState = senderAccount.getBalance();
        final double recipientResetBalanceState = recipientAccount.getBalance();
        logger.info("Saved state of both account before the transfer: sender: {}, balance: {}, recipient: {}, balance: {}", fromId, senderResetBalanceState, toId, recipientResetBalanceState);

        try {
            senderAccount.withdraw(amount);
            recipientAccount.deposit(amount);
            logger.info("Transfer executed successfully. New state: sender: {}, balance: {}, recipient: {}, balance: {}", fromId, senderAccount.getBalance(), toId, recipientAccount.getBalance());
            final TransferRecord transferRecord = new TransferRecord(fromId, toId, amount);
            senderAccount.recordTransfer(transferRecord);
            logger.info("Transfer recorded");
            return transferRecord;
        } catch(Exception e) {
            // rollback
            logger.error("Something went wrong. Rolling back. Error Message: {}", e.getMessage());
            senderAccount.setBalance(senderResetBalanceState);
            recipientAccount.setBalance(recipientResetBalanceState);
            throw e;
        }
    }

    public List<TransferRecord> getOutgoingTransfers(final long accountId) {
        final Account account = getAccount(accountId);
        return account.listTransfers();
    }
}
