package com.example.loyalty.service;

import com.example.loyalty.config.AppException;
import com.example.loyalty.config.ErrorCode;
import com.example.loyalty.domain.Customer;
import com.example.loyalty.repo.CustomerRepository;
import com.example.loyalty.web.dto.CreateCustomerRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public Customer create(CreateCustomerRequest req) {
        Customer customer = Customer.builder()
                .fullName(req.fullName())
                .phone(req.phone())
                .build();
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> AppException.notFound(
                        ErrorCode.CUSTOMER_NOT_FOUND,
                        "Customer not found: " + id));
    }
}
