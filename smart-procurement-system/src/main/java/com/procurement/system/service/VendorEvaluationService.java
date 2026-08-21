package com.procurement.system.service;

import com.procurement.system.dto.VendorEvaluationRequestDTO;
import com.procurement.system.dto.VendorEvaluationResponseDTO;

import java.util.List;

public interface VendorEvaluationService {

    VendorEvaluationResponseDTO evaluateVendor(VendorEvaluationRequestDTO requestDTO);

    List<VendorEvaluationResponseDTO> getVendorEvaluations(Long vendorId);
}
