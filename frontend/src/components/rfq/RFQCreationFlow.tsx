'use client';

import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import {
    Button,
    Input,
    Card,
    ProgressSteps,
    FileUpload,
    Badge,
    VerificationBadge
} from '@/components/ui/UIKit';
import { rfqService } from '@/services/rfq';
import { toast } from 'react-hot-toast';

// ============================================================
// RFQ CREATION FLOW
// Step-by-step guided RFQ submission with document support
// ============================================================

const rfqSteps = [
    { id: 'product', label: 'Product Details', description: 'What do you need?' },
    { id: 'requirements', label: 'Requirements', description: 'Specifications' },
    { id: 'documents', label: 'Documents', description: 'Supporting files' },
    { id: 'review', label: 'Review & Submit', description: 'Confirm details' },
];

const productCategories = [
    'Electronics & Components',
    'Machinery & Equipment',
    'Textiles & Apparel',
    'Food & Agriculture',
    'Chemicals & Materials',
    'Construction & Building',
    'Automotive Parts',
    'Medical Equipment',
    'Consumer Goods',
    'Other',
];

const incoterms = ['EXW', 'FOB', 'CIF', 'CFR', 'DDP', 'DAP', 'FCA', 'CPT'];

interface RFQDocument {
    file: File;
    type: string;
    description?: string;
}

