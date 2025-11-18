package com.ebank.app.payload;

import lombok.Data;

@Data
public class TransactionRequest {
    private String accountNumber;
    private double amount;
    private String receiverAccountNumber;
}

