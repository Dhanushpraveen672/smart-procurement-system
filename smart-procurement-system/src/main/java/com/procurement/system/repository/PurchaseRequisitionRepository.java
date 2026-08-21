package com.procurement.system.repository;

import com.procurement.system.entity.PurchaseRequisition;
import com.procurement.system.entity.RequisitionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition, Long> {

    List<PurchaseRequisition> findByStatus(RequisitionStatus status);

    List<PurchaseRequisition> findByRequestedById(Long userId);

    List<PurchaseRequisition> findByDepartment(String department);

    List<PurchaseRequisition> findByApproverId(Long approverId);

    Page<PurchaseRequisition> findByStatus(RequisitionStatus status, Pageable pageable);

    Page<PurchaseRequisition> findByDepartment(String department, Pageable pageable);

    Page<PurchaseRequisition> findByStatusAndDepartment(RequisitionStatus status, String department, Pageable pageable);

    long countByStatus(RequisitionStatus status);
}
