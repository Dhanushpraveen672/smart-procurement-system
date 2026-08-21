import React from 'react';
import { 
  LayoutDashboard, 
  Users, 
  FileText, 
  ShoppingCart, 
  Award, 
  LogOut, 
  ShieldCheck,
  Building2,
  ChevronRight
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const Sidebar = ({ activeTab, setActiveTab }) => {
  const { user, logout, switchRole } = useAuth();

  const navItems = [
    { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR'] },
    { id: 'vendors', label: 'Vendors Directory', icon: Users, roles: ['ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR'] },
    { id: 'requisitions', label: 'Requisitions & POs', icon: ShoppingCart, roles: ['ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR'] },
    { id: 'evaluations', label: 'Vendor Performance', icon: Award, roles: ['ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR'] },
  ];

  const roles = ['ADMIN', 'PROCUREMENT_OFFICER', 'APPROVER', 'VENDOR'];

  return (
    <aside className="w-64 bg-[#4C1D95] text-[#EDE9FE] flex flex-col justify-between min-h-screen shadow-xl border-r border-violet-900 z-20">
      <div>
        {/* Brand Header */}
        <div className="p-6 flex items-center gap-3 border-b border-violet-800/60">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-[#7C3AED] to-[#A78BFA] flex items-center justify-center shadow-lg text-white">
            <Building2 className="w-6 h-6" />
          </div>
          <div>
            <h1 className="font-bold text-lg text-white tracking-wide leading-tight">SmartProcure</h1>
            <p className="text-xs text-violet-300 font-medium">Vendor System v1.0</p>
          </div>
        </div>

        {/* Navigation Section */}
        <div className="px-3 py-6">
          <p className="px-3 text-xs font-semibold text-violet-300 uppercase tracking-wider mb-3">Main Menu</p>
          <nav className="space-y-1.5">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setActiveTab(item.id)}
                  className={`w-full flex items-center justify-between px-3.5 py-3 rounded-xl text-sm font-medium transition-all duration-200 ${
                    isActive
                      ? 'bg-[#7C3AED] text-white shadow-lg shadow-violet-900/50 font-semibold transform translate-x-1'
                      : 'hover:bg-violet-800/50 text-[#EDE9FE] hover:text-white'
                  }`}
                >
                  <div className="flex items-center gap-3">
                    <Icon className={`w-5 h-5 ${isActive ? 'text-white' : 'text-violet-300'}`} />
                    <span>{item.label}</span>
                  </div>
                  {isActive && <ChevronRight className="w-4 h-4 text-white" />}
                </button>
              );
            })}
          </nav>
        </div>
      </div>

      {/* Role Selector & Profile Footer */}
      <div className="p-4 border-t border-violet-800/60 bg-violet-950/40">
        <div className="mb-3 bg-violet-900/60 p-2.5 rounded-xl border border-violet-700/40">
          <div className="flex items-center justify-between text-xs text-violet-300 mb-1.5 font-medium">
            <span className="flex items-center gap-1">
              <ShieldCheck className="w-3.5 h-3.5 text-[#A78BFA]" /> Active Role
            </span>
            <span className="bg-[#7C3AED] text-white px-2 py-0.5 rounded-md font-bold text-[10px]">
              {user?.role}
            </span>
          </div>
          <select
            value={user?.role || 'ADMIN'}
            onChange={(e) => switchRole(e.target.value)}
            className="w-full bg-violet-950 text-white text-xs font-medium rounded-lg p-2 border border-violet-700 focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
          >
            {roles.map((r) => (
              <option key={r} value={r}>Switch to {r}</option>
            ))}
          </select>
        </div>

        <div className="flex items-center justify-between pt-2">
          <div className="flex items-center gap-2.5 overflow-hidden">
            <div className="w-8 h-8 rounded-full bg-[#7C3AED] text-white flex items-center justify-center font-bold text-xs shrink-0">
              {user?.name ? user.name.charAt(0) : 'U'}
            </div>
            <div className="truncate">
              <p className="text-xs font-semibold text-white truncate">{user?.name || 'User'}</p>
              <p className="text-[10px] text-violet-300 truncate">{user?.email || 'user@procurement.com'}</p>
            </div>
          </div>
          <button
            onClick={logout}
            className="p-1.5 rounded-lg text-violet-300 hover:text-white hover:bg-violet-800/60 transition-colors"
            title="Sign Out"
          >
            <LogOut className="w-4 h-4" />
          </button>
        </div>
      </div>
    </aside>
  );
};

export default Sidebar;
