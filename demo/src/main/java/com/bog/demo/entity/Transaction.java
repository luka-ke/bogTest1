package com.bog.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class Transaction {
    private String merchantId;
    private String transactionId;
    private BigDecimal amount;
    private Instant timestamp;
}
