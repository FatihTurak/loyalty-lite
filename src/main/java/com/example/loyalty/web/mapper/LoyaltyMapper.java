package com.example.loyalty.web.mapper;

import com.example.loyalty.domain.Customer;
import com.example.loyalty.domain.Merchant;
import com.example.loyalty.domain.Transaction;
import com.example.loyalty.web.dto.CustomerResponse;
import com.example.loyalty.web.dto.MerchantResponse;
import com.example.loyalty.web.dto.TransactionResponse;
import org.springframework.stereotype.Component;

@Component
public class LoyaltyMapper {

    public MerchantResponse toMerchantResponse(Merchant m) {
        return new MerchantResponse(m.getId(), m.getName(), m.isActive(), m.getCreatedAt());
    }

    public CustomerResponse toCustomerResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getFullName(), c.getPhone(), c.getCreatedAt());
    }

    public TransactionResponse toTransactionResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getMerchant().getId(),
                t.getCustomer().getId(),
                t.getAmount(),
                t.getType(),
                t.getPointsDelta(),
                t.getCreatedAt()
        );
    }
}
