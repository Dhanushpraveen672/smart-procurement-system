import React, { useState } from 'react';
import { Award, AlertTriangle, Plus, Sparkles, CheckCircle2, TrendingUp, HelpCircle } from 'lucide-react';
import Modal from '../components/Modal';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

const VendorEvaluationPage = () => {
  const { user } = useAuth();

  const [evaluations, setEvaluations] = useState([
    {
      id: 1,
      vendorName: 'Nexus IT Hardware Solutions',
      qualityScore: 4.8,
      deliveryScore: 4.5,
      priceScore: 4.2,
      overallScore: 4.55,
      evaluationDate: '2026-08-20',
      remarks: 'Consistently delivers high quality products on schedule.',
      underReviewFlag: false
    },
    {
      id: 2,
      vendorName: 'Acme Global Tech Pvt Ltd',
      qualityScore: 4.0,
      deliveryScore: 3.5,
      priceScore: 4.0,
      overallScore: 3.83,
      evaluationDate: '2026-08-18',
      remarks: 'Competitive pricing, minor delivery delay.',
      underReviewFlag: false
    },
    {
      id: 3,
      vendorName: 'Vanguard Office Supplies',
      qualityScore: 2.1,
      deliveryScore: 2.0,
      priceScore: 2.5,
      overallScore: 2.17,
      evaluationDate: '2026-08-15',
      remarks: 'Fails quality control inspection across 3 orders.',
      underReviewFlag: true
    }
  ]);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [evalForm, setEvalForm] = useState({
    vendorName: 'Nexus IT Hardware Solutions',
    qualityScore: 4.5,
    deliveryScore: 4.0,
    priceScore: 4.2,
    remarks: ''
  });

  const calculateOverall = (q, d, p) => {
    return ((q * 0.40) + (d * 0.35) + (p * 0.25)).toFixed(2);
  };

  const handleEvaluateVendor = (e) => {
    e.preventDefault();
    const q = Number(evalForm.qualityScore);
    const d = Number(evalForm.deliveryScore);
    const p = Number(evalForm.priceScore);

    const calculatedOverall = Number(calculateOverall(q, d, p));
    const isUnderReview = calculatedOverall < 3.0;

    const newEval = {
      id: evaluations.length + 1,
      vendorName: evalForm.vendorName,
      qualityScore: q,
      deliveryScore: d,
      priceScore: p,
      overallScore: calculatedOverall,
      evaluationDate: new Date().toISOString().split('T')[0],
      remarks: evalForm.remarks || 'Standard evaluation scorecard',
      underReviewFlag: isUnderReview
    };

    setEvaluations([newEval, ...evaluations]);
    setIsModalOpen(false);
  };

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Top Header Card */}
      <div className="bg-white p-6 rounded-xl border border-[#DDD6FE] shadow-soft flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h2 className="text-lg font-bold text-gray-900 flex items-center gap-2">
            <Award className="w-5 h-5 text-[#7C3AED]" /> Smart Vendor Performance & Scoring Engine
          </h2>
          <p className="text-xs text-gray-500 mt-0.5">
            Weighted Score Breakdown: Quality (40%), Delivery Timeliness (35%), Price Competitiveness (25%)
          </p>
        </div>

        {(user?.role === 'ADMIN' || user?.role === 'PROCUREMENT_OFFICER') && (
          <button
            onClick={() => setIsModalOpen(true)}
            className="bg-[#7C3AED] hover:bg-[#6D28D9] text-white font-bold text-xs px-4 py-2.5 rounded-xl shadow-lg shadow-violet-200 flex items-center gap-2 transition-all transform active:scale-95 shrink-0"
          >
            <Plus className="w-4 h-4" /> Evaluate Vendor
          </button>
        )}
      </div>

      {/* Auto-Flagged Warning Banner */}
      {evaluations.some(e => e.underReviewFlag) && (
        <div className="bg-amber-50 border border-amber-200 p-4 rounded-xl flex items-center gap-3 text-amber-800 text-xs">
          <AlertTriangle className="w-5 h-5 text-[#F59E0B] shrink-0" />
          <div>
            <span className="font-bold">Smart Intelligence Alert:</span> 1 or more vendors have been auto-flagged for compliance review due to consecutive overall scores falling below the 3.0 threshold.
          </div>
        </div>
      )}

      {/* Scorecard Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {evaluations.map((evalItem) => (
          <div 
            key={evalItem.id}
            className={`bg-white rounded-xl p-6 border shadow-soft transition-all duration-300 ${
              evalItem.underReviewFlag
                ? 'border-amber-300 ring-2 ring-amber-100'
                : 'border-[#DDD6FE] hover:border-[#7C3AED]'
            }`}
          >
            <div className="flex items-start justify-between mb-4">
              <div>
                <h3 className="font-bold text-gray-900 text-base">{evalItem.vendorName}</h3>
                <p className="text-xs text-gray-400 mt-0.5">Evaluated on {evalItem.evaluationDate}</p>
              </div>

              {/* Overall Score Circle */}
              <div className="w-14 h-14 rounded-2xl bg-gradient-to-tr from-[#7C3AED] to-[#A78BFA] text-white flex flex-col items-center justify-center shadow-lg shadow-violet-200 shrink-0">
                <span className="text-base font-extrabold leading-none">{evalItem.overallScore}</span>
                <span className="text-[9px] font-semibold text-violet-100 uppercase mt-0.5">/ 5.0</span>
              </div>
            </div>

            {/* Auto-Flagged Warning Pill */}
            {evalItem.underReviewFlag && (
              <div className="mb-4 bg-rose-50 border border-rose-200 text-[#EF4444] text-[11px] font-bold px-3 py-1.5 rounded-lg flex items-center gap-1.5">
                <AlertTriangle className="w-3.5 h-3.5" /> Auto-Flagged: Score Below 3.0 Threshold
              </div>
            )}

            {/* Score Progress Bars */}
            <div className="space-y-3 my-4 bg-[#F5F3FF] p-4 rounded-xl border border-[#DDD6FE]">
              {/* Quality Score Bar */}
              <div>
                <div className="flex justify-between text-xs font-semibold text-gray-700 mb-1">
                  <span>Quality Rating (40%)</span>
                  <span className="text-[#7C3AED]">{evalItem.qualityScore} / 5.0</span>
                </div>
                <div className="w-full bg-violet-200 h-2 rounded-full overflow-hidden">
                  <div 
                    className="bg-gradient-to-r from-[#7C3AED] to-[#A78BFA] h-full rounded-full transition-all duration-500"
                    style={{ width: `${(evalItem.qualityScore / 5) * 100}%` }}
                  />
                </div>
              </div>

              {/* Delivery Score Bar */}
              <div>
                <div className="flex justify-between text-xs font-semibold text-gray-700 mb-1">
                  <span>Delivery Timeliness (35%)</span>
                  <span className="text-[#7C3AED]">{evalItem.deliveryScore} / 5.0</span>
                </div>
                <div className="w-full bg-violet-200 h-2 rounded-full overflow-hidden">
                  <div 
                    className="bg-gradient-to-r from-[#7C3AED] to-[#A78BFA] h-full rounded-full transition-all duration-500"
                    style={{ width: `${(evalItem.deliveryScore / 5) * 100}%` }}
                  />
                </div>
              </div>

              {/* Price Score Bar */}
              <div>
                <div className="flex justify-between text-xs font-semibold text-gray-700 mb-1">
                  <span>Price Competitiveness (25%)</span>
                  <span className="text-[#7C3AED]">{evalItem.priceScore} / 5.0</span>
                </div>
                <div className="w-full bg-violet-200 h-2 rounded-full overflow-hidden">
                  <div 
                    className="bg-gradient-to-r from-[#7C3AED] to-[#A78BFA] h-full rounded-full transition-all duration-500"
                    style={{ width: `${(evalItem.priceScore / 5) * 100}%` }}
                  />
                </div>
              </div>
            </div>

            <p className="text-xs text-gray-600 italic bg-gray-50 p-2.5 rounded-lg border border-gray-200">
              "{evalItem.remarks}"
            </p>
          </div>
        ))}
      </div>

      {/* EVALUATION FORM MODAL */}
      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Submit Vendor Evaluation Scorecard">
        <form onSubmit={handleEvaluateVendor} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">Select Vendor</label>
            <select
              value={evalForm.vendorName}
              onChange={(e) => setEvalForm({ ...evalForm, vendorName: e.target.value })}
              className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
            >
              <option value="Nexus IT Hardware Solutions">Nexus IT Hardware Solutions</option>
              <option value="Acme Global Tech Pvt Ltd">Acme Global Tech Pvt Ltd</option>
              <option value="Vanguard Office Supplies">Vanguard Office Supplies</option>
            </select>
          </div>

          <div className="space-y-3 bg-[#F5F3FF] p-4 rounded-xl border border-[#DDD6FE]">
            <div>
              <div className="flex justify-between text-xs font-semibold text-gray-700 mb-1">
                <span>Quality Score (40% weight)</span>
                <span className="text-[#7C3AED] font-bold">{evalForm.qualityScore}</span>
              </div>
              <input
                type="range"
                min="1.0"
                max="5.0"
                step="0.1"
                value={evalForm.qualityScore}
                onChange={(e) => setEvalForm({ ...evalForm, qualityScore: e.target.value })}
                className="w-full accent-[#7C3AED]"
              />
            </div>

            <div>
              <div className="flex justify-between text-xs font-semibold text-gray-700 mb-1">
                <span>Delivery Timeliness Score (35% weight)</span>
                <span className="text-[#7C3AED] font-bold">{evalForm.deliveryScore}</span>
              </div>
              <input
                type="range"
                min="1.0"
                max="5.0"
                step="0.1"
                value={evalForm.deliveryScore}
                onChange={(e) => setEvalForm({ ...evalForm, deliveryScore: e.target.value })}
                className="w-full accent-[#7C3AED]"
              />
            </div>

            <div>
              <div className="flex justify-between text-xs font-semibold text-gray-700 mb-1">
                <span>Price Competitiveness Score (25% weight)</span>
                <span className="text-[#7C3AED] font-bold">{evalForm.priceScore}</span>
              </div>
              <input
                type="range"
                min="1.0"
                max="5.0"
                step="0.1"
                value={evalForm.priceScore}
                onChange={(e) => setEvalForm({ ...evalForm, priceScore: e.target.value })}
                className="w-full accent-[#7C3AED]"
              />
            </div>

            <div className="pt-2 border-t border-[#DDD6FE] flex justify-between items-center text-xs font-bold text-gray-900">
              <span>Calculated Overall Score:</span>
              <span className="text-base text-[#7C3AED]">
                {calculateOverall(evalForm.qualityScore, evalForm.deliveryScore, evalForm.priceScore)} / 5.0
              </span>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-gray-700 mb-1">Auditor Remarks</label>
            <textarea
              rows="3"
              value={evalForm.remarks}
              onChange={(e) => setEvalForm({ ...evalForm, remarks: e.target.value })}
              className="w-full bg-[#F5F3FF] text-xs text-gray-900 rounded-xl p-3 border border-[#DDD6FE] focus:outline-none focus:ring-2 focus:ring-[#7C3AED]"
              placeholder="Comments on quality, SLA compliance, or pricing..."
            />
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
              Submit Evaluation Scorecard
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

export default VendorEvaluationPage;
