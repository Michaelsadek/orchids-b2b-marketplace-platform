'use client';

import { Suspense } from 'react';
import { useSearchParams } from 'next/navigation';
import { CheckCircleIcon, ArrowLeftIcon } from '@heroicons/react/24/outline';
import Link from 'next/link';
import { Navbar } from '@/components/layout/Navbar';

function OnboardingCompleteContent() {
  const searchParams = useSearchParams();
  const companyId = searchParams.get('company');

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-950 via-slate-900 to-slate-950">
      <Navbar />
      <main className="container mx-auto px-4 py-16 max-w-2xl">
        <div className="bg-slate-900 rounded-2xl overflow-hidden">
          <div className="bg-gradient-to-r from-green-600 to-emerald-600 p-8 text-center">
            <div className="w-20 h-20 bg-white/20 rounded-full flex items-center justify-center mx-auto mb-4">
              <CheckCircleIcon className="w-12 h-12 text-white" />
            </div>
            <h1 className="text-2xl font-bold text-white mb-2">Setup Complete!</h1>
            <p className="text-green-100">Your payment account is now ready</p>
          </div>

          <div className="p-8 space-y-6">
            <div className="bg-slate-800/50 rounded-xl p-4">
              <h3 className="font-semibold text-white mb-2">What's next?</h3>
              <ul className="space-y-2 text-slate-300 text-sm">
                <li className="flex items-start gap-2">
                  <CheckCircleIcon className="w-5 h-5 text-green-500 flex-shrink-0 mt-0.5" />
                  <span>You can now receive payments from buyers through our escrow system</span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircleIcon className="w-5 h-5 text-green-500 flex-shrink-0 mt-0.5" />
                  <span>Funds will be transferred to your bank account after milestone completion</span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircleIcon className="w-5 h-5 text-green-500 flex-shrink-0 mt-0.5" />
                  <span>Access your Stripe dashboard to manage payouts and view transactions</span>
                </li>
              </ul>
            </div>

            <div className="flex gap-4">
              <Link
                href="/seller"
                className="flex-1 py-3 bg-slate-700 text-white rounded-xl hover:bg-slate-600 transition-colors flex items-center justify-center gap-2"
              >
                <ArrowLeftIcon className="w-5 h-5" />
                Back to Dashboard
              </Link>
              <Link
                href="/seller/onboarding"
                className="flex-1 py-3 bg-gradient-to-r from-green-500 to-emerald-500 text-white font-semibold rounded-xl hover:from-green-600 hover:to-emerald-600 transition-all flex items-center justify-center gap-2"
              >
                View Account Status
              </Link>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}

export default function OnboardingCompletePage() {
  return (
    <Suspense fallback={<div className="min-h-screen bg-slate-950 flex items-center justify-center"><div className="animate-spin w-8 h-8 border-4 border-green-500 border-t-transparent rounded-full"></div></div>}>
      <OnboardingCompleteContent />
    </Suspense>
  );
}
