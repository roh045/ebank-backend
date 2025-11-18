package com.ebank.app.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Data
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;   // DEPOSIT / WITHDRAW / TRANSFER
    private double amount;
    private Date date = new Date();

    private String accountNumber;          // NEW FIELD (for deposit/withdraw)
    private String senderAccountNumber;
    private String receiverAccountNumber;
}
