package com.ebank.app.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // account_number column
    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    // account_type column
    @Column(name = "account_type", nullable = false)
    private String accountType;

    // balance column
    @Column(nullable = false)
    private double balance;

    // user_id column
    @Column(name = "user_id", nullable = false)
    private Long userId;
}

