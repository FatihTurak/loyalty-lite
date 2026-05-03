package com.example.loyalty.config;

import com.example.loyalty.domain.Customer;
import com.example.loyalty.domain.Merchant;
import com.example.loyalty.repo.CustomerRepository;
import com.example.loyalty.repo.MerchantRepository;
import com.example.loyalty.service.TransactionService;
import com.example.loyalty.web.dto.PurchaseRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final MerchantRepository merchantRepository;
    private final CustomerRepository customerRepository;
    private final TransactionService transactionService;

    @Override
    public void run(String... args) {
        if (merchantRepository.count() > 0) {
            log.info("Seed data already exists, skipping.");
            return;
        }

        log.info("Seeding initial data...");

        Merchant demo = merchantRepository.save(
                Merchant.builder().name("Demo Market").build());

        Customer ali = customerRepository.save(
                Customer.builder().fullName("Ali Yılmaz").phone("+905551112233").build());

        customerRepository.save(
                Customer.builder().fullName("Ayşe Kaya").phone("+905554445566").build());

        // Ali → 250₺ alışveriş → 2 puan
        transactionService.purchase(PurchaseRequest.builder()
                .merchantId(demo.getId())
                .customerId(ali.getId())
                .amount(new BigDecimal("250.00"))
                .build());

        log.info("Seed complete: Merchant={}, Customer Ali={}", demo.getId(), ali.getId());
    }
}
