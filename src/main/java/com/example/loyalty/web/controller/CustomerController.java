package com.example.loyalty.web.controller;

import com.example.loyalty.service.CustomerService;
import com.example.loyalty.web.dto.CreateCustomerRequest;
import com.example.loyalty.web.dto.CustomerResponse;
import com.example.loyalty.web.mapper.LoyaltyMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Müşteri yönetimi")
public class CustomerController {

    private final CustomerService customerService;
    private final LoyaltyMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Yeni müşteri oluştur")
    public CustomerResponse create(@Valid @RequestBody CreateCustomerRequest req) {
        return mapper.toCustomerResponse(customerService.create(req));
    }

    @GetMapping("/{id}")
    @Operation(summary = "ID ile müşteri getir")
    public CustomerResponse getById(@PathVariable Long id) {
        return mapper.toCustomerResponse(customerService.findById(id));
    }
}
