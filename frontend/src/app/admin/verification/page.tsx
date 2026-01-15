'use client';

import { useState, useEffect } from 'react';
import { KycResponse, KybResponse, VerificationStatus } from '@/lib/api/verification-service';
import { api, escrowApi } from '@/lib/api';
import { VerificationBadge } from '@/components/verification/VerificationStatus';
import { 
  ShieldCheckIcon, 
  UserGroupIcon, 
  BuildingOfficeIcon,
  ExclamationTriangleIcon,
  CheckCircleIcon,
  XCircleIcon,
  ClockIcon,
  MagnifyingGlassIcon,
  EyeIcon,
  CurrencyDollarIcon,
  ScaleIcon
} from '@heroicons/react/24/outline';

interface AdminStats {
  pendingKyc: number;
  pendingKyb: number;
  highRiskCount: number;
  activeDisputes: number;
  totalEscrowVolume: number;
}

export default function AdminVerificationDashboard() {
  const [activeTab, setActiveTab] = useState<'kyc' | 'kyb' | 'escrow' | 'disputes'>('kyc');
  const [kycReviews, setKycReviews] = useState<KycResponse[]>([]);
  const [kybReviews, setKybReviews] = useState<KybResponse[]>([]);
  const [escrows, setEscrows] = useState<any[]>([]);
  const [disputes, setDisputes] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState<AdminStats>({
    pendingKyc: 0,
    pendingKyb: 0,
    highRiskCount: 0,
    activeDisputes: 0,
    totalEscrowVolume: 0
  });
  const [selectedReview, setSelectedReview] = useState<any | null>(null);
  const [reviewNotes, setReviewNotes] = useState('');
  const [filterStatus, setFilterStatus] = useState<string>('PENDING');

  useEffect(() => {
    fetchData();
  }, [activeTab, filterStatus]);

  const fetchData = async () => {
    setLoading(true);
    try {
      if (activeTab === 'kyc') {
        const res = await api.get(`/kyc/admin/pending?page=0&size=50`);
        setKycReviews(res.data.data.content || []);
        setStats(prev => ({ ...prev, pendingKyc: res.data.data.totalElements || 0 }));
      } else if (activeTab === 'kyb') {
        const res = await api.get(`/kyb/admin/pending?page=0&size=50`);
        setKybReviews(res.data.data.content || []);
        setStats(prev => ({ ...prev, pendingKyb: res.data.data.totalElements || 0 }));
      } else if (activeTab === 'escrow') {
        const res = await escrowApi.adminGetAllEscrows();
        setEscrows(res.data.content || []);
      } else if (activeTab === 'disputes') {
        const res = await escrowApi.adminGetDisputes();
        setDisputes(res.data.content || []);
      }

      // Fetch overall stats
      const statsRes = await api.get('/admin/stats');
      setStats(prev => ({
        ...prev,
        activeDisputes: statsRes.data.activeDisputes || 0,
        totalEscrowVolume: statsRes.data.totalEscrows || 0
      }));

    } catch (err) {
      console.error('Failed to fetch admin data', err);
    } finally {
      setLoading(false);
    }
  };

  const handleReview = async (type: 'kyc' | 'kyb', id: number, decision: VerificationStatus) => {
    try {
      const endpoint = type === 'kyc' ? `/kyc/admin/${id}/review` : `/kyb/admin/${id}/review`;
      await api.post(endpoint, {
        decision,
        verificationNotes: reviewNotes
      });
      setSelectedReview(null);
      setReviewNotes('');
      fetchData();
    } catch (err) {
      alert('Failed to submit review');
    }
  };

  const handleRefund = async (escrowId: number) => {
    const reason = prompt('Enter reason for refund:');
    if (!reason) return;
    
    try {
      await escrowApi.adminRefundEscrow(escrowId, reason);
      alert('Refund processed successfully');
      fetchData();
    } catch (err) {
      alert('Failed to process refund');
    }
  };

  const getRiskBadge = (score: number) => {
    if (score < 30) return <span className="px-2 py-1 bg-green-100 text-green-700 rounded-full text-xs">Low</span>;
    if (score < 50) return <span className="px-2 py-1 bg-yellow-100 text-yellow-700 rounded-full text-xs">Medium</span>;
    if (score < 70) return <span className="px-2 py-1 bg-orange-100 text-orange-700 rounded-full text-xs">High</span>;
    return <span className="px-2 py-1 bg-red-100 text-red-700 rounded-full text-xs">Critical</span>;
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <div className="flex items-center gap-3">
            <ShieldCheckIcon className="w-8 h-8 text-primary-600" />
            <div>
              <h1 className="text-2xl font-bold text-gray-900">Admin Command Center</h1>
              <p className="text-sm text-gray-500">KYC/KYB Verification & Escrow Oversight</p>
            </div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
          <div className="bg-white rounded-lg shadow p-4 border-l-4 border-yellow-500">
            <p className="text-sm text-gray-500 font-medium">Pending Verifications</p>
            <p className="text-2xl font-bold text-gray-900">{stats.pendingKyc + stats.pendingKyb}</p>
          </div>
          <div className="bg-white rounded-lg shadow p-4 border-l-4 border-red-500">
            <p className="text-sm text-gray-500 font-medium">Active Disputes</p>
            <p className="text-2xl font-bold text-gray-900">{stats.activeDisputes}</p>
          </div>
          <div className="bg-white rounded-lg shadow p-4 border-l-4 border-green-500">
            <p className="text-sm text-gray-500 font-medium">Total Escrows</p>
            <p className="text-2xl font-bold text-gray-900">{stats.totalEscrowVolume}</p>
          </div>
          <div className="bg-white rounded-lg shadow p-4 border-l-4 border-blue-500">
            <p className="text-sm text-gray-500 font-medium">Risk Alerts</p>
            <p className="text-2xl font-bold text-gray-900">{stats.highRiskCount}</p>
          </div>
        </div>

        <div className="bg-white rounded-lg shadow">
          <div className="border-b">
            <nav className="flex overflow-x-auto">
              {[
                { id: 'kyc', name: 'KYC Reviews', icon: UserGroupIcon },
                { id: 'kyb', name: 'KYB Reviews', icon: BuildingOfficeIcon },
                { id: 'escrow', name: 'Escrow Monitoring', icon: CurrencyDollarIcon },
                { id: 'disputes', name: 'Disputes', icon: ScaleIcon },
              ].map((tab) => (
                <button
                  key={tab.id}
                  onClick={() => setActiveTab(tab.id as any)}
                  className={`px-6 py-4 text-sm font-medium border-b-2 flex items-center whitespace-nowrap ${
                    activeTab === tab.id
                      ? 'border-primary-600 text-primary-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700'
                  }`}
                >
                  <tab.icon className="w-5 h-5 mr-2" />
                  {tab.name}
                </button>
              ))}
            </nav>
          </div>

          <div className="p-4 border-b bg-gray-50 flex items-center justify-between">
            <div className="relative flex-1 max-w-md">
              <MagnifyingGlassIcon className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
              <input
                type="text"
                placeholder="Search..."
                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500"
              />
            </div>
          </div>

          {loading ? (
            <div className="p-12 text-center">
              <div className="animate-spin w-10 h-10 border-4 border-primary-600 border-t-transparent rounded-full mx-auto"></div>
              <p className="mt-4 text-gray-500">Loading records...</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              {activeTab === 'kyc' && (
                <table className="w-full">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">User ID</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Risk</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Submitted</th>
                      <th className="px-6 py-3 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {kycReviews.map((kyc) => (
                      <tr key={kyc.id} className="hover:bg-gray-50">
                        <td className="px-6 py-4 font-medium">#{kyc.userId}</td>
                        <td className="px-6 py-4">{getRiskBadge(kyc.riskScore)}</td>
                        <td className="px-6 py-4"><VerificationBadge status={kyc.status} /></td>
                        <td className="px-6 py-4 text-sm text-gray-500">{new Date(kyc.submittedAt).toLocaleDateString()}</td>
                        <td className="px-6 py-4 text-right">
                          <button onClick={() => setSelectedReview(kyc)} className="text-primary-600 hover:underline">Review</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}

              {activeTab === 'escrow' && (
                <table className="w-full">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">ID</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Amount</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                      <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Payer/Payee</th>
                      <th className="px-6 py-3 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200">
                    {escrows.map((escrow) => (
                      <tr key={escrow.id} className="hover:bg-gray-50">
                        <td className="px-6 py-4">#{escrow.id}</td>
                        <td className="px-6 py-4 font-bold">{escrow.currency} {escrow.totalAmount}</td>
                        <td className="px-6 py-4">
                          <span className="px-2 py-1 bg-blue-100 text-blue-800 rounded text-xs font-bold">{escrow.status}</span>
                        </td>
                        <td className="px-6 py-4 text-sm">
                          <div className="text-gray-900">B: {escrow.payerName}</div>
                          <div className="text-gray-500">S: {escrow.payeeName}</div>
                        </td>
                        <td className="px-6 py-4 text-right">
                          <button onClick={() => handleRefund(escrow.id)} className="text-red-600 hover:underline">Refund</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}

              {(activeTab === 'kyc' || activeTab === 'kyb') && (kycReviews.length === 0 && kybReviews.length === 0) && (
                <div className="p-12 text-center text-gray-500">
                  <CheckCircleIcon className="w-12 h-12 mx-auto text-green-500 mb-4" />
                  No pending reviews in this category.
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      {selectedReview && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-xl shadow-2xl max-w-2xl w-full max-h-[90vh] flex flex-col">
            <div className="p-6 border-b flex justify-between items-center">
              <h2 className="text-xl font-bold">Reviewing {selectedReview.companyName ? 'KYB' : 'KYC'}</h2>
              <button onClick={() => setSelectedReview(null)}><XCircleIcon className="w-6 h-6 text-gray-400" /></button>
            </div>
            
            <div className="p-6 overflow-y-auto flex-1 space-y-6">
              <div className="bg-gray-50 p-4 rounded-lg grid grid-cols-2 gap-4">
                <div>
                  <label className="text-xs text-gray-500 uppercase font-bold">Risk Assessment</label>
                  <p className="mt-1">{getRiskBadge(selectedReview.riskScore)}</p>
                </div>
                <div>
                  <label className="text-xs text-gray-500 uppercase font-bold">Current Status</label>
                  <p className="mt-1"><VerificationBadge status={selectedReview.status} /></p>
                </div>
              </div>

              <div>
                <label className="block text-sm font-bold text-gray-700 mb-2">Internal Review Notes</label>
                <textarea
                  value={reviewNotes}
                  onChange={(e) => setReviewNotes(e.target.value)}
                  className="w-full border rounded-lg p-3 h-32 focus:ring-2 focus:ring-primary-500 outline-none"
                  placeholder="Reason for approval or rejection..."
                />
              </div>
            </div>

            <div className="p-6 border-t bg-gray-50 flex justify-end gap-3">
              <button 
                onClick={() => handleReview('companyId' in selectedReview ? 'kyb' : 'kyc', selectedReview.id, 'REJECTED')}
                className="px-6 py-2 bg-red-600 text-white rounded-lg font-bold hover:bg-red-700 transition"
              >
                Reject
              </button>
              <button 
                onClick={() => handleReview('companyId' in selectedReview ? 'kyb' : 'kyc', selectedReview.id, 'APPROVED')}
                className="px-6 py-2 bg-green-600 text-white rounded-lg font-bold hover:bg-green-700 transition"
              >
                Approve
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
