package com.procurement.system.repository;

import com.procurement.system.entity.Contract;
import com.procurement.system.entity.RenewalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {

    Optional<Contract> findByContractNumber(String contractNumber);

    List<Contract> findByVendorId(Long vendorId);

    List<Contract> findByRenewalStatus(RenewalStatus renewalStatus);

    List<Contract> findByEndDateBefore(LocalDate date);
}
