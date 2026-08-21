package com.procurement.system.service.impl;

import com.procurement.system.dto.VendorEvaluationRequestDTO;
import com.procurement.system.dto.VendorEvaluationResponseDTO;
import com.procurement.system.entity.Vendor;
import com.procurement.system.entity.VendorEvaluation;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.exception.ResourceNotFoundException;
import com.procurement.system.repository.VendorEvaluationRepository;
import com.procurement.system.repository.VendorRepository;
import com.procurement.system.service.VendorEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VendorEvaluationServiceImpl implements VendorEvaluationService {

    private static final double LOW_SCORE_THRESHOLD = 3.0;

    private final VendorEvaluationRepository evaluationRepository;
    private final VendorRepository vendorRepository;

    @Override
    public VendorEvaluationResponseDTO evaluateVendor(VendorEvaluationRequestDTO requestDTO) {
        log.info("Evaluating Vendor ID: {} (Quality: {}, Delivery: {}, Price: {})",
                requestDTO.getVendorId(), requestDTO.getQualityScore(), requestDTO.getDeliveryScore(), requestDTO.getPriceScore());

        Vendor vendor = vendorRepository.findById(requestDTO.getVendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", "id", requestDTO.getVendorId()));

        // Calculate weighted overall score: Quality 40%, Delivery 35%, Price 25%
        double overallScoreRaw = (requestDTO.getQualityScore() * 0.40)
                + (requestDTO.getDeliveryScore() * 0.35)
                + (requestDTO.getPriceScore() * 0.25);

        double overallScore = BigDecimal.valueOf(overallScoreRaw)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        VendorEvaluation evaluation = VendorEvaluation.builder()
                .vendor(vendor)
                .qualityScore(requestDTO.getQualityScore())
                .deliveryScore(requestDTO.getDeliveryScore())
                .priceScore(requestDTO.getPriceScore())
                .overallScore(overallScore)
                .evaluationDate(LocalDate.now())
                .remarks(requestDTO.getRemarks())
                .build();

        VendorEvaluation savedEvaluation = evaluationRepository.save(evaluation);

        // Check last 3 consecutive evaluations for auto-flagging
        List<VendorEvaluation> recentEvaluations = evaluationRepository.findTop3ByVendorIdOrderByEvaluationDateDesc(vendor.getId());
        boolean underReviewFlag = false;

        if (recentEvaluations.size() >= 3) {
            boolean allLowScores = recentEvaluations.stream()
                    .allMatch(eval -> eval.getOverallScore() < LOW_SCORE_THRESHOLD);

            if (allLowScores) {
                underReviewFlag = true;
                log.warn("[SMART ALERT] Vendor ID: {} ({}) auto-flagged for review! Overall score has fallen below {} across 3 consecutive evaluations.",
                        vendor.getId(), vendor.getCompanyName(), LOW_SCORE_THRESHOLD);

                if (vendor.getStatus() == VendorStatus.APPROVED) {
                    vendor.setStatus(VendorStatus.PENDING);
                }
            }
        }

        // Update vendor rating average score
        List<VendorEvaluation> allEvaluations = evaluationRepository.findByVendorId(vendor.getId());
        double avgRating = allEvaluations.stream()
                .mapToDouble(VendorEvaluation::getOverallScore)
                .average()
                .orElse(overallScore);

        vendor.setRating(BigDecimal.valueOf(avgRating).setScale(2, RoundingMode.HALF_UP).doubleValue());
        vendorRepository.save(vendor);

        return mapToResponseDTO(savedEvaluation, underReviewFlag);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendorEvaluationResponseDTO> getVendorEvaluations(Long vendorId) {
        log.info("Fetching evaluations for Vendor ID: {}", vendorId);
        List<VendorEvaluation> evaluations = evaluationRepository.findByVendorIdOrderByEvaluationDateDesc(vendorId);
        return evaluations.stream()
                .map(eval -> mapToResponseDTO(eval, false))
                .collect(Collectors.toList());
    }

    private VendorEvaluationResponseDTO mapToResponseDTO(VendorEvaluation evaluation, boolean underReviewFlag) {
        return VendorEvaluationResponseDTO.builder()
                .id(evaluation.getId())
                .vendorId(evaluation.getVendor() != null ? evaluation.getVendor().getId() : null)
                .vendorName(evaluation.getVendor() != null ? evaluation.getVendor().getCompanyName() : null)
                .qualityScore(evaluation.getQualityScore())
                .deliveryScore(evaluation.getDeliveryScore())
                .priceScore(evaluation.getPriceScore())
                .overallScore(evaluation.getOverallScore())
                .evaluationDate(evaluation.getEvaluationDate())
                .remarks(evaluation.getRemarks())
                .underReviewFlag(underReviewFlag)
                .build();
    }
}
