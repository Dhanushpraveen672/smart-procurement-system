package com.procurement.system.service.impl;

import com.procurement.system.entity.PurchaseOrder;
import com.procurement.system.entity.PurchaseRequisition;
import com.procurement.system.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MockNotificationServiceImpl implements NotificationService {

    @Override
    public void sendRequisitionApprovalNotification(PurchaseRequisition requisition) {
        log.info("[NOTIFICATION STUB] EMAIL SENT to Requester '{}' ({}) -> Purchase Requisition #{} for Department '{}' has been APPROVED by Approver '{}'.",
                requisition.getRequestedBy().getName(),
                requisition.getRequestedBy().getEmail(),
                requisition.getId(),
                requisition.getDepartment(),
                requisition.getApprover() != null ? requisition.getApprover().getName() : "System");
    }

    @Override
    public void sendRequisitionRejectionNotification(PurchaseRequisition requisition) {
        log.info("[NOTIFICATION STUB] EMAIL SENT to Requester '{}' ({}) -> Purchase Requisition #{} has been REJECTED.",
                requisition.getRequestedBy().getName(),
                requisition.getRequestedBy().getEmail(),
                requisition.getId());
    }

    @Override
    public void sendPurchaseOrderCreatedNotification(PurchaseOrder purchaseOrder) {
        log.info("[NOTIFICATION STUB] EMAIL SENT to Procurement Team -> Purchase Order '{}' created for Vendor '{}' with Total Amount: ${}.",
                purchaseOrder.getPoNumber(),
                purchaseOrder.getVendor().getCompanyName(),
                purchaseOrder.getTotalAmount());
    }

    @Override
    public void sendPurchaseOrderSentNotification(PurchaseOrder purchaseOrder) {
        log.info("[NOTIFICATION STUB] EMAIL SENT to Vendor '{}' ({}) -> Purchase Order '{}' has been DISPATCHED/SENT.",
                purchaseOrder.getVendor().getCompanyName(),
                purchaseOrder.getVendor().getEmail(),
                purchaseOrder.getPoNumber());
    }
}
