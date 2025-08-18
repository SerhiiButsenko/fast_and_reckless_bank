package com.fastandreckless.bank.controller;

import com.fastandreckless.bank.model.TransferRecord;
import com.fastandreckless.bank.types.request.TransferRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fastandreckless.bank.model.Account;
import com.fastandreckless.bank.AccountService;
import com.fastandreckless.bank.model.User;
import com.fastandreckless.bank.types.request.SingleAccountOperationRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService service;
    private final Logger logger = LoggerFactory.getLogger(AccountController.class);

    public AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping("/list")
    public List<Account> list() {
        logger.info("Received GET request to list the accounts");
        return service.listAccounts();
    }


    @PostMapping("/create")
    public Account create(@Valid @RequestBody final User user) {
        logger.info("Received POST request to create an account for user: first name {}, last name {}", user.getFirstName(), user.getLastName());
        return service.createAccount(user);
    }

    @PostMapping("deposit/{id}")
    public Account deposit(@PathVariable final long id, @Valid @RequestBody SingleAccountOperationRequest requestBody) {
        logger.info("Received POST request to deposit {} euros to account {}", requestBody.getAmount(), id);
        return service.deposit(id, requestBody.getAmount());
    }

    @PostMapping("withdraw/{id}")
    public Account withdraw(@PathVariable final long id, @Valid @RequestBody SingleAccountOperationRequest requestBody) {
        logger.info("Received POST request to withdraw {} euros from account {}", requestBody.getAmount(), id);
        return service.withdraw(id, requestBody.getAmount());
    }

    @PostMapping("transfer")
    public TransferRecord transfer(@Valid @RequestBody TransferRequest requestBody) {
        logger.info("Received POST request to transfer {} euros from account {} to account {}", requestBody.getAmount(), requestBody.getFromAccountId(), requestBody.getToAccountId());
        return service.transfer(requestBody.getFromAccountId(), requestBody.getToAccountId(), requestBody.getAmount());
    }

    @GetMapping("outgoingTransfers/{id}")
    public List<TransferRecord> outgoingTransfers(@PathVariable final long id) {
        logger.info("Received GET request to list the last transfers for an account {}", id);
        return service.getOutgoingTransfers(id);
    }
}