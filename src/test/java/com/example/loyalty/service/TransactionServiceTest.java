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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private MerchantService merchantService;
    @Mock
    private CustomerService customerService;

    @InjectMocks
    private TransactionService transactionService;

    private Merchant merchant;
    private Customer customer;

    @BeforeEach
    void setUp() {
        merchant = Merchant.builder().id(1L).name("Test Market").active(true).build();
        customer = Customer.builder().id(1L).fullName("Test User").build();
    }

    @Nested
    @DisplayName("purchase()")
    class PurchaseTests {

        @Test
        @DisplayName("250₺ alışveriş → 2 puan kazandırmalı")
        void purchase_250TL_earns2Points() {
            when(merchantService.findById(1L)).thenReturn(merchant);
            when(customerService.findById(1L)).thenReturn(customer);
            when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            PurchaseRequest req = PurchaseRequest.builder()
                    .merchantId(1L).customerId(1L)
                    .amount(new BigDecimal("250.00"))
                    .build();

            Transaction result = transactionService.purchase(req);

            assertThat(result.getPointsDelta()).isEqualTo(2);
            assertThat(result.getType()).isEqualTo(TransactionType.PURCHASE);
            assertThat(result.getAmount()).isEqualByComparingTo("250.00");
        }

        @Test
        @DisplayName("99₺ alışveriş → 0 puan (floor kuralı)")
        void purchase_99TL_earns0Points() {
            when(merchantService.findById(1L)).thenReturn(merchant);
            when(customerService.findById(1L)).thenReturn(customer);
            when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            PurchaseRequest req = PurchaseRequest.builder()
                    .merchantId(1L).customerId(1L)
                    .amount(new BigDecimal("99.99"))
                    .build();

            Transaction result = transactionService.purchase(req);
            assertThat(result.getPointsDelta()).isZero();
        }

        @Test
        @DisplayName("Pasif merchant ile purchase → MERCHANT_INACTIVE hatası")
        void purchase_inactiveMerchant_throwsException() {
            merchant.setActive(false);
            when(merchantService.findById(1L)).thenReturn(merchant);

            PurchaseRequest req = PurchaseRequest.builder()
                    .merchantId(1L).customerId(1L)
                    .amount(new BigDecimal("100.00"))
                    .build();

            assertThatThrownBy(() -> transactionService.purchase(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> assertThat(((AppException) e).getCode())
                            .isEqualTo(ErrorCode.MERCHANT_INACTIVE));
        }
    }

    @Nested
    @DisplayName("redeem()")
    class RedeemTests {

        @Test
        @DisplayName("Yeterli bakiyeyle redeem başarılı olmalı")
        void redeem_sufficientBalance_succeeds() {
            when(merchantService.findById(1L)).thenReturn(merchant);
            when(customerService.findById(1L)).thenReturn(customer);
            when(transactionRepository.sumPointsDelta(1L, 1L)).thenReturn(10);
            when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            RedeemRequest req = new RedeemRequest(1L, 1L, 5);
            Transaction result = transactionService.redeem(req);

            assertThat(result.getPointsDelta()).isEqualTo(-5);
            assertThat(result.getType()).isEqualTo(TransactionType.REDEEM);
        }

        @Test
        @DisplayName("Yetersiz bakiyeyle redeem → INSUFFICIENT_POINTS hatası")
        void redeem_insufficientBalance_throws400() {
            when(merchantService.findById(1L)).thenReturn(merchant);
            when(customerService.findById(1L)).thenReturn(customer);
            when(transactionRepository.sumPointsDelta(1L, 1L)).thenReturn(3);

            RedeemRequest req = new RedeemRequest(1L, 1L, 5);

            assertThatThrownBy(() -> transactionService.redeem(req))
                    .isInstanceOf(AppException.class)
                    .satisfies(e -> {
                        AppException ex = (AppException) e;
                        assertThat(ex.getCode()).isEqualTo(ErrorCode.INSUFFICIENT_POINTS);
                        assertThat(ex.getStatus().value()).isEqualTo(400);
                    });
        }

        @Test
        @DisplayName("Bakiye tam eşitken redeem başarılı olmalı (sınır)")
        void redeem_exactBalance_succeeds() {
            when(merchantService.findById(1L)).thenReturn(merchant);
            when(customerService.findById(1L)).thenReturn(customer);
            when(transactionRepository.sumPointsDelta(1L, 1L)).thenReturn(5);
            when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            RedeemRequest req = new RedeemRequest(1L, 1L, 5);
            Transaction result = transactionService.redeem(req);

            assertThat(result.getPointsDelta()).isEqualTo(-5);
        }
    }

    @Nested
    @DisplayName("getBalance()")
    class BalanceTests {

        @Test
        @DisplayName("Bakiye hesabı doğru çalışmalı")
        void getBalance_returnsCorrectValue() {
            when(customerService.findById(1L)).thenReturn(customer);
            when(merchantService.findById(1L)).thenReturn(merchant);
            when(transactionRepository.sumPointsDelta(1L, 1L)).thenReturn(42);

            int balance = transactionService.getBalance(1L, 1L);
            assertThat(balance).isEqualTo(42);
        }
    }
}
