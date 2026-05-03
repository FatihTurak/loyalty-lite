package com.example.loyalty.web.controller;

import com.example.loyalty.service.TransactionService;
import com.example.loyalty.web.dto.*;
import com.example.loyalty.web.mapper.LoyaltyMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Puan kazanım ve harcama işlemleri")
public class TransactionController {

    private final TransactionService transactionService;
    private final LoyaltyMapper mapper;

    @PostMapping("/api/transactions/purchase")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Alışveriş ile puan kazandır (floor(amount/100))")
    public TransactionResponse purchase(@Valid @RequestBody PurchaseRequest req) {
        return mapper.toTransactionResponse(transactionService.purchase(req));
    }

    @PostMapping("/api/transactions/redeem")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Puan harca — yetersizse 400 INSUFFICIENT_POINTS")
    public TransactionResponse redeem(@Valid @RequestBody RedeemRequest req) {
        return mapper.toTransactionResponse(transactionService.redeem(req));
    }

    @GetMapping("/api/customers/{id}/balance")
    @Operation(summary = "Müşterinin belirli bir merchant'taki puan bakiyesi")
    public BalanceResponse getBalance(@PathVariable Long id,
                                       @RequestParam Long merchantId) {
        return new BalanceResponse(transactionService.getBalance(id, merchantId));
    }

    @GetMapping("/api/customers/{id}/transactions")
    @Operation(summary = "Müşterinin belirli bir merchant'taki işlem geçmişi (sayfalı)")
    public Page<TransactionResponse> getTransactions(
            @PathVariable Long id,
            @RequestParam Long merchantId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return transactionService.listTransactions(id, merchantId, pageable)
                .map(mapper::toTransactionResponse);
    }
}
