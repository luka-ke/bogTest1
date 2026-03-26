package com.bog.demo.service;

import com.bog.demo.DTO.TransactionStatsResponse;
import com.bog.demo.entity.Transaction;
import com.bog.demo.exception.TransactionExpiredException;
import com.bog.demo.payload.CreateTransactionPayload;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TransactionService {

    private static final long MAX_AGE_SECONDS = 60;

    private final ConcurrentHashMap<String, Transaction> transactionsById = new ConcurrentHashMap<>();

    public void saveTransaction(CreateTransactionPayload payload) {
        removeExpiredTransactions();

        checkIfTransactionIsExpired(payload.getTimestamp());

        Transaction transaction = Transaction.builder()
                .merchantId(payload.getMerchantId())
                .transactionId(payload.getTransactionId())
                .amount(payload.getAmount())
                .timestamp(payload.getTimestamp())
                .build();

        transactionsById.putIfAbsent(payload.getTransactionId(), transaction);
    }

    public TransactionStatsResponse getStats(String merchantId) {
        removeExpiredTransactions();

        List<Transaction> transactions = new ArrayList<>();

        for (Transaction transaction : transactionsById.values()) {
            if (transaction.getMerchantId().equals(merchantId)) {
                transactions.add(transaction);
            }
        }

        if (transactions.isEmpty()) {
            return new TransactionStatsResponse(
                    BigDecimal.ZERO,
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal minAmount = transactions.get(0).getAmount();
        BigDecimal maxAmount = transactions.get(0).getAmount();

        for (Transaction transaction : transactions) {
            BigDecimal currentAmount = transaction.getAmount();
            totalAmount = totalAmount.add(currentAmount);

            if (currentAmount.compareTo(minAmount) < 0) {
                minAmount = currentAmount;
            }

            if (currentAmount.compareTo(maxAmount) > 0) {
                maxAmount = currentAmount;
            }
        }

        long transactionCount = transactions.size();

        BigDecimal avgAmount = totalAmount.divide(
                BigDecimal.valueOf(transactionCount),
                2,
                RoundingMode.HALF_UP
        );

        return new TransactionStatsResponse(
                totalAmount,
                transactionCount,
                minAmount,
                maxAmount,
                avgAmount
        );
    }

    private void checkIfTransactionIsExpired(Instant transactionTimestamp) {
        Instant now = Instant.now();

        if (transactionTimestamp.isBefore(now.minusSeconds(MAX_AGE_SECONDS))) {
            throw new TransactionExpiredException("Transaction is older than 60 seconds");
        }
    }

    private void removeExpiredTransactions() {
        Instant threshold = Instant.now().minusSeconds(MAX_AGE_SECONDS);

        transactionsById.entrySet().removeIf(entry ->
                entry.getValue().getTimestamp().isBefore(threshold)
        );
    }
}
