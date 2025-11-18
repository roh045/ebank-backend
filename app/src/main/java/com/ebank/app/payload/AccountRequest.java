package com.ebank.app.payload;

import lombok.Data;

@Data
public class AccountRequest {
    private Long userId;
    private String accountType;
    private double initialDeposit;
}
