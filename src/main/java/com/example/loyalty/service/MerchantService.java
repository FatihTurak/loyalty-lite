package com.example.loyalty.service;

import com.example.loyalty.config.AppException;
import com.example.loyalty.config.ErrorCode;
import com.example.loyalty.domain.Merchant;
import com.example.loyalty.repo.MerchantRepository;
import com.example.loyalty.web.dto.CreateMerchantRequest;
import com.example.loyalty.web.dto.MerchantStatusRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;

    @Transactional
    public Merchant create(CreateMerchantRequest req) {
        Merchant merchant = Merchant.builder()
                .name(req.name())
                .build();
        return merchantRepository.save(merchant);
    }

    @Transactional(readOnly = true)
    public List<Merchant> findAll() {
        return merchantRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Merchant findById(Long id) {
        return merchantRepository.findById(id)
                .orElseThrow(() -> AppException.notFound(
                        ErrorCode.MERCHANT_NOT_FOUND,
                        "Merchant not found: " + id));
    }

    @Transactional
    public Merchant updateStatus(Long id, MerchantStatusRequest req) {
        Merchant merchant = findById(id);
        merchant.setActive(req.isActive());
        return merchantRepository.save(merchant);
    }
}
