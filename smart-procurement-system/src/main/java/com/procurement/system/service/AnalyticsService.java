package com.procurement.system.service;

import com.procurement.system.dto.ChartDataDTO;
import com.procurement.system.dto.DashboardSummaryDTO;

public interface AnalyticsService {

    ChartDataDTO getTopVendorsByCategory(String category);

    ChartDataDTO getSpendAnalysis(String groupBy);

    DashboardSummaryDTO getDashboardSummary();
}
