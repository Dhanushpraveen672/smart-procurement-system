package com.procurement.system.repository;

import com.procurement.system.entity.POStatus;
import com.procurement.system.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    Optional<PurchaseOrder> findByPoNumber(String poNumber);

    List<PurchaseOrder> findByVendorId(Long vendorId);

    List<PurchaseOrder> findByStatus(POStatus status);

    List<PurchaseOrder> findByRequisitionId(Long requisitionId);

    Page<PurchaseOrder> findByStatus(POStatus status, Pageable pageable);

    Page<PurchaseOrder> findByVendorId(Long vendorId, Pageable pageable);

    @Query("SELECT pr.department, SUM(po.totalAmount) FROM PurchaseOrder po JOIN po.requisition pr GROUP BY pr.department")
    List<Object[]> getSpendByDepartment();

    @Query("SELECT v.companyName, SUM(po.totalAmount) FROM PurchaseOrder po JOIN po.vendor v GROUP BY v.companyName")
    List<Object[]> getSpendByVendor();

    @Query("SELECT FUNCTION('MONTHNAME', po.createdAt), SUM(po.totalAmount) FROM PurchaseOrder po GROUP BY FUNCTION('MONTHNAME', po.createdAt)")
    List<Object[]> getSpendByMonth();

    @Query("SELECT COALESCE(SUM(po.totalAmount), 0) FROM PurchaseOrder po")
    BigDecimal getTotalSpendAmount();

    @Query("SELECT COUNT(po) FROM PurchaseOrder po WHERE po.status IN (com.procurement.system.entity.POStatus.CREATED, com.procurement.system.entity.POStatus.SENT, com.procurement.system.entity.POStatus.ACKNOWLEDGED)")
    long countActivePurchaseOrders();
}
