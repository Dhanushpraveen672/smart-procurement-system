package com.procurement.system.controller;

import com.procurement.system.dto.VendorEvaluationRequestDTO;
import com.procurement.system.dto.VendorEvaluationResponseDTO;
import com.procurement.system.service.VendorEvaluationService;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/evaluations")
@RequiredArgsConstructor
@Tag(name = "Vendor Performance Scoring", description = "Endpoints for submitting vendor performance evaluations and auto-flagging review status")
public class VendorEvaluationController {

    private final VendorEvaluationService evaluationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER')")
    @Operation(summary = "Submit Vendor Evaluation", description = "Calculates weighted overall score (Quality 40%, Delivery 35%, Price 25%) and auto-flags underperforming vendors")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Evaluation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid score ranges or payload"),
            @ApiResponse(responseCode = "404", description = "Vendor not found")
    })
    public ResponseEntity<VendorEvaluationResponseDTO> evaluateVendor(@Valid @RequestBody VendorEvaluationRequestDTO requestDTO) {
        VendorEvaluationResponseDTO createdEvaluation = evaluationService.evaluateVendor(requestDTO);
        return new ResponseEntity<>(createdEvaluation, HttpStatus.CREATED);
    }

    @GetMapping("/vendor/{vendorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR')")
    @Operation(summary = "Get evaluations by Vendor ID", description = "Retrieves all performance evaluations for a specific vendor ordered by date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Evaluations retrieved successfully")
    })
    public ResponseEntity<List<VendorEvaluationResponseDTO>> getVendorEvaluations(
            @Parameter(description = "Vendor ID", required = true) @PathVariable Long vendorId) {
        List<VendorEvaluationResponseDTO> evaluations = evaluationService.getVendorEvaluations(vendorId);
        return ResponseEntity.ok(evaluations);
    }
}
