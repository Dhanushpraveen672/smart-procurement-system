package com.procurement.system.repository;

import com.procurement.system.entity.Vendor;
import com.procurement.system.entity.VendorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {

    List<Vendor> findByStatus(VendorStatus status);

    Optional<Vendor> findByGstNumber(String gstNumber);

    List<Vendor> findByCategory(String category);

    List<Vendor> findByRatingGreaterThanEqual(Double minRating);

    boolean existsByGstNumber(String gstNumber);

    boolean existsByEmail(String email);

    Page<Vendor> findByStatusAndCategory(VendorStatus status, String category, Pageable pageable);

    Page<Vendor> findByStatus(VendorStatus status, Pageable pageable);

    Page<Vendor> findByCategory(String category, Pageable pageable);

    long countByStatus(VendorStatus status);
}
