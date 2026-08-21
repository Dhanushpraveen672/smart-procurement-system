import React, { useState, useEffect } from 'react';
import { ShoppingBag, FileText, Plus, CheckCircle2, XCircle, Send, ArrowRight, ShieldCheck, Clock } from 'lucide-react';
import StatusBadge from '../components/StatusBadge';
import Stepper from '../components/Stepper';
import Modal from '../components/Modal';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const RequisitionsOrdersPage = () => {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState('requisitions'); // 'requisitions' | 'purchaseOrders'

  const [requisitions, setRequisitions] = useState([
    {
      id: 101,
      requestedByName: 'John Requester',
      department: 'Engineering',
      productName: 'Dell Workstation 5000',
      quantity: 10,
      requiredDate: '2026-09-01',
      status: 'APPROVED',
      approverName: 'Sarah Approver',
      createdDate: '2026-08-20'
    },
    {
      id: 102,
      requestedByName: 'Alice Manager',
      department: 'IT Infrastructure',
      productName: 'Cisco Core Switch 9300',
      quantity: 2,
      requiredDate: '2026-09-15',
      status: 'SUBMITTED',
      approverName: null,
      createdDate: '2026-08-21'
    }
  ]);

  const [purchaseOrders, setPurchaseOrders] = useState([
    {
      id: 1,
      poNumber: 'PO-2026-0001',
      vendorName: 'Nexus IT Hardware Solutions',
      requisitionId: 101,
      totalAmount: 15000.00,
      status: 'SENT',
      deliveryDate: '2026-09-15',
      paymentTerms: 'Net 30 Days',
      items: [
        { productName: 'Dell Workstation 5000', quantity: 10, unitPrice: 1500.00, totalPrice: 15000.00 }
      ]
    }
  ]);

  const [isReqModalOpen, setIsReqModalOpen] = useState(false);
  const [isPoModalOpen, setIsPoModalOpen] = useState(false);
  const [selectedReqForPo, setSelectedReqForPo] = useState(null);

  // Form States
  const [reqForm, setReqForm] = useState({
    department: 'Engineering',
    productName: 'Dell Latitude 7440 Laptop',
    quantity: 5,
    requiredDate: '2026-09-10'
  });

  const [poForm, setPoForm] = useState({
    vendorName: 'Nexus IT Hardware Solutions',
    unitPrice: 1200.00,
    deliveryDate: '2026-09-20',
    paymentTerms: 'Net 30 Days'
  });

  const poSteps = ['CREATED', 'SENT', 'ACKNOWLEDGED', 'DELIVERED', 'CLOSED'];

  const getPoStepIndex = (status) => {
    const idx = poSteps.indexOf(status);
    return idx >= 0 ? idx : 0;
  };

  const handleCreateRequisition = (e) => {
    e.preventDefault();
    const newReq = {
      id: 100 + requisitions.length + 1,
      requestedByName: user?.name || 'Current User',
      department: reqForm.department,
      productName: reqForm.productName,
      quantity: Number(reqForm.quantity),
      requiredDate: reqForm.requiredDate,
      status: 'DRAFT',
      approverName: null,
      createdDate: new Date().toISOString().split('T')[0]
    };

    setRequisitions([newReq, ...requisitions]);
    setIsReqModalOpen(false);
  };

  const handleReqSubmit = (id) => {
    setRequisitions(requisitions.map(r => r.id === id ? { ...r, status: 'SUBMITTED' } : r));
  };

  const handleReqApprove = (id) => {
    setRequisitions(requisitions.map(r => r.id === id ? { ...r, status: 'APPROVED', approverName: user?.name } : r));
  };

  const handleReqReject = (id) => {
    setRequisitions(requisitions.map(r => r.id === id ? { ...r, status: 'REJECTED', approverName: user?.name } : r));
  };

  const handleOpenPoModal = (req) => {
    setSelectedReqForPo(req);
    setIsPoModalOpen(true);
  };

  const handleGeneratePo = (e) => {
    e.preventDefault();
    if (!selectedReqForPo) return;

    const total = Number(selectedReqForPo.quantity) * Number(poForm.unitPrice);
    const poNum = `PO-2026-000${purchaseOrders.length + 1}`;

    const newPo = {
      id: purchaseOrders.length + 1,
      poNumber: poNum,
      vendorName: poForm.vendorName,
      requisitionId: selectedReqForPo.id,
      totalAmount: total,
      status: 'CREATED',
      deliveryDate: poForm.deliveryDate,
      paymentTerms: poForm.paymentTerms,
      items: [
        {
          productName: selectedReqForPo.productName,
          quantity: selectedReqForPo.quantity,
          unitPrice: Number(poForm.unitPrice),
          totalPrice: total
        }
      ]
    };

    setPurchaseOrders([newPo, ...purchaseOrders]);
    setIsPoModalOpen(false);
    setActiveTab('purchaseOrders');
  };

  const handleAdvancePoStatus = (poId) => {
    setPurchaseOrders(purchaseOrders.map(po => {
      if (po.id === poId) {
        const currentIdx = poSteps.indexOf(po.status);
        if (currentIdx < poSteps.length - 1) {
          return { ...po, status: poSteps[currentIdx + 1] };
        }
      }
      return po;
    }));
  };

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Top Header & Tab Switcher */}
      <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4 bg-white p-6 rounded-xl border border-[#DDD6FE] shadow-soft">
        <div className="flex items-center gap-3">
          <div className="w-12 h-12 rounded-xl bg-[#7C3AED] text-white flex items-center justify-center font-bold">
            {activeTab === 'requisitions' ? <FileText className="w-6 h-6" /> : <ShoppingBag className="w-6 h-6" />}
          </div>
          <div>
            <h2 className="text-lg font-bold text-gray-900">Procurement Workflow Center</h2>
            <p className="text-xs text-gray-500">Manage internal requisitions and dispatch purchase orders</p>
          </div>
        </div>

        {/* Tab Buttons */}
        <div className="flex items-center gap-2 bg-[#F5F3FF] p-1.5 rounded-xl border border-[#DDD6FE]">
          <button
            onClick={() => setActiveTab('requisitions')}
            className={`px-4 py-2 rounded-lg text-xs font-bold transition-all ${
              activeTab === 'requisitions'
                ? 'bg-[#7C3AED] text-white shadow-md'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            Purchase Requisitions ({requisitions.length})
          </button>
          <button
            onClick={() => setActiveTab('purchaseOrders')}
            className={`px-4 py-2 rounded-lg text-xs font-bold transition-all ${
              activeTab === 'purchaseOrders'
                ? 'bg-[#7C3AED] text-white shadow-md'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            Purchase Orders ({purchaseOrders.length})
          </button>
        </div>
      </div>

      {/* REQUISITIONS TAB */}
      {activeTab === 'requisitions' && (
        <div className="space-y-4">
          <div className="flex justify-end">
            {(user?.role === 'ADMIN' || user?.role === 'PROCUREMENT_OFFICER') && (
              <button
                onClick={() => setIsReqModalOpen(true)}
                className="bg-[#7C3AED] hover:bg-[#6D28D9] text-white font-bold text-xs px-4 py-2.5 rounded-xl shadow-lg shadow-violet-200 flex items-center gap-2 transition-all transform active:scale-95"
              >
                <Plus className="w-4 h-4" /> Create Requisition
              </button>
            )}
          </div>

          <div className="grid grid-cols-1 gap-4">
            {requisitions.map((req) => (
              <div key={req.id} className="bg-white rounded-xl p-6 border border-[#DDD6FE] shadow-soft hover:border-[#7C3AED] transition-colors">
                <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                  <div>
                    <div className="flex items-center gap-3">
                      <span className="text-xs font-mono font-bold text-[#7C3AED] bg-[#F5F3FF] px-2.5 py-1 rounded-md border border-[#DDD6FE]">
                        REQ #{req.id}
                      </span>
                      <StatusBadge status={req.status} />
                      <span className="text-xs text-gray-500">Dept: <strong className="text-gray-800">{req.department}</strong></span>
                    </div>

                    <h3 className="text-base font-bold text-gray-900 mt-2">{req.productName}</h3>
                    <p className="text-xs text-gray-500 mt-1">
                      Quantity: <strong className="text-gray-900">{req.quantity} units</strong> | Requested By: <strong className="text-gray-900">{req.requestedByName}</strong>
                    </p>
                  </div>

                  {/* Actions Column */}
                  <div className="flex items-center gap-2 shrink-0">
                    {req.status === 'DRAFT' && (user?.role === 'ADMIN' || user?.role === 'PROCUREMENT_OFFICER') && (
                      <button
                        onClick={() => handleReqSubmit(req.id)}
                        className="bg-[#7C3AED] hover:bg-[#6D28D9] text-white font-bold text-xs px-3.5 py-2 rounded-xl flex items-center gap-1.5 shadow-md shadow-violet-200"
                      >
                        <Send className="w-3.5 h-3.5" /> Submit Requisition
                      </button>
                    )}

                    {req.status === 'SUBMITTED' && (user?.role === 'ADMIN' || user?.role === 'APPROVER') && (
                      <>
                        <button
                          onClick={() => handleReqApprove(req.id)}
                          className="bg-emerald-50 text-[#22C55E] hover:bg-emerald-100 border border-emerald-200 font-bold text-xs px-3.5 py-2 rounded-xl flex items-center gap-1.5"
                        >
                          <CheckCircle2 className="w-3.5 h-3.5" /> Approve
                        </button>
                        <button
                          onClick={() => handleReqReject(req.id)}
                          className="bg-rose-50 text-[#EF4444] hover:bg-rose-100 border border-rose-200 font-bold text-xs px-3.5 py-2 rounded-xl flex items-center gap-1.5"
                        >
                          <XCircle className="w-3.5 h-3.5" /> Reject
                        </button>
                      </>
                    )}

                    {req.status === 'APPROVED' && (user?.role === 'ADMIN' || user?.role === 'PROCUREMENT_OFFICER') && (
                      <button
                        onClick={() => handleOpenPoModal(req)}
                        className="bg-gradient-to-tr from-[#7C3AED] to-[#A78BFA] text-white font-bold text-xs px-4 py-2.5 rounded-xl flex items-center gap-1.5 shadow-lg shadow-violet-200"
                      >
                        Generate PO <ArrowRight className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* PURCHASE ORDERS TAB */}
      {activeTab === 'purchaseOrders' && (
        <div className="space-y-6">
          {purchaseOrders.map((po) => (
            <div key={po.id} className="bg-white rounded-xl p-6 border border-[#DDD6FE] shadow-soft">
              <div className="flex flex-col md:flex-row md:items-center justify-between border-b border-violet-100 pb-4 mb-4 gap-4">
                <div>
                  <div className="flex items-center gap-3">
                    <h3 className="text-lg font-bold text-gray-900">{po.poNumber}</h3>
                    <StatusBadge status={po.status} />
                  </div>
                  <p className="text-xs text-gray-500 mt-1">
                    Vendor: <strong className="text-gray-900">{po.vendorName}</strong> | Payment Terms: <strong className="text-gray-900">{po.paymentTerms}</strong>
                  </p>
                </div>

                <div className="text-right">
                  <span className="text-xs text-gray-500 uppercase font-semibold">Total Amount</span>
                  <p className="text-xl font-bold text-[#7C3AED]">${po.totalAmount.toLocaleString()}</p>
                </div>
              </div>

              {/* Status Stepper Timeline */}
              <div className="bg-[#F5F3FF] p-4 rounded-xl border border-[#DDD6FE] mb-4">
                <p className="text-xs font-bold text-[#7C3AED] mb-2 uppercase tracking-wider">Order Lifecycle Progression</p>
                <Stepper steps={poSteps} currentStepIndex={getPoStepIndex(po.status)} />
              </div>

              {/* Items List */}
              <div className="space-y-2">
                <p className="text-xs font-bold text-gray-700 uppercase tracking-wider">Line Items</p>
                {po.items.map((item, idx) => (
                  <div key={idx} className="flex items-center justify-between text-xs bg-gray-50 p-3 rounded-lg border border-gray-200">
                    <div>
                      <span className="font-bold text-gray-900">{item.productName}</span>
                      <span className="text-gray-500 ml-2">x {item.quantity} units</span>
                    </div>
                    <span className="font-bold text-gray-900">${item.totalPrice.toLocaleString()}</span>
                  </div>
                ))}
              </div>

              {/* Action Buttons to Advance Lifecycle */}
              {po.status !== 'CLOSED' && (user?.role === 'ADMIN' || user?.role === 'PROCUREMENT_OFFICER') && (
                <div className="mt-4 pt-3 border-t border-gray-100 flex justify-end">
                  <button
                    onClick={() => handleAdvancePoStatus(po.id)}
                    className="bg-[#7C3AED] hover:bg-[#6D28D9] text-white font-bold text-xs px-4 py-2 rounded-xl flex items-center gap-1.5 shadow-md shadow-violet-200"
                  >
                    Advance PO Status to Next Stage <ArrowRight className="w-3.5 h-3.5" />
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* CREATE REQUISITION MODAL */}
      <Modal isOpen={isReqModalOpen} onClose={() => setIsReqModalOpen(false)} title="Create New Purchase Requisition">
        <form onSubmit={handleCreateRequisition} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">Department</label>
            <select
              value={reqForm.department}
              onChange={(e) => setReqForm({ ...reqForm, department: e.target.value })}
              className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
            >
              <option value="Engineering">Engineering</option>
              <option value="IT Infrastructure">IT Infrastructure</option>
              <option value="Marketing">Marketing</option>
              <option value="Operations">Operations</option>
            </select>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">Item / Product Name</label>
            <input
              type="text"
              required
              value={reqForm.productName}
              onChange={(e) => setReqForm({ ...reqForm, productName: e.target.value })}
              className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Quantity</label>
              <input
                type="number"
                min="1"
                required
                value={reqForm.quantity}
                onChange={(e) => setReqForm({ ...reqForm, quantity: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Required By Date</label>
              <input
                type="date"
                required
                value={reqForm.requiredDate}
                onChange={(e) => setReqForm({ ...reqForm, requiredDate: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              />
            </div>
          </div>

          <div className="pt-4 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={() => setIsReqModalOpen(false)}
              className="px-4 py-2.5 rounded-xl border border-[#DDD6FE] text-xs font-bold text-gray-600 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-5 py-2.5 rounded-xl bg-[#7C3AED] hover:bg-[#6D28D9] text-white text-xs font-bold shadow-lg shadow-violet-200"
            >
              Save Draft Requisition
            </button>
          </div>
        </form>
      </Modal>

      {/* GENERATE PO MODAL */}
      <Modal isOpen={isPoModalOpen} onClose={() => setIsPoModalOpen(false)} title={`Generate Purchase Order for REQ #${selectedReqForPo?.id}`}>
        <form onSubmit={handleGeneratePo} className="space-y-4">
          <div className="bg-[#F5F3FF] p-3 rounded-xl border border-[#DDD6FE] text-xs text-gray-700">
            <p>Item: <strong>{selectedReqForPo?.productName}</strong></p>
            <p>Quantity: <strong>{selectedReqForPo?.quantity} units</strong></p>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">Select Approved Vendor</label>
            <input
              type="text"
              required
              value={poForm.vendorName}
              onChange={(e) => setPoForm({ ...poForm, vendorName: e.target.value })}
              className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Unit Price ($)</label>
              <input
                type="number"
                min="0.01"
                step="0.01"
                required
                value={poForm.unitPrice}
                onChange={(e) => setPoForm({ ...poForm, unitPrice: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Payment Terms</label>
              <input
                type="text"
                required
                value={poForm.paymentTerms}
                onChange={(e) => setPoForm({ ...poForm, paymentTerms: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              />
            </div>
          </div>

          <div className="pt-4 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={() => setIsPoModalOpen(false)}
              className="px-4 py-2.5 rounded-xl border border-[#DDD6FE] text-xs font-bold text-gray-600 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-5 py-2.5 rounded-xl bg-[#7C3AED] hover:bg-[#6D28D9] text-white text-xs font-bold shadow-lg shadow-violet-200"
            >
              Generate PO (Auto Number)
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default RequisitionsOrdersPage;
