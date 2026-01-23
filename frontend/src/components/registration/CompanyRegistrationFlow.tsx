'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import {
    Button,
    Input,
    Card,
    ProgressSteps,
    FileUpload,
    Badge
} from '@/components/ui/UIKit';

// ============================================================
// COMPANY REGISTRATION FLOW
// Step-by-step guided registration with document upload
// ============================================================

interface DocumentUpload {
    file: File;
    type: string;
    status: 'pending' | 'uploading' | 'uploaded' | 'error';
    progress?: number;
}

const registrationSteps = [
    { id: 'account', label: 'Create Account', description: 'Basic info' },
    { id: 'company', label: 'Company Details', description: 'Business info' },
    { id: 'documents', label: 'Documents', description: 'Verification' },
    { id: 'review', label: 'Review', description: 'Submit' },
];

const requiredDocuments = [
    {
        type: 'BUSINESS_REGISTRATION',
        label: 'Business Registration Certificate',
        description: 'Official document proving your company registration',
        required: true,
        accept: '.pdf,.jpg,.jpeg,.png',
    },
    {
        type: 'TAX_CERTIFICATE',
        label: 'Tax ID / VAT Certificate',
        description: 'Your tax identification or VAT registration document',
        required: true,
        accept: '.pdf,.jpg,.jpeg,.png',
    },
    {
        type: 'IMPORT_EXPORT_LICENSE',
        label: 'Import/Export License',
        description: 'Your import or export license (if applicable)',
        required: false,
        accept: '.pdf,.jpg,.jpeg,.png',
    },
];

