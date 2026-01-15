'use client';

import { useState } from 'react';
import { stripeApi } from '@/lib/api/stripe-service';
import { EscrowPayment, Milestone } from '@/lib/api';
import EscrowTimeline, { EscrowStatusBadge } from './EscrowTimeline';
import EscrowPaymentForm from './EscrowPaymentForm';
import {
  BanknotesIcon,
  ShieldCheckIcon,
  ExclamationTriangleIcon,
  CheckCircleIcon,
  ArrowPathIcon,
  CurrencyDollarIcon,
  ClockIcon
} from '@heroicons/react/24/outline';

interface EscrowDashboardProps {
  escrow: EscrowPayment;
  userRole: 'buyer' | 'seller';
  onRefresh: () => void;
}

export default function EscrowDashboard({ escrow, userRole, onRefresh }: EscrowDashboardProps) {
  const [showPaymentForm, setShowPaymentForm] = useState(false);
  const [processingMilestone, setProcessingMilestone] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: escrow.currency || 'USD'
    }).format(amount);
  };

  const handleCompleteMilestone = async (milestoneId: number) => {
    setProcessingMilestone(milestoneId);
    try {
      await import('@/lib/api').then(m => m.escrowApi.completeMilestone(milestoneId));
      onRefresh();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to complete milestone');
    } finally {
      setProcessingMilestone(null);
    }
  };

  const handleReleaseMilestone = async (milestoneId: number) => {
    setProcessingMilestone(milestoneId);
    try {
      await stripeApi.releaseMilestonePayment(milestoneId);
      onRefresh();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to release payment');
    } finally {
      setProcessingMilestone(null);
    }
  };

  const handlePaymentSuccess = () => {
    setShowPaymentForm(false);
    onRefresh();
  };

  if (showPaymentForm && escrow.status === 'PENDING') {
    return (
      <EscrowPaymentForm
        escrow={escrow}
        onSuccess={handlePaymentSuccess}
        onCancel={() => setShowPaymentForm(false)}
      />
    );
  }

  return (
    <div className="space-y-6">
      {error && (
        <div className="bg-red-500/10 border border-red-500/30 rounded-xl p-4 flex items-center gap-3">
          <ExclamationTriangleIcon className="w-6 h-6 text-red-400" />
          <span className="text-red-400">{error}</span>
          <button onClick={() => setError(null)} className="ml-auto text-red-400 hover:text-red-300">
            Dismiss
          </button>
        </div>
      )}

      <div className="bg-slate-900 rounded-2xl overflow-hidden">
        <div className={`p-6 ${
          escrow.status === 'FUNDED' || escrow.status === 'PARTIALLY_RELEASED' 
            ? 'bg-gradient-to-r from-green-600 to-emerald-600'
            : escrow.status === 'FULLY_RELEASED'
            ? 'bg-gradient-to-r from-blue-600 to-indigo-600'
            : escrow.status === 'DISPUTED'
            ? 'bg-gradient-to-r from-red-600 to-rose-600'
            : 'bg-gradient-to-r from-slate-600 to-slate-700'
        }`}>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3 text-white">
              <BanknotesIcon className="w-8 h-8" />
              <div>
                <h2 className="text-xl font-bold">Escrow #{escrow.id}</h2>
                <p className="text-white/80 text-sm">
                  {userRole === 'buyer' ? `Paying to ${escrow.payeeName}` : `Receiving from ${escrow.payerName}`}
                </p>
              </div>
            </div>
            <EscrowStatusBadge status={escrow.status} />
          </div>
        </div>

        <div className="p-6">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
            <div className="bg-slate-800/50 rounded-xl p-4">
              <div className="flex items-center gap-2 text-slate-400 text-sm mb-1">
                <CurrencyDollarIcon className="w-4 h-4" />
                Total
              </div>
              <p className="text-xl font-bold text-white">{formatCurrency(escrow.totalAmount)}</p>
            </div>
            <div className="bg-slate-800/50 rounded-xl p-4">
              <div className="flex items-center gap-2 text-slate-400 text-sm mb-1">
                <ShieldCheckIcon className="w-4 h-4" />
                In Escrow
              </div>
              <p className="text-xl font-bold text-amber-500">{formatCurrency(escrow.heldAmount)}</p>
            </div>
            <div className="bg-slate-800/50 rounded-xl p-4">
              <div className="flex items-center gap-2 text-slate-400 text-sm mb-1">
                <CheckCircleIcon className="w-4 h-4" />
                Released
              </div>
              <p className="text-xl font-bold text-green-500">{formatCurrency(escrow.releasedAmount)}</p>
            </div>
            <div className="bg-slate-800/50 rounded-xl p-4">
              <div className="flex items-center gap-2 text-slate-400 text-sm mb-1">
                <ClockIcon className="w-4 h-4" />
                Progress
              </div>
              <p className="text-xl font-bold text-blue-500">
                {escrow.totalAmount > 0 
                  ? Math.round((escrow.releasedAmount / escrow.totalAmount) * 100) 
                  : 0}%
              </p>
            </div>
          </div>

          {escrow.status === 'PENDING' && userRole === 'buyer' && (
            <button
              onClick={() => setShowPaymentForm(true)}
              className="w-full py-4 bg-gradient-to-r from-amber-500 to-orange-500 text-white font-semibold rounded-xl hover:from-amber-600 hover:to-orange-600 transition-all flex items-center justify-center gap-2 mb-6"
            >
              <BanknotesIcon className="w-5 h-5" />
              Fund Escrow
            </button>
          )}

          {escrow.status === 'PAYMENT_INITIATED' && (
            <div className="bg-amber-500/10 border border-amber-500/30 rounded-xl p-4 mb-6 flex items-center gap-3">
              <ArrowPathIcon className="w-6 h-6 text-amber-500 animate-spin" />
              <span className="text-amber-400">Payment is being processed...</span>
            </div>
          )}
        </div>
      </div>

      <div className="bg-slate-900 rounded-2xl p-6">
        <h3 className="text-lg font-semibold text-white mb-4">Payment Milestones</h3>
        
        <div className="space-y-4">
          {escrow.milestones
            .sort((a, b) => a.sequenceOrder - b.sequenceOrder)
            .map((milestone) => (
              <MilestoneCard
                key={milestone.id}
                milestone={milestone}
                currency={escrow.currency}
                userRole={userRole}
                escrowStatus={escrow.status}
                processing={processingMilestone === milestone.id}
                onComplete={() => handleCompleteMilestone(milestone.id)}
                onRelease={() => handleReleaseMilestone(milestone.id)}
              />
            ))}
        </div>
      </div>
    </div>
  );
}

