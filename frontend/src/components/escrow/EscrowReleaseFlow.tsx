'use client';

import React, { useState } from 'react';
import {
    Button,
    Card,
    Badge,
    ProgressSteps,
    Input,
    VerificationBadge,
    Avatar
} from '@/components/ui/UIKit';

// ============================================================
// ESCROW RELEASE FLOW
// Step-by-step guided escrow release with document verification
// ============================================================

interface EscrowMilestone {
    id: string;
    name: string;
    amount: number;
    status: 'pending' | 'ready' | 'released' | 'disputed';
    dueDate: string;
    documentsRequired: string[];
    documentsUploaded: { type: string; verified: boolean }[];
}

interface EscrowDetails {
    id: string;
    orderId: string;
    totalAmount: number;
    currency: string;
    buyer: { name: string; company: string; verified: boolean };
    seller: { name: string; company: string; verified: boolean };
    milestones: EscrowMilestone[];
    createdAt: string;
    status: 'active' | 'completed' | 'disputed';
}

const escrowSteps = [
    { id: 'review', label: 'Review Details', description: 'Verify order' },
    { id: 'documents', label: 'Document Check', description: 'Required docs' },
    { id: 'confirmation', label: 'Confirmation', description: 'Authorize release' },
    { id: 'complete', label: 'Complete', description: 'Funds released' },
];

