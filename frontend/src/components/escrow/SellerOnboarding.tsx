'use client';

import { useState, useEffect } from 'react';
import { stripeApi, StripeAccountStatus } from '@/lib/api/stripe-service';
import {
  BuildingOfficeIcon,
  CheckCircleIcon,
  ExclamationTriangleIcon,
  ArrowTopRightOnSquareIcon,
  ArrowPathIcon,
  BanknotesIcon,
  ShieldCheckIcon,
  ClockIcon
} from '@heroicons/react/24/outline';

interface SellerOnboardingProps {
  onComplete?: () => void;
}

export default function SellerOnboarding({ onComplete }: SellerOnboardingProps) {
  const [status, setStatus] = useState<StripeAccountStatus | null>(null);
  const [loading, setLoading] = useState(true);
  const [redirecting, setRedirecting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchStatus = async () => {
    try {
      setLoading(true);
      const response = await stripeApi.getOnboardingStatus();
      setStatus(response.data);
      
      if (response.data.onboardingComplete && onComplete) {
        onComplete();
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to fetch account status');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchStatus();
  }, []);

  const handleStartOnboarding = async () => {
    try {
      setRedirecting(true);
      const response = await stripeApi.startOnboarding();
      window.location.href = response.data.url;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to start onboarding');
      setRedirecting(false);
    }
  };

  const handleContinueOnboarding = async () => {
    try {
      setRedirecting(true);
      const response = await stripeApi.refreshOnboardingLink();
      window.location.href = response.data.url;
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to get onboarding link');
      setRedirecting(false);
    }
  };

  const handleOpenDashboard = async () => {
    try {
      const response = await stripeApi.getDashboardLink();
      window.open(response.data.url, '_blank');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to open dashboard');
    }
  };

  if (loading) {
    return (
      <div className="bg-slate-900 rounded-2xl p-8 text-center">
        <ArrowPathIcon className="w-12 h-12 text-amber-500 animate-spin mx-auto mb-4" />
        <p className="text-slate-300">Loading account status...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-slate-900 rounded-2xl p-8">
        <div className="flex items-center gap-3 text-red-400 mb-4">
          <ExclamationTriangleIcon className="w-6 h-6" />
          <p>{error}</p>
        </div>
        <button
          onClick={fetchStatus}
          className="w-full py-3 bg-slate-700 text-white rounded-xl hover:bg-slate-600 transition-colors"
        >
          Retry
        </button>
      </div>
    );
  }

  if (!status?.hasAccount) {
    return (
      <div className="bg-slate-900 rounded-2xl overflow-hidden">
        <div className="bg-gradient-to-r from-violet-600 to-purple-600 p-6">
          <div className="flex items-center gap-3 text-white">
            <BuildingOfficeIcon className="w-8 h-8" />
            <div>
              <h2 className="text-xl font-bold">Seller Payment Setup</h2>
              <p className="text-violet-100 text-sm">Connect your business to receive payments</p>
            </div>
          </div>
        </div>

        <div className="p-6 space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="bg-slate-800/50 rounded-xl p-4 text-center">
              <BanknotesIcon className="w-8 h-8 text-green-500 mx-auto mb-2" />
              <h3 className="font-semibold text-white mb-1">Direct Payouts</h3>
              <p className="text-slate-400 text-sm">Receive funds directly to your bank</p>
            </div>
            <div className="bg-slate-800/50 rounded-xl p-4 text-center">
              <ShieldCheckIcon className="w-8 h-8 text-blue-500 mx-auto mb-2" />
              <h3 className="font-semibold text-white mb-1">Secure Platform</h3>
              <p className="text-slate-400 text-sm">PCI-DSS compliant payments</p>
            </div>
            <div className="bg-slate-800/50 rounded-xl p-4 text-center">
              <ClockIcon className="w-8 h-8 text-amber-500 mx-auto mb-2" />
              <h3 className="font-semibold text-white mb-1">Fast Setup</h3>
              <p className="text-slate-400 text-sm">Complete in under 10 minutes</p>
            </div>
          </div>

          <div className="bg-slate-800/30 rounded-xl p-4">
            <h4 className="font-semibold text-white mb-3">What you'll need:</h4>
            <ul className="space-y-2 text-slate-300 text-sm">
              <li className="flex items-center gap-2">
                <CheckCircleIcon className="w-5 h-5 text-green-500" />
                Business registration documents
              </li>
              <li className="flex items-center gap-2">
                <CheckCircleIcon className="w-5 h-5 text-green-500" />
                Bank account details
              </li>
              <li className="flex items-center gap-2">
                <CheckCircleIcon className="w-5 h-5 text-green-500" />
                Government-issued ID
              </li>
            </ul>
          </div>

          <button
            onClick={handleStartOnboarding}
            disabled={redirecting}
            className="w-full py-4 bg-gradient-to-r from-violet-500 to-purple-500 text-white font-semibold rounded-xl hover:from-violet-600 hover:to-purple-600 transition-all disabled:opacity-50 flex items-center justify-center gap-2"
          >
            {redirecting ? (
              <>
                <ArrowPathIcon className="w-5 h-5 animate-spin" />
                Redirecting to Stripe...
              </>
            ) : (
              <>
                <ArrowTopRightOnSquareIcon className="w-5 h-5" />
                Start Payment Setup
              </>
            )}
          </button>
        </div>
      </div>
    );
  }

  if (status.onboardingComplete) {
    return (
      <div className="bg-slate-900 rounded-2xl overflow-hidden">
        <div className="bg-gradient-to-r from-green-600 to-emerald-600 p-6">
          <div className="flex items-center gap-3 text-white">
            <CheckCircleIcon className="w-8 h-8" />
            <div>
              <h2 className="text-xl font-bold">Payment Setup Complete</h2>
              <p className="text-green-100 text-sm">You're ready to receive payments</p>
            </div>
          </div>
        </div>

        <div className="p-6 space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div className="bg-slate-800/50 rounded-xl p-4">
              <div className="flex items-center gap-2 mb-1">
                <div className={`w-3 h-3 rounded-full ${status.chargesEnabled ? 'bg-green-500' : 'bg-red-500'}`} />
                <span className="text-slate-400 text-sm">Charges</span>
              </div>
              <p className="text-white font-semibold">
                {status.chargesEnabled ? 'Enabled' : 'Disabled'}
              </p>
            </div>
            <div className="bg-slate-800/50 rounded-xl p-4">
              <div className="flex items-center gap-2 mb-1">
                <div className={`w-3 h-3 rounded-full ${status.payoutsEnabled ? 'bg-green-500' : 'bg-red-500'}`} />
                <span className="text-slate-400 text-sm">Payouts</span>
              </div>
              <p className="text-white font-semibold">
                {status.payoutsEnabled ? 'Enabled' : 'Disabled'}
              </p>
            </div>
          </div>

          <button
            onClick={handleOpenDashboard}
            className="w-full py-3 bg-slate-700 text-white rounded-xl hover:bg-slate-600 transition-colors flex items-center justify-center gap-2"
          >
            <ArrowTopRightOnSquareIcon className="w-5 h-5" />
            Open Stripe Dashboard
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-slate-900 rounded-2xl overflow-hidden">
      <div className="bg-gradient-to-r from-amber-600 to-orange-600 p-6">
        <div className="flex items-center gap-3 text-white">
          <ExclamationTriangleIcon className="w-8 h-8" />
          <div>
            <h2 className="text-xl font-bold">Complete Your Setup</h2>
            <p className="text-amber-100 text-sm">Additional information required</p>
          </div>
        </div>
      </div>

      <div className="p-6 space-y-4">
        {status.currentlyDue && status.currentlyDue.length > 0 && (
          <div className="bg-amber-500/10 border border-amber-500/30 rounded-xl p-4">
            <h4 className="font-semibold text-amber-400 mb-2">Required now:</h4>
            <ul className="space-y-1 text-slate-300 text-sm">
              {status.currentlyDue.map((item, index) => (
                <li key={index} className="flex items-center gap-2">
                  <div className="w-1.5 h-1.5 bg-amber-500 rounded-full" />
                  {item.replace(/_/g, ' ').replace(/\./g, ' > ')}
                </li>
              ))}
            </ul>
          </div>
        )}

        <button
          onClick={handleContinueOnboarding}
          disabled={redirecting}
          className="w-full py-4 bg-gradient-to-r from-amber-500 to-orange-500 text-white font-semibold rounded-xl hover:from-amber-600 hover:to-orange-600 transition-all disabled:opacity-50 flex items-center justify-center gap-2"
        >
          {redirecting ? (
            <>
              <ArrowPathIcon className="w-5 h-5 animate-spin" />
              Redirecting...
            </>
          ) : (
            <>
              <ArrowTopRightOnSquareIcon className="w-5 h-5" />
              Continue Setup
            </>
          )}
        </button>
      </div>
    </div>
  );
}