export const CompanyRegistrationFlow: React.FC = () => {
    const router = useRouter();
    const [currentStep, setCurrentStep] = useState(0);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [errors, setErrors] = useState<Record<string, string>>({});

    // Form state
    const [accountData, setAccountData] = useState({
        email: '',
        password: '',
        confirmPassword: '',
        acceptTerms: false,
    });

    const [companyData, setCompanyData] = useState({
        companyName: '',
        registrationNumber: '',
        country: '',
        city: '',
        address: '',
        phone: '',
        website: '',
        businessType: '',
        yearEstablished: '',
        employeeCount: '',
        annualRevenue: '',
        description: '',
    });

    const [documents, setDocuments] = useState<DocumentUpload[]>([]);

    // Validation
    const validateAccountStep = () => {
        const newErrors: Record<string, string> = {};

        if (!accountData.email) newErrors.email = 'Email is required';
        else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(accountData.email)) {
            newErrors.email = 'Invalid email format';
        }

        if (!accountData.password) newErrors.password = 'Password is required';
        else if (accountData.password.length < 8) {
            newErrors.password = 'Password must be at least 8 characters';
        }

        if (accountData.password !== accountData.confirmPassword) {
            newErrors.confirmPassword = 'Passwords do not match';
        }

        if (!accountData.acceptTerms) {
            newErrors.acceptTerms = 'You must accept the terms and conditions';
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const validateCompanyStep = () => {
        const newErrors: Record<string, string> = {};

        if (!companyData.companyName) newErrors.companyName = 'Company name is required';
        if (!companyData.registrationNumber) newErrors.registrationNumber = 'Registration number is required';
        if (!companyData.country) newErrors.country = 'Country is required';
        if (!companyData.city) newErrors.city = 'City is required';
        if (!companyData.address) newErrors.address = 'Address is required';
        if (!companyData.phone) newErrors.phone = 'Phone number is required';
        if (!companyData.businessType) newErrors.businessType = 'Business type is required';

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const validateDocumentsStep = () => {
        const newErrors: Record<string, string> = {};

        requiredDocuments.forEach(doc => {
            if (doc.required) {
                const uploaded = documents.find(d => d.type === doc.type);
                if (!uploaded) {
                    newErrors[doc.type] = `${doc.label} is required`;
                }
            }
        });

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleNext = () => {
        let isValid = false;

        switch (currentStep) {
            case 0:
                isValid = validateAccountStep();
                break;
            case 1:
                isValid = validateCompanyStep();
                break;
            case 2:
                isValid = validateDocumentsStep();
                break;
            case 3:
                handleSubmit();
                return;
        }

        if (isValid) {
            setCurrentStep(prev => prev + 1);
            setErrors({});
        }
    };

    const handleBack = () => {
        setCurrentStep(prev => prev - 1);
        setErrors({});
    };

    const handleDocumentUpload = (files: File[], docType: string) => {
        if (files.length > 0) {
            // Remove existing file of same type
            setDocuments(prev => [
                ...prev.filter(d => d.type !== docType),
                { file: files[0], type: docType, status: 'uploaded' }
            ]);
        }
    };

    const handleSubmit = async () => {
        setIsSubmitting(true);

        try {
            // Simulate API call
            await new Promise(resolve => setTimeout(resolve, 2000));

            // Redirect to success page or dashboard
            router.push('/onboarding/success');
        } catch (error) {
            console.error('Registration failed:', error);
        } finally {
            setIsSubmitting(false);
        }
    };

    const renderStepContent = () => {
        switch (currentStep) {
            case 0:
                return <AccountStep data={accountData} setData={setAccountData} errors={errors} />;
            case 1:
                return <CompanyStep data={companyData} setData={setCompanyData} errors={errors} />;
            case 2:
                return (
                    <DocumentsStep
                        documents={documents}
                        onUpload={handleDocumentUpload}
                        errors={errors}
                    />
                );
            case 3:
                return (
                    <ReviewStep
                        accountData={accountData}
                        companyData={companyData}
                        documents={documents}
                    />
                );
            default:
                return null;
        }
    };

    return (
        <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 py-12 px-4">
            <div className="max-w-4xl mx-auto">
                {/* Header */}
                <div className="text-center mb-12">
                    <Link href="/" className="inline-flex items-center gap-3 mb-8">
                        <div className="w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center">
                            <span className="text-white font-bold text-xl">T</span>
                        </div>
                        <span className="font-bold text-2xl text-gray-900">Teleport</span>
                    </Link>
                    <h1 className="text-3xl font-bold text-gray-900 mb-3">Create Your Company Account</h1>
                    <p className="text-gray-600 max-w-md mx-auto">
                        Join thousands of verified businesses on the world's most trusted B2B marketplace
                    </p>
                </div>

                {/* Progress Steps */}
                <div className="mb-12">
                    <ProgressSteps steps={registrationSteps} currentStep={currentStep} />
                </div>

                {/* Step Content */}
                <Card className="mb-8" padding="lg">
                    {renderStepContent()}
                </Card>

                {/* Navigation Buttons */}
                <div className="flex justify-between">
                    <Button
                        variant="outline"
                        onClick={handleBack}
                        disabled={currentStep === 0}
                        icon={
                            <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
                            </svg>
                        }
                    >
                        Back
                    </Button>

                    <Button
                        variant="primary"
                        onClick={handleNext}
                        loading={isSubmitting}
                        icon={
                            currentStep === 3 ? undefined : (
                                <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                                </svg>
                            )
                        }
                        iconPosition="right"
                    >
                        {currentStep === 3 ? 'Submit for Verification' : 'Continue'}
                    </Button>
                </div>

                {/* Login Link */}
                <p className="text-center mt-8 text-gray-600">
                    Already have an account?{' '}
                    <Link href="/login" className="text-indigo-600 font-medium hover:text-indigo-500">
                        Sign in
                    </Link>
                </p>
            </div>
        </div>
    );
};

// ============================================================
// STEP COMPONENTS
// ============================================================

interface AccountStepProps {
    data: typeof CompanyRegistrationFlow.prototype.accountData;
    setData: React.Dispatch<React.SetStateAction<any>>;
    errors: Record<string, string>;
}

const AccountStep: React.FC<AccountStepProps> = ({ data, setData, errors }) => {
    return (
        <div className="space-y-6">
            <div className="text-center mb-8">
                <h2 className="text-xl font-semibold text-gray-900">Account Information</h2>
                <p className="text-gray-600 mt-1">Let's start with your login credentials</p>
            </div>

            <Input
                label="Business Email"
                type="email"
                placeholder="company@example.com"
                value={data.email}
                onChange={(e) => setData((prev: any) => ({ ...prev, email: e.target.value }))}
                error={errors.email}
                icon={
                    <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                    </svg>
                }
                required
            />

            <Input
                label="Password"
                type="password"
                placeholder="Create a strong password"
                value={data.password}
                onChange={(e) => setData((prev: any) => ({ ...prev, password: e.target.value }))}
                error={errors.password}
                hint="Must be at least 8 characters with uppercase, lowercase, number, and special character"
                required
            />

            <Input
                label="Confirm Password"
                type="password"
                placeholder="Confirm your password"
                value={data.confirmPassword}
                onChange={(e) => setData((prev: any) => ({ ...prev, confirmPassword: e.target.value }))}
                error={errors.confirmPassword}
                required
            />

            <div className="flex items-start gap-3 pt-4">
                <input
                    type="checkbox"
                    id="terms"
                    checked={data.acceptTerms}
                    onChange={(e) => setData((prev: any) => ({ ...prev, acceptTerms: e.target.checked }))}
                    className="w-4 h-4 mt-1 text-indigo-600 border-gray-300 rounded focus:ring-indigo-500"
                />
                <label htmlFor="terms" className="text-sm text-gray-600">
                    I agree to the{' '}
                    <Link href="/terms" className="text-indigo-600 hover:underline">Terms of Service</Link>
                    {' '}and{' '}
                    <Link href="/privacy" className="text-indigo-600 hover:underline">Privacy Policy</Link>
                </label>
            </div>
            {errors.acceptTerms && (
                <p className="text-sm text-red-600">{errors.acceptTerms}</p>
            )}
        </div>
    );
};

interface CompanyStepProps {
    data: any;
    setData: React.Dispatch<React.SetStateAction<any>>;
    errors: Record<string, string>;
}

const CompanyStep: React.FC<CompanyStepProps> = ({ data, setData, errors }) => {
    const businessTypes = [
        'Manufacturer',
        'Distributor',
        'Wholesaler',
        'Retailer',
        'Trading Company',
        'Agent',
        'Other',
    ];

    return (
        <div className="space-y-6">
            <div className="text-center mb-8">
                <h2 className="text-xl font-semibold text-gray-900">Company Details</h2>
                <p className="text-gray-600 mt-1">Tell us about your business</p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <Input
                    label="Company Name"
                    placeholder="Acme Corporation"
                    value={data.companyName}
                    onChange={(e) => setData((prev: any) => ({ ...prev, companyName: e.target.value }))}
                    error={errors.companyName}
                    required
                />

                <Input
                    label="Registration Number"
                    placeholder="e.g., 12345678"
                    value={data.registrationNumber}
                    onChange={(e) => setData((prev: any) => ({ ...prev, registrationNumber: e.target.value }))}
                    error={errors.registrationNumber}
                    required
                />

                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Business Type <span className="text-red-500">*</span>
                    </label>
                    <select
                        value={data.businessType}
                        onChange={(e) => setData((prev: any) => ({ ...prev, businessType: e.target.value }))}
                        className="input"
                    >
                        <option value="">Select business type</option>
                        {businessTypes.map(type => (
                            <option key={type} value={type}>{type}</option>
                        ))}
                    </select>
                    {errors.businessType && (
                        <p className="mt-1.5 text-sm text-red-600">{errors.businessType}</p>
                    )}
                </div>

                <Input
                    label="Year Established"
                    type="number"
                    placeholder="e.g., 2010"
                    value={data.yearEstablished}
                    onChange={(e) => setData((prev: any) => ({ ...prev, yearEstablished: e.target.value }))}
                />

                <Input
                    label="Country"
                    placeholder="e.g., United States"
                    value={data.country}
                    onChange={(e) => setData((prev: any) => ({ ...prev, country: e.target.value }))}
                    error={errors.country}
                    required
                />

                <Input
                    label="City"
                    placeholder="e.g., New York"
                    value={data.city}
                    onChange={(e) => setData((prev: any) => ({ ...prev, city: e.target.value }))}
                    error={errors.city}
                    required
                />

                <div className="md:col-span-2">
                    <Input
                        label="Business Address"
                        placeholder="123 Business Street, Suite 100"
                        value={data.address}
                        onChange={(e) => setData((prev: any) => ({ ...prev, address: e.target.value }))}
                        error={errors.address}
                        required
                    />
                </div>

                <Input
                    label="Phone Number"
                    type="tel"
                    placeholder="+1 (555) 000-0000"
                    value={data.phone}
                    onChange={(e) => setData((prev: any) => ({ ...prev, phone: e.target.value }))}
                    error={errors.phone}
                    required
                />

                <Input
                    label="Website"
                    type="url"
                    placeholder="https://www.example.com"
                    value={data.website}
                    onChange={(e) => setData((prev: any) => ({ ...prev, website: e.target.value }))}
                />
            </div>

            <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                    Company Description
                </label>
                <textarea
                    value={data.description}
                    onChange={(e) => setData((prev: any) => ({ ...prev, description: e.target.value }))}
                    placeholder="Describe your company, products, and services..."
                    rows={4}
                    className="input resize-none"
                />
            </div>
        </div>
    );
};

interface DocumentsStepProps {
    documents: DocumentUpload[];
    onUpload: (files: File[], docType: string) => void;
    errors: Record<string, string>;
}

const DocumentsStep: React.FC<DocumentsStepProps> = ({ documents, onUpload, errors }) => {
    return (
        <div className="space-y-8">
            <div className="text-center mb-8">
                <h2 className="text-xl font-semibold text-gray-900">Verification Documents</h2>
                <p className="text-gray-600 mt-1">
                    Upload the required documents to verify your company
                </p>
            </div>

            <div className="bg-amber-50 border border-amber-200 rounded-xl p-4 flex items-start gap-3">
                <svg className="w-5 h-5 text-amber-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                </svg>
                <div>
                    <p className="text-sm font-medium text-amber-800">Important Notice</p>
                    <p className="text-sm text-amber-700 mt-1">
                        Your account will remain restricted until all required documents are verified by our compliance team.
                        This typically takes 1-2 business days.
                    </p>
                </div>
            </div>

            <div className="space-y-6">
                {requiredDocuments.map((doc) => {
                    const uploaded = documents.find(d => d.type === doc.type);

                    return (
                        <div key={doc.type} className="border border-gray-200 rounded-xl p-6">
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
                                {uploaded && (
                                    <Badge variant="verified" icon={
                                        <svg className="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                                            <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                                        </svg>
                                    }>
                                        Uploaded
                                    </Badge>
                                )}
                            </div>

                            {uploaded ? (
                                <div className="flex items-center justify-between bg-gray-50 rounded-lg p-3">
                                    <div className="flex items-center gap-3">
                                        <div className="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center">
                                            <svg className="w-5 h-5 text-indigo-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                            </svg>
                                        </div>
                                        <div>
                                            <p className="text-sm font-medium text-gray-900">{uploaded.file.name}</p>
                                            <p className="text-xs text-gray-500">
                                                {(uploaded.file.size / 1024 / 1024).toFixed(2)} MB
                                            </p>
                                        </div>
                                    </div>
                                    <button
                                        onClick={() => onUpload([], doc.type)}
                                        className="text-sm text-red-600 hover:text-red-700 font-medium"
                                    >
                                        Remove
                                    </button>
                                </div>
                            ) : (
                                <FileUpload
                                    accept={doc.accept}
                                    onUpload={(files) => onUpload(files, doc.type)}
                                    hint={`Accepted formats: ${doc.accept.replace(/\./g, '').toUpperCase()}`}
                                    error={errors[doc.type]}
                                />
                            )}
                        </div>
                    );
                })}
            </div>
        </div>
    );
};

interface ReviewStepProps {
    accountData: any;
    companyData: any;
    documents: DocumentUpload[];
}

const ReviewStep: React.FC<ReviewStepProps> = ({ accountData, companyData, documents }) => {
    return (
        <div className="space-y-8">
            <div className="text-center mb-8">
                <h2 className="text-xl font-semibold text-gray-900">Review Your Information</h2>
                <p className="text-gray-600 mt-1">
                    Please verify all details before submitting
                </p>
            </div>

            {/* Account Information */}
            <div className="border border-gray-200 rounded-xl p-6">
                <h3 className="text-lg font-medium text-gray-900 mb-4">Account Information</h3>
                <dl className="grid grid-cols-1 gap-4">
                    <div className="flex items-center justify-between py-2 border-b border-gray-100">
                        <dt className="text-sm text-gray-500">Email</dt>
                        <dd className="text-sm font-medium text-gray-900">{accountData.email}</dd>
                    </div>
                </dl>
            </div>

            {/* Company Information */}
            <div className="border border-gray-200 rounded-xl p-6">
                <h3 className="text-lg font-medium text-gray-900 mb-4">Company Information</h3>
                <dl className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    {[
                        { label: 'Company Name', value: companyData.companyName },
                        { label: 'Registration Number', value: companyData.registrationNumber },
                        { label: 'Business Type', value: companyData.businessType },
                        { label: 'Country', value: companyData.country },
                        { label: 'City', value: companyData.city },
                        { label: 'Phone', value: companyData.phone },
                    ].map((item, index) => (
                        <div key={index} className="flex items-center justify-between py-2 border-b border-gray-100">
                            <dt className="text-sm text-gray-500">{item.label}</dt>
                            <dd className="text-sm font-medium text-gray-900">{item.value || '-'}</dd>
                        </div>
                    ))}
                </dl>
            </div>

            {/* Uploaded Documents */}
            <div className="border border-gray-200 rounded-xl p-6">
                <h3 className="text-lg font-medium text-gray-900 mb-4">Uploaded Documents</h3>
                <div className="space-y-3">
                    {documents.map((doc, index) => {
                        const docConfig = requiredDocuments.find(d => d.type === doc.type);
                        return (
                            <div key={index} className="flex items-center justify-between py-2 border-b border-gray-100">
                                <div className="flex items-center gap-3">
                                    <svg className="w-5 h-5 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                                        <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                                    </svg>
                                    <span className="text-sm text-gray-900">{docConfig?.label}</span>
                                </div>
                                <span className="text-sm text-gray-500">{doc.file.name}</span>
                            </div>
                        );
                    })}
                </div>
            </div>

            {/* Verification Notice */}
            <div className="bg-indigo-50 border border-indigo-200 rounded-xl p-4 flex items-start gap-3">
                <svg className="w-5 h-5 text-indigo-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clipRule="evenodd" />
                </svg>
                <div>
                    <p className="text-sm font-medium text-indigo-800">What happens next?</p>
                    <p className="text-sm text-indigo-700 mt-1">
                        Our compliance team will review your documents within 1-2 business days.
                        You'll receive an email notification once your account is verified.
                        You can still browse the marketplace, but some features will be restricted until verification is complete.
                    </p>
                </div>
            </div>
        </div>
    );
};

export default CompanyRegistrationFlow;
