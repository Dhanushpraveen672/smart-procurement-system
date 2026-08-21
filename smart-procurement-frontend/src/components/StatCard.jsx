import React from 'react';
import { TrendingUp } from 'lucide-react';

const StatCard = ({ title, value, icon: Icon, change, changeType = 'positive', subtitle }) => {
  return (
    <div className="bg-white rounded-xl p-6 border border-[#DDD6FE] shadow-soft hover:shadow-violet transition-all duration-300 transform hover:-translate-y-1">
      <div className="flex items-center justify-between">
        <div>
          <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider">{title}</p>
          <h3 className="text-2xl font-bold text-gray-900 mt-1">{value}</h3>
        </div>
        <div className="w-12 h-12 rounded-xl bg-gradient-to-tr from-[#7C3AED] to-[#A78BFA] flex items-center justify-center text-white shadow-md shadow-violet-200">
          <Icon className="w-6 h-6" />
        </div>
      </div>

      {(change || subtitle) && (
        <div className="mt-4 pt-3 border-t border-violet-100 flex items-center justify-between text-xs">
          {change && (
            <span className={`font-semibold flex items-center gap-1 ${
              changeType === 'positive' ? 'text-[#22C55E]' : 'text-[#EF4444]'
            }`}>
              <TrendingUp className="w-3.5 h-3.5" /> {change}
            </span>
          )}
          {subtitle && (
            <span className="text-gray-500 font-medium">{subtitle}</span>
          )}
        </div>
      )}
    </div>
  );
};

export default StatCard;
