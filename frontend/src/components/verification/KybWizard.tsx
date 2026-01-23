'use client';

import React, { useState } from 'react';
import api from '@/lib/api/api';

interface KybWizardProps {
  onComplete?: () => void;
}

export const KybWizard = ({ onComplete }: KybWizardProps) => {
  const [formData, setFormData] = useState({
    companyName: '',
    registrationNumber: '',
    taxVatId: '',
    companyType: 'EXPORTER',
    address: '',
    website: '',
  });
  const [step, setStep] = useState(1);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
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
      await api.post('/onboarding/kyb', formData);
      alert('KYB submission successful! Awaiting admin review.');
    } catch (error) {
      alert('Submission failed');
    }
  };

  return (
    <div className="bg-white p-8 rounded shadow-lg max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold mb-6">Company KYB Verification</h2>

      {step === 1 && (
        <div className="space-y-4">
          <input name="companyName" placeholder="Company Legal Name" className="w-full border p-2 rounded" onChange={handleInputChange} />
          <div className="grid grid-cols-2 gap-4">
            <input name="registrationNumber" placeholder="Business Registration No." className="border p-2 rounded" onChange={handleInputChange} />
            <input name="taxVatId" placeholder="Tax/VAT ID" className="border p-2 rounded" onChange={handleInputChange} />
          </div>
          <select name="companyType" className="w-full border p-2 rounded" onChange={handleInputChange}>
            <option value="EXPORTER">Exporter</option>
            <option value="IMPORTER">Importer</option>
            <option value="SHIPPING_COMPANY">Shipping Company</option>
          </select>
          <textarea name="address" placeholder="Registered Office Address" className="w-full border p-2 rounded" onChange={handleInputChange} />
          <input name="website" placeholder="Company Website (Optional)" className="w-full border p-2 rounded" onChange={handleInputChange} />
          <button onClick={() => setStep(2)} className="bg-blue-600 text-white px-6 py-2 rounded">Next: Upload Business Docs</button>
        </div>
      )}

      {step === 2 && (
        <div className="space-y-6">
          <div>
            <label className="block font-medium mb-2">Business Registration Certificate</label>
            <input type="file" onChange={(e) => handleFileUpload(e, 'BUSINESS_REGISTRATION')} />
          </div>
          <div>
            <label className="block font-medium mb-2">Tax/VAT Certificate</label>
            <input type="file" onChange={(e) => handleFileUpload(e, 'TAX_CERTIFICATE')} />
          </div>
          <div>
            <label className="block font-medium mb-2">Import/Export License</label>
            <input type="file" onChange={(e) => handleFileUpload(e, 'IMPORT_EXPORT_LICENSE')} />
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
