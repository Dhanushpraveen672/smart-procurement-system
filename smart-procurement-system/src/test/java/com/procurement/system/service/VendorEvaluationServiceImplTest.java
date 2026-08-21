package com.procurement.system.service;

import com.procurement.system.dto.VendorEvaluationRequestDTO;
import com.procurement.system.dto.VendorEvaluationResponseDTO;
import com.procurement.system.entity.Vendor;
import com.procurement.system.entity.VendorEvaluation;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.repository.VendorEvaluationRepository;
import com.procurement.system.repository.VendorRepository;
import com.procurement.system.service.impl.VendorEvaluationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendorEvaluationServiceImplTest {

    @Mock
    private VendorEvaluationRepository evaluationRepository;

    @Mock
    private VendorRepository vendorRepository;

    @InjectMocks
    private VendorEvaluationServiceImpl evaluationService;

    private Vendor sampleVendor;
    private VendorEvaluationRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        sampleVendor = Vendor.builder()
                .id(1L)
                .companyName("Apex Supplies Ltd")
                .gstNumber("22AAAAA0000A1Z5")
                .category("Office Supplies")
                .status(VendorStatus.APPROVED)
                .rating(4.0)
                .registeredDate(LocalDate.now())
                .build();

        requestDTO = VendorEvaluationRequestDTO.builder()
                .vendorId(1L)
                .qualityScore(4.0) // 40% = 1.6
                .deliveryScore(3.0) // 35% = 1.05
                .priceScore(4.0)    // 25% = 1.00
                .remarks("Good overall performance")
                .build();
    }

    @Test
    @DisplayName("Should correctly calculate weighted overall score (Quality 40%, Delivery 35%, Price 25%)")
    void evaluateVendor_CalculatesWeightedScore() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        when(evaluationRepository.save(any(VendorEvaluation.class))).thenAnswer(invocation -> {
            VendorEvaluation eval = invocation.getArgument(0);
            eval.setId(100L);
            return eval;
        });
        when(evaluationRepository.findTop3ByVendorIdOrderByEvaluationDateDesc(1L)).thenReturn(List.of());
        when(evaluationRepository.findByVendorId(1L)).thenReturn(List.of());

        VendorEvaluationResponseDTO response = evaluationService.evaluateVendor(requestDTO);

        assertNotNull(response);
        // Expected: (4.0 * 0.40) + (3.0 * 0.35) + (4.0 * 0.25) = 1.60 + 1.05 + 1.00 = 3.65
        assertEquals(3.65, response.getOverallScore());
        assertFalse(response.getUnderReviewFlag());
        verify(evaluationRepository, times(1)).save(any(VendorEvaluation.class));
    }

    @Test
    @DisplayName("Should auto-flag vendor for review when 3 consecutive evaluations fall below 3.0 threshold")
    void evaluateVendor_AutoFlags_UnderperformingVendor_After3LowScores() {
        VendorEvaluation lowEval1 = VendorEvaluation.builder().overallScore(2.5).build();
        VendorEvaluation lowEval2 = VendorEvaluation.builder().overallScore(2.0).build();
        VendorEvaluation lowEval3 = VendorEvaluation.builder().overallScore(2.8).build();

        requestDTO.setQualityScore(2.0);
        requestDTO.setDeliveryScore(2.0);
        requestDTO.setPriceScore(2.0);

        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        when(evaluationRepository.save(any(VendorEvaluation.class))).thenAnswer(invocation -> {
            VendorEvaluation eval = invocation.getArgument(0);
            eval.setId(101L);
            return eval;
        });

        // Mock 3 consecutive low score evaluations
        when(evaluationRepository.findTop3ByVendorIdOrderByEvaluationDateDesc(1L))
                .thenReturn(List.of(lowEval1, lowEval2, lowEval3));
        when(evaluationRepository.findByVendorId(1L)).thenReturn(List.of(lowEval1, lowEval2, lowEval3));

        VendorEvaluationResponseDTO response = evaluationService.evaluateVendor(requestDTO);

        assertNotNull(response);
        assertTrue(response.getUnderReviewFlag(), "Vendor should be auto-flagged under review");
        assertEquals(VendorStatus.PENDING, sampleVendor.getStatus(), "Vendor status should change to PENDING for review");
        verify(vendorRepository, times(1)).save(sampleVendor);
    }
}
