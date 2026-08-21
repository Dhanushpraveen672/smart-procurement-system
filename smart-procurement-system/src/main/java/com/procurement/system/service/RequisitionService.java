package com.procurement.system.service;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.RequisitionRequestDTO;
import com.procurement.system.dto.RequisitionResponseDTO;
import com.procurement.system.entity.RequisitionStatus;

public interface RequisitionService {

    RequisitionResponseDTO createRequisition(RequisitionRequestDTO requestDTO);

    RequisitionResponseDTO submitRequisition(Long id);

    RequisitionResponseDTO approveRequisition(Long id, Long approverId);

    RequisitionResponseDTO rejectRequisition(Long id, Long approverId);

    RequisitionResponseDTO getRequisitionById(Long id);

    PagedResponseDTO<RequisitionResponseDTO> getRequisitions(
            RequisitionStatus status, String department, int pageNo, int pageSize, String sortBy, String sortDir);
}
