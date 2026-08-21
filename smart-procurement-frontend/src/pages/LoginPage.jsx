import React, { useState } from 'react';
import { Building2, Lock, Mail, ShieldCheck, ArrowRight, Sparkles } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const LoginPage = () => {
  const { login } = useAuth();
  const [email, setEmail] = useState('admin@procurement.com');
  const [password, setPassword] = useState('password123');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    await login(email, password);
    setLoading(false);
  };

  const handleRolePreset = (presetEmail) => {
    setEmail(presetEmail);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-[#7C3AED] via-[#6D28D9] to-[#4C1D95] flex items-center justify-center p-4 relative overflow-hidden">
      {/* Decorative Blur Orbs */}
      <div className="absolute top-1/4 left-10 w-96 h-96 bg-[#A78BFA]/20 rounded-full blur-3xl pointer-events-none" />
      <div className="absolute bottom-10 right-10 w-96 h-96 bg-purple-900/40 rounded-full blur-3xl pointer-events-none" />

      <div className="w-full max-w-md bg-white/95 backdrop-blur-xl rounded-3xl p-8 shadow-2xl border border-white/20 relative z-10">
        {/* Brand Header */}
        <div className="text-center mb-8">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-tr from-[#7C3AED] to-[#A78BFA] flex items-center justify-center text-white mx-auto shadow-lg shadow-violet-900/30 mb-4">
            <Building2 className="w-9 h-9" />
          </div>
          <h2 className="text-2xl font-bold text-gray-900 tracking-tight">SmartProcure Enterprise</h2>
          <p className="text-xs text-gray-500 mt-1">Vendor Onboarding & Procurement Platform</p>
        </div>

        {/* Quick Role Fill Presets */}
        <div className="mb-6 bg-[#F5F3FF] p-3 rounded-2xl border border-[#DDD6FE]">
          <p className="text-xs font-semibold text-[#7C3AED] mb-2 flex items-center gap-1">
            <Sparkles className="w-3.5 h-3.5" /> Quick Demo Role Login:
          </p>
          <div className="grid grid-cols-2 gap-1.5 text-[11px] font-medium">
            <button
              onClick={() => handleRolePreset('admin@procurement.com')}
              className="px-2.5 py-1.5 bg-white rounded-lg border border-[#DDD6FE] hover:border-[#7C3AED] text-left truncate text-gray-700 hover:text-[#7C3AED] transition-colors"
            >
              👑 Admin
            </button>
            <button
              onClick={() => handleRolePreset('officer@procurement.com')}
              className="px-2.5 py-1.5 bg-white rounded-lg border border-[#DDD6FE] hover:border-[#7C3AED] text-left truncate text-gray-700 hover:text-[#7C3AED] transition-colors"
            >
              🛒 Officer
            </button>
            <button
              onClick={() => handleRolePreset('approver@procurement.com')}
              className="px-2.5 py-1.5 bg-white rounded-lg border border-[#DDD6FE] hover:border-[#7C3AED] text-left truncate text-gray-700 hover:text-[#7C3AED] transition-colors"
            >
              ✅ Approver
            </button>
            <button
              onClick={() => handleRolePreset('vendor@acme.com')}
              className="px-2.5 py-1.5 bg-white rounded-lg border border-[#DDD6FE] hover:border-[#7C3AED] text-left truncate text-gray-700 hover:text-[#7C3AED] transition-colors"
            >
              🏢 Vendor
            </button>
          </div>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1.5 uppercase tracking-wider">Email Address</label>
            <div className="relative">
              <Mail className="w-4 h-4 text-gray-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full bg-[#F5F3FF] text-sm text-gray-900 rounded-xl pl-10 pr-4 py-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED] focus:bg-white transition-all"
                placeholder="user@procurement.com"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1.5 uppercase tracking-wider">Password</label>
            <div className="relative">
              <Lock className="w-4 h-4 text-gray-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full bg-[#F5F3FF] text-sm text-gray-900 rounded-xl pl-10 pr-4 py-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED] focus:bg-white transition-all"
                placeholder="••••••••"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-[#7C3AED] hover:bg-[#6D28D9] text-white font-bold py-3.5 px-4 rounded-xl shadow-lg shadow-violet-500/30 flex items-center justify-center gap-2 transition-all transform active:scale-95 disabled:opacity-50 mt-6"
          >
            {loading ? 'Authenticating...' : 'Sign In to Portal'}
            <ArrowRight className="w-4 h-4" />
          </button>
        </form>

        <div className="mt-6 text-center text-xs text-gray-400 flex items-center justify-center gap-1">
          <ShieldCheck className="w-4 h-4 text-[#A78BFA]" />
          <span>Spring Security 3.x + JWT Protected</span>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
