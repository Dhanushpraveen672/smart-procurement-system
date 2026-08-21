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
@Schema(description = "Purchase Order line item response payload")
public class PurchaseOrderItemResponseDTO {

    @Schema(description = "Line item ID", example = "1")
    private Long id;

    @Schema(description = "Product ID", example = "1")
    private Long productId;

    @Schema(description = "Product Name", example = "Dell Latitude Laptop")
    private String productName;

    @Schema(description = "Quantity ordered", example = "10.0")
    private Double quantity;

    @Schema(description = "Unit price amount", example = "1200.00")
    private BigDecimal unitPrice;

    @Schema(description = "Calculated total line item price", example = "12000.00")
    private BigDecimal totalPrice;
}
