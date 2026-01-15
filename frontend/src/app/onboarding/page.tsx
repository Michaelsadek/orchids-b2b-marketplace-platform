'use client';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useAuthStore } from '@/lib/store/auth-store';
import { kycApi, kybApi, KycPermissions, KybPermissions } from '@/lib/api/verification-service';
import KycWizard from '@/components/verification/KycWizard';
import KybWizard from '@/components/verification/KybWizard';
import VerificationStatus from '@/components/verification/VerificationStatus';
import { 
  BuildingOfficeIcon, 
  UserIcon, 
  ShieldCheckIcon,
  ArrowRightIcon,
  CheckCircleIcon
} from '@heroicons/react/24/outline';

type UserType = 'COMPANY_USER' | 'ASSISTED_TRADER' | null;

export default function OnboardingPage() {
  const router = useRouter();
  const { user } = useAuthStore();
  const [selectedType, setSelectedType] = useState<UserType>(null);
  const [step, setStep] = useState<'select' | 'verify'>('select');
  const [kycStatus, setKycStatus] = useState<KycPermissions | null>(null);
  const [kybStatus, setKybStatus] = useState<KybPermissions | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    checkVerificationStatus();
  }, []);

  const checkVerificationStatus = async () => {
    setLoading(true);
    try {
      const kycRes = await kycApi.getPermissions();
      setKycStatus(kycRes.data.data);
      
      if (user?.companyId) {
        const kybRes = await kybApi.getPermissions(user.companyId);
        setKybStatus(kybRes.data.data);
      }
    } catch (err) {
    } finally {
      setLoading(false);
    }
  };

  const handleTypeSelect = (type: UserType) => {
    setSelectedType(type);
    setStep('verify');
  };

  const handleVerificationComplete = () => {
    router.push('/dashboard');
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="animate-spin w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full"></div>
      </div>
    );
  }

  if (kycStatus?.status === 'APPROVED' || kybStatus?.status === 'APPROVED') {
    return (
      <div className="min-h-screen bg-gray-50 py-12">
        <div className="max-w-2xl mx-auto px-4">
          <div className="bg-white rounded-xl shadow-lg p-8 text-center">
            <div className="w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-4">
              <CheckCircleIcon className="w-8 h-8 text-green-600" />
            </div>
            <h1 className="text-2xl font-bold text-gray-900 mb-2">Verification Complete!</h1>
            <p className="text-gray-600 mb-6">
              Your identity has been verified. You now have full access to all trading features.
            </p>
            <button
              onClick={() => router.push('/dashboard')}
              className="bg-primary-600 text-white px-6 py-3 rounded-lg hover:bg-primary-700 transition-colors"
            >
              Go to Dashboard
            </button>
          </div>
        </div>
      </div>
    );
  }

  if (step === 'select') {
    return (
      <div className="min-h-screen bg-gray-50 py-12">
        <div className="max-w-4xl mx-auto px-4">
          <div className="text-center mb-12">
            <div className="w-16 h-16 bg-primary-100 rounded-full flex items-center justify-center mx-auto mb-4">
              <ShieldCheckIcon className="w-8 h-8 text-primary-600" />
            </div>
            <h1 className="text-3xl font-bold text-gray-900 mb-2">Identity Verification</h1>
            <p className="text-gray-600 max-w-xl mx-auto">
              To ensure a safe trading environment and comply with international trade regulations, 
              we need to verify your identity before you can access trading features.
            </p>
          </div>

          <div className="grid md:grid-cols-2 gap-6">
            <button
              onClick={() => handleTypeSelect('COMPANY_USER')}
              className="bg-white rounded-xl shadow-lg p-6 text-left hover:shadow-xl transition-shadow border-2 border-transparent hover:border-primary-500 group"
            >
              <div className="flex items-start gap-4">
                <div className="w-14 h-14 bg-blue-100 rounded-lg flex items-center justify-center flex-shrink-0">
                  <BuildingOfficeIcon className="w-7 h-7 text-blue-600" />
                </div>
                <div className="flex-1">
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">Company Account</h3>
                  <p className="text-gray-600 text-sm mb-4">
                    For importers, exporters, and shipping companies. Requires business verification (KYB).
                  </p>
                  <ul className="space-y-2 text-sm text-gray-500">
                    <li className="flex items-center gap-2">
                      <CheckCircleIcon className="w-4 h-4 text-green-500" />
                      Direct trading capabilities
                    </li>
                    <li className="flex items-center gap-2">
                      <CheckCircleIcon className="w-4 h-4 text-green-500" />
                      Full platform access
                    </li>
                    <li className="flex items-center gap-2">
                      <CheckCircleIcon className="w-4 h-4 text-green-500" />
                      Company verification badge
                    </li>
                  </ul>
                </div>
              </div>
              <div className="mt-4 flex items-center justify-end text-primary-600 group-hover:translate-x-1 transition-transform">
                <span className="text-sm font-medium">Start KYB Verification</span>
                <ArrowRightIcon className="w-4 h-4 ml-2" />
              </div>
            </button>

            <button
              onClick={() => handleTypeSelect('ASSISTED_TRADER')}
              className="bg-white rounded-xl shadow-lg p-6 text-left hover:shadow-xl transition-shadow border-2 border-transparent hover:border-primary-500 group"
            >
              <div className="flex items-start gap-4">
                <div className="w-14 h-14 bg-purple-100 rounded-lg flex items-center justify-center flex-shrink-0">
                  <UserIcon className="w-7 h-7 text-purple-600" />
                </div>
                <div className="flex-1">
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">Assisted Trader</h3>
                  <p className="text-gray-600 text-sm mb-4">
                    For individuals new to international trade. Platform manages your transactions.
                  </p>
                  <ul className="space-y-2 text-sm text-gray-500">
                    <li className="flex items-center gap-2">
                      <CheckCircleIcon className="w-4 h-4 text-green-500" />
                      Platform-managed trades
                    </li>
                    <li className="flex items-center gap-2">
                      <CheckCircleIcon className="w-4 h-4 text-green-500" />
                      Expert guidance
                    </li>
                    <li className="flex items-center gap-2">
                      <CheckCircleIcon className="w-4 h-4 text-green-500" />
                      Lower risk exposure
                    </li>
                  </ul>
                </div>
              </div>
              <div className="mt-4 flex items-center justify-end text-primary-600 group-hover:translate-x-1 transition-transform">
                <span className="text-sm font-medium">Start KYC Verification</span>
                <ArrowRightIcon className="w-4 h-4 ml-2" />
              </div>
            </button>
          </div>

          <div className="mt-8 bg-blue-50 rounded-lg p-4">
            <h4 className="font-medium text-blue-900 mb-2">Why is verification required?</h4>
            <p className="text-sm text-blue-700">
              TradeHub follows FATF (Financial Action Task Force) standards and World Bank trade compliance 
              guidelines. Verification helps prevent fraud, money laundering, and ensures all traders are 
              legitimate businesses or individuals.
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-4xl mx-auto px-4">
        <button
          onClick={() => setStep('select')}
          className="text-gray-500 hover:text-gray-700 mb-6 flex items-center gap-2"
        >
          &larr; Back to selection
        </button>
        
        {selectedType === 'ASSISTED_TRADER' ? (
          <KycWizard onComplete={handleVerificationComplete} />
        ) : (
          <KybWizard onComplete={handleVerificationComplete} />
        )}
      </div>
    </div>
  );
}
