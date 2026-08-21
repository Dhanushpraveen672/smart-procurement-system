package com.procurement.system.controller;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.VendorRequestDTO;
import com.procurement.system.dto.VendorResponseDTO;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.service.VendorService;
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
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor Management", description = "Endpoints for vendor onboarding, profile management, status approval, and scoring")
public class VendorController {

    private final VendorService vendorService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'VENDOR')")
    @Operation(summary = "Register a new vendor", description = "Creates a new vendor profile with default PENDING status after validating GST format and checking for duplicates")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vendor registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload or GST format"),
            @ApiResponse(responseCode = "409", description = "Vendor with duplicate GST number or email already exists"),
            @ApiResponse(responseCode = "422", description = "Validation error on required fields")
    })
    public ResponseEntity<VendorResponseDTO> registerVendor(@Valid @RequestBody VendorRequestDTO requestDTO) {
        VendorResponseDTO createdVendor = vendorService.registerVendor(requestDTO);
        return new ResponseEntity<>(createdVendor, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR')")
    @Operation(summary = "Get all vendors with pagination & filters", description = "Retrieves paginated vendor list with optional filtering by status and business category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor list retrieved successfully")
    })
    public ResponseEntity<PagedResponseDTO<VendorResponseDTO>> getAllVendors(
            @Parameter(description = "Filter by vendor status (PENDING, APPROVED, REJECTED, BLACKLISTED)")
            @RequestParam(required = false) VendorStatus status,
            @Parameter(description = "Filter by business category")
            @RequestParam(required = false) String category,
            @Parameter(description = "Zero-indexed page number (default: 0)")
            @RequestParam(defaultValue = "0") int pageNo,
            @Parameter(description = "Page size (default: 10)")
            @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "Field name to sort by (default: id)")
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction: asc or desc (default: asc)")
            @RequestParam(defaultValue = "asc") String sortDir) {
        PagedResponseDTO<VendorResponseDTO> response = vendorService.getAllVendors(status, category, pageNo, pageSize, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR')")
    @Operation(summary = "Get vendor by ID", description = "Retrieves specific vendor profile details by primary key ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor profile found"),
            @ApiResponse(responseCode = "404", description = "Vendor not found with given ID")
    })
    public ResponseEntity<VendorResponseDTO> getVendorById(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long id) {
        VendorResponseDTO vendor = vendorService.getVendorById(id);
        return ResponseEntity.ok(vendor);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'VENDOR')")
    @Operation(summary = "Update vendor details", description = "Updates vendor contact, address, or GST details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Vendor not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with existing GST number or email")
    })
    public ResponseEntity<VendorResponseDTO> updateVendor(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long id,
            @Valid @RequestBody VendorRequestDTO requestDTO) {
        VendorResponseDTO updatedVendor = vendorService.updateVendor(id, requestDTO);
        return ResponseEntity.ok(updatedVendor);
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve vendor", description = "Changes vendor status to APPROVED")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor approved successfully"),
            @ApiResponse(responseCode = "404", description = "Vendor not found")
    })
    public ResponseEntity<VendorResponseDTO> approveVendor(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long id) {
        VendorResponseDTO response = vendorService.approveVendor(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject vendor", description = "Changes vendor status to REJECTED")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor rejected successfully"),
            @ApiResponse(responseCode = "404", description = "Vendor not found")
    })
    public ResponseEntity<VendorResponseDTO> rejectVendor(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long id) {
        VendorResponseDTO response = vendorService.rejectVendor(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Blacklist vendor", description = "Changes vendor status to BLACKLISTED")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vendor blacklisted successfully"),
            @ApiResponse(responseCode = "404", description = "Vendor not found")
    })
    public ResponseEntity<VendorResponseDTO> blacklistVendor(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long id) {
        VendorResponseDTO response = vendorService.blacklistVendor(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete vendor", description = "Permanently deletes a vendor record by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vendor deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Vendor not found")
    })
    public ResponseEntity<Void> deleteVendor(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long id) {
        vendorService.deleteVendor(id);
        return ResponseEntity.noContent().build();
    }
}
