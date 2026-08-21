package com.procurement.system.controller;

import com.procurement.system.dto.ChartDataDTO;
import com.procurement.system.dto.DashboardSummaryDTO;
import com.procurement.system.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Procurement Analytics", description = "Endpoints for spend analysis, top vendors by category, and executive dashboard metrics formatted for UI charts")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/top-vendors")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER')")
    @Operation(summary = "Top performing vendors by category", description = "Returns chart data structure (labels[], values[]) containing top vendors sorted by average score")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Top vendors analytics retrieved successfully")
    })
    public ResponseEntity<ChartDataDTO> getTopVendorsByCategory(
            @Parameter(description = "Business Category", required = true) @RequestParam String category) {
        ChartDataDTO chartData = analyticsService.getTopVendorsByCategory(category);
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/spend-analysis")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER')")
    @Operation(summary = "Procurement Spend Analysis", description = "Returns aggregated spend data grouped by department, vendor, or month formatted for chart libraries")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Spend analysis retrieved successfully")
    })
    public ResponseEntity<ChartDataDTO> getSpendAnalysis(
            @Parameter(description = "Grouping criteria: department, vendor, or month (default: department)")
            @RequestParam(defaultValue = "department") String groupBy) {
        ChartDataDTO chartData = analyticsService.getSpendAnalysis(groupBy);
        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/dashboard-summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER')")
    @Operation(summary = "Executive Dashboard Metrics", description = "Returns key performance counters for vendor statuses, pending requisitions, active POs, and total spend")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard summary metrics retrieved successfully")
    })
    public ResponseEntity<DashboardSummaryDTO> getDashboardSummary() {
        DashboardSummaryDTO summary = analyticsService.getDashboardSummary();
        return ResponseEntity.ok(summary);
    }
}
