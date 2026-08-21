package com.procurement.system.dto;

import com.procurement.system.entity.POStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Purchase Order details response payload")
public class PurchaseOrderResponseDTO {

    @Schema(description = "Purchase Order ID", example = "1")
    private Long id;

    @Schema(description = "Auto-generated PO Number", example = "PO-2026-0001")
    private String poNumber;

    @Schema(description = "Vendor ID", example = "1")
    private Long vendorId;

    @Schema(description = "Vendor Company Name", example = "Acme Global Tech")
    private String vendorName;

    @Schema(description = "Associated Requisition ID", example = "1")
    private Long requisitionId;

    @Schema(description = "List of PO line items")
    private List<PurchaseOrderItemResponseDTO> items;

    @Schema(description = "Calculated total amount", example = "12000.00")
    private BigDecimal totalAmount;

    @Schema(description = "Purchase Order status", example = "CREATED")
    private POStatus status;

    @Schema(description = "Expected delivery date", example = "2026-09-15")
    private LocalDate deliveryDate;

    @Schema(description = "Payment terms", example = "Net 30 Days")
    private String paymentTerms;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last updated timestamp")
    private LocalDateTime updatedAt;
}
