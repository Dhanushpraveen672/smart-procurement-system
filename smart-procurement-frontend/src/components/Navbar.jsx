import React from 'react';
import { Search, Bell, Sparkles, Filter } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const Navbar = ({ activeTab, searchTerm, setSearchTerm }) => {
  const { user } = useAuth();

  const getTitle = () => {
    switch (activeTab) {
      case 'dashboard': return 'Executive Procurement Analytics';
      case 'vendors': return 'Vendor Lifecycle & Compliance Management';
      case 'requisitions': return 'Purchase Requisitions & Purchase Orders';
      case 'evaluations': return 'Vendor Performance Scorecards';
      default: return 'Smart Procurement System';
    }
  };

  return (
    <header className="bg-white border-b border-[#DDD6FE] px-8 py-4 flex items-center justify-between sticky top-0 z-10 shadow-sm">
      <div>
        <h2 className="text-xl font-bold text-gray-900 tracking-tight flex items-center gap-2">
          {getTitle()}
          <span className="inline-flex items-center gap-1 bg-[#F5F3FF] border border-[#DDD6FE] text-[#7C3AED] text-xs font-semibold px-2.5 py-1 rounded-full">
            <Sparkles className="w-3.5 h-3.5 text-[#7C3AED]" /> Live REST API
          </span>
        </h2>
        <p className="text-xs text-gray-500 mt-0.5">Manage vendors, approvals, purchase orders, and performance ratings</p>
      </div>

      <div className="flex items-center gap-4">
        {/* Search Bar */}
        <div className="relative">
          <Search className="w-4 h-4 text-gray-400 absolute left-3.5 top-1/2 transform -translate-y-1/2" />
          <input
            type="text"
            placeholder="Search vendors, POs, items..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-64 bg-[#F5F3FF] text-sm text-gray-800 rounded-xl pl-10 pr-4 py-2 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED] focus:bg-white transition-all"
          />
        </div>

        {/* Notifications Button */}
        <button className="relative p-2.5 rounded-xl text-gray-600 bg-[#F5F3FF] hover:bg-[#DDD6FE]/50 border border-[#DDD6FE] transition-colors">
          <Bell className="w-4 h-4 text-[#7C3AED]" />
          <span className="absolute top-1 right-1 w-2 h-2 rounded-full bg-[#EF4444] animate-pulse"></span>
        </button>

        {/* Active Role Card */}
        <div className="flex items-center gap-3 pl-2 border-l border-[#DDD6FE]">
          <div className="text-right">
            <p className="text-xs font-bold text-gray-800">{user?.name}</p>
            <p className="text-[10px] font-semibold text-[#7C3AED] uppercase">{user?.role}</p>
          </div>
          <div className="w-9 h-9 rounded-xl bg-[#7C3AED] text-white flex items-center justify-center font-bold text-sm shadow-md shadow-violet-200">
            {user?.name?.charAt(0) || 'A'}
          </div>
        </div>
      </div>
    </header>
  );
};

export default Navbar;