export const RFQCreationFlow: React.FC = () => {
    const router = useRouter();
    const [currentStep, setCurrentStep] = useState(0);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [errors, setErrors] = useState<Record<string, string>>({});

    // Form state
    const [productData, setProductData] = useState({
        title: '',
        category: '',
        description: '',
        keywords: '',
    });

    const [requirementsData, setRequirementsData] = useState({
        quantity: '',
        unit: 'pieces',
        targetPrice: '',
        currency: 'USD',
        deliveryDate: '',
        destinationCountry: '',
        destinationPort: '',
        incoterm: '',
        qualityCertifications: [] as string[],
        additionalRequirements: '',
    });

    const [documents, setDocuments] = useState<RFQDocument[]>([]);
    const [rfqVisibility, setRfqVisibility] = useState<'public' | 'private'>('public');

    // Validation
    const validateProductStep = () => {
        const newErrors: Record<string, string> = {};
        if (!productData.title) newErrors.title = 'Product title is required';
        if (!productData.category) newErrors.category = 'Category is required';
        if (!productData.description || productData.description.length < 50) {
            newErrors.description = 'Description must be at least 50 characters';
        }
        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const validateRequirementsStep = () => {
        const newErrors: Record<string, string> = {};
        if (!requirementsData.quantity) newErrors.quantity = 'Quantity is required';
        if (!requirementsData.destinationCountry) newErrors.destinationCountry = 'Destination country is required';
        if (!requirementsData.incoterm) newErrors.incoterm = 'Incoterm is required';
        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleNext = () => {
        let isValid = true;

        switch (currentStep) {
            case 0:
                isValid = validateProductStep();
                break;
            case 1:
                isValid = validateRequirementsStep();
                break;
            case 2:
                // Documents step - optional, no validation required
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
        files.forEach(file => {
            setDocuments(prev => [...prev, { file, type: docType }]);
        });
    };

    const removeDocument = (index: number) => {
        setDocuments(prev => prev.filter((_, i) => i !== index));
    };

    const handleSubmit = async () => {
        setIsSubmitting(true);
        try {
            await rfqService.createRFQ({
                title: productData.title,
                description: productData.description,
                productCategory: productData.category,
                quantity: parseInt(requirementsData.quantity),
                unit: requirementsData.unit,
                targetPrice: parseFloat(requirementsData.targetPrice),
                currency: requirementsData.currency,
                destinationCountry: requirementsData.destinationCountry,
                deliveryDate: requirementsData.deliveryDate,
                specialRequirements: requirementsData.additionalRequirements
            });
            toast.success('RFQ submitted successfully!');
            router.push('/dashboard/rfqs?success=true');
        } catch (error) {
            console.error('RFQ submission failed:', error);
            toast.error('Failed to submit RFQ. Please try again.');
        } finally {
            setIsSubmitting(false);
        }
    };

    const renderStepContent = () => {
        switch (currentStep) {
            case 0:
                return <ProductStep data={productData} setData={setProductData} errors={errors} />;
            case 1:
                return <RequirementsStep data={requirementsData} setData={setRequirementsData} errors={errors} />;
            case 2:
                return (
                    <DocumentsStep
                        documents={documents}
                        onUpload={handleDocumentUpload}
                        onRemove={removeDocument}
                    />
                );
            case 3:
                return (
                    <ReviewStep
                        productData={productData}
                        requirementsData={requirementsData}
                        documents={documents}
                        visibility={rfqVisibility}
                        setVisibility={setRfqVisibility}
                    />
                );
            default:
                return null;
        }
    };

    return (
        <div className="max-w-4xl mx-auto py-8 px-4">
            {/* Header */}
            <div className="mb-8">
                <h1 className="text-2xl font-bold text-gray-900">Create Request for Quote</h1>
                <p className="text-gray-600 mt-1">
                    Describe what you need and receive quotes from verified suppliers worldwide
                </p>
            </div>

            {/* Progress Steps */}
            <div className="mb-8">
                <ProgressSteps steps={rfqSteps} currentStep={currentStep} />
            </div>

            {/* Step Content */}
            <Card className="mb-8" padding="lg">
                {renderStepContent()}
            </Card>

            {/* Navigation */}
            <div className="flex justify-between">
                <Button variant="outline" onClick={handleBack} disabled={currentStep === 0}>
                    Back
                </Button>
                <div className="flex gap-3">
                    <Button variant="ghost" onClick={() => router.back()}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={handleNext} loading={isSubmitting}>
                        {currentStep === 3 ? 'Submit RFQ' : 'Continue'}
                    </Button>
                </div>
            </div>
        </div>
    );
};

// ============================================================
// STEP COMPONENTS
// ============================================================

interface ProductStepProps {
    data: any;
    setData: React.Dispatch<React.SetStateAction<any>>;
    errors: Record<string, string>;
}

const ProductStep: React.FC<ProductStepProps> = ({ data, setData, errors }) => {
    return (
        <div className="space-y-6">
            <div className="mb-6">
                <h2 className="text-lg font-semibold text-gray-900">Product Information</h2>
                <p className="text-gray-600 mt-1">Describe the product or service you're looking for</p>
            </div>

            <Input
                label="Product Title"
                placeholder="e.g., Industrial Grade Stainless Steel Bolts"
                value={data.title}
                onChange={(e) => setData((prev: any) => ({ ...prev, title: e.target.value }))}
                error={errors.title}
                required
            />

            <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                    Category <span className="text-red-500">*</span>
                </label>
                <select
                    value={data.category}
                    onChange={(e) => setData((prev: any) => ({ ...prev, category: e.target.value }))}
                    className="input"
                >
                    <option value="">Select a category</option>
                    {productCategories.map(cat => (
                        <option key={cat} value={cat}>{cat}</option>
                    ))}
                </select>
                {errors.category && (
                    <p className="mt-1.5 text-sm text-red-600">{errors.category}</p>
                )}
            </div>

            <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                    Detailed Description <span className="text-red-500">*</span>
                </label>
                <textarea
                    value={data.description}
                    onChange={(e) => setData((prev: any) => ({ ...prev, description: e.target.value }))}
                    placeholder="Provide a detailed description including specifications, materials, dimensions, colors, etc."
                    rows={6}
                    className="input resize-none"
                />
                <div className="flex justify-between mt-1.5">
                    {errors.description ? (
                        <p className="text-sm text-red-600">{errors.description}</p>
                    ) : (
                        <p className="text-sm text-gray-500">Minimum 50 characters</p>
                    )}
                    <p className="text-sm text-gray-500">{data.description.length}/50</p>
                </div>
            </div>

            <Input
                label="Keywords (optional)"
                placeholder="e.g., stainless steel, M10, hex head, industrial"
                value={data.keywords}
                onChange={(e) => setData((prev: any) => ({ ...prev, keywords: e.target.value }))}
                hint="Separate keywords with commas to help suppliers find your RFQ"
            />

            {/* AI Suggestion Banner */}
            <div className="bg-gradient-to-r from-indigo-50 to-purple-50 border border-indigo-100 rounded-xl p-4 flex items-start gap-3">
                <div className="w-8 h-8 rounded-lg bg-indigo-100 flex items-center justify-center flex-shrink-0">
                    <svg className="w-4 h-4 text-indigo-600" fill="currentColor" viewBox="0 0 20 20">
                        <path d="M10 2a6 6 0 00-6 6v3.586l-.707.707A1 1 0 004 14h12a1 1 0 00.707-1.707L16 11.586V8a6 6 0 00-6-6z" />
                    </svg>
                </div>
                <div>
                    <p className="text-sm font-medium text-indigo-900">Pro Tip</p>
                    <p className="text-sm text-indigo-700 mt-0.5">
                        Include technical specifications, quality standards (e.g., ISO, CE), and any certifications required.
                        The more details you provide, the more accurate quotes you'll receive.
                    </p>
                </div>
            </div>
        </div>
    );
};

interface RequirementsStepProps {
    data: any;
    setData: React.Dispatch<React.SetStateAction<any>>;
    errors: Record<string, string>;
}

const RequirementsStep: React.FC<RequirementsStepProps> = ({ data, setData, errors }) => {
    const units = ['pieces', 'sets', 'kg', 'tons', 'meters', 'liters', 'boxes', 'pallets'];
    const currencies = ['USD', 'EUR', 'GBP', 'CNY', 'AED'];
    const certifications = ['ISO 9001', 'ISO 14001', 'CE', 'FDA', 'GOTS', 'BSCI', 'SA8000'];

    const toggleCertification = (cert: string) => {
        const current = data.qualityCertifications || [];
        if (current.includes(cert)) {
            setData((prev: any) => ({
                ...prev,
                qualityCertifications: current.filter((c: string) => c !== cert)
            }));
        } else {
            setData((prev: any) => ({
                ...prev,
                qualityCertifications: [...current, cert]
            }));
        }
    };

    return (
        <div className="space-y-6">
            <div className="mb-6">
                <h2 className="text-lg font-semibold text-gray-900">Order Requirements</h2>
                <p className="text-gray-600 mt-1">Specify quantity, pricing, and delivery details</p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Quantity <span className="text-red-500">*</span>
                    </label>
                    <div className="flex gap-2">
                        <input
                            type="number"
                            value={data.quantity}
                            onChange={(e) => setData((prev: any) => ({ ...prev, quantity: e.target.value }))}
                            placeholder="Enter quantity"
                            className="input flex-1"
                        />
                        <select
                            value={data.unit}
                            onChange={(e) => setData((prev: any) => ({ ...prev, unit: e.target.value }))}
                            className="input w-32"
                        >
                            {units.map(unit => (
                                <option key={unit} value={unit}>{unit}</option>
                            ))}
                        </select>
                    </div>
                    {errors.quantity && (
                        <p className="mt-1.5 text-sm text-red-600">{errors.quantity}</p>
                    )}
                </div>

                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Target Unit Price (optional)
                    </label>
                    <div className="flex gap-2">
                        <select
                            value={data.currency}
                            onChange={(e) => setData((prev: any) => ({ ...prev, currency: e.target.value }))}
                            className="input w-24"
                        >
                            {currencies.map(c => (
                                <option key={c} value={c}>{c}</option>
                            ))}
                        </select>
                        <input
                            type="number"
                            value={data.targetPrice}
                            onChange={(e) => setData((prev: any) => ({ ...prev, targetPrice: e.target.value }))}
                            placeholder="Target price per unit"
                            className="input flex-1"
                        />
                    </div>
                </div>

                <Input
                    label="Required Delivery Date"
                    type="date"
                    value={data.deliveryDate}
                    onChange={(e) => setData((prev: any) => ({ ...prev, deliveryDate: e.target.value }))}
                />

                <Input
                    label="Destination Country"
                    placeholder="e.g., United States"
                    value={data.destinationCountry}
                    onChange={(e) => setData((prev: any) => ({ ...prev, destinationCountry: e.target.value }))}
                    error={errors.destinationCountry}
                    required
                />

                <Input
                    label="Destination Port/City"
                    placeholder="e.g., Los Angeles, CA"
                    value={data.destinationPort}
                    onChange={(e) => setData((prev: any) => ({ ...prev, destinationPort: e.target.value }))}
                />

                <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Incoterm <span className="text-red-500">*</span>
                    </label>
                    <select
                        value={data.incoterm}
                        onChange={(e) => setData((prev: any) => ({ ...prev, incoterm: e.target.value }))}
                        className="input"
                    >
                        <option value="">Select Incoterm</option>
                        {incoterms.map(term => (
                            <option key={term} value={term}>{term}</option>
                        ))}
                    </select>
                    {errors.incoterm && (
                        <p className="mt-1.5 text-sm text-red-600">{errors.incoterm}</p>
                    )}
                </div>
            </div>

            {/* Certifications */}
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-3">
                    Required Certifications (optional)
                </label>
                <div className="flex flex-wrap gap-2">
                    {certifications.map(cert => (
                        <button
                            key={cert}
                            type="button"
                            onClick={() => toggleCertification(cert)}
                            className={`
                px-4 py-2 rounded-xl text-sm font-medium transition-all
                ${data.qualityCertifications?.includes(cert)
                                    ? 'bg-indigo-100 text-indigo-700 border-2 border-indigo-300'
                                    : 'bg-gray-100 text-gray-600 border-2 border-transparent hover:bg-gray-200'
                                }
              `}
                        >
                            {cert}
                        </button>
                    ))}
                </div>
            </div>

            <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                    Additional Requirements
                </label>
                <textarea
                    value={data.additionalRequirements}
                    onChange={(e) => setData((prev: any) => ({ ...prev, additionalRequirements: e.target.value }))}
                    placeholder="Any additional requirements, packaging preferences, quality standards, etc."
                    rows={4}
                    className="input resize-none"
                />
            </div>
        </div>
    );
};

interface DocumentsStepProps {
    documents: RFQDocument[];
    onUpload: (files: File[], docType: string) => void;
    onRemove: (index: number) => void;
}

const DocumentsStep: React.FC<DocumentsStepProps> = ({ documents, onUpload, onRemove }) => {
    const documentTypes = [
        { type: 'SPECIFICATIONS', label: 'Technical Specifications', description: 'CAD drawings, technical specs, or blueprints' },
        { type: 'SAMPLES', label: 'Sample Images', description: 'Photos of sample products or references' },
        { type: 'CERTIFICATIONS', label: 'Required Certifications', description: 'List of required certifications' },
        { type: 'OTHER', label: 'Other Documents', description: 'Any other supporting documents' },
    ];

    return (
        <div className="space-y-6">
            <div className="mb-6">
                <h2 className="text-lg font-semibold text-gray-900">Supporting Documents</h2>
                <p className="text-gray-600 mt-1">
                    Upload any specifications, drawings, or sample images to help suppliers understand your requirements
                </p>
            </div>

            {/* Uploaded Documents List */}
            {documents.length > 0 && (
                <div className="space-y-2 mb-6">
                    <label className="block text-sm font-medium text-gray-700">Uploaded Documents</label>
                    {documents.map((doc, index) => (
                        <div key={index} className="flex items-center justify-between bg-gray-50 rounded-lg p-3">
                            <div className="flex items-center gap-3">
                                <div className="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center">
                                    <svg className="w-5 h-5 text-indigo-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                    </svg>
                                </div>
                                <div>
                                    <p className="text-sm font-medium text-gray-900">{doc.file.name}</p>
                                    <p className="text-xs text-gray-500">
                                        {documentTypes.find(d => d.type === doc.type)?.label} • {(doc.file.size / 1024 / 1024).toFixed(2)} MB
                                    </p>
                                </div>
                            </div>
                            <button
                                onClick={() => onRemove(index)}
                                className="text-red-600 hover:text-red-700 p-2"
                            >
                                <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                                </svg>
                            </button>
                        </div>
                    ))}
                </div>
            )}

            {/* Upload Areas */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {documentTypes.map(docType => (
                    <div key={docType.type} className="border border-gray-200 rounded-xl p-4">
                        <div className="flex items-start gap-3 mb-4">
                            <div className="w-10 h-10 rounded-lg bg-gray-100 flex items-center justify-center">
                                <svg className="w-5 h-5 text-gray-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                </svg>
                            </div>
                            <div>
                                <h4 className="text-sm font-medium text-gray-900">{docType.label}</h4>
                                <p className="text-xs text-gray-500">{docType.description}</p>
                            </div>
                        </div>
                        <FileUpload
                            accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
                            multiple
                            onUpload={(files) => onUpload(files, docType.type)}
                            hint="PDF, images, or documents up to 10MB"
                        />
                    </div>
                ))}
            </div>

            <div className="bg-blue-50 border border-blue-200 rounded-xl p-4 flex items-start gap-3">
                <svg className="w-5 h-5 text-blue-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clipRule="evenodd" />
                </svg>
                <p className="text-sm text-blue-700">
                    <strong>Optional:</strong> Documents are not required but help suppliers provide more accurate quotes.
                    You can also add documents later from your RFQ dashboard.
                </p>
            </div>
        </div>
    );
};

interface ReviewStepProps {
    productData: any;
    requirementsData: any;
    documents: RFQDocument[];
    visibility: 'public' | 'private';
    setVisibility: (v: 'public' | 'private') => void;
}

const ReviewStep: React.FC<ReviewStepProps> = ({
    productData,
    requirementsData,
    documents,
    visibility,
    setVisibility
}) => {
    return (
        <div className="space-y-6">
            <div className="mb-6">
                <h2 className="text-lg font-semibold text-gray-900">Review Your RFQ</h2>
                <p className="text-gray-600 mt-1">Confirm all details before submitting</p>
            </div>

            {/* RFQ Visibility */}
            <div className="border border-gray-200 rounded-xl p-6">
                <h3 className="text-sm font-medium text-gray-900 mb-4">RFQ Visibility</h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <button
                        type="button"
                        onClick={() => setVisibility('public')}
                        className={`p-4 rounded-xl border-2 text-left transition-all ${visibility === 'public'
                            ? 'border-indigo-500 bg-indigo-50'
                            : 'border-gray-200 hover:border-gray-300'
                            }`}
                    >
                        <div className="flex items-center gap-2 mb-2">
                            <svg className="w-5 h-5 text-indigo-600" fill="currentColor" viewBox="0 0 20 20">
                                <path d="M10 12a2 2 0 100-4 2 2 0 000 4z" />
                                <path fillRule="evenodd" d="M.458 10C1.732 5.943 5.522 3 10 3s8.268 2.943 9.542 7c-1.274 4.057-5.064 7-9.542 7S1.732 14.057.458 10zM14 10a4 4 0 11-8 0 4 4 0 018 0z" clipRule="evenodd" />
                            </svg>
                            <span className="font-medium text-gray-900">Public RFQ</span>
                        </div>
                        <p className="text-sm text-gray-600">Visible to all verified suppliers</p>
                    </button>

                    <button
                        type="button"
                        onClick={() => setVisibility('private')}
                        className={`p-4 rounded-xl border-2 text-left transition-all ${visibility === 'private'
                            ? 'border-indigo-500 bg-indigo-50'
                            : 'border-gray-200 hover:border-gray-300'
                            }`}
                    >
                        <div className="flex items-center gap-2 mb-2">
                            <svg className="w-5 h-5 text-indigo-600" fill="currentColor" viewBox="0 0 20 20">
                                <path fillRule="evenodd" d="M5 9V7a5 5 0 0110 0v2a2 2 0 012 2v5a2 2 0 01-2 2H5a2 2 0 01-2-2v-5a2 2 0 012-2zm8-2v2H7V7a3 3 0 016 0z" clipRule="evenodd" />
                            </svg>
                            <span className="font-medium text-gray-900">Private RFQ</span>
                        </div>
                        <p className="text-sm text-gray-600">Invite specific suppliers only</p>
                    </button>
                </div>
            </div>

            {/* Product Summary */}
            <div className="border border-gray-200 rounded-xl p-6">
                <h3 className="text-sm font-medium text-gray-900 mb-4">Product Information</h3>
                <dl className="space-y-3">
                    <div className="flex justify-between">
                        <dt className="text-sm text-gray-500">Title</dt>
                        <dd className="text-sm font-medium text-gray-900">{productData.title}</dd>
                    </div>
                    <div className="flex justify-between">
                        <dt className="text-sm text-gray-500">Category</dt>
                        <dd className="text-sm font-medium text-gray-900">{productData.category}</dd>
                    </div>
                    <div className="pt-3 border-t border-gray-100">
                        <dt className="text-sm text-gray-500 mb-2">Description</dt>
                        <dd className="text-sm text-gray-900 whitespace-pre-line">{productData.description}</dd>
                    </div>
                </dl>
            </div>

            {/* Requirements Summary */}
            <div className="border border-gray-200 rounded-xl p-6">
                <h3 className="text-sm font-medium text-gray-900 mb-4">Order Requirements</h3>
                <dl className="grid grid-cols-2 gap-4">
                    <div>
                        <dt className="text-sm text-gray-500">Quantity</dt>
                        <dd className="text-sm font-medium text-gray-900">
                            {requirementsData.quantity} {requirementsData.unit}
                        </dd>
                    </div>
                    <div>
                        <dt className="text-sm text-gray-500">Target Price</dt>
                        <dd className="text-sm font-medium text-gray-900">
                            {requirementsData.targetPrice
                                ? `${requirementsData.currency} ${requirementsData.targetPrice}`
                                : 'Not specified'
                            }
                        </dd>
                    </div>
                    <div>
                        <dt className="text-sm text-gray-500">Destination</dt>
                        <dd className="text-sm font-medium text-gray-900">
                            {requirementsData.destinationPort && `${requirementsData.destinationPort}, `}
                            {requirementsData.destinationCountry}
                        </dd>
                    </div>
                    <div>
                        <dt className="text-sm text-gray-500">Incoterm</dt>
                        <dd className="text-sm font-medium text-gray-900">{requirementsData.incoterm}</dd>
                    </div>
                    {requirementsData.deliveryDate && (
                        <div>
                            <dt className="text-sm text-gray-500">Delivery Date</dt>
                            <dd className="text-sm font-medium text-gray-900">{requirementsData.deliveryDate}</dd>
                        </div>
                    )}
                </dl>
                {requirementsData.qualityCertifications?.length > 0 && (
                    <div className="mt-4 pt-4 border-t border-gray-100">
                        <dt className="text-sm text-gray-500 mb-2">Required Certifications</dt>
                        <dd className="flex flex-wrap gap-2">
                            {requirementsData.qualityCertifications.map((cert: string) => (
                                <Badge key={cert} variant="default">{cert}</Badge>
                            ))}
                        </dd>
                    </div>
                )}
            </div>

            {/* Documents Summary */}
            {documents.length > 0 && (
                <div className="border border-gray-200 rounded-xl p-6">
                    <h3 className="text-sm font-medium text-gray-900 mb-4">
                        Attached Documents ({documents.length})
                    </h3>
                    <div className="space-y-2">
                        {documents.map((doc, index) => (
                            <div key={index} className="flex items-center gap-3 text-sm">
                                <svg className="w-4 h-4 text-green-500" fill="currentColor" viewBox="0 0 20 20">
                                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                                </svg>
                                <span className="text-gray-900">{doc.file.name}</span>
                            </div>
                        ))}
                    </div>
                </div>
            )}

            {/* Submit Notice */}
            <div className="bg-green-50 border border-green-200 rounded-xl p-4 flex items-start gap-3">
                <svg className="w-5 h-5 text-green-600 flex-shrink-0 mt-0.5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                </svg>
                <div>
                    <p className="text-sm font-medium text-green-800">Ready to Submit</p>
                    <p className="text-sm text-green-700 mt-1">
                        Your RFQ will be visible to verified suppliers within minutes.
                        You'll receive notifications when suppliers submit quotes.
                    </p>
                </div>
            </div>
        </div>
    );
};

export default RFQCreationFlow;
