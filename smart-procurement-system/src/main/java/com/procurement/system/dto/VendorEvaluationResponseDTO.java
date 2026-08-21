package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vendor Evaluation result payload")
public class VendorEvaluationResponseDTO {

    @Schema(description = "Evaluation record ID", example = "1")
    private Long id;

    @Schema(description = "Vendor ID", example = "1")
    private Long vendorId;

    @Schema(description = "Vendor Company Name", example = "Acme Global Tech")
    private String vendorName;

    @Schema(description = "Quality rating score", example = "4.5")
    private Double qualityScore;

    @Schema(description = "Delivery score", example = "4.0")
    private Double deliveryScore;

    @Schema(description = "Price score", example = "4.2")
    private Double priceScore;

    @Schema(description = "Weighted calculated overall score (Quality 40%, Delivery 35%, Price 25%)", example = "4.25")
    private Double overallScore;

    @Schema(description = "Evaluation date", example = "2026-08-21")
    private LocalDate evaluationDate;

    @Schema(description = "Evaluation remarks", example = "Consistently high quality deliverables")
    private String remarks;

    @Schema(description = "Flag indicating if vendor has been auto-flagged for review due to consecutive low scores", example = "false")
    private Boolean underReviewFlag;
}
