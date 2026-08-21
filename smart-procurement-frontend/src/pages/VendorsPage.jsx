import React, { useState, useEffect } from 'react';
import { Plus, Search, Filter, CheckCircle2, XCircle, ShieldAlert, Trash2, Building, Mail, Phone, MapPin, Award } from 'lucide-react';
import StatusBadge from '../components/StatusBadge';
import Modal from '../components/Modal';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const VendorsPage = ({ globalSearch }) => {
  const { user } = useAuth();
  const [vendors, setVendors] = useState([
    {
      id: 1,
      companyName: 'Nexus IT Hardware Solutions',
      gstNumber: '27ABCDE1234F1Z5',
      category: 'IT Hardware',
      contactPerson: 'Michael Scott',
      email: 'sales@nexusit.com',
      phone: '+919999888877',
      address: '456 Cyber City, Pune',
      status: 'APPROVED',
      rating: 4.8,
      registeredDate: '2026-08-01'
    },
    {
      id: 2,
      companyName: 'Acme Global Tech Pvt Ltd',
      gstNumber: '22AAAAA0000A1Z5',
      category: 'IT Services',
      contactPerson: 'Alice Smith',
      email: 'alice@acmeglobal.com',
      phone: '+919876543210',
      address: '789 Silicon Valley, Bangalore',
      status: 'PENDING',
      rating: 0.0,
      registeredDate: '2026-08-15'
    },
    {
      id: 3,
      companyName: 'Vanguard Office Supplies',
      gstNumber: '33BBBBB1111B2Z6',
      category: 'Office Supplies',
      contactPerson: 'Robert Johnson',
      email: 'contact@vanguard.com',
      phone: '+919123456789',
      address: '12 Industrial Estate, Mumbai',
      status: 'BLACKLISTED',
      rating: 2.1,
      registeredDate: '2026-06-10'
    }
  ]);

  const [statusFilter, setStatusFilter] = useState('ALL');
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [isModalOpen, setIsModalOpen] = useState(false);

  // Form State
  const [formData, setFormData] = useState({
    companyName: '',
    gstNumber: '',
    category: 'IT Hardware',
    contactPerson: '',
    email: '',
    phone: '',
    address: ''
  });

  const [errorMsg, setErrorMsg] = useState('');

  const fetchVendors = async () => {
    try {
      const res = await api.get('/vendors');
      if (res.data?.content && res.data.content.length > 0) {
        setVendors(res.data.content);
      }
    } catch (err) {
      console.log('Using simulated vendor directory');
    }
  };

  useEffect(() => {
    fetchVendors();
  }, []);

  const handleRegisterVendor = async (e) => {
    e.preventDefault();
    setErrorMsg('');

    // Basic GST regex validation check
    const gstRegex = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$/;
    if (!gstRegex.test(formData.gstNumber)) {
      setErrorMsg('Invalid GST Format! Example format: 22AAAAA0000A1Z5');
      return;
    }

    try {
      const res = await api.post('/vendors', formData);
      if (res.data) {
        setVendors([res.data, ...vendors]);
      }
    } catch (err) {
      // Standalone simulation fallback
      const newVendor = {
        id: Date.now(),
        ...formData,
        status: 'PENDING',
        rating: 0.0,
        registeredDate: new Date().toISOString().split('T')[0]
      };
      setVendors([newVendor, ...vendors]);
    }

    setIsModalOpen(false);
    setFormData({
      companyName: '',
      gstNumber: '',
      category: 'IT Hardware',
      contactPerson: '',
      email: '',
      phone: '',
      address: ''
    });
  };

  const handleStatusUpdate = async (id, newStatus) => {
    try {
      if (newStatus === 'APPROVED') await api.patch(`/vendors/${id}/approve`);
      else if (newStatus === 'REJECTED') await api.patch(`/vendors/${id}/reject`);
      else if (newStatus === 'BLACKLISTED') await api.patch(`/vendors/${id}/blacklist`);
    } catch (err) {
      console.log(`Updated status to ${newStatus} locally`);
    }

    setVendors(vendors.map(v => v.id === id ? { ...v, status: newStatus } : v));
  };

  const handleDeleteVendor = async (id) => {
    try {
      await api.delete(`/vendors/${id}`);
    } catch (err) {
      console.log('Deleted vendor locally');
    }
    setVendors(vendors.filter(v => v.id !== id));
  };

  const filteredVendors = vendors.filter(v => {
    const matchesSearch = 
      v.companyName.toLowerCase().includes(globalSearch.toLowerCase()) ||
      v.gstNumber.toLowerCase().includes(globalSearch.toLowerCase()) ||
      v.contactPerson.toLowerCase().includes(globalSearch.toLowerCase()) ||
      v.category.toLowerCase().includes(globalSearch.toLowerCase());

    const matchesStatus = statusFilter === 'ALL' || v.status === statusFilter;
    const matchesCategory = categoryFilter === 'ALL' || v.category === categoryFilter;

    return matchesSearch && matchesStatus && matchesCategory;
  });

  const categories = Array.from(new Set(vendors.map(v => v.category)));

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Top Toolbar Header */}
      <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4 bg-white p-6 rounded-xl border border-[#DDD6FE] shadow-soft">
        <div>
          <h2 className="text-lg font-bold text-gray-900 flex items-center gap-2">
            <Building className="w-5 h-5 text-[#7C3AED]" /> Vendor Directory & Compliance
          </h2>
          <p className="text-xs text-gray-500 mt-0.5">Filter vendors, manage onboarding approvals, and monitor GST details</p>
        </div>

        <div className="flex items-center gap-3 w-full md:w-auto">
          {/* Status Filter */}
          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="bg-[#F5F3FF] text-xs font-semibold text-gray-700 rounded-xl px-3 py-2.5 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
          >
            <option value="ALL">All Statuses</option>
            <option value="PENDING">PENDING</option>
            <option value="APPROVED">APPROVED</option>
            <option value="REJECTED">REJECTED</option>
            <option value="BLACKLISTED">BLACKLISTED</option>
          </select>

          {/* Register Vendor Button */}
          {(user?.role === 'ADMIN' || user?.role === 'PROCUREMENT_OFFICER' || user?.role === 'VENDOR') && (
            <button
              onClick={() => setIsModalOpen(true)}
              className="bg-[#7C3AED] hover:bg-[#6D28D9] text-white font-bold text-xs px-4 py-2.5 rounded-xl shadow-lg shadow-violet-200 flex items-center gap-2 transition-all transform active:scale-95 shrink-0"
            >
              <Plus className="w-4 h-4" /> Register Vendor
            </button>
          )}
        </div>
      </div>

      {/* Vendors Data Table */}
      <div className="bg-white rounded-xl border border-[#DDD6FE] shadow-soft overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-[#F5F3FF] border-b border-[#DDD6FE] text-xs font-bold text-gray-600 uppercase tracking-wider">
                <th className="py-4 px-6">Company & GST</th>
                <th className="py-4 px-6">Category</th>
                <th className="py-4 px-6">Contact & Email</th>
                <th className="py-4 px-6">Rating</th>
                <th className="py-4 px-6">Status</th>
                <th className="py-4 px-6 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-violet-100 text-sm">
              {filteredVendors.length === 0 ? (
                <tr>
                  <td colSpan="6" className="text-center py-12 text-gray-400 font-medium text-xs">
                    No vendors found matching your criteria.
                  </td>
                </tr>
              ) : (
                filteredVendors.map((vendor) => (
                  <tr key={vendor.id} className="hover:bg-[#F5F3FF]/50 transition-colors">
                    <td className="py-4 px-6">
                      <div className="font-bold text-gray-900">{vendor.companyName}</div>
                      <div className="text-xs text-gray-500 font-mono mt-0.5">GST: {vendor.gstNumber}</div>
                    </td>
                    <td className="py-4 px-6">
                      <span className="inline-block bg-[#F5F3FF] text-[#7C3AED] border border-[#DDD6FE] text-xs font-semibold px-2.5 py-1 rounded-lg">
                        {vendor.category}
                      </span>
                    </td>
                    <td className="py-4 px-6">
                      <div className="font-semibold text-gray-800 text-xs">{vendor.contactPerson}</div>
                      <div className="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                        <Mail className="w-3 h-3 text-[#A78BFA]" /> {vendor.email}
                      </div>
                    </td>
                    <td className="py-4 px-6">
                      <div className="flex items-center gap-1 font-bold text-xs text-amber-600 bg-amber-50 px-2.5 py-1 rounded-lg border border-amber-200 w-fit">
                        <Award className="w-3.5 h-3.5" /> {vendor.rating > 0 ? vendor.rating : 'N/A'}
                      </div>
                    </td>
                    <td className="py-4 px-6">
                      <StatusBadge status={vendor.status} />
                    </td>
                    <td className="py-4 px-6 text-right">
                      <div className="flex items-center justify-end gap-1.5">
                        {user?.role === 'ADMIN' && vendor.status === 'PENDING' && (
                          <>
                            <button
                              onClick={() => handleStatusUpdate(vendor.id, 'APPROVED')}
                              className="p-1.5 bg-emerald-50 text-[#22C55E] hover:bg-emerald-100 rounded-lg border border-emerald-200"
                              title="Approve Vendor"
                            >
                              <CheckCircle2 className="w-4 h-4" />
                            </button>
                            <button
                              onClick={() => handleStatusUpdate(vendor.id, 'REJECTED')}
                              className="p-1.5 bg-rose-50 text-[#EF4444] hover:bg-rose-100 rounded-lg border border-rose-200"
                              title="Reject Vendor"
                            >
                              <XCircle className="w-4 h-4" />
                            </button>
                          </>
                        )}
                        {user?.role === 'ADMIN' && vendor.status !== 'BLACKLISTED' && (
                          <button
                            onClick={() => handleStatusUpdate(vendor.id, 'BLACKLISTED')}
                            className="p-1.5 bg-purple-900 text-white hover:bg-purple-950 rounded-lg border border-purple-800"
                            title="Blacklist Vendor"
                          >
                            <ShieldAlert className="w-4 h-4" />
                          </button>
                        )}
                        {user?.role === 'ADMIN' && (
                          <button
                            onClick={() => handleDeleteVendor(vendor.id)}
                            className="p-1.5 text-gray-400 hover:text-[#EF4444] hover:bg-rose-50 rounded-lg transition-colors"
                            title="Delete Record"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Register Vendor Modal Form */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Register New Vendor Profile">
        <form onSubmit={handleRegisterVendor} className="space-y-4">
          {errorMsg && (
            <div className="p-3 bg-rose-50 border border-rose-200 text-[#EF4444] text-xs font-semibold rounded-xl">
              {errorMsg}
            </div>
          )}

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">Company Legal Name</label>
            <input
              type="text"
              required
              value={formData.companyName}
              onChange={(e) => setFormData({ ...formData, companyName: e.target.value })}
              className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              placeholder="e.g., Acme Solutions Pvt Ltd"
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">15-Digit GST Number</label>
              <input
                type="text"
                required
                value={formData.gstNumber}
                onChange={(e) => setFormData({ ...formData, gstNumber: e.target.value.toUpperCase() })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
                placeholder="22AAAAA0000A1Z5"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Category</label>
              <select
                value={formData.category}
                onChange={(e) => setFormData({ ...formData, category: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              >
                <option value="IT Hardware">IT Hardware</option>
                <option value="IT Services">IT Services</option>
                <option value="Office Supplies">Office Supplies</option>
                <option value="Logistics & Freight">Logistics & Freight</option>
              </select>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Contact Person Name</label>
              <input
                type="text"
                required
                value={formData.contactPerson}
                onChange={(e) => setFormData({ ...formData, contactPerson: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
                placeholder="John Doe"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Business Email</label>
              <input
                type="email"
                required
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
                placeholder="sales@company.com"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Phone Number</label>
              <input
                type="text"
                required
                value={formData.phone}
                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
                placeholder="+919876543210"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-gray-700 mb-1">Office Address</label>
              <input
                type="text"
                required
                value={formData.address}
                onChange={(e) => setFormData({ ...formData, address: e.target.value })}
                className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
                placeholder="City, State"
              />
            </div>
          </div>

          <div className="pt-4 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={() => setIsModalOpen(false)}
              className="px-4 py-2.5 rounded-xl border border-[#DDD6FE] text-xs font-bold text-gray-600 hover:bg-gray-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-5 py-2.5 rounded-xl bg-[#7C3AED] hover:bg-[#6D28D9] text-white text-xs font-bold shadow-lg shadow-violet-200"
            >
              Submit Vendor Profile
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default VendorsPage;
