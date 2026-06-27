package com.abcbank.negotiatedrates.entities;

import java.sql.Timestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class RateRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String custId;                // ✅ stays as custId
    private String sourceCurrency;
    private String destinationCurrency;
    private Double requestedAmountLimit;
    private Double grantedAmountLimit;
    private Double requestedRate;
    private Double grantedRate;
    private String requestedBy;
    private String grantedBy;
    private Timestamp createdOn;
    private Timestamp edittedOn;          // ✅ typo preserved intentionally
    private byte status;
    private boolean appeal;
    private String transferType;
    private String uuid;
    private String customerName;
    private String notificationEmail;
}