export const EscrowReleaseFlow: React.FC<{ escrowId?: string }> = ({ escrowId }) => {
    const [currentStep, setCurrentStep] = useState(0);
    const [isProcessing, setIsProcessing] = useState(false);
    const [releaseConfirmed, setReleaseConfirmed] = useState(false);
    const [mfaCode, setMfaCode] = useState('');
    const [releaseNotes, setReleaseNotes] = useState('');

    // Mock escrow data
    const escrow: EscrowDetails = {
        id: 'ESC-2026-001234',
        orderId: 'ORD-2026-005678',
        totalAmount: 125000,
        currency: 'USD',
        buyer: {
            name: 'John Smith',
            company: 'Smith Trading Co.',
            verified: true,
        },
        seller: {
            name: 'Chen Wei',
            company: 'Shanghai Electronics Ltd.',
            verified: true,
        },
        milestones: [
            {
                id: 'm1',
                name: 'Initial Deposit',
                amount: 37500,
                status: 'released',
                dueDate: '2026-01-10',
                documentsRequired: ['COMMERCIAL_INVOICE', 'PROFORMA_INVOICE'],
                documentsUploaded: [
                    { type: 'COMMERCIAL_INVOICE', verified: true },
                    { type: 'PROFORMA_INVOICE', verified: true },
                ],
            },
            {
                id: 'm2',
                name: 'Production Complete',
                amount: 50000,
                status: 'ready',
                dueDate: '2026-01-20',
                documentsRequired: ['QUALITY_INSPECTION', 'PACKING_LIST'],
                documentsUploaded: [
                    { type: 'QUALITY_INSPECTION', verified: true },
                    { type: 'PACKING_LIST', verified: true },
                ],
            },
            {
                id: 'm3',
                name: 'Shipment Arrived',
                amount: 37500,
                status: 'pending',
                dueDate: '2026-02-01',
                documentsRequired: ['BILL_OF_LADING', 'CUSTOMS_CLEARANCE'],
                documentsUploaded: [],
            },
        ],
        createdAt: '2026-01-05T10:00:00Z',
        status: 'active',
    };

    const currentMilestone = escrow.milestones.find(m => m.status === 'ready');
    const completedMilestones = escrow.milestones.filter(m => m.status === 'released').length;
    const completionPercentage = Math.round((completedMilestones / escrow.milestones.length) * 100);

    const handleRelease = async () => {
        if (!mfaCode || mfaCode.length !== 6) {
            return;
        }

        setIsProcessing(true);
        try {
            // Simulate API call
            await new Promise(resolve => setTimeout(resolve, 2000));
            setCurrentStep(3);
        } catch (error) {
            console.error('Release failed:', error);
        } finally {
            setIsProcessing(false);
        }
    };

    const canProceed = () => {
        switch (currentStep) {
            case 0:
                return true;
            case 1:
                return currentMilestone?.documentsUploaded.every(d => d.verified) ?? false;
            case 2:
                return releaseConfirmed && mfaCode.length === 6;
            default:
                return false;
        }
    };

    return (
        <div className="max-w-3xl mx-auto py-8 px-4">
            {/* Header */}
            <div className="mb-8">
                <div className="flex items-center gap-2 text-sm text-gray-500 mb-2">
                    <span>Order #{escrow.orderId}</span>
                    <span>•</span>
                    <span>Escrow #{escrow.id}</span>
                </div>
                <h1 className="text-2xl font-bold text-gray-900">Release Escrow Funds</h1>
                <p className="text-gray-600 mt-1">
                    Review and authorize the release of milestone payment
                </p>
            </div>

            {/* Progress */}
            <div className="mb-8">
                <ProgressSteps steps={escrowSteps} currentStep={currentStep} />
            </div>

            {/* Escrow Overview Card */}
            <Card className="mb-6 p-6 bg-gradient-to-br from-indigo-50 to-purple-50 border-indigo-100">
                <div className="flex items-center justify-between mb-4">
                    <div>
                        <p className="text-sm text-indigo-600 font-medium">Total Escrow Value</p>
                        <p className="text-3xl font-bold text-gray-900">
                            ${escrow.totalAmount.toLocaleString()} <span className="text-lg text-gray-500">{escrow.currency}</span>
                        </p>
                    </div>
                    <div className="text-right">
                        <p className="text-sm text-gray-500">Progress</p>
                        <div className="flex items-center gap-2 mt-1">
                            <div className="w-24 h-2 bg-white rounded-full overflow-hidden">
                                <div
                                    className="h-full bg-indigo-600 rounded-full transition-all"
                                    style={{ width: `${completionPercentage}%` }}
                                />
                            </div>
                            <span className="text-sm font-medium text-gray-700">{completionPercentage}%</span>
                        </div>
                    </div>
                </div>

                {/* Parties */}
                <div className="grid grid-cols-2 gap-4 pt-4 border-t border-indigo-200">
                    <div className="flex items-center gap-3">
                        <Avatar name={escrow.buyer.name} size="sm" verified={escrow.buyer.verified} />
                        <div>
                            <p className="text-xs text-gray-500">Buyer</p>
                            <p className="text-sm font-medium text-gray-900">{escrow.buyer.company}</p>
                        </div>
                    </div>
                    <div className="flex items-center gap-3">
                        <Avatar name={escrow.seller.name} size="sm" verified={escrow.seller.verified} />
                        <div>
                            <p className="text-xs text-gray-500">Seller</p>
                            <p className="text-sm font-medium text-gray-900">{escrow.seller.company}</p>
                        </div>
                    </div>
                </div>
            </Card>

            {/* Step Content */}
            <Card className="mb-6" padding="lg">
                {currentStep === 0 && (
                    <ReviewStep escrow={escrow} currentMilestone={currentMilestone} />
                )}
                {currentStep === 1 && (
                    <DocumentCheckStep milestone={currentMilestone} />
                )}
                {currentStep === 2 && (
                    <ConfirmationStep
                        milestone={currentMilestone}
                        releaseConfirmed={releaseConfirmed}
                        setReleaseConfirmed={setReleaseConfirmed}
                        mfaCode={mfaCode}
                        setMfaCode={setMfaCode}
                        releaseNotes={releaseNotes}
                        setReleaseNotes={setReleaseNotes}
                    />
                )}
                {currentStep === 3 && (
                    <CompleteStep milestone={currentMilestone} />
                )}
            </Card>

            {/* Navigation */}
            {currentStep < 3 && (
                <div className="flex justify-between">
                    <Button
                        variant="outline"
                        onClick={() => setCurrentStep(prev => prev - 1)}
                        disabled={currentStep === 0}
                    >
                        Back
                    </Button>
                    <Button
                        variant="primary"
                        onClick={() => {
                            if (currentStep === 2) {
                                handleRelease();
                            } else {
                                setCurrentStep(prev => prev + 1);
                            }
                        }}
                        loading={isProcessing}
                        disabled={!canProceed()}
                    >
                        {currentStep === 2 ? 'Authorize Release' : 'Continue'}
                    </Button>
                </div>
            )}

            {currentStep === 3 && (
                <div className="flex justify-center">
                    <Button variant="primary" onClick={() => window.location.href = '/dashboard/escrow'}>
                        Return to Escrow Dashboard
                    </Button>
                </div>
            )}
        </div>
    );
};

