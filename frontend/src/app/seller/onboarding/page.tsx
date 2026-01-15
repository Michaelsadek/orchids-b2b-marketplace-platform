'use client';

import { useEffect } from 'react';
import { useSearchParams, useRouter } from 'next/navigation';
import SellerOnboarding from '@/components/escrow/SellerOnboarding';
import Navbar from '@/components/layout/Navbar';

export default function SellerOnboardingPage() {
  const searchParams = useSearchParams();
  const router = useRouter();
  const refresh = searchParams.get('refresh');

  useEffect(() => {
    if (refresh === 'true') {
      window.history.replaceState({}, '', '/seller/onboarding');
    }
  }, [refresh]);

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-950 via-slate-900 to-slate-950">
      <Navbar />
      <main className="container mx-auto px-4 py-8 max-w-2xl">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-white mb-2">Payment Setup</h1>
          <p className="text-slate-400">Configure your account to receive payments from buyers</p>
        </div>
        
        <SellerOnboarding onComplete={() => router.push('/seller')} />
      </main>
    </div>
  );
}
