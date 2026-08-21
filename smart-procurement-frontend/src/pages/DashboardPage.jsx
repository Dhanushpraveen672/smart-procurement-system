import React, { useState, useEffect } from 'react';
import { Users, FileText, ShoppingBag, DollarSign, Award, ArrowUpRight, ShieldAlert, CheckCircle } from 'lucide-react';
import StatCard from '../components/StatCard';
import { AreaChart, Area, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import api from '../services/api';

const DashboardPage = ({ setActiveTab }) => {
  const [summary, setSummary] = useState({
    totalVendors: 24,
    approvedVendors: 18,
    pendingVendors: 4,
    pendingRequisitions: 5,
    approvedRequisitions: 3,
    activePurchaseOrders: 12,
    totalSpendAmount: 148500
  });

  const spendData = [
    { month: 'Jan', spend: 32000 },
    { month: 'Feb', spend: 45000 },
    { month: 'Mar', spend: 28000 },
    { month: 'Apr', spend: 52000 },
    { month: 'May', spend: 61000 },
    { month: 'Jun', spend: 48000 },
    { month: 'Jul', spend: 73000 },
    { month: 'Aug', spend: 89000 },
  ];

  const vendorPerformanceData = [
    { name: 'Nexus IT Hardware', score: 4.8, category: 'IT Hardware' },
    { name: 'Acme Solutions', score: 4.6, category: 'Services' },
    { name: 'Global Logistics', score: 4.3, category: 'Logistics' },
    { name: 'Summit Office', score: 4.1, category: 'Supplies' },
    { name: 'Vanguard Systems', score: 3.9, category: 'IT Hardware' },
  ];

  useEffect(() => {
    const fetchSummary = async () => {
      try {
        const res = await api.get('/analytics/dashboard-summary');
        if (res.data) {
          setSummary(res.data);
        }
      } catch (err) {
        console.log('Using simulated dashboard metrics');
      }
    };
    fetchSummary();
  }, []);

  return (
    <div className="space-y-8 animate-fade-in">
      {/* 4 Executive KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          title="Total Registered Vendors"
          value={summary.totalVendors}
          icon={Users}
          change="+12% this month"
          subtitle={`${summary.approvedVendors} Approved`}
        />
        <StatCard
          title="Pending Requisitions"
          value={summary.pendingRequisitions}
          icon={FileText}
          change="Requires Approver Action"
          changeType="warning"
          subtitle={`${summary.approvedRequisitions} Approved & Ready`}
        />
        <StatCard
          title="Active Purchase Orders"
          value={summary.activePurchaseOrders}
          icon={ShoppingBag}
          change="8 Dispatched to Vendors"
          subtitle="Lifecycle In-Progress"
        />
        <StatCard
          title="Total Spend Amount"
          value={`$${Number(summary.totalSpendAmount).toLocaleString()}`}
          icon={DollarSign}
          change="+18.4% YTD"
          subtitle="All Purchase Orders"
        />
      </div>

      {/* Analytics Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Monthly Spend Area Chart */}
        <div className="lg:col-span-2 bg-white rounded-xl p-6 border border-[#DDD6FE] shadow-soft">
          <div className="flex items-center justify-between mb-6">
            <div>
              <h3 className="text-base font-bold text-gray-900">Procurement Expenditure Trend</h3>
              <p className="text-xs text-gray-500">Monthly spend aggregation in USD ($)</p>
            </div>
            <span className="text-xs font-semibold text-[#7C3AED] bg-[#F5F3FF] px-3 py-1 rounded-full border border-[#DDD6FE]">
              2026 Analytics
            </span>
          </div>

          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={spendData} margin={{ top: 10, right: 10, left: 0, bottom: 0 }}>
                <defs>
                  <linearGradient id="violetGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#7C3AED" stopOpacity={0.4}/>
                    <stop offset="95%" stopColor="#7C3AED" stopOpacity={0.0}/>
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#F5F3FF" />
                <XAxis dataKey="month" stroke="#9CA3AF" fontSize={12} tickLine={false} />
                <YAxis stroke="#9CA3AF" fontSize={12} tickLine={false} tickFormatter={(v) => `$${v/1000}k`} />
                <Tooltip 
                  contentStyle={{ backgroundColor: '#4C1D95', borderRadius: '12px', color: '#fff', border: 'none' }}
                  formatter={(value) => [`$${value.toLocaleString()}`, 'Total Spend']}
                />
                <Area type="monotone" dataKey="spend" stroke="#7C3AED" strokeWidth={3} fillOpacity={1} fill="url(#violetGradient)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Top Vendors Bar Chart */}
        <div className="bg-white rounded-xl p-6 border border-[#DDD6FE] shadow-soft">
          <div className="flex items-center justify-between mb-6">
            <div>
              <h3 className="text-base font-bold text-gray-900">Top Rated Vendors</h3>
              <p className="text-xs text-gray-500">Score out of 5.0 rating</p>
            </div>
            <Award className="w-5 h-5 text-[#7C3AED]" />
          </div>

          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={vendorPerformanceData} layout="vertical" margin={{ top: 0, right: 10, left: 10, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#F5F3FF" />
                <XAxis type="number" domain={[0, 5]} stroke="#9CA3AF" fontSize={12} />
                <YAxis dataKey="name" type="category" width={100} stroke="#4B5563" fontSize={11} tickLine={false} />
                <Tooltip 
                  contentStyle={{ backgroundColor: '#4C1D95', borderRadius: '12px', color: '#fff', border: 'none' }}
                />
                <Bar dataKey="score" fill="#7C3AED" radius={[0, 8, 8, 0]} barSize={18} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Actionable Quick Links Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div 
          onClick={() => setActiveTab('vendors')}
          className="bg-[#F5F3FF] border border-[#DDD6FE] p-5 rounded-xl flex items-center justify-between cursor-pointer hover:bg-white hover:shadow-violet transition-all group"
        >
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-lg bg-[#7C3AED] text-white flex items-center justify-center font-bold">
              <Users className="w-5 h-5" />
            </div>
            <div>
              <h4 className="text-sm font-bold text-gray-900 group-hover:text-[#7C3AED] transition-colors">Vendor Directory</h4>
              <p className="text-xs text-gray-500">Register & Approve Vendors</p>
            </div>
          </div>
          <ArrowUpRight className="w-5 h-5 text-[#7C3AED] group-hover:translate-x-1 group-hover:-translate-y-1 transition-transform" />
        </div>

        <div 
          onClick={() => setActiveTab('requisitions')}
          className="bg-[#F5F3FF] border border-[#DDD6FE] p-5 rounded-xl flex items-center justify-between cursor-pointer hover:bg-white hover:shadow-violet transition-all group"
        >
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-lg bg-[#7C3AED] text-white flex items-center justify-center font-bold">
              <FileText className="w-5 h-5" />
            </div>
            <div>
              <h4 className="text-sm font-bold text-gray-900 group-hover:text-[#7C3AED] transition-colors">Requisitions & POs</h4>
              <p className="text-xs text-gray-500">Issue & Track Purchase Orders</p>
            </div>
          </div>
          <ArrowUpRight className="w-5 h-5 text-[#7C3AED] group-hover:translate-x-1 group-hover:-translate-y-1 transition-transform" />
        </div>

        <div 
          onClick={() => setActiveTab('evaluations')}
          className="bg-[#F5F3FF] border border-[#DDD6FE] p-5 rounded-xl flex items-center justify-between cursor-pointer hover:bg-white hover:shadow-violet transition-all group"
        >
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-lg bg-[#7C3AED] text-white flex items-center justify-center font-bold">
              <Award className="w-5 h-5" />
            </div>
            <div>
              <h4 className="text-sm font-bold text-gray-900 group-hover:text-[#7C3AED] transition-colors">Vendor Evaluation</h4>
              <p className="text-xs text-gray-500">Weighted Performance Scoring</p>
            </div>
          </div>
          <ArrowUpRight className="w-5 h-5 text-[#7C3AED] group-hover:translate-x-1 group-hover:-translate-y-1 transition-transform" />
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;
