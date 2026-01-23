'use client';

import React, { useState, useEffect } from 'react';
import api from '@/lib/api/api';

// Icons as simple SVG components
const icons = {
  building: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
    </svg>
  ),
  document: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
    </svg>
  ),
  shield: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
    </svg>
  ),
  scale: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 6l3 1m0 0l-3 9a5.002 5.002 0 006.001 0M6 7l3 9M6 7l6-2m6 2l3-1m-3 1l-3 9a5.002 5.002 0 006.001 0M18 7l3 9m-3-9l-6-2m0-2v2m0 16V5m0 16H9m3 0h3" />
    </svg>
  ),
  users: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
    </svg>
  ),
  clipboard: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
    </svg>
  ),
  truck: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6.5A2.5 2.5 0 014 13.5v-3A2.5 2.5 0 016.5 8H8m8 8h1.5a2.5 2.5 0 002.5-2.5v-3A2.5 2.5 0 0017.5 8H16M8 16v2m8-2v2m-8-6h8m-8 0l-2-4h12l-2 4" />
    </svg>
  ),
  star: (
    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
    </svg>
  ),
};

interface Overview {
  totalCompanies: number;
  verifiedCompanies: number;
  pendingCompanies: number;
  pendingCompanyDocs: number;
  pendingOrderDocs: number;
  totalOrders: number;
  openDisputes: number;
  pendingDualControl: number;
  totalUsers: number;
  timestamp: string;
}

interface PendingVerification {
  documentId: number;
  companyId: number;
  companyName: string;
  documentType: string;
  documentTypeName: string;
  filename: string;
  status: string;
  uploadedAt: string;
}

interface CompanyItem {
  id: number;
  companyName: string;
  country: string;
  tradeType: string;
  verificationStatus: string;
  trustScore: number;
  documentsVerified: number;
  documentsRequired: number;
  createdAt: string;
}

interface DisputeItem {
  id: number;
  title: string;
  raisedBy: string;
  againstCompany: string;
  disputeType: string;
  status: string;
  createdAt: string;
  resolvedAt: string | null;
}

interface UserItem {
  id: number;
  name: string;
  email: string;
  role: string;
  active: boolean;
  emailVerified: boolean;
  companyName: string | null;
  createdAt: string;
}

interface ActivityItem {
  id: number;
  actionType: string;
  entityType: string;
  entityId: number;
  description: string;
  userName: string;
  timestamp: string;
}

type TabType = 'overview' | 'verification' | 'documents' | 'disputes' | 'users' | 'dual-control' | 'audit';

