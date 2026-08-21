package com.procurement.system.controller;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.PurchaseOrderRequestDTO;
import com.procurement.system.dto.PurchaseOrderResponseDTO;
import com.procurement.system.entity.POStatus;
import com.procurement.system.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/purchase-orders")
@RequiredArgsConstructor
@Tag(name = "Purchase Order Management", description = "Endpoints for generating POs from approved requisitions, dispatching to vendors, and tracking PO lifecycle status")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER')")
    @Operation(summary = "Generate a Purchase Order", description = "Generates a PO from an APPROVED requisition with auto-generated PO number and total amount calculation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Purchase Order created successfully"),
            @ApiResponse(responseCode = "400", description = "Requisition is not APPROVED or Vendor is not APPROVED"),
            @ApiResponse(responseCode = "404", description = "Requisition, Vendor, or Product not found")
    })
    public ResponseEntity<PurchaseOrderResponseDTO> generatePurchaseOrder(@Valid @RequestBody PurchaseOrderRequestDTO requestDTO) {
        PurchaseOrderResponseDTO createdPO = purchaseOrderService.generatePurchaseOrder(requestDTO);
        return new ResponseEntity<>(createdPO, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER')")
    @Operation(summary = "Send Purchase Order to Vendor", description = "Transitions PO status from CREATED to SENT and sends notification email to vendor")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Purchase Order sent successfully"),
            @ApiResponse(responseCode = "400", description = "PO status is not CREATED"),
            @ApiResponse(responseCode = "404", description = "Purchase Order not found")
    })
    public ResponseEntity<PurchaseOrderResponseDTO> sendPurchaseOrder(
            @Parameter(description = "Purchase Order ID", required = true) @PathVariable Long id) {
        PurchaseOrderResponseDTO response = purchaseOrderService.sendPurchaseOrder(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER')")
    @Operation(summary = "Update PO lifecycle status", description = "Updates PO status following sequential workflow rules (ACKNOWLEDGED -> DELIVERED -> CLOSED)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PO status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status transition rule"),
            @ApiResponse(responseCode = "404", description = "Purchase Order not found")
    })
    public ResponseEntity<PurchaseOrderResponseDTO> updatePOStatus(
            @Parameter(description = "Purchase Order ID", required = true) @PathVariable Long id,
            @Parameter(description = "New PO Status (ACKNOWLEDGED, DELIVERED, CLOSED)", required = true) @RequestParam POStatus newStatus) {
        PurchaseOrderResponseDTO response = purchaseOrderService.updatePOStatus(id, newStatus);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR')")
    @Operation(summary = "Get Purchase Order by ID", description = "Retrieves PO details including line items and total amount")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PO found"),
            @ApiResponse(responseCode = "404", description = "Purchase Order not found")
    })
    public ResponseEntity<PurchaseOrderResponseDTO> getPurchaseOrderById(
            @Parameter(description = "Purchase Order ID", required = true) @PathVariable Long id) {
        PurchaseOrderResponseDTO response = purchaseOrderService.getPurchaseOrderById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/number/{poNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR')")
    @Operation(summary = "Get Purchase Order by PO Number", description = "Retrieves PO details by formatted PO Number (e.g. PO-2026-0001)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PO found"),
            @ApiResponse(responseCode = "404", description = "Purchase Order not found")
    })
    public ResponseEntity<PurchaseOrderResponseDTO> getPurchaseOrderByPoNumber(
            @Parameter(description = "PO Number string", required = true) @PathVariable String poNumber) {
        PurchaseOrderResponseDTO response = purchaseOrderService.getPurchaseOrderByPoNumber(poNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR')")
    @Operation(summary = "List Purchase Orders", description = "Retrieves paginated Purchase Orders with optional status and vendor filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Purchase Orders retrieved successfully")
    })
    public ResponseEntity<PagedResponseDTO<PurchaseOrderResponseDTO>> getAllPurchaseOrders(
            @RequestParam(required = false) POStatus status,
            @RequestParam(required = false) Long vendorId,
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponseDTO<PurchaseOrderResponseDTO> response = purchaseOrderService.getAllPurchaseOrders(status, vendorId, pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }
}
