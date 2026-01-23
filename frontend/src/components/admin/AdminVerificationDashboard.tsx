'use client';

import React, { useState } from 'react';
import {
    Button,
    Card,
    Badge,
    VerificationBadge,
    Avatar,
    Input,
    EmptyState,
    StatCard
} from '@/components/ui/UIKit';

// ============================================================
// ADMIN VERIFICATION DASHBOARD
// Review and approve company documents
// ============================================================

interface PendingVerification {
    id: string;
    companyId: string;
    companyName: string;
    registrationNumber: string;
    country: string;
    businessType: string;
    submittedAt: string;
    documents: VerificationDocument[];
    status: 'PENDING' | 'IN_REVIEW' | 'APPROVED' | 'REJECTED';
    assignedTo?: string;
    priority: 'normal' | 'high' | 'urgent';
}

interface VerificationDocument {
    id: string;
    type: string;
    fileName: string;
    fileSize: number;
    uploadedAt: string;
    status: 'PENDING' | 'APPROVED' | 'REJECTED';
    rejectionReason?: string;
}

// Mock data
const mockVerifications: PendingVerification[] = [
    {
        id: '1',
        companyId: 'c1',
        companyName: 'Global Trade Solutions Ltd',
        registrationNumber: 'UK123456789',
        country: 'United Kingdom',
        businessType: 'Trading Company',
        submittedAt: '2026-01-20T10:30:00Z',
        priority: 'high',
        status: 'PENDING',
        documents: [
            { id: 'd1', type: 'BUSINESS_REGISTRATION', fileName: 'business_cert.pdf', fileSize: 2500000, uploadedAt: '2026-01-20T10:30:00Z', status: 'PENDING' },
            { id: 'd2', type: 'TAX_CERTIFICATE', fileName: 'vat_cert.pdf', fileSize: 1800000, uploadedAt: '2026-01-20T10:30:00Z', status: 'PENDING' },
            { id: 'd3', type: 'IMPORT_EXPORT_LICENSE', fileName: 'export_license.pdf', fileSize: 3200000, uploadedAt: '2026-01-20T10:30:00Z', status: 'PENDING' },
        ],
    },
    {
        id: '2',
        companyId: 'c2',
        companyName: 'Shanghai Electronics Co.',
        registrationNumber: 'CN987654321',
        country: 'China',
        businessType: 'Manufacturer',
        submittedAt: '2026-01-19T15:45:00Z',
        priority: 'normal',
        status: 'IN_REVIEW',
        assignedTo: 'admin@teleport.io',
        documents: [
            { id: 'd4', type: 'BUSINESS_REGISTRATION', fileName: 'business_license.pdf', fileSize: 2100000, uploadedAt: '2026-01-19T15:45:00Z', status: 'APPROVED' },
            { id: 'd5', type: 'TAX_CERTIFICATE', fileName: 'tax_certificate.pdf', fileSize: 1500000, uploadedAt: '2026-01-19T15:45:00Z', status: 'PENDING' },
        ],
    },
    {
        id: '3',
        companyId: 'c3',
        companyName: 'Dubai Commercial Trading FZE',
        registrationNumber: 'AE456789123',
        country: 'United Arab Emirates',
        businessType: 'Wholesaler',
        submittedAt: '2026-01-21T08:00:00Z',
        priority: 'urgent',
        status: 'PENDING',
        documents: [
            { id: 'd6', type: 'BUSINESS_REGISTRATION', fileName: 'trade_license.pdf', fileSize: 2800000, uploadedAt: '2026-01-21T08:00:00Z', status: 'PENDING' },
            { id: 'd7', type: 'TAX_CERTIFICATE', fileName: 'tax_registration.pdf', fileSize: 1200000, uploadedAt: '2026-01-21T08:00:00Z', status: 'PENDING' },
        ],
    },
];

