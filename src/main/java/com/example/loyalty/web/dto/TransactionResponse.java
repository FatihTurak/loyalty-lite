package com.example.loyalty.web.dto;

import com.example.loyalty.domain.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long merchantId,
        Long customerId,
        BigDecimal amount,
        TransactionType type,
        int pointsDelta,
        Instant createdAt
) {}