// ============================================================
// STEP COMPONENTS
// ============================================================

interface ReviewStepProps {
    escrow: EscrowDetails;
    currentMilestone?: EscrowMilestone;
}

const ReviewStep: React.FC<ReviewStepProps> = ({ escrow, currentMilestone }) => {
    return (
        <div className="space-y-6">
            <div>
                <h2 className="text-lg font-semibold text-gray-900">Milestone Overview</h2>
                <p className="text-gray-600 mt-1">Review the milestone details before proceeding</p>
            </div>

            {/* Current Milestone */}
            {currentMilestone && (
                <div className="bg-green-50 border border-green-200 rounded-xl p-4">
                    <div className="flex items-start justify-between">
                        <div>
                            <div className="flex items-center gap-2">
                                <Badge variant="verified">Ready for Release</Badge>
                            </div>
                            <h3 className="text-lg font-medium text-gray-900 mt-2">{currentMilestone.name}</h3>
                            <p className="text-sm text-gray-500">Due: {currentMilestone.dueDate}</p>
                        </div>
                        <div className="text-right">
                            <p className="text-2xl font-bold text-gray-900">
                                ${currentMilestone.amount.toLocaleString()}
                            </p>
                            <p className="text-sm text-gray-500">to be released</p>
                        </div>
                    </div>
                </div>
            )}

            {/* All Milestones */}
            <div>
                <h3 className="text-sm font-medium text-gray-700 mb-3">All Milestones</h3>
                <div className="space-y-2">
                    {escrow.milestones.map((milestone, index) => (
                        <div
                            key={milestone.id}
                            className={`flex items-center justify-between p-4 rounded-xl border ${milestone.status === 'released' ? 'bg-gray-50 border-gray-200' :
                                    milestone.status === 'ready' ? 'bg-green-50 border-green-200' :
                                        'border-gray-200'
                                }`}
                        >
                            <div className="flex items-center gap-3">
                                <div className={`w-8 h-8 rounded-full flex items-center justify-center ${milestone.status === 'released' ? 'bg-green-100 text-green-600' :
                                        milestone.status === 'ready' ? 'bg-green-500 text-white' :
                                            'bg-gray-100 text-gray-400'
                                    }`}>
                                    {milestone.status === 'released' ? (
                                        <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                                            <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                                        </svg>
                                    ) : (
                                        <span className="text-sm font-medium">{index + 1}</span>
                                    )}
                                </div>
                                <div>
                                    <p className="font-medium text-gray-900">{milestone.name}</p>
                                    <p className="text-sm text-gray-500">Due: {milestone.dueDate}</p>
                                </div>
                            </div>
                            <div className="text-right">
                                <p className="font-medium text-gray-900">${milestone.amount.toLocaleString()}</p>
                                <Badge
                                    variant={
                                        milestone.status === 'released' ? 'verified' :
                                            milestone.status === 'ready' ? 'success' :
                                                'default'
                                    }
                                    size="sm"
                                >
                                    {milestone.status === 'released' ? 'Released' :
                                        milestone.status === 'ready' ? 'Ready' : 'Pending'}
                                </Badge>
                            </div>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
};

interface DocumentCheckStepProps {
    milestone?: EscrowMilestone;
}

const DocumentCheckStep: React.FC<DocumentCheckStepProps> = ({ milestone }) => {
    const documentLabels: Record<string, string> = {
        'COMMERCIAL_INVOICE': 'Commercial Invoice',
        'PROFORMA_INVOICE': 'Proforma Invoice',
        'QUALITY_INSPECTION': 'Quality Inspection Report',
        'PACKING_LIST': 'Packing List',
        'BILL_OF_LADING': 'Bill of Lading',
        'CUSTOMS_CLEARANCE': 'Customs Clearance Certificate',
    };

    return (
        <div className="space-y-6">
            <div>
                <h2 className="text-lg font-semibold text-gray-900">Document Verification</h2>
                <p className="text-gray-600 mt-1">
                    Verify that all required documents have been submitted and approved
                </p>
            </div>

            <div className="space-y-3">
                {milestone?.documentsRequired.map(docType => {
                    const uploaded = milestone.documentsUploaded.find(d => d.type === docType);

                    return (
                        <div
                            key={docType}
                            className={`flex items-center justify-between p-4 rounded-xl border ${uploaded?.verified ? 'border-green-200 bg-green-50' : 'border-gray-200'
                                }`}
                        >
                            <div className="flex items-center gap-3">
                                <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${uploaded?.verified ? 'bg-green-100' : 'bg-gray-100'
                                    }`}>
                                    {uploaded?.verified ? (
                                        <svg className="w-5 h-5 text-green-600" fill="currentColor" viewBox="0 0 20 20">
                                            <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                                        </svg>
                                    ) : (
                                        <svg className="w-5 h-5 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                        </svg>
                                    )}
                                </div>
                                <div>
                                    <p className="font-medium text-gray-900">
                                        {documentLabels[docType] || docType}
                                    </p>
                                    <p className="text-sm text-gray-500">
                                        {uploaded?.verified ? 'Uploaded and verified' : 'Not yet uploaded'}
                                    </p>
                                </div>
                            </div>
                            <div className="flex items-center gap-2">
                                {uploaded?.verified && (
                                    <Button variant="ghost" size="sm">
                                        View
                                    </Button>
                                )}
                                <Badge variant={uploaded?.verified ? 'verified' : 'pending'}>
                                    {uploaded?.verified ? 'Verified' : 'Required'}
                                </Badge>
                            </div>
                        </div>
                    );
                })}
            </div>

            {milestone?.documentsUploaded.every(d => d.verified) && (
                <div className="bg-green-50 border border-green-200 rounded-xl p-4 flex items-center gap-3">
                    <svg className="w-5 h-5 text-green-600" fill="currentColor" viewBox="0 0 20 20">
                        <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                    </svg>
                    <p className="text-sm font-medium text-green-800">
                        All required documents have been verified. You may proceed with the release.
                    </p>
                </div>
            )}
        </div>
    );
};

interface ConfirmationStepProps {
    milestone?: EscrowMilestone;
    releaseConfirmed: boolean;
    setReleaseConfirmed: (v: boolean) => void;
    mfaCode: string;
    setMfaCode: (v: string) => void;
    releaseNotes: string;
    setReleaseNotes: (v: string) => void;
}

const ConfirmationStep: React.FC<ConfirmationStepProps> = ({
    milestone,
    releaseConfirmed,
    setReleaseConfirmed,
    mfaCode,
    setMfaCode,
    releaseNotes,
    setReleaseNotes,
}) => {
    return (
        <div className="space-y-6">
            <div>
                <h2 className="text-lg font-semibold text-gray-900">Confirm Release</h2>
                <p className="text-gray-600 mt-1">
                    Authorize the release of funds to the seller
                </p>
            </div>

            {/* Amount Summary */}
            <div className="bg-indigo-50 border border-indigo-200 rounded-xl p-6 text-center">
                <p className="text-sm text-indigo-600 font-medium mb-2">Amount to Release</p>
                <p className="text-4xl font-bold text-gray-900">
                    ${milestone?.amount.toLocaleString()}
                </p>
                <p className="text-sm text-gray-500 mt-2">for "{milestone?.name}"</p>
            </div>

            {/* Confirmation Checkbox */}
            <div className="border border-gray-200 rounded-xl p-4">
                <label className="flex items-start gap-3 cursor-pointer">
                    <input
                        type="checkbox"
                        checked={releaseConfirmed}
                        onChange={(e) => setReleaseConfirmed(e.target.checked)}
                        className="w-5 h-5 mt-0.5 text-indigo-600 border-gray-300 rounded focus:ring-indigo-500"
                    />
                    <div>
                        <p className="font-medium text-gray-900">I confirm the release of these funds</p>
                        <p className="text-sm text-gray-500 mt-1">
                            I have verified that the goods/services have been delivered as per the agreement,
                            and all required documents have been validated. This action cannot be undone.
                        </p>
                    </div>
                </label>
            </div>

            {/* MFA Code */}
            <div className="border border-gray-200 rounded-xl p-4">
                <h3 className="font-medium text-gray-900 mb-2">Two-Factor Authentication</h3>
                <p className="text-sm text-gray-500 mb-4">
                    Enter the 6-digit code from your authenticator app to authorize this release
                </p>
                <Input
                    type="text"
                    placeholder="000000"
                    value={mfaCode}
                    onChange={(e) => setMfaCode(e.target.value.replace(/\D/g, '').slice(0, 6))}
                    className="text-center text-2xl tracking-widest font-mono"
                />
            </div>

            {/* Release Notes (Optional) */}
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                    Release Notes (Optional)
                </label>
                <textarea
                    value={releaseNotes}
                    onChange={(e) => setReleaseNotes(e.target.value)}
                    placeholder="Add any notes for this release..."
                    rows={3}
                    className="input resize-none"
                />
            </div>

            {/* Warning */}
            <div className="bg-amber-50 border border-amber-200 rounded-xl p-4 flex items-start gap-3">
                <svg className="w-5 h-5 text-amber-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                </svg>
                <div>
                    <p className="text-sm font-medium text-amber-800">This action is irreversible</p>
                    <p className="text-sm text-amber-700 mt-1">
                        Once released, funds will be transferred to the seller's account within 1-2 business days.
                        If there's a dispute, file it before authorizing the release.
                    </p>
                </div>
            </div>
        </div>
    );
};

interface CompleteStepProps {
    milestone?: EscrowMilestone;
}

const CompleteStep: React.FC<CompleteStepProps> = ({ milestone }) => {
    return (
        <div className="text-center py-8">
            <div className="w-20 h-20 bg-green-100 rounded-full flex items-center justify-center mx-auto mb-6">
                <svg className="w-10 h-10 text-green-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                </svg>
            </div>

            <h2 className="text-2xl font-bold text-gray-900 mb-2">Funds Released Successfully!</h2>
            <p className="text-gray-600 mb-6">
                ${milestone?.amount.toLocaleString()} has been released for "{milestone?.name}"
            </p>

            <div className="bg-gray-50 rounded-xl p-4 max-w-sm mx-auto">
                <dl className="space-y-2 text-sm">
                    <div className="flex justify-between">
                        <dt className="text-gray-500">Transaction ID</dt>
                        <dd className="font-mono text-gray-900">TXN-2026-789456</dd>
                    </div>
                    <div className="flex justify-between">
                        <dt className="text-gray-500">Released At</dt>
                        <dd className="text-gray-900">{new Date().toLocaleString()}</dd>
                    </div>
                    <div className="flex justify-between">
                        <dt className="text-gray-500">Expected Arrival</dt>
                        <dd className="text-gray-900">1-2 business days</dd>
                    </div>
                </dl>
            </div>

            <p className="text-sm text-gray-500 mt-6">
                A confirmation email has been sent to all parties.
                The transaction has been logged in the audit trail.
            </p>
        </div>
    );
};

export default EscrowReleaseFlow;
