package com.procurement.system.service;

import com.procurement.system.dto.RequisitionRequestDTO;
import com.procurement.system.dto.RequisitionResponseDTO;
import com.procurement.system.entity.*;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.exception.ResourceNotFoundException;
import com.procurement.system.repository.ProductRepository;
import com.procurement.system.repository.PurchaseRequisitionRepository;
import com.procurement.system.repository.UserRepository;
import com.procurement.system.service.impl.RequisitionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequisitionServiceImplTest {

    @Mock
    private PurchaseRequisitionRepository requisitionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private RequisitionServiceImpl requisitionService;

    private User requester;
    private User approver;
    private Product product;
    private PurchaseRequisition requisition;

    @BeforeEach
    void setUp() {
        requester = User.builder().id(1L).name("John Requester").role(Role.PROCUREMENT_OFFICER).build();
        approver = User.builder().id(2L).name("Sarah Approver").role(Role.APPROVER).build();
        product = Product.builder().id(10L).name("Laptop").build();

        requisition = PurchaseRequisition.builder()
                .id(100L)
                .requestedBy(requester)
                .department("Engineering")
                .item(product)
                .quantity(5.0)
                .status(RequisitionStatus.DRAFT)
                .createdDate(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should successfully create a requisition in DRAFT state")
    void createRequisition_Success() {
        RequisitionRequestDTO dto = RequisitionRequestDTO.builder()
                .requestedById(1L)
                .department("Engineering")
                .productId(10L)
                .quantity(5.0)
                .requiredDate(LocalDate.now().plusDays(10))
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenReturn(requisition);

        RequisitionResponseDTO response = requisitionService.createRequisition(dto);

        assertNotNull(response);
        assertEquals(RequisitionStatus.DRAFT, response.getStatus());
        assertEquals("Engineering", response.getDepartment());
    }

    @Test
    @DisplayName("Should successfully submit DRAFT requisition to SUBMITTED status")
    void submitRequisition_Success() {
        when(requisitionRepository.findById(100L)).thenReturn(Optional.of(requisition));
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenAnswer(i -> i.getArgument(0));

        RequisitionResponseDTO response = requisitionService.submitRequisition(100L);

        assertEquals(RequisitionStatus.SUBMITTED, response.getStatus());
    }

    @Test
    @DisplayName("Should throw BusinessException when trying to submit a non-DRAFT requisition")
    void submitRequisition_InvalidState_ThrowsException() {
        requisition.setStatus(RequisitionStatus.APPROVED);
        when(requisitionRepository.findById(100L)).thenReturn(Optional.of(requisition));

        assertThrows(BusinessException.class, () -> requisitionService.submitRequisition(100L));
    }

    @Test
    @DisplayName("Should successfully approve SUBMITTED requisition by valid approver")
    void approveRequisition_Success() {
        requisition.setStatus(RequisitionStatus.SUBMITTED);
        when(requisitionRepository.findById(100L)).thenReturn(Optional.of(requisition));
        when(userRepository.findById(2L)).thenReturn(Optional.of(approver));
        when(requisitionRepository.save(any(PurchaseRequisition.class))).thenAnswer(i -> i.getArgument(0));

        RequisitionResponseDTO response = requisitionService.approveRequisition(100L, 2L);

        assertEquals(RequisitionStatus.APPROVED, response.getStatus());
        assertEquals(2L, response.getApproverId());
        verify(notificationService, times(1)).sendRequisitionApprovalNotification(any());
    }
}
