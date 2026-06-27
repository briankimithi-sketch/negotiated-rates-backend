package com.abcbank.negotiatedrates.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DTORateApproval {
    private int id;
    private String uuid;
    private Double grantedAmountLimit;
    private Double grantedRate;
    private String grantedBy;
    private byte status;   // ✅ changed from int → byte to match entity/service usage
}
