package com.procurement.system.service;

import com.procurement.system.entity.PurchaseOrder;
import com.procurement.system.entity.PurchaseRequisition;

public interface NotificationService {

    void sendRequisitionApprovalNotification(PurchaseRequisition requisition);

    void sendRequisitionRejectionNotification(PurchaseRequisition requisition);

    void sendPurchaseOrderCreatedNotification(PurchaseOrder purchaseOrder);

    void sendPurchaseOrderSentNotification(PurchaseOrder purchaseOrder);
}