function MilestoneCard({
  milestone,
  currency,
  userRole,
  escrowStatus,
  processing,
  onComplete,
  onRelease
}: {
  milestone: Milestone;
  currency: string;
  userRole: 'buyer' | 'seller';
  escrowStatus: string;
  processing: boolean;
  onComplete: () => void;
  onRelease: () => void;
}) {
  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency || 'USD'
    }).format(amount);
  };

  const getStatusBg = (status: string) => {
    switch (status) {
      case 'RELEASED': return 'bg-green-500/10 border-green-500/30';
      case 'COMPLETED': return 'bg-blue-500/10 border-blue-500/30';
      case 'IN_PROGRESS': return 'bg-amber-500/10 border-amber-500/30';
      default: return 'bg-slate-800/50 border-slate-700';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'RELEASED': return <CheckCircleIcon className="w-5 h-5 text-green-500" />;
      case 'COMPLETED': return <ShieldCheckIcon className="w-5 h-5 text-blue-500" />;
      case 'IN_PROGRESS': return <ArrowPathIcon className="w-5 h-5 text-amber-500 animate-spin" />;
      default: return <ClockIcon className="w-5 h-5 text-slate-500" />;
    }
  };

  const canFundEscrow = escrowStatus === 'FUNDED' || escrowStatus === 'PARTIALLY_RELEASED';
  const canComplete = userRole === 'seller' && (milestone.status === 'PENDING' || milestone.status === 'IN_PROGRESS') && canFundEscrow;
  const canRelease = userRole === 'buyer' && milestone.status === 'COMPLETED' && canFundEscrow;

  return (
    <div className={`p-4 rounded-xl border ${getStatusBg(milestone.status)}`}>
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-3">
          {getStatusIcon(milestone.status)}
          <div>
            <h4 className="font-semibold text-white">{milestone.name}</h4>
            <p className="text-sm text-slate-400">{milestone.milestoneType.replace(/_/g, ' ')}</p>
            {milestone.completedAt && (
              <p className="text-xs text-slate-500 mt-1">
                Completed: {new Date(milestone.completedAt).toLocaleDateString()}
              </p>
            )}
            {milestone.releasedAt && (
              <p className="text-xs text-green-500 mt-1">
                Released: {new Date(milestone.releasedAt).toLocaleDateString()}
              </p>
            )}
          </div>
        </div>
        <div className="text-right">
          <p className="text-lg font-bold text-white">{formatCurrency(milestone.amount)}</p>
          <p className="text-xs text-slate-400">{milestone.percentage}%</p>
        </div>
      </div>

      {(canComplete || canRelease) && (
        <div className="mt-4 pt-3 border-t border-slate-700">
          {canComplete && (
            <button
              onClick={onComplete}
              disabled={processing}
              className="w-full py-2.5 bg-blue-600 text-white text-sm font-medium rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 flex items-center justify-center gap-2"
            >
              {processing ? (
                <>
                  <ArrowPathIcon className="w-4 h-4 animate-spin" />
                  Processing...
                </>
              ) : (
                <>
                  <CheckCircleIcon className="w-4 h-4" />
                  Mark as Completed
                </>
              )}
            </button>
          )}
          {canRelease && (
            <button
              onClick={onRelease}
              disabled={processing}
              className="w-full py-2.5 bg-green-600 text-white text-sm font-medium rounded-lg hover:bg-green-700 transition-colors disabled:opacity-50 flex items-center justify-center gap-2"
            >
              {processing ? (
                <>
                  <ArrowPathIcon className="w-4 h-4 animate-spin" />
                  Releasing...
                </>
              ) : (
                <>
                  <BanknotesIcon className="w-4 h-4" />
                  Release Payment
                </>
              )}
            </button>
          )}
        </div>
      )}
    </div>
  );
}
