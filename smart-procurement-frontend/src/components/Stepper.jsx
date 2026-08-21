import React from 'react';
import { Check } from 'lucide-react';

const Stepper = ({ steps, currentStepIndex }) => {
  return (
    <div className="w-full py-4">
      <div className="flex items-center justify-between relative">
        {/* Background Connecting Line */}
        <div className="absolute top-1/2 left-0 right-0 h-1 bg-[#DDD6FE] -translate-y-1/2 z-0" />
        
        {/* Active Line Fill */}
        <div 
          className="absolute top-1/2 left-0 h-1 bg-[#7C3AED] -translate-y-1/2 z-0 transition-all duration-500"
          style={{ width: `${(currentStepIndex / (steps.length - 1)) * 100}%` }}
        />

        {steps.map((step, index) => {
          const isCompleted = index < currentStepIndex;
          const isCurrent = index === currentStepIndex;

          return (
            <div key={step} className="relative z-10 flex flex-col items-center group">
              <div
                className={`w-10 h-10 rounded-full flex items-center justify-center font-bold text-xs transition-all duration-300 ${
                  isCompleted
                    ? 'bg-[#7C3AED] text-white ring-4 ring-violet-100 shadow-md'
                    : isCurrent
                    ? 'bg-white border-2 border-[#7C3AED] text-[#7C3AED] ring-4 ring-violet-200 shadow-lg scale-110'
                    : 'bg-white border-2 border-[#DDD6FE] text-gray-400'
                }`}
              >
                {isCompleted ? <Check className="w-5 h-5 stroke-[3]" /> : index + 1}
              </div>
              <span
                className={`mt-2 text-xs font-semibold tracking-wide ${
                  isCurrent
                    ? 'text-[#7C3AED]'
                    : isCompleted
                    ? 'text-gray-900'
                    : 'text-gray-400'
                }`}
              >
                {step}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default Stepper;
