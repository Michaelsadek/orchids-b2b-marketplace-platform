'use client';

import { VerificationStatus } from '@/lib/api/verification-service';
import { 
  CheckCircleIcon, 
  ClockIcon, 
  ExclamationTriangleIcon, 
  XCircleIcon,
  ShieldCheckIcon 
} from '@heroicons/react/24/outline';

interface VerificationStatusProps {
  status: VerificationStatus;
  completionPercentage?: number;
  message?: string;
}

const STATUS_CONFIG = {
  NOT_STARTED: {
    icon: ShieldCheckIcon,
    color: 'text-gray-500',
    bgColor: 'bg-gray-100',
    label: 'Not Started',
  },
  PENDING: {
    icon: ClockIcon,
    color: 'text-yellow-600',
    bgColor: 'bg-yellow-100',
    label: 'Pending Review',
  },
  UNDER_REVIEW: {
    icon: ClockIcon,
    color: 'text-blue-600',
    bgColor: 'bg-blue-100',
    label: 'Under Review',
  },
  ADDITIONAL_INFO_REQUIRED: {
    icon: ExclamationTriangleIcon,
    color: 'text-orange-600',
    bgColor: 'bg-orange-100',
    label: 'Info Required',
  },
  APPROVED: {
    icon: CheckCircleIcon,
    color: 'text-green-600',
    bgColor: 'bg-green-100',
    label: 'Verified',
  },
  REJECTED: {
    icon: XCircleIcon,
    color: 'text-red-600',
    bgColor: 'bg-red-100',
    label: 'Rejected',
  },
  SUSPENDED: {
    icon: XCircleIcon,
    color: 'text-red-600',
    bgColor: 'bg-red-100',
    label: 'Suspended',
  },
  EXPIRED: {
    icon: ExclamationTriangleIcon,
    color: 'text-orange-600',
    bgColor: 'bg-orange-100',
    label: 'Expired',
  },
};

export default function VerificationStatusComponent({ 
  status, 
  completionPercentage, 
  message 
}: VerificationStatusProps) {
  const config = STATUS_CONFIG[status];
  const Icon = config.icon;

  return (
    <div className={`rounded-lg p-4 ${config.bgColor}`}>
      <div className="flex items-center gap-3">
        <div className={`w-10 h-10 rounded-full flex items-center justify-center ${config.bgColor}`}>
          <Icon className={`w-6 h-6 ${config.color}`} />
        </div>
        <div className="flex-1">
          <p className={`font-medium ${config.color}`}>{config.label}</p>
          {message && (
            <p className="text-sm text-gray-600 mt-1">{message}</p>
          )}
        </div>
      </div>
      
      {completionPercentage !== undefined && status !== 'APPROVED' && (
        <div className="mt-3">
          <div className="flex justify-between text-sm mb-1">
            <span className="text-gray-600">Completion</span>
            <span className="font-medium">{completionPercentage}%</span>
          </div>
          <div className="w-full bg-gray-200 rounded-full h-2">
            <div 
              className="bg-primary-600 h-2 rounded-full transition-all"
              style={{ width: `${completionPercentage}%` }}
            />
          </div>
        </div>
      )}
    </div>
  );
}

export function VerificationBadge({ status }: { status: VerificationStatus }) {
  const config = STATUS_CONFIG[status];
  const Icon = config.icon;

  return (
    <span className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-xs font-medium ${config.bgColor} ${config.color}`}>
      <Icon className="w-3 h-3" />
      {config.label}
    </span>
  );
}
