package com.procurement.system.repository;

import com.procurement.system.entity.VendorEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VendorEvaluationRepository extends JpaRepository<VendorEvaluation, Long> {

    List<VendorEvaluation> findByVendorId(Long vendorId);

    List<VendorEvaluation> findByOverallScoreGreaterThanEqual(Double score);

    List<VendorEvaluation> findByVendorIdOrderByEvaluationDateDesc(Long vendorId);

    List<VendorEvaluation> findTop3ByVendorIdOrderByEvaluationDateDesc(Long vendorId);

    @Query("SELECT e.vendor, AVG(e.overallScore) FROM VendorEvaluation e WHERE e.vendor.category = :category GROUP BY e.vendor ORDER BY AVG(e.overallScore) DESC")
    List<Object[]> findTopVendorsByCategory(@Param("category") String category);
}
