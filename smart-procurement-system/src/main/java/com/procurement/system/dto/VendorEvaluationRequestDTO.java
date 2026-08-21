package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vendor Evaluation score input payload")
public class VendorEvaluationRequestDTO {

    @NotNull(message = "Vendor ID is required")
    @Schema(description = "Vendor ID to evaluate", example = "1")
    private Long vendorId;

    @NotNull(message = "Quality score is required")
    @DecimalMin(value = "0.0", message = "Quality score must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Quality score cannot exceed 5.0")
    @Schema(description = "Quality rating score (0.0 to 5.0)", example = "4.5")
    private Double qualityScore;

    @NotNull(message = "Delivery score is required")
    @DecimalMin(value = "0.0", message = "Delivery score must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Delivery score cannot exceed 5.0")
    @Schema(description = "Delivery timeliness score (0.0 to 5.0)", example = "4.0")
    private Double deliveryScore;

    @NotNull(message = "Price score is required")
    @DecimalMin(value = "0.0", message = "Price score must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Price score cannot exceed 5.0")
    @Schema(description = "Price competitiveness score (0.0 to 5.0)", example = "4.2")
    private Double priceScore;

    @Schema(description = "Evaluation remarks / auditor comments", example = "Consistently high quality deliverables, minor delay on delivery.")
    private String remarks;
}
