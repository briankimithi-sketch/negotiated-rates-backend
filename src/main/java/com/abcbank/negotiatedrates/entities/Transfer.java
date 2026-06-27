package com.abcbank.negotiatedrates.entities;

import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private Double amount;
    private String recipientName;
    private String recipientAddress;
    private String recipientBank;
    private String recipientBankAddress;
    private String createdBy;
    private Timestamp createdOn;
    private Timestamp edittedOn;   // ✅ matches service usage
    private String sourceAccount;
    private String sourceCurrency;
    private String destinationCurrency;
    private byte status;
    private String transferType;

    @ManyToOne(fetch = FetchType.LAZY)
    private RateRequest rateRequest;  // ✅ ensures setRateRequest(...) compiles
}
