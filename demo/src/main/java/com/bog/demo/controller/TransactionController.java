package com.bog.demo.controller;

import com.bog.demo.DTO.TransactionStatsResponse;
import com.bog.demo.payload.CreateTransactionPayload;
import com.bog.demo.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transactions")
    public void saveTransaction(@RequestBody CreateTransactionPayload payload) {
        transactionService.saveTransaction(payload);
    }

    @GetMapping("/stats")
    public TransactionStatsResponse getStats(@RequestParam String merchantId) {
        return transactionService.getStats(merchantId);
    }
}
