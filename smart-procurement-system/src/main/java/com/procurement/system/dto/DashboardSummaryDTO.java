package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Executive Dashboard summary metrics widget payload")
public class DashboardSummaryDTO {

    @Schema(description = "Total vendors registered", example = "25")
    private long totalVendors;

    @Schema(description = "Number of approved vendors", example = "18")
    private long approvedVendors;

    @Schema(description = "Number of pending vendor registrations", example = "5")
    private long pendingVendors;

    @Schema(description = "Number of pending requisitions awaiting approval", example = "4")
    private long pendingRequisitions;

    @Schema(description = "Number of approved requisitions awaiting PO generation", example = "2")
    private long approvedRequisitions;

    @Schema(description = "Number of active purchase orders", example = "12")
    private long activePurchaseOrders;

    @Schema(description = "Total expenditure amount across all purchase orders", example = "125000.00")
    private BigDecimal totalSpendAmount;
}
