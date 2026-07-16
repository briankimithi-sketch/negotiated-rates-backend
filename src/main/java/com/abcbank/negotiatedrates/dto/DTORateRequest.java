package com.abcbank.negotiatedrates.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DTORateRequest {
    private Integer id;
    private String custId;
    private String sourceCurrency;
    private String destinationCurrency;
    private Double amountLimit;
    private Double requestedRate;
    private String requestedBy;
    private String transferType;
    private String uuid;
    private Boolean appeal;
    private String customerName;
    private String notificationEmail;
}
