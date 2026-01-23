'use client';

import { CheckCircleIcon, TruckIcon, ClockIcon, XCircleIcon } from '@heroicons/react/24/solid';

interface TimelineEvent {
  milestone: string;
  status: string;
  location?: string;
  timestamp: string;
  isCompleted: boolean;
  isCurrent: boolean;
}

interface ShipmentTimelineProps {
  events: TimelineEvent[];
  currentStatus: string;
}

const MILESTONE_ORDER = [
  'ORDER_CONFIRMED',
  'PAYMENT_RECEIVED',
  'PRODUCTION_STARTED',
  'GOODS_READY',
  'INSPECTION_PASSED',
  'SHIPPED',
  'IN_TRANSIT',
  'ARRIVED_AT_PORT',
  'CUSTOMS_SUBMITTED',
  'CUSTOMS_CLEARED',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'ACCEPTED_BY_BUYER'
];

const MILESTONE_LABELS: Record<string, string> = {
  ORDER_CONFIRMED: 'Order Confirmed',
  PAYMENT_RECEIVED: 'Payment Received',
  PRODUCTION_STARTED: 'Production Started',
  GOODS_READY: 'Goods Ready',
  INSPECTION_PASSED: 'Inspection Passed',
  SHIPPED: 'Shipped',
  IN_TRANSIT: 'In Transit',
  ARRIVED_AT_PORT: 'Arrived at Port',
  CUSTOMS_SUBMITTED: 'Customs Submitted',
  CUSTOMS_CLEARED: 'Customs Cleared',
  OUT_FOR_DELIVERY: 'Out for Delivery',
  DELIVERED: 'Delivered',
  ACCEPTED_BY_BUYER: 'Accepted by Buyer',
  EXCEPTION: 'Exception',
  RETURNED: 'Returned'
};

export default function ShipmentTimeline({ events, currentStatus }: ShipmentTimelineProps) {
  // Get list of completed milestones
  const completedMilestones = new Set(events.filter(e => e.isCompleted).map(e => e.milestone));
  const currentMilestone = events.find(e => e.isCurrent)?.milestone;

  // Calculate progress percentage
  const currentIndex = MILESTONE_ORDER.findIndex(m => m === currentMilestone);
  const progressPercent = currentIndex >= 0 ? ((currentIndex + 1) / MILESTONE_ORDER.length) * 100 : 0;

  const getMilestoneStatus = (milestone: string) => {
    if (completedMilestones.has(milestone)) return 'completed';
    if (milestone === currentMilestone) return 'current';
    return 'pending';
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'completed':
        return <CheckCircleIcon className="w-6 h-6 text-green-500" />;
      case 'current':
        return <TruckIcon className="w-6 h-6 text-blue-500 animate-pulse" />;
      default:
        return <ClockIcon className="w-6 h-6 text-gray-300" />;
    }
  };

  const getEventForMilestone = (milestone: string) => {
    return events.find(e => e.milestone === milestone);
  };

  return (
    <div className="bg-white rounded-xl shadow-lg p-6">
      <div className="flex items-center justify-between mb-6">
        <h3 className="text-lg font-semibold text-gray-900">Shipment Timeline</h3>
        <span className="text-sm text-gray-500">
          {Math.round(progressPercent)}% Complete
        </span>
      </div>

      {/* Progress Bar */}
      <div className="mb-8">
        <div className="h-2 bg-gray-200 rounded-full overflow-hidden">
          <div
            className="h-full bg-green-500 transition-all duration-500"
            style={{ width: `${progressPercent}%` }}
          />
        </div>
      </div>

      {/* Timeline */}
      <div className="relative">
        {/* Vertical Line */}
        <div className="absolute left-3 top-0 bottom-0 w-0.5 bg-gray-200" />

        <div className="space-y-6">
          {MILESTONE_ORDER.map((milestone, index) => {
            const status = getMilestoneStatus(milestone);
            const event = getEventForMilestone(milestone);

            return (
              <div key={milestone} className="relative flex items-start gap-4">
                {/* Icon */}
                <div className={`
                  relative z-10 w-6 h-6 rounded-full flex items-center justify-center
                  ${status === 'completed' ? 'bg-green-100' : status === 'current' ? 'bg-blue-100' : 'bg-gray-100'}
                `}>
                  {getStatusIcon(status)}
                </div>

                {/* Content */}
                <div className="flex-1 pb-4">
                  <div className="flex items-center justify-between">
                    <h4 className={`font-medium ${status === 'completed' ? 'text-gray-900' :
                      status === 'current' ? 'text-blue-600' : 'text-gray-400'
                      }`}>
                      {MILESTONE_LABELS[milestone] || milestone}
                    </h4>
                    {event?.timestamp && (
                      <span className="text-xs text-gray-500">
                        {new Date(event.timestamp).toLocaleDateString()}
                      </span>
                    )}
                  </div>

                  {event?.location && (
                    <p className="text-sm text-gray-500 mt-1">{event.location}</p>
                  )}

                  {status === 'current' && (
                    <span className="inline-block mt-2 px-2 py-1 bg-blue-100 text-blue-700 text-xs rounded-full">
                      Current Status
                    </span>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}

// Mini version for lists
export function ShipmentStatusBadge({ status }: { status: string }) {
  const getStatusColor = () => {
    switch (status) {
      case 'DELIVERED':
        return 'bg-green-100 text-green-800';
      case 'IN_TRANSIT':
        return 'bg-blue-100 text-blue-800';
      case 'PROCESSING':
      case 'PACKED':
        return 'bg-yellow-100 text-yellow-800';
      case 'EXCEPTION':
      case 'RETURNED':
        return 'bg-red-100 text-red-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  return (
    <span className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-xs font-medium ${getStatusColor()}`}>
      {status === 'IN_TRANSIT' && <TruckIcon className="w-3 h-3" />}
      {status === 'DELIVERED' && <CheckCircleIcon className="w-3 h-3" />}
      {MILESTONE_LABELS[status] || status}
    </span>
  );
}
