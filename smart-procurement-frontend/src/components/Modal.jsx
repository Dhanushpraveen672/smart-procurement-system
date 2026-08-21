import React from 'react';
import { X } from 'lucide-react';

const Modal = ({ isOpen, onClose, title, children }) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-violet-950/60 backdrop-blur-sm animate-fade-in p-4">
      <div className="bg-white rounded-2xl border border-[#DDD6FE] shadow-2xl w-full max-w-2xl overflow-hidden transform transition-all">
        {/* Modal Header */}
        <div className="px-6 py-4 bg-[#F5F3FF] border-b border-[#DDD6FE] flex items-center justify-between">
          <h3 className="text-lg font-bold text-gray-900 tracking-tight">{title}</h3>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-gray-400 hover:text-gray-700 hover:bg-violet-200/50 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Modal Body */}
        <div className="p-6 max-h-[80vh] overflow-y-auto">
          {children}
        </div>
      </div>
    </div>
  );
};

export default Modal;
