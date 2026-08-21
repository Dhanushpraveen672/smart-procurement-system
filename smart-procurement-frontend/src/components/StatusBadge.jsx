import React from 'react';
import { CheckCircle2, Clock, XCircle, AlertTriangle, ShieldAlert } from 'lucide-react';

const StatusBadge = ({ status }) => {
  const getBadgeStyle = () => {
    switch (status?.toUpperCase()) {
      case 'APPROVED':
      case 'DELIVERED':
      case 'CLOSED':
        return {
          bg: 'bg-emerald-50 border-emerald-200 text-[#22C55E]',
          icon: CheckCircle2,
          label: status
        };
      case 'PENDING':
      case 'SUBMITTED':
      case 'SENT':
      case 'CREATED':
        return {
          bg: 'bg-amber-50 border-amber-200 text-[#F59E0B]',
          icon: Clock,
          label: status
        };
      case 'REJECTED':
      case 'EXPIRED':
        return {
          bg: 'bg-rose-50 border-rose-200 text-[#EF4444]',
          icon: XCircle,
          label: status
        };
      case 'BLACKLISTED':
        return {
          bg: 'bg-purple-900 border-purple-950 text-white',
          icon: ShieldAlert,
          label: status
        };
      case 'ACKNOWLEDGED':
        return {
          bg: 'bg-violet-50 border-[#DDD6FE] text-[#7C3AED]',
          icon: CheckCircle2,
          label: status
        };
      default:
        return {
          bg: 'bg-gray-50 border-gray-200 text-gray-700',
          icon: AlertTriangle,
          label: status || 'UNKNOWN'
        };
    }
  };

  const style = getBadgeStyle();
  const Icon = style.icon;

  return (
    <span className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold border shadow-sm ${style.bg}`}>
      <Icon className="w-3.5 h-3.5 shrink-0" />
      <span>{style.label}</span>
    </span>
  );
};

export default StatusBadge;
