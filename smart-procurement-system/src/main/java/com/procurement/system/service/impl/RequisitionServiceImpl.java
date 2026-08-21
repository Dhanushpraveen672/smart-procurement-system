package com.procurement.system.service.impl;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.RequisitionRequestDTO;
import com.procurement.system.dto.RequisitionResponseDTO;
import com.procurement.system.entity.*;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.exception.ResourceNotFoundException;
import com.procurement.system.repository.ProductRepository;
import com.procurement.system.repository.PurchaseRequisitionRepository;
import com.procurement.system.repository.UserRepository;
import com.procurement.system.service.NotificationService;
import com.procurement.system.service.RequisitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RequisitionServiceImpl implements RequisitionService {

    private final PurchaseRequisitionRepository requisitionRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final NotificationService notificationService;

    @Override
    public RequisitionResponseDTO createRequisition(RequisitionRequestDTO requestDTO) {
        log.info("Creating purchase requisition for user ID: {}, department: {}", requestDTO.getRequestedById(), requestDTO.getDepartment());

        User requestedBy = userRepository.findById(requestDTO.getRequestedById())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", requestDTO.getRequestedById()));

        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", requestDTO.getProductId()));

        PurchaseRequisition requisition = PurchaseRequisition.builder()
                .requestedBy(requestedBy)
                .department(requestDTO.getDepartment())
                .item(product)
                .quantity(requestDTO.getQuantity())
                .requiredDate(requestDTO.getRequiredDate())
                .status(RequisitionStatus.DRAFT)
                .createdDate(LocalDateTime.now())
                .build();

        PurchaseRequisition savedRequisition = requisitionRepository.save(requisition);
        log.info("Requisition created with ID: {} in DRAFT status", savedRequisition.getId());
        return mapToResponseDTO(savedRequisition);
    }

    @Override
    public RequisitionResponseDTO submitRequisition(Long id) {
        log.info("Submitting purchase requisition ID: {}", id);
        PurchaseRequisition requisition = findRequisitionOrThrow(id);

        if (requisition.getStatus() != RequisitionStatus.DRAFT) {
            throw new BusinessException("Cannot submit requisition #" + id + " because it is currently in " + requisition.getStatus() + " state.");
        }

        requisition.setStatus(RequisitionStatus.SUBMITTED);
        PurchaseRequisition updatedRequisition = requisitionRepository.save(requisition);
        return mapToResponseDTO(updatedRequisition);
    }

    @Override
    public RequisitionResponseDTO approveRequisition(Long id, Long approverId) {
        log.info("Approving purchase requisition ID: {} by approver ID: {}", id, approverId);
        PurchaseRequisition requisition = findRequisitionOrThrow(id);

        if (requisition.getStatus() != RequisitionStatus.SUBMITTED) {
            throw new BusinessException("Cannot approve requisition #" + id + " because it is currently in " + requisition.getStatus() + " state. Must be SUBMITTED.");
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new ResourceNotFoundException("User (Approver)", "id", approverId));

        if (approver.getRole() != Role.APPROVER && approver.getRole() != Role.ADMIN && approver.getRole() != Role.PROCUREMENT_OFFICER) {
            throw new BusinessException("User ID: " + approverId + " does not have approver privileges. Current Role: " + approver.getRole());
        }

        requisition.setStatus(RequisitionStatus.APPROVED);
        requisition.setApprover(approver);

        PurchaseRequisition approvedRequisition = requisitionRepository.save(requisition);
        notificationService.sendRequisitionApprovalNotification(approvedRequisition);

        return mapToResponseDTO(approvedRequisition);
    }

    @Override
    public RequisitionResponseDTO rejectRequisition(Long id, Long approverId) {
        log.info("Rejecting purchase requisition ID: {} by approver ID: {}", id, approverId);
        PurchaseRequisition requisition = findRequisitionOrThrow(id);

        if (requisition.getStatus() != RequisitionStatus.SUBMITTED) {
            throw new BusinessException("Cannot reject requisition #" + id + " because it is currently in " + requisition.getStatus() + " state. Must be SUBMITTED.");
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new ResourceNotFoundException("User (Approver)", "id", approverId));

        requisition.setStatus(RequisitionStatus.REJECTED);
        requisition.setApprover(approver);

        PurchaseRequisition rejectedRequisition = requisitionRepository.save(requisition);
        notificationService.sendRequisitionRejectionNotification(rejectedRequisition);

        return mapToResponseDTO(rejectedRequisition);
    }

    @Override
    @Transactional(readOnly = true)
    public RequisitionResponseDTO getRequisitionById(Long id) {
        PurchaseRequisition requisition = findRequisitionOrThrow(id);
        return mapToResponseDTO(requisition);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<RequisitionResponseDTO> getRequisitions(
            RequisitionStatus status, String department, int pageNo, int pageSize, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<PurchaseRequisition> requisitionPage;

        if (status != null && department != null && !department.trim().isEmpty()) {
            requisitionPage = requisitionRepository.findByStatusAndDepartment(status, department, pageable);
        } else if (status != null) {
            requisitionPage = requisitionRepository.findByStatus(status, pageable);
        } else if (department != null && !department.trim().isEmpty()) {
            requisitionPage = requisitionRepository.findByDepartment(department, pageable);
        } else {
            requisitionPage = requisitionRepository.findAll(pageable);
        }

        List<RequisitionResponseDTO> content = requisitionPage.getContent()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());

        return PagedResponseDTO.<RequisitionResponseDTO>builder()
                .content(content)
                .pageNo(requisitionPage.getNumber())
                .pageSize(requisitionPage.getSize())
                .totalElements(requisitionPage.getTotalElements())
                .totalPages(requisitionPage.getTotalPages())
                .last(requisitionPage.isLast())
                .build();
    }

    private PurchaseRequisition findRequisitionOrThrow(Long id) {
        return requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseRequisition", "id", id));
    }

    private RequisitionResponseDTO mapToResponseDTO(PurchaseRequisition requisition) {
        return RequisitionResponseDTO.builder()
                .id(requisition.getId())
                .requestedById(requisition.getRequestedBy() != null ? requisition.getRequestedBy().getId() : null)
                .requestedByName(requisition.getRequestedBy() != null ? requisition.getRequestedBy().getName() : null)
                .department(requisition.getDepartment())
                .productId(requisition.getItem() != null ? requisition.getItem().getId() : null)
                .productName(requisition.getItem() != null ? requisition.getItem().getName() : null)
                .quantity(requisition.getQuantity())
                .requiredDate(requisition.getRequiredDate())
                .status(requisition.getStatus())
                .approverId(requisition.getApprover() != null ? requisition.getApprover().getId() : null)
                .approverName(requisition.getApprover() != null ? requisition.getApprover().getName() : null)
                .createdDate(requisition.getCreatedDate())
                .build();
    }
}
