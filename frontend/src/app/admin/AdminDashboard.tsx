'use client';

import React, { useState, useEffect } from 'react';
import api from '@/lib/api/api';

export const AdminDashboard = () => {
  const [pendingKyc, setPendingKyc] = useState<any[]>([]);
  const [pendingKyb, setPendingKyb] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchPending();
  }, []);

  const fetchPending = async () => {
    try {
      const [kycRes, kybRes] = await Promise.all([
        api.get('/admin/kyc/pending'),
        api.get('/admin/kyb/pending')
      ]);
      setPendingKyc(kycRes.data);
      setPendingKyb(kybRes.data);
    } catch (error) {
      console.error('Failed to fetch pending reviews');
    } finally {
      setLoading(false);
    }
  };

  const handleReview = async (type: 'kyc' | 'kyb', id: string, approved: boolean) => {
    const notes = prompt('Enter review notes:');
    try {
      await api.post(`/admin/${type}/${id}/review`, { approved, notes });
      alert('Review submitted');
      fetchPending();
    } catch (error) {
      alert('Review failed');
    }
  };

  if (loading) return <div>Loading Admin Panel...</div>;

  return (
    <div className="space-y-10">
      <section>
        <h2 className="text-2xl font-bold mb-4">Pending KYC (Individuals)</h2>
        <div className="bg-white rounded shadow overflow-hidden">
          <table className="w-full text-left">
            <thead className="bg-gray-50 border-b">
              <tr>
                <th className="p-4">Name</th>
                <th className="p-4">ID Number</th>
                <th className="p-4">Email</th>
                <th className="p-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {pendingKyc.map((kyc) => (
                <tr key={kyc.id} className="border-b">
                  <td className="p-4">{kyc.firstName} {kyc.lastName}</td>
                  <td className="p-4">{kyc.idNumber}</td>
                  <td className="p-4">{kyc.user.email}</td>
                  <td className="p-4 text-right space-x-2">
                    <button onClick={() => handleReview('kyc', kyc.id, true)} className="bg-green-100 text-green-700 px-3 py-1 rounded">Approve</button>
                    <button onClick={() => handleReview('kyc', kyc.id, false)} className="bg-red-100 text-red-700 px-3 py-1 rounded">Reject</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section>
        <h2 className="text-2xl font-bold mb-4">Pending KYB (Companies)</h2>
        <div className="bg-white rounded shadow overflow-hidden">
          <table className="w-full text-left">
            <thead className="bg-gray-50 border-b">
              <tr>
                <th className="p-4">Company Name</th>
                <th className="p-4">Reg Number</th>
                <th className="p-4">Type</th>
                <th className="p-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {pendingKyb.map((kyb) => (
                <tr key={kyb.id} className="border-b">
                  <td className="p-4">{kyb.companyName}</td>
                  <td className="p-4">{kyb.registrationNumber}</td>
                  <td className="p-4">{kyb.companyType}</td>
                  <td className="p-4 text-right space-x-2">
                    <button onClick={() => handleReview('kyb', kyb.id, true)} className="bg-green-100 text-green-700 px-3 py-1 rounded">Approve</button>
                    <button onClick={() => handleReview('kyb', kyb.id, false)} className="bg-red-100 text-red-700 px-3 py-1 rounded">Reject</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
};
