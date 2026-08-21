package com.procurement.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.procurement.system.dto.VendorRequestDTO;
import com.procurement.system.dto.VendorResponseDTO;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.security.CustomUserDetailsService;
import com.procurement.system.security.JwtTokenProvider;
import com.procurement.system.service.VendorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class VendorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VendorService vendorService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/v1/vendors - Success")
    void registerVendor_Success() throws Exception {
        VendorRequestDTO requestDTO = VendorRequestDTO.builder()
                .companyName("Acme Global Tech")
                .gstNumber("22AAAAA0000A1Z5")
                .category("IT Services")
                .contactPerson("Alice Smith")
                .email("alice@acmeglobal.com")
                .phone("+919876543210")
                .address("Bangalore")
                .build();

        VendorResponseDTO responseDTO = VendorResponseDTO.builder()
                .id(1L)
                .companyName("Acme Global Tech")
                .gstNumber("22AAAAA0000A1Z5")
                .status(VendorStatus.PENDING)
                .build();

        when(vendorService.registerVendor(any(VendorRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/vendors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PATCH /api/v1/vendors/{id}/approve - Success")
    void approveVendor_Success() throws Exception {
        VendorResponseDTO responseDTO = VendorResponseDTO.builder()
                .id(1L)
                .companyName("Acme Global Tech")
                .status(VendorStatus.APPROVED)
                .build();

        when(vendorService.approveVendor(eq(1L))).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/v1/vendors/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
