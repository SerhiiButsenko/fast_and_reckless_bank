package com.fastandreckless.bank.types.request;

import jakarta.validation.constraints.NotNull;

public class TransferRequest {
    @NotNull private Long fromAccountId;
    @NotNull private Long toAccountId;
    @NotNull private Double amount;

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public Double getAmount() {
        return amount;
    }
}