export const AdminVerificationDashboard: React.FC = () => {
    const [verifications, setVerifications] = useState<PendingVerification[]>(mockVerifications);
    const [selectedVerification, setSelectedVerification] = useState<PendingVerification | null>(null);
    const [filter, setFilter] = useState<'all' | 'pending' | 'in_review'>('all');
    const [searchQuery, setSearchQuery] = useState('');

    const stats = {
        pending: verifications.filter(v => v.status === 'PENDING').length,
        inReview: verifications.filter(v => v.status === 'IN_REVIEW').length,
        approvedToday: 8,
        avgProcessingTime: '4.2 hours',
    };

    const filteredVerifications = verifications.filter(v => {
        if (filter === 'pending' && v.status !== 'PENDING') return false;
        if (filter === 'in_review' && v.status !== 'IN_REVIEW') return false;
        if (searchQuery) {
            const query = searchQuery.toLowerCase();
            return v.companyName.toLowerCase().includes(query) ||
                v.registrationNumber.toLowerCase().includes(query);
        }
        return true;
    });

    const handleApproveDocument = (verificationId: string, documentId: string) => {
        setVerifications(prev => prev.map(v => {
            if (v.id !== verificationId) return v;
            return {
                ...v,
                documents: v.documents.map(d =>
                    d.id === documentId ? { ...d, status: 'APPROVED' as const } : d
                ),
            };
        }));
    };

    const handleRejectDocument = (verificationId: string, documentId: string, reason: string) => {
        setVerifications(prev => prev.map(v => {
            if (v.id !== verificationId) return v;
            return {
                ...v,
                documents: v.documents.map(d =>
                    d.id === documentId ? { ...d, status: 'REJECTED' as const, rejectionReason: reason } : d
                ),
            };
        }));
    };

    const handleApproveCompany = (verificationId: string) => {
        setVerifications(prev => prev.map(v =>
            v.id === verificationId ? { ...v, status: 'APPROVED' as const } : v
        ));
        setSelectedVerification(null);
    };

    const handleRejectCompany = (verificationId: string) => {
        setVerifications(prev => prev.map(v =>
            v.id === verificationId ? { ...v, status: 'REJECTED' as const } : v
        ));
        setSelectedVerification(null);
    };

    return (
        <div className="space-y-6">
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-gray-900">Verification Queue</h1>
                    <p className="text-gray-600 mt-1">Review and approve company verification documents</p>
                </div>
                <div className="flex gap-2">
                    <Button variant="outline" size="sm">
                        <svg className="w-4 h-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                        </svg>
                        Export Report
                    </Button>
                </div>
            </div>

            {/* Stats */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <StatCard
                    label="Pending Review"
                    value={stats.pending}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                    }
                />
                <StatCard
                    label="In Progress"
                    value={stats.inReview}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                        </svg>
                    }
                />
                <StatCard
                    label="Approved Today"
                    value={stats.approvedToday}
                    change={{ value: 12, trend: 'up' }}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                    }
                />
                <StatCard
                    label="Avg. Processing Time"
                    value={stats.avgProcessingTime}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                    }
                />
            </div>

            {/* Filters */}
            <div className="flex flex-col sm:flex-row gap-4">
                <div className="flex-1">
                    <Input
                        placeholder="Search by company name or registration number..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                        icon={
                            <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                            </svg>
                        }
                    />
                </div>
                <div className="flex gap-2">
                    {(['all', 'pending', 'in_review'] as const).map(f => (
                        <button
                            key={f}
                            onClick={() => setFilter(f)}
                            className={`px-4 py-2 rounded-xl text-sm font-medium transition-all ${filter === f
                                    ? 'bg-indigo-100 text-indigo-700'
                                    : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                }`}
                        >
                            {f === 'all' ? 'All' : f === 'pending' ? 'Pending' : 'In Review'}
                        </button>
                    ))}
                </div>
            </div>

            {/* Main Content */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                {/* Verification List */}
                <div className="lg:col-span-1">
                    <Card padding="none" className="overflow-hidden">
                        <div className="p-4 border-b border-gray-100">
                            <h2 className="font-semibold text-gray-900">
                                Companies ({filteredVerifications.length})
                            </h2>
                        </div>
                        <div className="divide-y divide-gray-100 max-h-[600px] overflow-y-auto">
                            {filteredVerifications.map(verification => (
                                <button
                                    key={verification.id}
                                    onClick={() => setSelectedVerification(verification)}
                                    className={`w-full p-4 text-left hover:bg-gray-50 transition-colors ${selectedVerification?.id === verification.id ? 'bg-indigo-50' : ''
                                        }`}
                                >
                                    <div className="flex items-start justify-between gap-3">
                                        <div className="flex-1 min-w-0">
                                            <div className="flex items-center gap-2">
                                                <p className="font-medium text-gray-900 truncate">
                                                    {verification.companyName}
                                                </p>
                                                {verification.priority === 'urgent' && (
                                                    <Badge variant="error" size="sm">Urgent</Badge>
                                                )}
                                                {verification.priority === 'high' && (
                                                    <Badge variant="warning" size="sm">High</Badge>
                                                )}
                                            </div>
                                            <p className="text-sm text-gray-500 mt-0.5">{verification.country}</p>
                                            <div className="flex items-center gap-2 mt-2">
                                                <Badge
                                                    variant={verification.status === 'PENDING' ? 'pending' : 'default'}
                                                    size="sm"
                                                >
                                                    {verification.status === 'IN_REVIEW' ? 'In Review' : 'Pending'}
                                                </Badge>
                                                <span className="text-xs text-gray-400">
                                                    {verification.documents.length} docs
                                                </span>
                                            </div>
                                        </div>
                                        <svg className="w-5 h-5 text-gray-400 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                                        </svg>
                                    </div>
                                </button>
                            ))}

                            {filteredVerifications.length === 0 && (
                                <div className="p-8 text-center">
                                    <p className="text-gray-500">No verifications found</p>
                                </div>
                            )}
                        </div>
                    </Card>
                </div>

                {/* Verification Details */}
                <div className="lg:col-span-2">
                    {selectedVerification ? (
                        <VerificationDetails
                            verification={selectedVerification}
                            onApproveDocument={handleApproveDocument}
                            onRejectDocument={handleRejectDocument}
                            onApproveCompany={handleApproveCompany}
                            onRejectCompany={handleRejectCompany}
                        />
                    ) : (
                        <Card className="h-full flex items-center justify-center">
                            <EmptyState
                                icon={
                                    <svg className="w-8 h-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                    </svg>
                                }
                                title="Select a company to review"
                                description="Click on a company from the list to view and verify their documents"
                            />
                        </Card>
                    )}
                </div>
            </div>
        </div>
    );
};

