package com.procurement.system.service;

import com.procurement.system.dto.PurchaseOrderItemRequestDTO;
import com.procurement.system.dto.PurchaseOrderRequestDTO;
import com.procurement.system.dto.PurchaseOrderResponseDTO;
import com.procurement.system.entity.*;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.repository.ProductRepository;
import com.procurement.system.repository.PurchaseOrderRepository;
import com.procurement.system.repository.PurchaseRequisitionRepository;
import com.procurement.system.repository.VendorRepository;
import com.procurement.system.service.impl.PurchaseOrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceImplTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private PurchaseRequisitionRepository requisitionRepository;

    @Mock
    private VendorRepository vendorRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PurchaseOrderServiceImpl purchaseOrderService;

    private PurchaseRequisition approvedReq;
    private Vendor approvedVendor;
    private Product product;
    private PurchaseOrder purchaseOrder;

    @BeforeEach
    void setUp() {
        product = Product.builder().id(10L).name("Laptop").build();
        approvedReq = PurchaseRequisition.builder().id(100L).status(RequisitionStatus.APPROVED).build();
        approvedVendor = Vendor.builder().id(1L).companyName("Nexus IT").status(VendorStatus.APPROVED).build();

        purchaseOrder = PurchaseOrder.builder()
                .id(500L)
                .poNumber("PO-2026-0001")
                .vendor(approvedVendor)
                .requisition(approvedReq)
                .status(POStatus.CREATED)
                .totalAmount(new BigDecimal("10000.00"))
                .items(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should successfully generate Purchase Order with calculated total amount")
    void generatePurchaseOrder_Success() {
        PurchaseOrderRequestDTO requestDTO = PurchaseOrderRequestDTO.builder()
                .requisitionId(100L)
                .vendorId(1L)
                .deliveryDate(LocalDate.now().plusDays(10))
                .paymentTerms("Net 30")
                .items(List.of(PurchaseOrderItemRequestDTO.builder()
                        .productId(10L)
                        .quantity(5.0)
                        .unitPrice(new BigDecimal("2000.00"))
                        .build()))
                .build();

        when(requisitionRepository.findById(100L)).thenReturn(Optional.of(approvedReq));
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(approvedVendor));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(purchaseOrderRepository.count()).thenReturn(0L);
        when(purchaseOrderRepository.findByPoNumber(any())).thenReturn(Optional.empty());
        when(purchaseOrderRepository.save(any(PurchaseOrder.class))).thenAnswer(i -> {
            PurchaseOrder po = i.getArgument(0);
            po.setId(500L);
            return po;
        });

        PurchaseOrderResponseDTO response = purchaseOrderService.generatePurchaseOrder(requestDTO);

        assertNotNull(response);
        assertEquals(POStatus.CREATED, response.getStatus());
        assertEquals(0, new BigDecimal("10000.00").compareTo(response.getTotalAmount()));
        verify(notificationService, times(1)).sendPurchaseOrderCreatedNotification(any());
    }

    @Test
    @DisplayName("Should throw BusinessException when generating PO from non-APPROVED requisition")
    void generatePurchaseOrder_UnapprovedRequisition_ThrowsException() {
        approvedReq.setStatus(RequisitionStatus.SUBMITTED);
        PurchaseOrderRequestDTO requestDTO = PurchaseOrderRequestDTO.builder()
                .requisitionId(100L)
                .vendorId(1L)
                .build();

        when(requisitionRepository.findById(100L)).thenReturn(Optional.of(approvedReq));

        assertThrows(BusinessException.class, () -> purchaseOrderService.generatePurchaseOrder(requestDTO));
    }

    @Test
    @DisplayName("Should transition PO status from CREATED to SENT")
    void sendPurchaseOrder_Success() {
        when(purchaseOrderRepository.findById(500L)).thenReturn(Optional.of(purchaseOrder));
        when(purchaseOrderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PurchaseOrderResponseDTO response = purchaseOrderService.sendPurchaseOrder(500L);

        assertEquals(POStatus.SENT, response.getStatus());
        verify(notificationService, times(1)).sendPurchaseOrderSentNotification(any());
    }
}
