package com.abcbank.negotiatedrates.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DTOTransfer {
    private Integer id;
    private Integer rateRequestId;
    private Double amount;
    private String sourceAccount;
    private String custId;              // ✅ renamed from customerId → custId
    private String sourceCurrency;
    private String destinationCurrency;
    private String recipientName;
    private String recipientAddress;
    private String recipientBank;
    private String recipientBankAddress;
    private String createdBy;
}