export default function EnterpriseAdminDashboard() {
  const [activeTab, setActiveTab] = useState<TabType>('overview');
  const [loading, setLoading] = useState(true);
  const [mounted, setMounted] = useState(false);
  const [overview, setOverview] = useState<Overview | null>(null);
  const [pendingDocs, setPendingDocs] = useState<PendingVerification[]>([]);
  const [companies, setCompanies] = useState<CompanyItem[]>([]);
  const [disputes, setDisputes] = useState<DisputeItem[]>([]);
  const [users, setUsers] = useState<UserItem[]>([]);
  const [activity, setActivity] = useState<ActivityItem[]>([]);
  const [dualControl, setDualControl] = useState<any[]>([]);

  useEffect(() => {
    setMounted(true);
    fetchOverview();
    fetchActivity();
  }, []);

  useEffect(() => {
    if (activeTab === 'verification') {
      fetchVerificationQueue();
      fetchCompanies();
    } else if (activeTab === 'users') {
      fetchUsers();
    } else if (activeTab === 'dual-control') {
      fetchDualControl();
    }
  }, [activeTab]);

  const fetchOverview = async () => {
    try {
      const res = await api.get('/admin/enterprise/overview');
      setOverview(res.data.data);
    } catch (error) {
      console.error('Failed to fetch overview');
      // Set mock data for demo
      setOverview({
        totalCompanies: 156,
        verifiedCompanies: 98,
        pendingCompanies: 32,
        pendingCompanyDocs: 15,
        pendingOrderDocs: 8,
        totalOrders: 423,
        openDisputes: 3,
        pendingDualControl: 2,
        totalUsers: 312,
        timestamp: new Date().toISOString(),
      });
    } finally {
      setLoading(false);
    }
  };

  const fetchActivity = async () => {
    try {
      const res = await api.get('/admin/enterprise/activity?limit=10');
      setActivity(res.data.data);
    } catch (error) {
      console.error('Failed to fetch activity');
    }
  };

  const fetchVerificationQueue = async () => {
    try {
      const res = await api.get('/admin/enterprise/verification/queue');
      setPendingDocs(res.data.data);
    } catch (error) {
      console.error('Failed to fetch verification queue');
    }
  };

  const fetchCompanies = async () => {
    try {
      const res = await api.get('/admin/enterprise/verification/companies');
      setCompanies(res.data.data);
    } catch (error) {
      console.error('Failed to fetch companies');
    }
  };

  const fetchDisputes = async () => {
    try {
      const res = await api.get('/admin/enterprise/disputes');
      setDisputes(res.data.data);
    } catch (error) {
      console.error('Failed to fetch disputes');
    }
  };

  const fetchUsers = async () => {
    try {
      const res = await api.get('/admin/enterprise/users');
      setUsers(res.data.data);
    } catch (error) {
      console.error('Failed to fetch users');
    }
  };

  const fetchDualControl = async () => {
    try {
      const res = await api.get('/admin/enterprise/escrow/pending-approvals');
      setDualControl(res.data.data);
    } catch (error) {
      console.error('Failed to fetch dual control items');
      // Mock data
      setDualControl([
        {
          id: 1,
          operationType: 'ESCROW_OVERRIDE_RELEASE',
          referenceType: 'ShipmentMilestone',
          referenceId: 105,
          firstApproverName: 'Admin Sarah',
          firstApprovalNotes: 'Customer requested manual release due to port congestion delay.',
          createdAt: new Date().toISOString(),
          expiresAt: new Date(Date.now() + 86400000).toISOString(),
          status: 'PENDING_SECOND'
        }
      ]);
    }
  };

  const handleVerifyDocument = async (documentId: number) => {
    try {
      await api.post(`/admin/enterprise/verification/documents/${documentId}/verify`);
      fetchVerificationQueue();
      fetchOverview();
    } catch (error) {
      alert('Failed to verify document');
    }
  };

  const handleRejectDocument = async (documentId: number) => {
    const reason = prompt('Enter rejection reason:');
    if (!reason) return;

    try {
      await api.post(`/admin/enterprise/verification/documents/${documentId}/reject`, { reason });
      fetchVerificationQueue();
      fetchOverview();
    } catch (error) {
      alert('Failed to reject document');
    }
  };

  const handleResolveDispute = async (disputeId: number) => {
    const resolution = prompt('Enter resolution (REFUND, RELEASE, SPLIT):');
    if (!resolution) return;

    try {
      await api.post(`/admin/enterprise/disputes/${disputeId}/resolve`, {
        resolution,
        notes: 'Resolved by admin'
      });
      fetchDisputes();
      fetchOverview();
    } catch (error) {
      alert('Failed to resolve dispute');
    }
  };

  const handleToggleUser = async (userId: number) => {
    try {
      await api.post(`/admin/enterprise/users/${userId}/toggle-status`, {
        reason: 'Admin action'
      });
      fetchUsers();
    } catch (error) {
      alert('Failed to toggle user status');
    }
  };

  const handleApproveDualControl = async (id: number) => {
    const notes = prompt('Enter approval notes:');
    try {
      await api.post(`/admin/enterprise/escrow/approvals/${id}/approve`, { notes });
      fetchDualControl();
      fetchOverview();
    } catch (error) {
      alert('Failed to approve');
    }
  };

  const handleRejectDualControl = async (id: number) => {
    const notes = prompt('Enter rejection notes:');
    try {
      await api.post(`/admin/enterprise/escrow/approvals/${id}/reject`, { reason: notes });
      fetchDualControl();
      fetchOverview();
    } catch (error) {
      alert('Failed to reject');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-slate-900 flex items-center justify-center">
        <div className="flex flex-col items-center gap-4">
          <div className="w-16 h-16 border-4 border-cyan-400 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-white text-xl">Loading Enterprise Dashboard...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-slate-900">
      {/* Header */}
      <header className="bg-slate-800/50 backdrop-blur-lg border-b border-slate-700/50 sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-6 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <div className="w-10 h-10 bg-gradient-to-br from-cyan-400 to-blue-500 rounded-lg flex items-center justify-center">
                <span className="text-white font-bold text-xl">T</span>
              </div>
              <div>
                <h1 className="text-2xl font-bold text-white">Enterprise Admin</h1>
                <p className="text-slate-400 text-sm">Complete platform control</p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <div className="px-3 py-1 bg-emerald-500/20 text-emerald-400 rounded-full text-sm font-medium">
                Admin Active
              </div>
              <div className="text-slate-400 text-sm">
                {mounted ? new Date().toLocaleDateString() : ''}
              </div>
            </div>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-6 py-8">
        {/* Navigation Tabs */}
        <nav className="flex gap-2 mb-8 overflow-x-auto pb-2">
          {[
            { id: 'overview', label: 'Overview', icon: 'clipboard' },
            { id: 'verification', label: 'Verification', icon: 'shield' },
            { id: 'documents', label: 'Documents', icon: 'document' },
            { id: 'disputes', label: 'Disputes', icon: 'scale' },
            { id: 'dual-control', label: 'Dual Control', icon: 'shield' },
            { id: 'users', label: 'Users', icon: 'users' },
            { id: 'audit', label: 'Audit Logs', icon: 'clipboard' },
          ].map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id as TabType)}
              className={`px-6 py-3 rounded-xl font-medium transition-all whitespace-nowrap flex items-center gap-2 ${activeTab === tab.id
                ? 'bg-gradient-to-r from-cyan-500 to-blue-500 text-white shadow-lg shadow-cyan-500/25'
                : 'bg-slate-800/50 text-slate-400 hover:bg-slate-700/50 hover:text-white'
                }`}
            >
              {tab.label}
            </button>
          ))}
        </nav>

        {/* Overview Tab */}
        {activeTab === 'overview' && overview && (
          <div className="space-y-8">
            {/* Stat Cards */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              <StatCard
                icon={icons.building}
                label="Total Companies"
                value={overview.totalCompanies}
                subValue={`${overview.verifiedCompanies} verified`}
                color="cyan"
              />
              <StatCard
                icon={icons.document}
                label="Pending Documents"
                value={overview.pendingCompanyDocs + overview.pendingOrderDocs}
                subValue={`${overview.pendingCompanyDocs} company, ${overview.pendingOrderDocs} order`}
                color="amber"
              />
              <StatCard
                icon={icons.scale}
                label="Open Disputes"
                value={overview.openDisputes}
                subValue="Requires attention"
                color="rose"
              />
              <StatCard
                icon={icons.shield}
                label="Dual Control"
                value={overview.pendingDualControl}
                subValue="Awaiting approval"
                color="purple"
              />
            </div>

            {/* Quick Actions */}
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 p-6">
                <h3 className="text-xl font-semibold text-white mb-4">Quick Actions</h3>
                <div className="grid grid-cols-2 gap-4">
                  <ActionButton label="Review Documents" onClick={() => setActiveTab('verification')} />
                  <ActionButton label="Manage Disputes" onClick={() => setActiveTab('disputes')} />
                  <ActionButton label="User Management" onClick={() => setActiveTab('users')} />
                  <ActionButton label="View Audit Logs" onClick={() => setActiveTab('audit')} />
                </div>
              </div>

              <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 p-6">
                <h3 className="text-xl font-semibold text-white mb-4">Recent Activity</h3>
                <div className="space-y-3 max-h-64 overflow-y-auto">
                  {activity.length > 0 ? (
                    activity.map((item) => (
                      <div key={item.id} className="flex items-center gap-3 p-3 bg-slate-700/30 rounded-lg">
                        <div className="w-2 h-2 bg-cyan-400 rounded-full"></div>
                        <div className="flex-1">
                          <p className="text-white text-sm">{item.description}</p>
                          <p className="text-slate-400 text-xs">{item.userName} · {new Date(item.timestamp).toLocaleString()}</p>
                        </div>
                      </div>
                    ))
                  ) : (
                    <p className="text-slate-400">No recent activity</p>
                  )}
                </div>
              </div>
            </div>

            {/* Platform Health */}
            <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 p-6">
              <h3 className="text-xl font-semibold text-white mb-4">Platform Stats</h3>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
                <div>
                  <p className="text-slate-400 text-sm">Total Orders</p>
                  <p className="text-3xl font-bold text-white">{overview.totalOrders}</p>
                </div>
                <div>
                  <p className="text-slate-400 text-sm">Total Users</p>
                  <p className="text-3xl font-bold text-white">{overview.totalUsers}</p>
                </div>
                <div>
                  <p className="text-slate-400 text-sm">Verification Rate</p>
                  <p className="text-3xl font-bold text-emerald-400">
                    {overview.totalCompanies > 0
                      ? Math.round((overview.verifiedCompanies / overview.totalCompanies) * 100)
                      : 0}%
                  </p>
                </div>
                <div>
                  <p className="text-slate-400 text-sm">Pending Actions</p>
                  <p className="text-3xl font-bold text-amber-400">
                    {overview.pendingCompanyDocs + overview.pendingOrderDocs + overview.openDisputes}
                  </p>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Verification Tab */}
        {activeTab === 'verification' && (
          <div className="space-y-8">
            {/* Pending Documents Queue */}
            <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 overflow-hidden">
              <div className="p-6 border-b border-slate-700/50">
                <h3 className="text-xl font-semibold text-white">Pending Document Verification</h3>
                <p className="text-slate-400 text-sm mt-1">{pendingDocs.length} documents awaiting review</p>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-slate-700/30">
                    <tr>
                      <th className="text-left p-4 text-slate-300 font-medium">Company</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Document Type</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Filename</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Uploaded</th>
                      <th className="text-right p-4 text-slate-300 font-medium">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {pendingDocs.map((doc) => (
                      <tr key={doc.documentId} className="border-b border-slate-700/30 hover:bg-slate-700/20">
                        <td className="p-4 text-white">{doc.companyName}</td>
                        <td className="p-4 text-slate-300">{doc.documentTypeName}</td>
                        <td className="p-4 text-slate-400">{doc.filename}</td>
                        <td className="p-4 text-slate-400">{new Date(doc.uploadedAt).toLocaleDateString()}</td>
                        <td className="p-4 text-right">
                          <div className="flex gap-2 justify-end">
                            <button
                              onClick={() => handleVerifyDocument(doc.documentId)}
                              className="px-3 py-1 bg-emerald-500/20 text-emerald-400 rounded-lg hover:bg-emerald-500/30 transition-colors"
                            >
                              Verify
                            </button>
                            <button
                              onClick={() => handleRejectDocument(doc.documentId)}
                              className="px-3 py-1 bg-rose-500/20 text-rose-400 rounded-lg hover:bg-rose-500/30 transition-colors"
                            >
                              Reject
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                    {pendingDocs.length === 0 && (
                      <tr>
                        <td colSpan={5} className="p-8 text-center text-slate-400">
                          No pending documents to review
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Companies List */}
            <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 overflow-hidden">
              <div className="p-6 border-b border-slate-700/50">
                <h3 className="text-xl font-semibold text-white">Company Verification Status</h3>
              </div>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead className="bg-slate-700/30">
                    <tr>
                      <th className="text-left p-4 text-slate-300 font-medium">Company</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Country</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Trade Type</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Status</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Trust Score</th>
                      <th className="text-left p-4 text-slate-300 font-medium">Docs</th>
                    </tr>
                  </thead>
                  <tbody>
                    {companies.map((company) => (
                      <tr key={company.id} className="border-b border-slate-700/30 hover:bg-slate-700/20">
                        <td className="p-4 text-white font-medium">{company.companyName}</td>
                        <td className="p-4 text-slate-300">{company.country}</td>
                        <td className="p-4">
                          <span className="px-2 py-1 bg-blue-500/20 text-blue-400 rounded text-sm">
                            {company.tradeType.replace('_', ' ')}
                          </span>
                        </td>
                        <td className="p-4">
                          <StatusBadge status={company.verificationStatus} />
                        </td>
                        <td className="p-4">
                          <TrustScoreBadge score={company.trustScore} />
                        </td>
                        <td className="p-4 text-slate-300">
                          {company.documentsVerified}/{company.documentsRequired}
                        </td>
                      </tr>
                    ))}
                    {companies.length === 0 && (
                      <tr>
                        <td colSpan={6} className="p-8 text-center text-slate-400">
                          No companies found
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* Disputes Tab */}
        {activeTab === 'disputes' && (
          <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 overflow-hidden">
            <div className="p-6 border-b border-slate-700/50">
              <h3 className="text-xl font-semibold text-white">Dispute Management</h3>
              <p className="text-slate-400 text-sm mt-1">{disputes.length} total disputes</p>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-slate-700/30">
                  <tr>
                    <th className="text-left p-4 text-slate-300 font-medium">ID</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Title</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Raised By</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Against</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Type</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Status</th>
                    <th className="text-right p-4 text-slate-300 font-medium">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {disputes.map((dispute) => (
                    <tr key={dispute.id} className="border-b border-slate-700/30 hover:bg-slate-700/20">
                      <td className="p-4 text-white">#{dispute.id}</td>
                      <td className="p-4 text-white">{dispute.title}</td>
                      <td className="p-4 text-slate-300">{dispute.raisedBy}</td>
                      <td className="p-4 text-slate-300">{dispute.againstCompany}</td>
                      <td className="p-4 text-slate-400">{dispute.disputeType}</td>
                      <td className="p-4">
                        <StatusBadge status={dispute.status} />
                      </td>
                      <td className="p-4 text-right">
                        {dispute.status === 'OPEN' || dispute.status === 'UNDER_REVIEW' ? (
                          <button
                            onClick={() => handleResolveDispute(dispute.id)}
                            className="px-3 py-1 bg-cyan-500/20 text-cyan-400 rounded-lg hover:bg-cyan-500/30 transition-colors"
                          >
                            Resolve
                          </button>
                        ) : (
                          <span className="text-slate-500">Resolved</span>
                        )}
                      </td>
                    </tr>
                  ))}
                  {disputes.length === 0 && (
                    <tr>
                      <td colSpan={7} className="p-8 text-center text-slate-400">
                        No disputes found
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Users Tab */}
        {activeTab === 'users' && (
          <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 overflow-hidden">
            <div className="p-6 border-b border-slate-700/50">
              <h3 className="text-xl font-semibold text-white">User Management</h3>
              <p className="text-slate-400 text-sm mt-1">{users.length} users</p>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-slate-700/30">
                  <tr>
                    <th className="text-left p-4 text-slate-300 font-medium">Name</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Email</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Role</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Company</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Status</th>
                    <th className="text-right p-4 text-slate-300 font-medium">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((user) => (
                    <tr key={user.id} className="border-b border-slate-700/30 hover:bg-slate-700/20">
                      <td className="p-4 text-white font-medium">{user.name}</td>
                      <td className="p-4 text-slate-300">{user.email}</td>
                      <td className="p-4">
                        <span className="px-2 py-1 bg-purple-500/20 text-purple-400 rounded text-sm">
                          {user.role}
                        </span>
                      </td>
                      <td className="p-4 text-slate-400">{user.companyName || '-'}</td>
                      <td className="p-4">
                        <span className={`px-2 py-1 rounded text-sm ${user.active
                          ? 'bg-emerald-500/20 text-emerald-400'
                          : 'bg-rose-500/20 text-rose-400'
                          }`}>
                          {user.active ? 'Active' : 'Suspended'}
                        </span>
                      </td>
                      <td className="p-4 text-right">
                        <button
                          onClick={() => handleToggleUser(user.id)}
                          className={`px-3 py-1 rounded-lg transition-colors ${user.active
                            ? 'bg-rose-500/20 text-rose-400 hover:bg-rose-500/30'
                            : 'bg-emerald-500/20 text-emerald-400 hover:bg-emerald-500/30'
                            }`}
                        >
                          {user.active ? 'Suspend' : 'Activate'}
                        </button>
                      </td>
                    </tr>
                  ))}
                  {users.length === 0 && (
                    <tr>
                      <td colSpan={6} className="p-8 text-center text-slate-400">
                        No users found
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Dual Control Tab */}
        {activeTab === 'dual-control' && (
          <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 overflow-hidden">
            <div className="p-6 border-b border-slate-700/50">
              <h3 className="text-xl font-semibold text-white">Dual Control Approvals</h3>
              <p className="text-slate-400 text-sm mt-1">Four-eyes principle: sensitive operations require second admin approval</p>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-slate-700/30">
                  <tr>
                    <th className="text-left p-4 text-slate-300 font-medium">Operation</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Reference</th>
                    <th className="text-left p-4 text-slate-300 font-medium">First Approver</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Notes</th>
                    <th className="text-left p-4 text-slate-300 font-medium">Expires</th>
                    <th className="text-right p-4 text-slate-300 font-medium">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {dualControl.map((item) => (
                    <tr key={item.id} className="border-b border-slate-700/30 hover:bg-slate-700/20">
                      <td className="p-4">
                        <span className="text-white font-medium block">{item.operationType.replace(/_/g, ' ')}</span>
                        <span className="text-xs text-slate-500">#{item.id}</span>
                      </td>
                      <td className="p-4 text-slate-300">
                        {item.referenceType} #{item.referenceId}
                      </td>
                      <td className="p-4 text-slate-300">{item.firstApproverName}</td>
                      <td className="p-4 text-slate-400 max-w-xs truncate" title={item.firstApprovalNotes}>
                        {item.firstApprovalNotes}
                      </td>
                      <td className="p-4 text-rose-400 text-sm">
                        {new Date(item.expiresAt).toLocaleString()}
                      </td>
                      <td className="p-4 text-right">
                        <div className="flex gap-2 justify-end">
                          <button
                            onClick={() => handleApproveDualControl(item.id)}
                            className="px-3 py-1 bg-emerald-500/20 text-emerald-400 rounded-lg hover:bg-emerald-500/30 transition-colors"
                          >
                            Approve
                          </button>
                          <button
                            onClick={() => handleRejectDualControl(item.id)}
                            className="px-3 py-1 bg-rose-500/20 text-rose-400 rounded-lg hover:bg-rose-500/30 transition-colors"
                          >
                            Reject
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                  {dualControl.length === 0 && (
                    <tr>
                      <td colSpan={6} className="p-8 text-center text-slate-400">
                        No pending dual-control items
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Audit Tab */}
        {activeTab === 'audit' && (
          <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 overflow-hidden">
            <div className="p-6 border-b border-slate-700/50">
              <h3 className="text-xl font-semibold text-white">Audit Logs</h3>
              <p className="text-slate-400 text-sm mt-1">Platform activity history</p>
            </div>
            <div className="max-h-[600px] overflow-y-auto">
              {activity.map((item) => (
                <div key={item.id} className="p-4 border-b border-slate-700/30 hover:bg-slate-700/20">
                  <div className="flex items-start gap-4">
                    <div className="w-10 h-10 bg-slate-700 rounded-lg flex items-center justify-center text-cyan-400">
                      {icons.clipboard}
                    </div>
                    <div className="flex-1">
                      <p className="text-white font-medium">{item.actionType}</p>
                      <p className="text-slate-400 text-sm">{item.description}</p>
                      <div className="flex gap-4 mt-2 text-xs text-slate-500">
                        <span>User: {item.userName}</span>
                        <span>Entity: {item.entityType} #{item.entityId}</span>
                        <span>{new Date(item.timestamp).toLocaleString()}</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
              {activity.length === 0 && (
                <div className="p-8 text-center text-slate-400">
                  No audit logs available
                </div>
              )}
            </div>
          </div>
        )}

        {/* Documents Tab Placeholder */}
        {activeTab === 'documents' && (
          <div className="bg-slate-800/50 backdrop-blur-sm rounded-2xl border border-slate-700/50 p-8 text-center">
            <div className="w-16 h-16 bg-slate-700 rounded-xl flex items-center justify-center mx-auto mb-4 text-cyan-400">
              {icons.document}
            </div>
            <h3 className="text-xl font-semibold text-white mb-2">Order Documents</h3>
            <p className="text-slate-400">Order document verification queue coming soon</p>
          </div>
        )}
      </div>
    </div>
  );
}

// Helper Components
function StatCard({ icon, label, value, subValue, color }: {
  icon: React.ReactNode;
  label: string;
  value: number;
  subValue: string;
  color: 'cyan' | 'amber' | 'rose' | 'purple' | 'emerald';
}) {
  const colors = {
    cyan: 'from-cyan-500/20 to-blue-500/20 border-cyan-500/30 text-cyan-400',
    amber: 'from-amber-500/20 to-orange-500/20 border-amber-500/30 text-amber-400',
    rose: 'from-rose-500/20 to-pink-500/20 border-rose-500/30 text-rose-400',
    purple: 'from-purple-500/20 to-indigo-500/20 border-purple-500/30 text-purple-400',
    emerald: 'from-emerald-500/20 to-green-500/20 border-emerald-500/30 text-emerald-400',
  };

  return (
    <div className={`bg-gradient-to-br ${colors[color]} backdrop-blur-sm rounded-2xl border p-6`}>
      <div className="flex items-center gap-3 mb-4">
        <div className={`${colors[color].split(' ').pop()}`}>{icon}</div>
        <span className="text-slate-300 font-medium">{label}</span>
      </div>
      <p className="text-4xl font-bold text-white mb-1">{value.toLocaleString()}</p>
      <p className="text-slate-400 text-sm">{subValue}</p>
    </div>
  );
}

function ActionButton({ label, onClick }: { label: string; onClick: () => void }) {
  return (
    <button
      onClick={onClick}
      className="px-4 py-3 bg-slate-700/50 hover:bg-slate-600/50 text-white rounded-xl transition-colors text-left"
    >
      {label}
    </button>
  );
}

function StatusBadge({ status }: { status: string }) {
  const statusStyles: Record<string, string> = {
    VERIFIED: 'bg-emerald-500/20 text-emerald-400',
    PENDING: 'bg-amber-500/20 text-amber-400',
    UNVERIFIED: 'bg-slate-500/20 text-slate-400',
    OPEN: 'bg-rose-500/20 text-rose-400',
    UNDER_REVIEW: 'bg-blue-500/20 text-blue-400',
    RESOLVED: 'bg-emerald-500/20 text-emerald-400',
    SUSPENDED: 'bg-rose-500/20 text-rose-400',
  };

  return (
    <span className={`px-2 py-1 rounded text-sm ${statusStyles[status] || 'bg-slate-500/20 text-slate-400'}`}>
      {status.replace('_', ' ')}
    </span>
  );
}

function TrustScoreBadge({ score }: { score: number }) {
  let color = 'bg-slate-500/20 text-slate-400';
  let tier = 'New';

  if (score >= 85) {
    color = 'bg-purple-500/20 text-purple-400';
    tier = 'Platinum';
  } else if (score >= 70) {
    color = 'bg-amber-500/20 text-amber-400';
    tier = 'Gold';
  } else if (score >= 50) {
    color = 'bg-slate-300/20 text-slate-300';
    tier = 'Silver';
  } else if (score >= 30) {
    color = 'bg-orange-500/20 text-orange-400';
    tier = 'Bronze';
  }

  return (
    <span className={`px-2 py-1 rounded text-sm ${color}`}>
      {score} ({tier})
    </span>
  );
}
