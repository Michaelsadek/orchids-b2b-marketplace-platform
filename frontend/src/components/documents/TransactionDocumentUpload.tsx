'use client';

import React, { useState } from 'react';
import {
    Button,
    Card,
    Badge,
    ProgressSteps,
    FileUpload,
    VerificationBadge
} from '@/components/ui/UIKit';

// ============================================================
// TRANSACTION DOCUMENT UPLOAD FLOW
// For individual users - required before order completion
// ============================================================

interface RequiredDocument {
    type: string;
    label: string;
    description: string;
    required: boolean;
    status: 'pending' | 'uploaded' | 'verified' | 'rejected';
    uploadedFile?: {
        name: string;
        size: number;
        uploadedAt: string;
    };
    rejectionReason?: string;
}

interface TransactionDocumentUploadProps {
    orderId: string;
    onComplete?: () => void;
}

const documentSteps = [
    { id: 'review', label: 'Review Requirements', description: 'See what\'s needed' },
    { id: 'upload', label: 'Upload Documents', description: 'Add your files' },
    { id: 'verification', label: 'Verification', description: 'Await approval' },
];

export const TransactionDocumentUpload: React.FC<TransactionDocumentUploadProps> = ({
    orderId,
    onComplete
}) => {
    const [currentStep, setCurrentStep] = useState(0);
    const [isSubmitting, setIsSubmitting] = useState(false);

    // Mock required documents based on order/product type
    const [documents, setDocuments] = useState<RequiredDocument[]>([
        {
            type: 'COMMERCIAL_INVOICE',
            label: 'Commercial Invoice',
            description: 'Official invoice for the goods being traded',
            required: true,
            status: 'pending',
        },
        {
            type: 'PRODUCT_CERTIFICATE',
            label: 'Product Certificate',
            description: 'Certificate of conformity or quality for the product',
            required: true,
            status: 'pending',
        },
        {
            type: 'IMPORT_AUTHORIZATION',
            label: 'Import Authorization',
            description: 'Authorization document from your local customs authority',
            required: true,
            status: 'pending',
        },
        {
            type: 'INSURANCE_CERTIFICATE',
            label: 'Insurance Certificate',
            description: 'Cargo insurance documentation (if applicable)',
            required: false,
            status: 'pending',
        },
    ]);

    const requiredDocs = documents.filter(d => d.required);
    const uploadedDocs = documents.filter(d => d.status !== 'pending');
    const allRequiredUploaded = requiredDocs.every(d => d.status !== 'pending');
    const allVerified = requiredDocs.every(d => d.status === 'verified');

    const handleFileUpload = (files: File[], docType: string) => {
        if (files.length > 0) {
            const file = files[0];
            setDocuments(prev => prev.map(doc => {
                if (doc.type === docType) {
                    return {
                        ...doc,
                        status: 'uploaded' as const,
                        uploadedFile: {
                            name: file.name,
                            size: file.size,
                            uploadedAt: new Date().toISOString(),
                        },
                    };
                }
                return doc;
            }));
        }
    };

    const handleRemoveFile = (docType: string) => {
        setDocuments(prev => prev.map(doc => {
            if (doc.type === docType) {
                return {
                    ...doc,
                    status: 'pending' as const,
                    uploadedFile: undefined,
                };
            }
            return doc;
        }));
    };

    const handleSubmit = async () => {
        setIsSubmitting(true);
        try {
            // Simulate API call
            await new Promise(resolve => setTimeout(resolve, 2000));
            setCurrentStep(2);
        } catch (error) {
            console.error('Submit failed:', error);
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <div className="max-w-3xl mx-auto py-8 px-4">
            {/* Header */}
            <div className="mb-8">
                <div className="flex items-center gap-2 text-sm text-gray-500 mb-2">
                    <span>Order #{orderId}</span>
                </div>
                <h1 className="text-2xl font-bold text-gray-900">Upload Required Documents</h1>
                <p className="text-gray-600 mt-1">
                    These documents are required to complete your transaction
                </p>
            </div>

            {/* Progress Steps */}
            <div className="mb-8">
                <ProgressSteps steps={documentSteps} currentStep={currentStep} />
            </div>

            {/* Warning Banner */}
            {currentStep < 2 && (
                <div className="mb-6 bg-amber-50 border border-amber-200 rounded-xl p-4 flex items-start gap-3">
                    <svg className="w-5 h-5 text-amber-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                        <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                    </svg>
                    <div>
                        <p className="text-sm font-medium text-amber-800">Transaction Blocked</p>
                        <p className="text-sm text-amber-700 mt-1">
                            This transaction cannot be completed until all required documents are uploaded and verified by our compliance team.
                        </p>
                    </div>
                </div>
            )}

            {/* Main Content */}
            <Card className="mb-6" padding="lg">
                {currentStep === 0 && (
                    <div className="space-y-6">
                        <div>
                            <h2 className="text-lg font-semibold text-gray-900">Document Requirements</h2>
                            <p className="text-gray-600 mt-1">
                                The following documents are required for this transaction:
                            </p>
                        </div>

                        <div className="space-y-4">
                            {documents.map(doc => (
                                <div
                                    key={doc.type}
                                    className="flex items-start gap-4 p-4 border border-gray-200 rounded-xl"
                                >
                                    <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${doc.required ? 'bg-red-100' : 'bg-gray-100'
                                        }`}>
                                        <svg className={`w-5 h-5 ${doc.required ? 'text-red-600' : 'text-gray-500'}`} fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                        </svg>
                                    </div>
                                    <div className="flex-1">
                                        <div className="flex items-center gap-2">
                                            <h3 className="font-medium text-gray-900">{doc.label}</h3>
                                            {doc.required ? (
                                                <Badge variant="error" size="sm">Required</Badge>
                                            ) : (
                                                <Badge variant="default" size="sm">Optional</Badge>
                                            )}
                                        </div>
                                        <p className="text-sm text-gray-500 mt-1">{doc.description}</p>
                                    </div>
                                </div>
                            ))}
                        </div>

                        <div className="bg-blue-50 border border-blue-200 rounded-xl p-4">
                            <p className="text-sm text-blue-800">
                                <strong>Accepted formats:</strong> PDF, JPG, PNG (max 10MB per file).
                                Documents must be clearly legible and in English or with certified translation.
                            </p>
                        </div>
                    </div>
                )}

                {currentStep === 1 && (
                    <div className="space-y-6">
                        <div>
                            <h2 className="text-lg font-semibold text-gray-900">Upload Your Documents</h2>
                            <p className="text-gray-600 mt-1">
                                Upload all required documents below
                            </p>
                        </div>

                        <div className="space-y-4">
                            {documents.map(doc => (
                                <div
                                    key={doc.type}
                                    className={`border rounded-xl p-6 ${doc.status === 'uploaded' ? 'border-green-200 bg-green-50' : 'border-gray-200'
                                        }`}
                                >
                                    <div className="flex items-start justify-between mb-4">
                                        <div>
                                            <div className="flex items-center gap-2">
                                                <h3 className="font-medium text-gray-900">{doc.label}</h3>
                                                {doc.required ? (
                                                    <Badge variant="error" size="sm">Required</Badge>
                                                ) : (
                                                    <Badge variant="default" size="sm">Optional</Badge>
                                                )}
                                            </div>
                                            <p className="text-sm text-gray-500 mt-1">{doc.description}</p>
                                        </div>
                                        {doc.status === 'uploaded' && (
                                            <Badge variant="success" icon={
                                                <svg className="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                                                    <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                                                </svg>
                                            }>
                                                Uploaded
                                            </Badge>
                                        )}
                                    </div>

                                    {doc.uploadedFile ? (
                                        <div className="flex items-center justify-between bg-white rounded-lg p-3 border border-gray-200">
                                            <div className="flex items-center gap-3">
                                                <div className="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center">
                                                    <svg className="w-5 h-5 text-indigo-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                                    </svg>
                                                </div>
                                                <div>
                                                    <p className="text-sm font-medium text-gray-900">{doc.uploadedFile.name}</p>
                                                    <p className="text-xs text-gray-500">
                                                        {(doc.uploadedFile.size / 1024 / 1024).toFixed(2)} MB
                                                    </p>
                                                </div>
                                            </div>
                                            <button
                                                onClick={() => handleRemoveFile(doc.type)}
                                                className="text-sm text-red-600 hover:text-red-700 font-medium"
                                            >
                                                Remove
                                            </button>
                                        </div>
                                    ) : (
                                        <FileUpload
                                            accept=".pdf,.jpg,.jpeg,.png"
                                            onUpload={(files) => handleFileUpload(files, doc.type)}
                                            hint="PDF, JPG, or PNG up to 10MB"
                                        />
                                    )}
                                </div>
                            ))}
                        </div>
                    </div>
                )}

                {currentStep === 2 && (
                    <div className="text-center py-8">
                        <div className="w-20 h-20 bg-indigo-100 rounded-full flex items-center justify-center mx-auto mb-6">
                            <svg className="w-10 h-10 text-indigo-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                            </svg>
                        </div>

                        <h2 className="text-2xl font-bold text-gray-900 mb-2">Documents Submitted</h2>
                        <p className="text-gray-600 mb-6">
                            Your documents have been submitted for verification
                        </p>

                        <div className="bg-gray-50 rounded-xl p-6 max-w-md mx-auto mb-6">
                            <div className="space-y-3">
                                {documents.filter(d => d.status !== 'pending').map(doc => (
                                    <div key={doc.type} className="flex items-center justify-between">
                                        <span className="text-sm text-gray-600">{doc.label}</span>
                                        <Badge variant="pending" size="sm">Under Review</Badge>
                                    </div>
                                ))}
                            </div>
                        </div>

                        <div className="bg-blue-50 border border-blue-200 rounded-xl p-4 max-w-md mx-auto">
                            <p className="text-sm text-blue-800">
                                <strong>What happens next?</strong> Our compliance team will review your documents within
                                24-48 hours. You'll receive an email notification once verified.
                            </p>
                        </div>
                    </div>
                )}
            </Card>

            {/* Navigation */}
            {currentStep < 2 && (
                <div className="flex justify-between">
                    <Button
                        variant="outline"
                        onClick={() => setCurrentStep(prev => Math.max(0, prev - 1))}
                        disabled={currentStep === 0}
                    >
                        Back
                    </Button>

                    {currentStep === 0 && (
                        <Button
                            variant="primary"
                            onClick={() => setCurrentStep(1)}
                        >
                            Continue to Upload
                        </Button>
                    )}

                    {currentStep === 1 && (
                        <Button
                            variant="primary"
                            onClick={handleSubmit}
                            loading={isSubmitting}
                            disabled={!allRequiredUploaded}
                        >
                            Submit for Verification
                        </Button>
                    )}
                </div>
            )}

            {currentStep === 2 && (
                <div className="flex justify-center">
                    <Button variant="primary" onClick={onComplete}>
                        Return to Order
                    </Button>
                </div>
            )}
        </div>
    );
};

export default TransactionDocumentUpload;
