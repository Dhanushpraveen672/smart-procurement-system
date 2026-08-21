package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Purchase Order creation request payload")
public class PurchaseOrderRequestDTO {

    @NotNull(message = "Vendor ID is required")
    @Schema(description = "Vendor ID", example = "1")
    private Long vendorId;

    @NotNull(message = "Requisition ID is required")
    @Schema(description = "Approved Purchase Requisition ID", example = "1")
    private Long requisitionId;

    @NotEmpty(message = "Purchase Order must contain at least one item")
    @Valid
    @Schema(description = "List of line items")
    private List<PurchaseOrderItemRequestDTO> items;

    @Schema(description = "Expected delivery date", example = "2026-09-15")
    private LocalDate deliveryDate;

    @Schema(description = "Payment terms (e.g. Net 30)", example = "Net 30 Days")
    private String paymentTerms;
}
