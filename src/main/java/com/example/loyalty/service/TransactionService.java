package com.example.loyalty.service;

import com.example.loyalty.config.AppException;
import com.example.loyalty.config.ErrorCode;
import com.example.loyalty.domain.Customer;
import com.example.loyalty.domain.Merchant;
import com.example.loyalty.domain.Transaction;
import com.example.loyalty.domain.TransactionType;
import com.example.loyalty.repo.TransactionRepository;
import com.example.loyalty.web.dto.PurchaseRequest;
import com.example.loyalty.web.dto.RedeemRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionService {

    // Business rule: 1 point per 100 ₺
    static final int EARN_RATE_DIVISOR = 100;

    private final TransactionRepository transactionRepository;
    private final MerchantService merchantService;
    private final CustomerService customerService;

    @Transactional
    public Transaction purchase(PurchaseRequest req) {
        Merchant merchant = merchantService.findById(req.merchantId());
        ensureMerchantActive(merchant);
        Customer customer = customerService.findById(req.customerId());

        int pointsDelta = req.amount()
                .divideToIntegralValue(BigDecimal.valueOf(EARN_RATE_DIVISOR))
                .intValue();

        Transaction tx = Transaction.builder()
                .merchant(merchant)
                .customer(customer)
                .amount(req.amount())
                .type(TransactionType.PURCHASE)
                .pointsDelta(pointsDelta)
                .build();

        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction redeem(RedeemRequest req) {
        Merchant merchant = merchantService.findById(req.merchantId());
        ensureMerchantActive(merchant);
        Customer customer = customerService.findById(req.customerId());

        int currentBalance = transactionRepository
                .sumPointsDelta(customer.getId(), merchant.getId());

        if (currentBalance < req.points()) {
            throw AppException.badRequest(
                    ErrorCode.INSUFFICIENT_POINTS,
                    "Not enough points. Current balance: " + currentBalance);
        }

        Transaction tx = Transaction.builder()
                .merchant(merchant)
                .customer(customer)
                .amount(BigDecimal.ZERO)
                .type(TransactionType.REDEEM)
                .pointsDelta(-req.points())
                .build();

        return transactionRepository.save(tx);
    }

    @Transactional(readOnly = true)
    public int getBalance(Long customerId, Long merchantId) {
        // Validate existence
        customerService.findById(customerId);
        merchantService.findById(merchantId);
        return transactionRepository.sumPointsDelta(customerId, merchantId);
    }

    @Transactional(readOnly = true)
    public Page<Transaction> listTransactions(Long customerId, Long merchantId, Pageable pageable) {
        customerService.findById(customerId);
        merchantService.findById(merchantId);
        return transactionRepository.findByCustomerIdAndMerchantId(customerId, merchantId, pageable);
    }

    private void ensureMerchantActive(Merchant merchant) {
        if (!merchant.isActive()) {
            throw AppException.badRequest(
                    ErrorCode.MERCHANT_INACTIVE,
                    "Merchant is not active: " + merchant.getId());
        }
    }
}
