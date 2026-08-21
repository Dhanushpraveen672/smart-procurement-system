package com.procurement.system.integration;

import com.procurement.system.dto.*;
import com.procurement.system.entity.*;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.repository.*;
import com.procurement.system.service.PurchaseOrderService;
import com.procurement.system.service.RequisitionService;
import com.procurement.system.service.VendorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProcurementWorkflowIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private RequisitionService requisitionService;

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @Autowired
    private VendorService vendorService;

    private User requester;
    private User approver;
    private Product product;
    private Vendor approvedVendor;

    @BeforeEach
    void setUp() {
        requester = userRepository.save(User.builder()
                .name("John Requester")
                .email("john.requester@company.com")
                .password("password123")
                .role(Role.PROCUREMENT_OFFICER)
                .build());

        approver = userRepository.save(User.builder()
                .name("Sarah Approver")
                .email("sarah.approver@company.com")
                .password("password123")
                .role(Role.APPROVER)
                .build());

        product = productRepository.save(Product.builder()
                .name("Dell UltraSharp Monitor 27-inch")
                .category("IT Accessories")
                .unit("PCS")
                .description("4K IPS Display Monitor")
                .build());

        approvedVendor = vendorRepository.save(Vendor.builder()
                .companyName("Nexus IT Hardware Solutions")
                .gstNumber("27ABCDE1234F1Z5")
                .category("IT Hardware")
                .contactPerson("Michael Scott")
                .email("sales@nexusit.com")
                .phone("+919999888877")
                .address("456 Cyber City, Pune")
                .status(VendorStatus.APPROVED)
                .rating(4.8)
                .registeredDate(LocalDate.now())
                .build());
    }

    @Test
    @DisplayName("Full End-to-End Workflow Integration Test: Requisition -> Approval -> PO Generation -> Dispatch")
    void fullProcurementWorkflow_Success() {
        // Step 1: Create Purchase Requisition (Status: DRAFT)
        RequisitionRequestDTO reqRequest = RequisitionRequestDTO.builder()
                .requestedById(requester.getId())
                .department("Engineering")
                .productId(product.getId())
                .quantity(10.0)
                .requiredDate(LocalDate.now().plusDays(15))
                .build();

        RequisitionResponseDTO createdReq = requisitionService.createRequisition(reqRequest);
        assertNotNull(createdReq.getId());
        assertEquals(RequisitionStatus.DRAFT, createdReq.getStatus());
        assertEquals("Engineering", createdReq.getDepartment());

        // Step 2: State Machine Validation - Cannot generate PO from DRAFT requisition
        PurchaseOrderRequestDTO invalidPoRequest = PurchaseOrderRequestDTO.builder()
                .requisitionId(createdReq.getId())
                .vendorId(approvedVendor.getId())
                .items(List.of(PurchaseOrderItemRequestDTO.builder()
                        .productId(product.getId())
                        .quantity(10.0)
                        .unitPrice(new BigDecimal("500.00"))
                        .build()))
                .build();

        assertThrows(BusinessException.class, () -> purchaseOrderService.generatePurchaseOrder(invalidPoRequest),
                "Should throw BusinessException when attempting to generate PO from DRAFT requisition");

        // Step 3: Submit Requisition for Approval (Status: SUBMITTED)
        RequisitionResponseDTO submittedReq = requisitionService.submitRequisition(createdReq.getId());
        assertEquals(RequisitionStatus.SUBMITTED, submittedReq.getStatus());

        // Step 4: Approve Requisition by Approver (Status: APPROVED)
        RequisitionResponseDTO approvedReq = requisitionService.approveRequisition(submittedReq.getId(), approver.getId());
        assertEquals(RequisitionStatus.APPROVED, approvedReq.getStatus());
        assertEquals(approver.getId(), approvedReq.getApproverId());

        // Step 5: State Machine Validation - Cannot approve an already APPROVED requisition
        assertThrows(BusinessException.class, () -> requisitionService.approveRequisition(approvedReq.getId(), approver.getId()),
                "Should throw BusinessException when attempting to approve an already APPROVED requisition");

        // Step 6: Generate Purchase Order from APPROVED Requisition
        PurchaseOrderRequestDTO validPoRequest = PurchaseOrderRequestDTO.builder()
                .requisitionId(approvedReq.getId())
                .vendorId(approvedVendor.getId())
                .deliveryDate(LocalDate.now().plusDays(20))
                .paymentTerms("Net 30 Days")
                .items(List.of(PurchaseOrderItemRequestDTO.builder()
                        .productId(product.getId())
                        .quantity(10.0)
                        .unitPrice(new BigDecimal("500.00"))
                        .build()))
                .build();

        PurchaseOrderResponseDTO createdPO = purchaseOrderService.generatePurchaseOrder(validPoRequest);
        assertNotNull(createdPO.getId());
        assertTrue(createdPO.getPoNumber().startsWith("PO-"), "PO number format should start with PO-");
        assertEquals(POStatus.CREATED, createdPO.getStatus());
        assertEquals(0, new BigDecimal("5000.00").compareTo(createdPO.getTotalAmount()), "Total amount should be quantity (10) * unitPrice (500.00) = 5000.00");

        // Step 7: Send Purchase Order to Vendor (Status: SENT)
        PurchaseOrderResponseDTO sentPO = purchaseOrderService.sendPurchaseOrder(createdPO.getId());
        assertEquals(POStatus.SENT, sentPO.getStatus());

        // Step 8: Update PO lifecycle status: SENT -> ACKNOWLEDGED -> DELIVERED -> CLOSED
        PurchaseOrderResponseDTO ackPO = purchaseOrderService.updatePOStatus(sentPO.getId(), POStatus.ACKNOWLEDGED);
        assertEquals(POStatus.ACKNOWLEDGED, ackPO.getStatus());

        PurchaseOrderResponseDTO delPO = purchaseOrderService.updatePOStatus(ackPO.getId(), POStatus.DELIVERED);
        assertEquals(POStatus.DELIVERED, delPO.getStatus());

        PurchaseOrderResponseDTO closedPO = purchaseOrderService.updatePOStatus(delPO.getId(), POStatus.CLOSED);
        assertEquals(POStatus.CLOSED, closedPO.getStatus());
    }
}
