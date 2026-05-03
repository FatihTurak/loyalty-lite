package com.example.loyalty.web;

import com.example.loyalty.config.AppException;
import com.example.loyalty.config.ErrorCode;
import com.example.loyalty.domain.Merchant;
import com.example.loyalty.service.MerchantService;
import com.example.loyalty.web.controller.MerchantController;
import com.example.loyalty.web.dto.CreateMerchantRequest;
import com.example.loyalty.web.dto.MerchantStatusRequest;
import com.example.loyalty.web.mapper.LoyaltyMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MerchantController.class)
class MerchantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MerchantService merchantService;

    @MockBean
    private LoyaltyMapper mapper;

    private Merchant sampleMerchant() {
        return Merchant.builder()
                .id(1L)
                .name("Test Market")
                .active(true)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("POST /api/merchants → 201 Created")
    void createMerchant_returns201() throws Exception {
        Merchant m = sampleMerchant();
        when(merchantService.create(any())).thenReturn(m);
        when(mapper.toMerchantResponse(m)).thenCallRealMethod();

        // Use real mapper for response conversion
        LoyaltyMapper realMapper = new LoyaltyMapper();
        when(mapper.toMerchantResponse(m)).thenReturn(realMapper.toMerchantResponse(m));

        mockMvc.perform(post("/api/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateMerchantRequest("Test Market"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Market"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("POST /api/merchants with blank name → 400 Validation Error")
    void createMerchant_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/merchants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("GET /api/merchants/{id} → 200 OK")
    void getMerchant_exists_returns200() throws Exception {
        Merchant m = sampleMerchant();
        when(merchantService.findById(1L)).thenReturn(m);
        LoyaltyMapper realMapper = new LoyaltyMapper();
        when(mapper.toMerchantResponse(m)).thenReturn(realMapper.toMerchantResponse(m));

        mockMvc.perform(get("/api/merchants/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("GET /api/merchants/{id} not found → 404 MERCHANT_NOT_FOUND")
    void getMerchant_notFound_returns404() throws Exception {
        when(merchantService.findById(99L))
                .thenThrow(AppException.notFound(ErrorCode.MERCHANT_NOT_FOUND, "Not found"));

        mockMvc.perform(get("/api/merchants/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("MERCHANT_NOT_FOUND"));
    }

    @Test
    @DisplayName("PATCH /api/merchants/{id}/status → 200 OK")
    void updateStatus_returns200() throws Exception {
        Merchant m = sampleMerchant();
        m.setActive(false);
        when(merchantService.updateStatus(eq(1L), any())).thenReturn(m);
        LoyaltyMapper realMapper = new LoyaltyMapper();
        when(mapper.toMerchantResponse(m)).thenReturn(realMapper.toMerchantResponse(m));

        mockMvc.perform(patch("/api/merchants/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MerchantStatusRequest(false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
