package com.procurement.system.service;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.VendorRequestDTO;
import com.procurement.system.dto.VendorResponseDTO;
import com.procurement.system.entity.VendorStatus;

public interface VendorService {

    VendorResponseDTO registerVendor(VendorRequestDTO requestDTO);

    PagedResponseDTO<VendorResponseDTO> getAllVendors(
            VendorStatus status, String category, int pageNo, int pageSize, String sortBy, String sortDir);

    VendorResponseDTO getVendorById(Long id);

    VendorResponseDTO updateVendor(Long id, VendorRequestDTO requestDTO);

    VendorResponseDTO approveVendor(Long id);

    VendorResponseDTO rejectVendor(Long id);

    VendorResponseDTO blacklistVendor(Long id);

    void deleteVendor(Long id);
}
