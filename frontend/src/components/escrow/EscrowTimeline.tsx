'use client';

import { EscrowPayment, Milestone } from '@/lib/api';
import { 
  CheckCircleIcon, 
  ClockIcon, 
  LockClosedIcon,
  BanknotesIcon,
  ArrowPathIcon
} from '@heroicons/react/24/outline';

interface EscrowTimelineProps {
  escrow: EscrowPayment;
  onCompleteMilestone?: (milestoneId: number) => void;
  onReleaseMilestone?: (milestoneId: number) => void;
}

export default function EscrowTimeline({ escrow, onCompleteMilestone, onReleaseMilestone }: EscrowTimelineProps) {
  const progressPercent = escrow.totalAmount > 0 
    ? (escrow.releasedAmount / escrow.totalAmount) * 100 
    : 0;

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'RELEASED':
        return <CheckCircleIcon className="w-6 h-6 text-green-500" />;
      case 'COMPLETED':
        return <LockClosedIcon className="w-6 h-6 text-blue-500" />;
      case 'IN_PROGRESS':
        return <ArrowPathIcon className="w-6 h-6 text-yellow-500 animate-spin" />;
      default:
        return <ClockIcon className="w-6 h-6 text-gray-300" />;
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'RELEASED':
        return 'bg-green-50 border-green-200';
      case 'COMPLETED':
        return 'bg-blue-50 border-blue-200';
      case 'IN_PROGRESS':
        return 'bg-yellow-50 border-yellow-200';
      default:
        return 'bg-gray-50 border-gray-200';
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: escrow.currency || 'USD'
    }).format(amount);
  };

  return (
    <div className="bg-white rounded-xl shadow-lg p-6">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h3 className="text-lg font-semibold text-gray-900">Milestone Payments</h3>
          <p className="text-sm text-gray-500">
            {escrow.payerName} → {escrow.payeeName}
          </p>
        </div>
        <div className="text-right">
          <p className="text-2xl font-bold text-gray-900">{formatCurrency(escrow.totalAmount)}</p>
          <p className="text-sm text-gray-500">Total Amount</p>
        </div>
      </div>

      {/* Progress Summary */}
      <div className="grid grid-cols-3 gap-4 mb-6">
        <div className="bg-green-50 rounded-lg p-3 text-center">
          <p className="text-lg font-bold text-green-700">{formatCurrency(escrow.releasedAmount)}</p>
          <p className="text-xs text-green-600">Released</p>
        </div>
        <div className="bg-yellow-50 rounded-lg p-3 text-center">
          <p className="text-lg font-bold text-yellow-700">{formatCurrency(escrow.heldAmount)}</p>
          <p className="text-xs text-yellow-600">In Escrow</p>
        </div>
        <div className="bg-gray-50 rounded-lg p-3 text-center">
          <p className="text-lg font-bold text-gray-700">{Math.round(progressPercent)}%</p>
          <p className="text-xs text-gray-600">Complete</p>
        </div>
      </div>

      {/* Progress Bar */}
      <div className="mb-6">
        <div className="h-3 bg-gray-200 rounded-full overflow-hidden">
          <div 
            className="h-full bg-green-500 transition-all duration-500"
            style={{ width: `${progressPercent}%` }}
          />
        </div>
      </div>

      {/* Milestones */}
      <div className="space-y-4">
        {escrow.milestones
          .sort((a, b) => a.sequenceOrder - b.sequenceOrder)
          .map((milestone) => (
            <MilestoneCard 
              key={milestone.id}
              milestone={milestone}
              currency={escrow.currency}
              onComplete={onCompleteMilestone}
              onRelease={onReleaseMilestone}
            />
          ))}
      </div>

      {/* Status Badge */}
      <div className="mt-6 pt-4 border-t">
        <div className="flex items-center justify-between">
          <span className="text-sm text-gray-500">Escrow Status</span>
          <EscrowStatusBadge status={escrow.status} />
        </div>
      </div>
    </div>
  );
}

