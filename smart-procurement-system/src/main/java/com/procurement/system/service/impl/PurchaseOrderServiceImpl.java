package com.procurement.system.service.impl;

import com.procurement.system.dto.*;
import com.procurement.system.entity.*;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.exception.ResourceNotFoundException;
import com.procurement.system.repository.*;
import com.procurement.system.service.NotificationService;
import com.procurement.system.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseRequisitionRepository requisitionRepository;
    private final VendorRepository vendorRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    @Override
    public PurchaseOrderResponseDTO generatePurchaseOrder(PurchaseOrderRequestDTO requestDTO) {
        log.info("Generating Purchase Order for Requisition ID: {} and Vendor ID: {}",
                requestDTO.getRequisitionId(), requestDTO.getVendorId());

        PurchaseRequisition requisition = requisitionRepository.findById(requestDTO.getRequisitionId())
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseRequisition", "id", requestDTO.getRequisitionId()));

        // State Machine Rule: Cannot create PO from non-APPROVED requisition
        if (requisition.getStatus() != RequisitionStatus.APPROVED) {
            throw new BusinessException("Cannot generate Purchase Order from a non-APPROVED requisition. Current status: " + requisition.getStatus());
        }

        Vendor vendor = vendorRepository.findById(requestDTO.getVendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", "id", requestDTO.getVendorId()));

        // State Machine Rule: Vendor must be APPROVED
        if (vendor.getStatus() != VendorStatus.APPROVED) {
            throw new BusinessException("Cannot issue Purchase Order to vendor with status: " + vendor.getStatus() + ". Vendor must be APPROVED.");
        }

        String poNumber = generateUniquePoNumber();

        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .poNumber(poNumber)
                .vendor(vendor)
                .requisition(requisition)
                .status(POStatus.CREATED)
                .deliveryDate(requestDTO.getDeliveryDate())
                .paymentTerms(requestDTO.getPaymentTerms())
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (PurchaseOrderItemRequestDTO itemDto : requestDTO.getItems()) {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemDto.getProductId()));

            BigDecimal lineTotal = itemDto.getUnitPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            PurchaseOrderItem orderItem = PurchaseOrderItem.builder()
                    .purchaseOrder(purchaseOrder)
                    .product(product)
                    .quantity(itemDto.getQuantity())
                    .unitPrice(itemDto.getUnitPrice())
                    .totalPrice(lineTotal)
                    .build();

            purchaseOrder.addItem(orderItem);
            grandTotal = grandTotal.add(lineTotal);
        }

        purchaseOrder.setTotalAmount(grandTotal);

        PurchaseOrder savedPO = purchaseOrderRepository.save(purchaseOrder);
        log.info("Successfully generated Purchase Order '{}' with Total Amount: ${}", savedPO.getPoNumber(), savedPO.getTotalAmount());

        notificationService.sendPurchaseOrderCreatedNotification(savedPO);

        return mapToResponseDTO(savedPO);
    }

    @Override
    public PurchaseOrderResponseDTO sendPurchaseOrder(Long id) {
        log.info("Sending Purchase Order ID: {} to vendor", id);
        PurchaseOrder purchaseOrder = findPoOrThrow(id);

        if (purchaseOrder.getStatus() != POStatus.CREATED) {
            throw new BusinessException("Cannot send Purchase Order #" + id + " because it is in " + purchaseOrder.getStatus() + " state. Must be CREATED.");
        }

        purchaseOrder.setStatus(POStatus.SENT);
        PurchaseOrder updatedPO = purchaseOrderRepository.save(purchaseOrder);

        notificationService.sendPurchaseOrderSentNotification(updatedPO);

        return mapToResponseDTO(updatedPO);
    }

    @Override
    public PurchaseOrderResponseDTO updatePOStatus(Long id, POStatus newStatus) {
        log.info("Updating Purchase Order ID: {} status to {}", id, newStatus);
        PurchaseOrder purchaseOrder = findPoOrThrow(id);

        validateStatusTransition(purchaseOrder.getStatus(), newStatus);

        purchaseOrder.setStatus(newStatus);
        PurchaseOrder updatedPO = purchaseOrderRepository.save(purchaseOrder);
        return mapToResponseDTO(updatedPO);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponseDTO getPurchaseOrderById(Long id) {
        PurchaseOrder purchaseOrder = findPoOrThrow(id);
        return mapToResponseDTO(purchaseOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponseDTO getPurchaseOrderByPoNumber(String poNumber) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByPoNumber(poNumber)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", "poNumber", poNumber));
        return mapToResponseDTO(purchaseOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<PurchaseOrderResponseDTO> getAllPurchaseOrders(
            POStatus status, Long vendorId, int pageNo, int pageSize, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<PurchaseOrder> poPage;

        if (status != null && vendorId != null) {
            poPage = purchaseOrderRepository.findByStatus(status, pageable);
        } else if (status != null) {
            poPage = purchaseOrderRepository.findByStatus(status, pageable);
        } else if (vendorId != null) {
            poPage = purchaseOrderRepository.findByVendorId(vendorId, pageable);
        } else {
            poPage = purchaseOrderRepository.findAll(pageable);
        }

        List<PurchaseOrderResponseDTO> content = poPage.getContent()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());

        return PagedResponseDTO.<PurchaseOrderResponseDTO>builder()
                .content(content)
                .pageNo(poPage.getNumber())
                .pageSize(poPage.getSize())
                .totalElements(poPage.getTotalElements())
                .totalPages(poPage.getTotalPages())
                .last(poPage.isLast())
                .build();
    }

    private PurchaseOrder findPoOrThrow(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", "id", id));
    }

    private synchronized String generateUniquePoNumber() {
        int year = LocalDate.now().getYear();
        long count = purchaseOrderRepository.count() + 1;
        String candidatePoNumber;
        do {
            candidatePoNumber = String.format("PO-%d-%04d", year, count++);
        } while (purchaseOrderRepository.findByPoNumber(candidatePoNumber).isPresent());

        return candidatePoNumber;
    }

    private void validateStatusTransition(POStatus currentStatus, POStatus newStatus) {
        if (currentStatus == newStatus) {
            return;
        }

        boolean isValid = false;
        switch (currentStatus) {
            case CREATED -> isValid = (newStatus == POStatus.SENT);
            case SENT -> isValid = (newStatus == POStatus.ACKNOWLEDGED);
            case ACKNOWLEDGED -> isValid = (newStatus == POStatus.DELIVERED);
            case DELIVERED -> isValid = (newStatus == POStatus.CLOSED);
            case CLOSED -> isValid = false;
        }

        if (!isValid) {
            throw new BusinessException("Invalid Purchase Order status transition from " + currentStatus + " to " + newStatus);
        }
    }

    private PurchaseOrderResponseDTO mapToResponseDTO(PurchaseOrder po) {
        List<PurchaseOrderItemResponseDTO> itemDTOs = po.getItems().stream()
                .map(item -> PurchaseOrderItemResponseDTO.builder()
                        .id(item.getId())
                        .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                        .productName(item.getProduct() != null ? item.getProduct().getName() : null)
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return PurchaseOrderResponseDTO.builder()
                .id(po.getId())
                .poNumber(po.getPoNumber())
                .vendorId(po.getVendor() != null ? po.getVendor().getId() : null)
                .vendorName(po.getVendor() != null ? po.getVendor().getCompanyName() : null)
                .requisitionId(po.getRequisition() != null ? po.getRequisition().getId() : null)
                .items(itemDTOs)
                .totalAmount(po.getTotalAmount())
                .status(po.getStatus())
                .deliveryDate(po.getDeliveryDate())
                .paymentTerms(po.getPaymentTerms())
                .createdAt(po.getCreatedAt())
                .updatedAt(po.getUpdatedAt())
                .build();
    }
}
