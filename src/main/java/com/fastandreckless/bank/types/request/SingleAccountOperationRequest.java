package com.fastandreckless.bank.types.request;

import jakarta.validation.constraints.NotNull;

public class SingleAccountOperationRequest {
    @NotNull private Double amount;

    public Double getAmount() {
        return amount;
    }
}
