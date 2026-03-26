package com.bog.demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionStatsResponse {

    private BigDecimal totalAmount;
    private long transactionCount;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private BigDecimal avgAmount;

}
