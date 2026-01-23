'use client';

import React, { useState } from 'react';
import api from '@/lib/api/api';

interface KycWizardProps {
  onComplete?: () => void;
}

export const KycWizard = ({ onComplete }: KycWizardProps) => {
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    idNumber: '',
    address: '',
    tradeIntent: '',
  });
  const [step, setStep] = useState(1);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleFileUpload = async (e: React.ChangeEvent<HTMLInputElement>, docType: string) => {
    if (!e.target.files?.[0]) return;
    const file = e.target.files[0];
    const uploadData = new FormData();
    uploadData.append('file', file);
    uploadData.append('docType', docType);

    try {
      await api.post('/onboarding/documents', uploadData);
      alert(`${docType} uploaded successfully`);
    } catch (error) {
      alert('Upload failed');
    }
  };

  const handleSubmit = async () => {
    try {
      await api.post('/onboarding/kyc', formData);
      alert('KYC submission successful! Awaiting admin review.');
    } catch (error) {
      alert('Submission failed');
    }
  };

  return (
    <div className="bg-white p-8 rounded shadow-lg max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold mb-6">Individual KYC Verification</h2>

      {step === 1 && (
        <div className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <input name="firstName" placeholder="First Name" className="border p-2 rounded" onChange={handleInputChange} />
            <input name="lastName" placeholder="Last Name" className="border p-2 rounded" onChange={handleInputChange} />
          </div>
          <input name="idNumber" placeholder="Government ID Number" className="w-full border p-2 rounded" onChange={handleInputChange} />
          <textarea name="address" placeholder="Full Residential Address" className="w-full border p-2 rounded" onChange={handleInputChange} />
          <textarea name="tradeIntent" placeholder="Trade Intent Declaration" className="w-full border p-2 rounded" onChange={handleInputChange} />
          <button onClick={() => setStep(2)} className="bg-blue-600 text-white px-6 py-2 rounded">Next: Upload Documents</button>
        </div>
      )}

      {step === 2 && (
        <div className="space-y-6">
          <div>
            <label className="block font-medium mb-2">Government ID (Passport/National ID)</label>
            <input type="file" onChange={(e) => handleFileUpload(e, 'ID_CARD')} />
          </div>
          <div>
            <label className="block font-medium mb-2">Proof of Address (Utility Bill)</label>
            <input type="file" onChange={(e) => handleFileUpload(e, 'ADDRESS_PROOF')} />
          </div>
          <div>
            <label className="block font-medium mb-2">Selfie with ID (Liveness Check)</label>
            <input type="file" onChange={(e) => handleFileUpload(e, 'SELFIE_LIVENESS')} />
          </div>
          <div className="flex justify-between">
            <button onClick={() => setStep(1)} className="text-blue-600">Back</button>
            <button onClick={handleSubmit} className="bg-green-600 text-white px-6 py-2 rounded">Submit for Verification</button>
          </div>
        </div>
      )}
    </div>
  );
};
