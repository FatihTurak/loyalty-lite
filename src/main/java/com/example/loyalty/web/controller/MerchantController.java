package com.example.loyalty.web.controller;

import com.example.loyalty.service.MerchantService;
import com.example.loyalty.web.dto.CreateMerchantRequest;
import com.example.loyalty.web.dto.MerchantResponse;
import com.example.loyalty.web.dto.MerchantStatusRequest;
import com.example.loyalty.web.mapper.LoyaltyMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
@Tag(name = "Merchants", description = "Merchant yönetimi")
public class MerchantController {

    private final MerchantService merchantService;
    private final LoyaltyMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Yeni merchant oluştur")
    public MerchantResponse create(@Valid @RequestBody CreateMerchantRequest req) {
        return mapper.toMerchantResponse(merchantService.create(req));
    }

    @GetMapping
    @Operation(summary = "Tüm merchant'ları listele")
    public List<MerchantResponse> list() {
        return merchantService.findAll().stream()
                .map(mapper::toMerchantResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "ID ile merchant getir")
    public MerchantResponse getById(@PathVariable Long id) {
        return mapper.toMerchantResponse(merchantService.findById(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Merchant aktiflik durumunu güncelle")
    public MerchantResponse updateStatus(@PathVariable Long id,
                                          @Valid @RequestBody MerchantStatusRequest req) {
        return mapper.toMerchantResponse(merchantService.updateStatus(id, req));
    }
}
