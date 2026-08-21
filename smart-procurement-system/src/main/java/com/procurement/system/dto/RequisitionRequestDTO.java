package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Purchase Requisition creation payload")
public class RequisitionRequestDTO {

    @NotNull(message = "Requester User ID is required")
    @Schema(description = "User ID of the requester", example = "1")
    private Long requestedById;

    @NotBlank(message = "Department name is required")
    @Schema(description = "Department name requesting procurement", example = "IT & Infrastructure")
    private String department;

    @NotNull(message = "Product ID is required")
    @Schema(description = "Product/Item ID to procure", example = "1")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Schema(description = "Quantity required", example = "10")
    private Double quantity;

    @Schema(description = "Date by which item is required", example = "2026-09-01")
    private LocalDate requiredDate;
}
