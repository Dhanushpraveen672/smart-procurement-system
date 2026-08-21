package com.procurement.system.service;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.PurchaseOrderRequestDTO;
import com.procurement.system.dto.PurchaseOrderResponseDTO;
import com.procurement.system.entity.POStatus;

public interface PurchaseOrderService {

    PurchaseOrderResponseDTO generatePurchaseOrder(PurchaseOrderRequestDTO requestDTO);

    PurchaseOrderResponseDTO sendPurchaseOrder(Long id);

    PurchaseOrderResponseDTO updatePOStatus(Long id, POStatus newStatus);

    PurchaseOrderResponseDTO getPurchaseOrderById(Long id);

    PurchaseOrderResponseDTO getPurchaseOrderByPoNumber(String poNumber);

    PagedResponseDTO<PurchaseOrderResponseDTO> getAllPurchaseOrders(
            POStatus status, Long vendorId, int pageNo, int pageSize, String sortBy, String sortDir);
}
