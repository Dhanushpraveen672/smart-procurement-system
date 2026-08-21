package com.procurement.system.controller;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.RequisitionRequestDTO;
import com.procurement.system.dto.RequisitionResponseDTO;
import com.procurement.system.entity.RequisitionStatus;
import com.procurement.system.service.RequisitionService;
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
@RequestMapping("/api/v1/requisitions")
@RequiredArgsConstructor
@Tag(name = "Purchase Requisition Management", description = "Endpoints for creating, submitting, approving, and rejecting purchase requisitions")
public class RequisitionController {

    private final RequisitionService requisitionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER')")
    @Operation(summary = "Create a purchase requisition", description = "Creates a new requisition in DRAFT status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Requisition created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "404", description = "User or Product not found")
    })
    public ResponseEntity<RequisitionResponseDTO> createRequisition(@Valid @RequestBody RequisitionRequestDTO requestDTO) {
        RequisitionResponseDTO createdRequisition = requisitionService.createRequisition(requestDTO);
        return new ResponseEntity<>(createdRequisition, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER')")
    @Operation(summary = "Submit requisition for approval", description = "Transitions requisition from DRAFT to SUBMITTED status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requisition submitted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid state transition"),
            @ApiResponse(responseCode = "404", description = "Requisition not found")
    })
    public ResponseEntity<RequisitionResponseDTO> submitRequisition(
            @Parameter(description = "Requisition ID", required = true) @PathVariable Long id) {
        RequisitionResponseDTO response = requisitionService.submitRequisition(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'APPROVER')")
    @Operation(summary = "Approve requisition", description = "Approves a SUBMITTED requisition by authorized approver")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requisition approved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid state transition or role"),
            @ApiResponse(responseCode = "404", description = "Requisition or Approver not found")
    })
    public ResponseEntity<RequisitionResponseDTO> approveRequisition(
            @Parameter(description = "Requisition ID", required = true) @PathVariable Long id,
            @Parameter(description = "Approver User ID", required = true) @RequestParam Long approverId) {
        RequisitionResponseDTO response = requisitionService.approveRequisition(id, approverId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'APPROVER')")
    @Operation(summary = "Reject requisition", description = "Rejects a SUBMITTED requisition")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requisition rejected successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid state transition"),
            @ApiResponse(responseCode = "404", description = "Requisition or Approver not found")
    })
    public ResponseEntity<RequisitionResponseDTO> rejectRequisition(
            @Parameter(description = "Requisition ID", required = true) @PathVariable Long id,
            @Parameter(description = "Approver User ID", required = true) @RequestParam Long approverId) {
        RequisitionResponseDTO response = requisitionService.rejectRequisition(id, approverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER')")
    @Operation(summary = "Get requisition by ID", description = "Fetches requisition details by primary key ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requisition found"),
            @ApiResponse(responseCode = "404", description = "Requisition not found")
    })
    public ResponseEntity<RequisitionResponseDTO> getRequisitionById(
            @Parameter(description = "Requisition ID", required = true) @PathVariable Long id) {
        RequisitionResponseDTO response = requisitionService.getRequisitionById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER')")
    @Operation(summary = "List requisitions", description = "Retrieves paginated requisitions filtered by status and/or department")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Requisitions retrieved successfully")
    })
    public ResponseEntity<PagedResponseDTO<RequisitionResponseDTO>> getRequisitions(
            @RequestParam(required = false) RequisitionStatus status,
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponseDTO<RequisitionResponseDTO> response = requisitionService.getRequisitions(status, department, pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }
}