// ============================================================
// VERIFICATION DETAILS PANEL
// ============================================================

interface VerificationDetailsProps {
    verification: PendingVerification;
    onApproveDocument: (verificationId: string, documentId: string) => void;
    onRejectDocument: (verificationId: string, documentId: string, reason: string) => void;
    onApproveCompany: (verificationId: string) => void;
    onRejectCompany: (verificationId: string) => void;
}

const VerificationDetails: React.FC<VerificationDetailsProps> = ({
    verification,
    onApproveDocument,
    onRejectDocument,
    onApproveCompany,
    onRejectCompany,
}) => {
    const [rejectingDoc, setRejectingDoc] = useState<string | null>(null);
    const [rejectReason, setRejectReason] = useState('');
    const [showRejectModal, setShowRejectModal] = useState(false);

    const allDocsApproved = verification.documents.every(d => d.status === 'APPROVED');
    const anyDocRejected = verification.documents.some(d => d.status === 'REJECTED');

    const documentTypeLabels: Record<string, string> = {
        'BUSINESS_REGISTRATION': 'Business Registration Certificate',
        'TAX_CERTIFICATE': 'Tax ID / VAT Certificate',
        'IMPORT_EXPORT_LICENSE': 'Import/Export License',
    };

    const handleRejectDoc = () => {
        if (rejectingDoc && rejectReason) {
            onRejectDocument(verification.id, rejectingDoc, rejectReason);
            setRejectingDoc(null);
            setRejectReason('');
        }
    };

    return (
        <Card padding="none">
            {/* Header */}
            <div className="p-6 border-b border-gray-100">
                <div className="flex items-start justify-between">
                    <div>
                        <div className="flex items-center gap-3">
                            <Avatar name={verification.companyName} size="lg" />
                            <div>
                                <h2 className="text-lg font-semibold text-gray-900">{verification.companyName}</h2>
                                <p className="text-sm text-gray-500">{verification.country} • {verification.businessType}</p>
                            </div>
                        </div>
                    </div>
                    <div className="flex items-center gap-2">
                        {verification.priority === 'urgent' && (
                            <Badge variant="error">Urgent</Badge>
                        )}
                        {verification.priority === 'high' && (
                            <Badge variant="warning">High Priority</Badge>
                        )}
                    </div>
                </div>

                {/* Company Info */}
                <div className="grid grid-cols-2 gap-4 mt-6 p-4 bg-gray-50 rounded-xl">
                    <div>
                        <p className="text-xs text-gray-500 uppercase tracking-wide">Registration Number</p>
                        <p className="text-sm font-medium text-gray-900 mt-1">{verification.registrationNumber}</p>
                    </div>
                    <div>
                        <p className="text-xs text-gray-500 uppercase tracking-wide">Submitted</p>
                        <p className="text-sm font-medium text-gray-900 mt-1">
                            {new Date(verification.submittedAt).toLocaleDateString()}
                        </p>
                    </div>
                </div>
            </div>

            {/* Documents */}
            <div className="p-6">
                <h3 className="font-medium text-gray-900 mb-4">Verification Documents</h3>
                <div className="space-y-4">
                    {verification.documents.map(doc => (
                        <div
                            key={doc.id}
                            className={`border rounded-xl p-4 ${doc.status === 'APPROVED' ? 'border-green-200 bg-green-50' :
                                    doc.status === 'REJECTED' ? 'border-red-200 bg-red-50' :
                                        'border-gray-200'
                                }`}
                        >
                            <div className="flex items-center justify-between">
                                <div className="flex items-center gap-3">
                                    <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${doc.status === 'APPROVED' ? 'bg-green-100' :
                                            doc.status === 'REJECTED' ? 'bg-red-100' :
                                                'bg-gray-100'
                                        }`}>
                                        <svg className={`w-5 h-5 ${doc.status === 'APPROVED' ? 'text-green-600' :
                                                doc.status === 'REJECTED' ? 'text-red-600' :
                                                    'text-gray-600'
                                            }`} fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                        </svg>
                                    </div>
                                    <div>
                                        <p className="font-medium text-gray-900">
                                            {documentTypeLabels[doc.type] || doc.type}
                                        </p>
                                        <p className="text-sm text-gray-500">
                                            {doc.fileName} • {(doc.fileSize / 1024 / 1024).toFixed(2)} MB
                                        </p>
                                    </div>
                                </div>

                                <div className="flex items-center gap-2">
                                    {doc.status === 'PENDING' ? (
                                        <>
                                            <Button
                                                variant="ghost"
                                                size="sm"
                                                onClick={() => window.open(`/api/documents/${doc.id}/preview`, '_blank')}
                                            >
                                                <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                                                </svg>
                                                View
                                            </Button>
                                            <Button
                                                variant="outline"
                                                size="sm"
                                                onClick={() => setRejectingDoc(doc.id)}
                                            >
                                                Reject
                                            </Button>
                                            <Button
                                                variant="accent"
                                                size="sm"
                                                onClick={() => onApproveDocument(verification.id, doc.id)}
                                            >
                                                Approve
                                            </Button>
                                        </>
                                    ) : (
                                        <Badge variant={doc.status === 'APPROVED' ? 'verified' : 'rejected'}>
                                            {doc.status === 'APPROVED' ? 'Approved' : 'Rejected'}
                                        </Badge>
                                    )}
                                </div>
                            </div>

                            {doc.rejectionReason && (
                                <div className="mt-3 p-3 bg-red-100 rounded-lg">
                                    <p className="text-sm text-red-800">
                                        <strong>Rejection reason:</strong> {doc.rejectionReason}
                                    </p>
                                </div>
                            )}

                            {/* Reject Input */}
                            {rejectingDoc === doc.id && (
                                <div className="mt-4 p-4 bg-gray-50 rounded-lg">
                                    <label className="block text-sm font-medium text-gray-700 mb-2">
                                        Rejection Reason
                                    </label>
                                    <textarea
                                        value={rejectReason}
                                        onChange={(e) => setRejectReason(e.target.value)}
                                        placeholder="Explain why this document is being rejected..."
                                        className="input resize-none"
                                        rows={2}
                                    />
                                    <div className="flex gap-2 mt-3">
                                        <Button
                                            variant="ghost"
                                            size="sm"
                                            onClick={() => {
                                                setRejectingDoc(null);
                                                setRejectReason('');
                                            }}
                                        >
                                            Cancel
                                        </Button>
                                        <Button
                                            variant="danger"
                                            size="sm"
                                            onClick={handleRejectDoc}
                                            disabled={!rejectReason}
                                        >
                                            Confirm Rejection
                                        </Button>
                                    </div>
                                </div>
                            )}
                        </div>
                    ))}
                </div>
            </div>

            {/* Actions */}
            <div className="p-6 border-t border-gray-100 bg-gray-50">
                <div className="flex items-center justify-between">
                    <div>
                        {allDocsApproved && (
                            <p className="text-sm text-green-600 flex items-center gap-2">
                                <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                                </svg>
                                All documents approved
                            </p>
                        )}
                        {anyDocRejected && (
                            <p className="text-sm text-red-600 flex items-center gap-2">
                                <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                                </svg>
                                Some documents rejected
                            </p>
                        )}
                    </div>
                    <div className="flex gap-3">
                        <Button
                            variant="outline"
                            onClick={() => setShowRejectModal(true)}
                        >
                            Reject Company
                        </Button>
                        <Button
                            variant="primary"
                            disabled={!allDocsApproved}
                            onClick={() => onApproveCompany(verification.id)}
                        >
                            Approve Company
                        </Button>
                    </div>
                </div>
            </div>

            {/* Reject Company Modal - simplified version */}
            {showRejectModal && (
                <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
                    <div className="bg-white rounded-2xl max-w-md w-full p-6">
                        <h3 className="text-lg font-semibold text-gray-900 mb-2">Reject Company</h3>
                        <p className="text-gray-600 text-sm mb-4">
                            Are you sure you want to reject this company's verification?
                            They will need to resubmit their documents.
                        </p>
                        <div className="flex gap-3 justify-end">
                            <Button variant="ghost" onClick={() => setShowRejectModal(false)}>
                                Cancel
                            </Button>
                            <Button
                                variant="danger"
                                onClick={() => {
                                    onRejectCompany(verification.id);
                                    setShowRejectModal(false);
                                }}
                            >
                                Reject Company
                            </Button>
                        </div>
                    </div>
                </div>
            )}
        </Card>
    );
};

export default AdminVerificationDashboard;
