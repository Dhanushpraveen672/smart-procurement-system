package com.procurement.system.service.impl;

import com.procurement.system.dto.ChartDataDTO;
import com.procurement.system.dto.DashboardSummaryDTO;
import com.procurement.system.entity.RequisitionStatus;
import com.procurement.system.entity.Vendor;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.repository.PurchaseOrderRepository;
import com.procurement.system.repository.PurchaseRequisitionRepository;
import com.procurement.system.repository.VendorEvaluationRepository;
import com.procurement.system.repository.VendorRepository;
import com.procurement.system.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final VendorEvaluationRepository evaluationRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseRequisitionRepository requisitionRepository;
    private final VendorRepository vendorRepository;

    @Override
    public ChartDataDTO getTopVendorsByCategory(String category) {
        log.info("Fetching top vendors analytics for category: {}", category);

        List<Object[]> results = evaluationRepository.findTopVendorsByCategory(category);

        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();

        for (Object[] row : results) {
            Vendor vendor = (Vendor) row[0];
            Double avgScore = (Double) row[1];

            labels.add(vendor.getCompanyName());
            values.add(avgScore != null ? BigDecimal.valueOf(avgScore).setScale(2, BigDecimal.ROUND_HALF_UP) : 0.0);
        }

        return ChartDataDTO.builder()
                .title("Top Performing Vendors in Category: " + category)
                .labels(labels)
                .values(values)
                .metadata(Map.of("category", category, "count", labels.size()))
                .build();
    }

    @Override
    public ChartDataDTO getSpendAnalysis(String groupBy) {
        log.info("Fetching spend analysis grouped by: {}", groupBy);

        List<Object[]> queryResults;
        String title;

        if ("vendor".equalsIgnoreCase(groupBy)) {
            queryResults = purchaseOrderRepository.getSpendByVendor();
            title = "Procurement Spend Analysis by Vendor";
        } else if ("month".equalsIgnoreCase(groupBy)) {
            queryResults = purchaseOrderRepository.getSpendByMonth();
            title = "Procurement Spend Analysis by Month";
        } else {
            // Default to department
            queryResults = purchaseOrderRepository.getSpendByDepartment();
            title = "Procurement Spend Analysis by Department";
        }

        List<String> labels = new ArrayList<>();
        List<Number> values = new ArrayList<>();

        for (Object[] row : queryResults) {
            String label = row[0] != null ? row[0].toString() : "Unknown";
            BigDecimal amount = row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO;

            labels.add(label);
            values.add(amount);
        }

        return ChartDataDTO.builder()
                .title(title)
                .labels(labels)
                .values(values)
                .metadata(Map.of("groupBy", groupBy, "dataPoints", labels.size()))
                .build();
    }

    @Override
    public DashboardSummaryDTO getDashboardSummary() {
        log.info("Fetching Executive Dashboard Summary metrics");

        long totalVendors = vendorRepository.count();
        long approvedVendors = vendorRepository.countByStatus(VendorStatus.APPROVED);
        long pendingVendors = vendorRepository.countByStatus(VendorStatus.PENDING);

        long pendingRequisitions = requisitionRepository.countByStatus(RequisitionStatus.SUBMITTED);
        long approvedRequisitions = requisitionRepository.countByStatus(RequisitionStatus.APPROVED);

        long activePOCount = purchaseOrderRepository.countActivePurchaseOrders();
        BigDecimal totalSpend = purchaseOrderRepository.getTotalSpendAmount();

        return DashboardSummaryDTO.builder()
                .totalVendors(totalVendors)
                .approvedVendors(approvedVendors)
                .pendingVendors(pendingVendors)
                .pendingRequisitions(pendingRequisitions)
                .approvedRequisitions(approvedRequisitions)
                .activePurchaseOrders(activePOCount)
                .totalSpendAmount(totalSpend)
                .build();
    }
}