function MilestoneCard({ 
  milestone, 
  currency,
  onComplete, 
  onRelease 
}: { 
  milestone: Milestone; 
  currency: string;
  onComplete?: (id: number) => void;
  onRelease?: (id: number) => void;
}) {
  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'RELEASED':
        return <CheckCircleIcon className="w-5 h-5 text-green-500" />;
      case 'COMPLETED':
        return <LockClosedIcon className="w-5 h-5 text-blue-500" />;
      case 'IN_PROGRESS':
        return <ArrowPathIcon className="w-5 h-5 text-yellow-500" />;
      default:
        return <ClockIcon className="w-5 h-5 text-gray-400" />;
    }
  };

  const getStatusBg = (status: string) => {
    switch (status) {
      case 'RELEASED':
        return 'bg-green-50 border-green-200';
      case 'COMPLETED':
        return 'bg-blue-50 border-blue-200';
      case 'IN_PROGRESS':
        return 'bg-yellow-50 border-yellow-200';
      default:
        return 'bg-gray-50 border-gray-200';
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency || 'USD'
    }).format(amount);
  };

  return (
    <div className={`p-4 rounded-lg border ${getStatusBg(milestone.status)}`}>
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-3">
          {getStatusIcon(milestone.status)}
          <div>
            <h4 className="font-medium text-gray-900">{milestone.name}</h4>
            <p className="text-sm text-gray-500">{milestone.description}</p>
            {milestone.completedAt && (
              <p className="text-xs text-gray-400 mt-1">
                Completed: {new Date(milestone.completedAt).toLocaleDateString()}
              </p>
            )}
            {milestone.releasedAt && (
              <p className="text-xs text-green-600 mt-1">
                Released: {new Date(milestone.releasedAt).toLocaleDateString()}
              </p>
            )}
          </div>
        </div>
        <div className="text-right">
          <p className="font-bold text-gray-900">{formatCurrency(milestone.amount)}</p>
          <p className="text-xs text-gray-500">{milestone.percentage}%</p>
        </div>
      </div>

      {/* Action Buttons */}
      {(milestone.status === 'PENDING' || milestone.status === 'IN_PROGRESS') && onComplete && (
        <div className="mt-3 pt-3 border-t border-gray-200">
          <button
            onClick={() => onComplete(milestone.id)}
            className="w-full py-2 px-4 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700 transition-colors"
          >
            Mark as Completed
          </button>
        </div>
      )}

      {milestone.status === 'COMPLETED' && onRelease && (
        <div className="mt-3 pt-3 border-t border-gray-200">
          <button
            onClick={() => onRelease(milestone.id)}
            className="w-full py-2 px-4 bg-green-600 text-white text-sm rounded-lg hover:bg-green-700 transition-colors"
          >
            Release Payment
          </button>
        </div>
      )}
    </div>
  );
}

export function EscrowStatusBadge({ status }: { status: string }) {
  const getStatusColor = () => {
    switch (status) {
      case 'FULLY_RELEASED':
        return 'bg-green-100 text-green-800';
      case 'PARTIALLY_RELEASED':
        return 'bg-blue-100 text-blue-800';
      case 'FUNDED':
        return 'bg-yellow-100 text-yellow-800';
      case 'PENDING':
        return 'bg-gray-100 text-gray-800';
      case 'DISPUTED':
        return 'bg-red-100 text-red-800';
      case 'REFUNDED':
        return 'bg-purple-100 text-purple-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  const getStatusLabel = () => {
    switch (status) {
      case 'FULLY_RELEASED':
        return 'Fully Released';
      case 'PARTIALLY_RELEASED':
        return 'Partially Released';
      case 'FUNDED':
        return 'Funded';
      case 'PENDING':
        return 'Pending';
      case 'DISPUTED':
        return 'Disputed';
      case 'REFUNDED':
        return 'Refunded';
      default:
        return status;
    }
  };

  return (
    <span className={`inline-flex items-center gap-1 px-3 py-1 rounded-full text-sm font-medium ${getStatusColor()}`}>
      {status === 'FULLY_RELEASED' && <CheckCircleIcon className="w-4 h-4" />}
      {status === 'FUNDED' && <BanknotesIcon className="w-4 h-4" />}
      {getStatusLabel()}
    </span>
  );
}
