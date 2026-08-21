package com.procurement.system.dto;

import com.procurement.system.entity.RequisitionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Purchase Requisition details response payload")
public class RequisitionResponseDTO {

    @Schema(description = "Requisition ID", example = "1")
    private Long id;

    @Schema(description = "Requester User ID", example = "1")
    private Long requestedById;

    @Schema(description = "Requester User Name", example = "Alice Requester")
    private String requestedByName;

    @Schema(description = "Department name", example = "IT & Infrastructure")
    private String department;

    @Schema(description = "Product/Item ID", example = "1")
    private Long productId;

    @Schema(description = "Product Name", example = "Dell Latitude Laptop")
    private String productName;

    @Schema(description = "Quantity requested", example = "10.0")
    private Double quantity;

    @Schema(description = "Required by date", example = "2026-09-01")
    private LocalDate requiredDate;

    @Schema(description = "Requisition status", example = "DRAFT")
    private RequisitionStatus status;

    @Schema(description = "Approver User ID", example = "2")
    private Long approverId;

    @Schema(description = "Approver User Name", example = "Bob Approver")
    private String approverName;

    @Schema(description = "Creation date")
    private LocalDateTime createdDate;
}
