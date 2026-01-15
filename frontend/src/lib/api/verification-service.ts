import { api } from '../api';

export type VerificationStatus = 
  | 'NOT_STARTED' 
  | 'PENDING' 
  | 'UNDER_REVIEW' 
  | 'ADDITIONAL_INFO_REQUIRED' 
  | 'APPROVED' 
  | 'REJECTED' 
  | 'SUSPENDED' 
  | 'EXPIRED';

export type UserType = 'COMPANY_USER' | 'ASSISTED_TRADER';

export interface KycSubmission {
  governmentIdType: string;
  governmentIdNumber: string;
  governmentIdCountry: string;
  governmentIdExpiry: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  state: string;
  postalCode: string;
  country: string;
  addressProofType: string;
  bankAccountHolder: string;
  bankAccountNumber: string;
  bankName: string;
  bankCountry: string;
  tradeIntentDeclaration: string;
  tradeIntentCategories: string;
  estimatedMonthlyVolume: string;
  sourceOfFunds: string;
}

export interface KycResponse {
  id: number;
  userId: number;
  status: VerificationStatus;
  governmentIdType: string;
  governmentIdCountry: string;
  governmentIdExpiry: string;
  governmentIdUploaded: boolean;
  selfieUploaded: boolean;
  selfieVerified: boolean;
  addressLine1: string;
  city: string;
  state: string;
  postalCode: string;
  country: string;
  addressProofUploaded: boolean;
  bankName: string;
  bankCountry: string;
  bankProofUploaded: boolean;
  tradeIntentDeclaration: string;
  estimatedMonthlyVolume: string;
  riskScore: number;
  riskLevel: string;
  submittedAt: string;
  reviewedAt: string;
  verificationNotes: string;
}

export interface KycPermissions {
  status: VerificationStatus;
  canTrade: boolean;
  canMessage: boolean;
  canTransact: boolean;
  message: string;
  completionPercentage: number;
  pendingSteps: string[];
}

export interface KybSubmission {
  businessRegistrationNumber: string;
  businessRegistrationCountry: string;
  businessRegistrationDate: string;
  taxCertificateNumber: string;
  vatNumber?: string;
  importExportLicenseNumber: string;
  importExportLicenseExpiry: string;
  companyAddressLine1: string;
  companyAddressLine2?: string;
  companyCity: string;
  companyState: string;
  companyPostalCode: string;
  companyCountry: string;
  addressProofType: string;
  signatoryName: string;
  signatoryTitle: string;
  signatoryIdType: string;
  signatoryIdNumber: string;
  beneficialOwnersDeclared: boolean;
  beneficialOwnersData?: string;
  annualRevenueRange: string;
  employeeCountRange: string;
  yearsInBusiness: number;
  primaryTradeCategories: string;
  primaryTradeCountries: string;
  bankAccountHolder: string;
  bankAccountNumber: string;
  bankName: string;
  bankCountry: string;
}

export interface KybResponse {
  id: number;
  companyId: number;
  companyName: string;
  status: VerificationStatus;
  businessRegistrationCountry: string;
  businessRegistrationDate: string;
  businessRegistrationUploaded: boolean;
  taxCertificateUploaded: boolean;
  vatCertificateUploaded: boolean;
  importExportLicenseUploaded: boolean;
  importExportLicenseExpiry: string;
  companyAddressLine1: string;
  companyCity: string;
  companyState: string;
  companyPostalCode: string;
  companyCountry: string;
  addressProofUploaded: boolean;
  signatoryName: string;
  signatoryTitle: string;
  signatoryIdUploaded: boolean;
  signatoryAuthorizationUploaded: boolean;
  beneficialOwnersDeclared: boolean;
  annualRevenueRange: string;
  employeeCountRange: string;
  yearsInBusiness: number;
  bankName: string;
  bankCountry: string;
  bankStatementUploaded: boolean;
  riskScore: number;
  riskLevel: string;
  submittedAt: string;
  reviewedAt: string;
  verificationNotes: string;
}

export interface KybPermissions {
  status: VerificationStatus;
  canTrade: boolean;
  canMessage: boolean;
  canTransact: boolean;
  message: string;
  completionPercentage: number;
  pendingSteps: string[];
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export const kycApi = {
  initiate: () => 
    api.post<ApiResponse<KycResponse>>('/kyc/initiate'),

  submit: (data: KycSubmission) => 
    api.post<ApiResponse<KycResponse>>('/kyc/submit', data),

  getStatus: () => 
    api.get<ApiResponse<KycResponse>>('/kyc/status'),

  getPermissions: () => 
    api.get<ApiResponse<KycPermissions>>('/kyc/permissions'),
};

export const kybApi = {
  initiate: (companyId: number) => 
    api.post<ApiResponse<KybResponse>>(`/kyb/initiate/${companyId}`),

  submit: (companyId: number, data: KybSubmission) => 
    api.post<ApiResponse<KybResponse>>(`/kyb/submit/${companyId}`, data),

  getStatus: (companyId: number) => 
    api.get<ApiResponse<KybResponse>>(`/kyb/status/${companyId}`),

  getPermissions: (companyId: number) => 
    api.get<ApiResponse<KybPermissions>>(`/kyb/permissions/${companyId}`),
};

export type DocumentType = 
  | 'GOVERNMENT_ID' 
  | 'SELFIE' 
  | 'ADDRESS_PROOF' 
  | 'BANK_STATEMENT'
  | 'BUSINESS_REGISTRATION'
  | 'TAX_CERTIFICATE'
  | 'VAT_CERTIFICATE'
  | 'IMPORT_EXPORT_LICENSE'
  | 'SIGNATORY_ID'
  | 'SIGNATORY_AUTHORIZATION';

export type EntityType = 'USER' | 'COMPANY';

export interface VerificationDocument {
  id: number;
  documentType: DocumentType;
  entityType: EntityType;
  entityId: number;
  fileName: string;
  fileUrl: string;
  fileSize: number;
  mimeType: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'EXPIRED';
  rejectionReason?: string;
  createdAt: string;
}

export const documentApi = {
  upload: (file: File, documentType: DocumentType, entityType: EntityType, entityId: number) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('documentType', documentType);
    formData.append('entityType', entityType);
    formData.append('entityId', entityId.toString());
    return api.post<ApiResponse<VerificationDocument>>('/documents/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  },

  getDocuments: (entityType: EntityType, entityId: number) =>
    api.get<ApiResponse<VerificationDocument[]>>(`/documents/${entityType}/${entityId}`),

  getPendingDocuments: (entityType: EntityType, entityId: number) =>
    api.get<ApiResponse<VerificationDocument[]>>(`/documents/${entityType}/${entityId}/pending`),
};
