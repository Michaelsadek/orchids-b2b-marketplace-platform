import axios, { AxiosInstance, AxiosError, InternalAxiosRequestConfig } from 'axios';
import DOMPurify from 'dompurify';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

/**
 * SECURITY HARDENED API Client
 * - Automatic token refresh
 * - XSS prevention via DOMPurify
 * - CSRF protection
 * - Secure error handling
 */

// Secure token storage class
class SecureStorage {
  private static readonly ACCESS_TOKEN_KEY = 'at_secure';
  private static readonly REFRESH_TOKEN_KEY = 'rt_secure';
  private static readonly TOKEN_EXPIRY_KEY = 'token_expiry';
  
  // Use memory for access token (more secure than localStorage)
  private static accessToken: string | null = null;
  
  static setTokens(accessToken: string, refreshToken: string, expiresIn: number): void {
    this.accessToken = accessToken;
    
    // Store refresh token in localStorage with encryption consideration
    // In production, use HttpOnly cookies instead
    if (typeof window !== 'undefined') {
      localStorage.setItem(this.REFRESH_TOKEN_KEY, refreshToken);
      localStorage.setItem(this.TOKEN_EXPIRY_KEY, String(Date.now() + expiresIn));
    }
  }
  
  static getAccessToken(): string | null {
    return this.accessToken;
  }
  
  static getRefreshToken(): string | null {
    if (typeof window === 'undefined') return null;
    return localStorage.getItem(this.REFRESH_TOKEN_KEY);
  }
  
  static isTokenExpired(): boolean {
    if (typeof window === 'undefined') return true;
    const expiry = localStorage.getItem(this.TOKEN_EXPIRY_KEY);
    if (!expiry) return true;
    return Date.now() >= parseInt(expiry);
  }
  
  static isTokenExpiringSoon(): boolean {
    if (typeof window === 'undefined') return true;
    const expiry = localStorage.getItem(this.TOKEN_EXPIRY_KEY);
    if (!expiry) return true;
    // Consider token expiring if less than 5 minutes left
    return Date.now() >= parseInt(expiry) - (5 * 60 * 1000);
  }
  
  static clearTokens(): void {
    this.accessToken = null;
    if (typeof window !== 'undefined') {
      localStorage.removeItem(this.REFRESH_TOKEN_KEY);
      localStorage.removeItem(this.TOKEN_EXPIRY_KEY);
      localStorage.removeItem('auth-storage');
    }
  }
  
  static setAccessToken(token: string): void {
    this.accessToken = token;
  }
}

// Create axios instance
export const api: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000, // 30 second timeout
  withCredentials: true, // Required for cookies
});

// Request queue for token refresh
let isRefreshing = false;
let failedQueue: Array<{
  resolve: (value: unknown) => void;
  reject: (reason?: unknown) => void;
}> = [];

const processQueue = (error: Error | null, token: string | null = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

// Request interceptor - add auth token
api.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = SecureStorage.getAccessToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    
    // Add CSRF token if available
    if (typeof window !== 'undefined') {
      const csrfToken = document.querySelector('meta[name="csrf-token"]')?.getAttribute('content');
      if (csrfToken) {
        config.headers['X-CSRF-Token'] = csrfToken;
      }
    }
    
    // Add request ID for tracing
    config.headers['X-Request-ID'] = generateRequestId();
    
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor - handle errors and token refresh
api.interceptors.response.use(
  (response) => {
    // Sanitize response data to prevent XSS
    if (response.data && typeof response.data === 'object') {
      response.data = sanitizeObject(response.data);
    }
    return response;
  },
  async (error: AxiosError) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };
    
    // Handle 401 - attempt token refresh
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        // Queue this request while refreshing
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        }).then(token => {
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return api(originalRequest);
        }).catch(err => {
          return Promise.reject(err);
        });
      }
      
      originalRequest._retry = true;
      isRefreshing = true;
      
      const refreshToken = SecureStorage.getRefreshToken();
      
      if (refreshToken) {
        try {
          const response = await axios.post(`${API_BASE_URL}/auth/refresh`, {
            refreshToken
          });
          
          const { accessToken, expiresIn } = response.data;
          SecureStorage.setAccessToken(accessToken);
          
          processQueue(null, accessToken);
          
          originalRequest.headers.Authorization = `Bearer ${accessToken}`;
          return api(originalRequest);
        } catch (refreshError) {
          processQueue(refreshError as Error, null);
          SecureStorage.clearTokens();
          
          if (typeof window !== 'undefined') {
            window.location.href = '/login?session=expired';
          }
          
          return Promise.reject(refreshError);
        } finally {
          isRefreshing = false;
        }
      } else {
        // No refresh token, redirect to login
        SecureStorage.clearTokens();
        if (typeof window !== 'undefined') {
          window.location.href = '/login';
        }
      }
    }
    
    // Handle rate limiting
    if (error.response?.status === 429) {
      const retryAfter = error.response.headers['retry-after'];
      console.warn(`Rate limited. Retry after ${retryAfter} seconds`);
    }
    
    // Handle other errors
    return Promise.reject(sanitizeError(error));
  }
);

// ==================== SECURITY UTILITIES ====================

/**
 * Generate unique request ID for tracing
 */
function generateRequestId(): string {
  return `${Date.now()}-${Math.random().toString(36).substring(2, 9)}`;
}

/**
 * Sanitize object recursively to prevent XSS
 */
function sanitizeObject(obj: Record<string, unknown>): Record<string, unknown> {
  if (obj === null || obj === undefined) return obj;
  
  if (Array.isArray(obj)) {
    return obj.map(item => {
      if (typeof item === 'object') return sanitizeObject(item as Record<string, unknown>);
      if (typeof item === 'string') return sanitizeString(item);
      return item;
    }) as unknown as Record<string, unknown>;
  }
  
  const sanitized: Record<string, unknown> = {};
  for (const [key, value] of Object.entries(obj)) {
    if (typeof value === 'string') {
      sanitized[key] = sanitizeString(value);
    } else if (typeof value === 'object' && value !== null) {
      sanitized[key] = sanitizeObject(value as Record<string, unknown>);
    } else {
      sanitized[key] = value;
    }
  }
  return sanitized;
}

/**
 * Sanitize string to prevent XSS
 */
function sanitizeString(str: string): string {
  if (typeof DOMPurify !== 'undefined') {
    return DOMPurify.sanitize(str, { ALLOWED_TAGS: [] });
  }
  // Fallback: basic HTML encoding
  return str
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#x27;');
}

/**
 * Sanitize error to not expose sensitive info
 */
function sanitizeError(error: AxiosError): Error {
  // Don't expose internal details in production
  if (process.env.NODE_ENV === 'production') {
    const sanitizedError = new Error(
      error.response?.data?.message || 'An error occurred'
    );
    (sanitizedError as any).status = error.response?.status;
    return sanitizedError;
  }
  return error;
}

/**
 * Validate and sanitize user input
 */
export function sanitizeInput(input: string): string {
  if (!input) return '';
  return sanitizeString(input.trim());
}

/**
 * Validate email format
 */
export function isValidEmail(email: string): boolean {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email) && email.length <= 254;
}

/**
 * Validate password strength
 */
export function validatePassword(password: string): { valid: boolean; errors: string[] } {
  const errors: string[] = [];
  
  if (password.length < 8) errors.push('Password must be at least 8 characters');
  if (!/[A-Z]/.test(password)) errors.push('Password must contain uppercase letter');
  if (!/[a-z]/.test(password)) errors.push('Password must contain lowercase letter');
  if (!/\d/.test(password)) errors.push('Password must contain a number');
  if (!/[!@#$%^&*(),.?":{}|<>]/.test(password)) errors.push('Password must contain special character');
  
  return { valid: errors.length === 0, errors };
}

// ==================== AUTH FUNCTIONS ====================

export async function login(email: string, password: string) {
  const response = await api.post('/auth/login', { 
    email: sanitizeInput(email), 
    password 
  });
  
  const { accessToken, refreshToken, expiresIn, user } = response.data;
  SecureStorage.setTokens(accessToken, refreshToken, expiresIn);
  
  return { user, accessToken };
}

export async function logout() {
  try {
    await api.post('/auth/logout');
  } catch (e) {
    // Continue with logout even if API fails
  } finally {
    SecureStorage.clearTokens();
  }
}

export async function refreshAccessToken() {
  const refreshToken = SecureStorage.getRefreshToken();
  if (!refreshToken) throw new Error('No refresh token');
  
  const response = await api.post('/auth/refresh', { refreshToken });
  const { accessToken, expiresIn } = response.data;
  SecureStorage.setAccessToken(accessToken);
  
  return accessToken;
}

// ==================== EXISTING API EXPORTS ====================

// Compliance API
export const complianceApi = {
  checkCompliance: (data: ComplianceCheckRequest) => 
    api.post<ComplianceCheckResponse>('/compliance/check', data),
  getRules: () => api.get<ComplianceRule[]>('/compliance/rules'),
  createRule: (data: CreateComplianceRuleRequest) => 
    api.post<ComplianceRule>('/compliance/rules', data),
  getRestrictedProducts: () => 
    api.get<RestrictedProduct[]>('/compliance/restricted-products'),
};

// Trust Score API
export const trustApi = {
  getTrustScore: (companyId: number) => 
    api.get<TrustScore>(`/trust/company/${companyId}`),
  getTrustScoreSummary: (companyId: number) => 
    api.get<TrustScoreSummary>(`/trust/company/${companyId}/summary`),
  getCompanyBadges: (companyId: number) => 
    api.get<Badge[]>(`/trust/company/${companyId}/badges`),
  awardBadge: (data: AwardBadgeRequest) => 
    api.post<Badge>('/trust/badges/award', data),
  adminOverrideScore: (data: AdminOverrideRequest) =>
    api.post<TrustScore>('/trust/admin/override', data),
};

// Dispute API
export const disputeApi = {
  getMyDisputes: () => api.get<Dispute[]>('/disputes/my'),
  getDispute: (id: number) => api.get<Dispute>(`/disputes/${id}`),
  createDispute: (data: CreateDisputeRequest) => 
    api.post<Dispute>('/disputes', data),
  updateStatus: (id: number, data: UpdateDisputeStatusRequest) =>
    api.put<Dispute>(`/disputes/${id}/status`, data),
  resolveDispute: (id: number, data: ResolveDisputeRequest) =>
    api.post<Dispute>(`/disputes/${id}/resolve`, data),
  getMessages: (disputeId: number) => 
    api.get<DisputeMessage[]>(`/disputes/${disputeId}/messages`),
  sendMessage: (disputeId: number, content: string) =>
    api.post<DisputeMessage>(`/disputes/${disputeId}/messages`, { content: sanitizeInput(content) }),
};

// Notification API
export const notificationApi = {
  getNotifications: (page = 0, size = 20) => 
    api.get<NotificationListResponse>(`/notifications?page=${page}&size=${Math.min(size, 100)}`),
  getUnread: () => api.get<Notification[]>('/notifications/unread'),
  getUnreadCount: () => api.get<{ count: number }>('/notifications/unread/count'),
  markAsRead: (id: number) => api.post(`/notifications/${id}/read`),
  markAllAsRead: () => api.post('/notifications/read-all'),
};

// Escrow API
export const escrowApi = {
  getEscrow: (id: number) => api.get<EscrowPayment>(`/escrow/${id}`),
  getMyEscrows: () => api.get<EscrowPayment[]>('/escrow/my'),
  createEscrow: (data: CreateEscrowRequest) => 
    api.post<EscrowPayment>('/escrow', data),
  fundEscrow: (id: number) => api.post<EscrowPayment>(`/escrow/${id}/fund`, {}),
  completeMilestone: (milestoneId: number, notes?: string) =>
    api.post<Milestone>(`/escrow/milestones/${milestoneId}/complete`, { notes: notes ? sanitizeInput(notes) : undefined }),
  releaseMilestone: (milestoneId: number, notes?: string) =>
    api.post<Milestone>(`/escrow/milestones/${milestoneId}/release`, { notes: notes ? sanitizeInput(notes) : undefined }),
  
  // Admin Escrow APIs
  adminGetAllEscrows: (page = 0, size = 50) =>
    api.get<any>(`/admin/escrow?page=${page}&size=${size}`),
  adminGetDisputes: (page = 0, size = 50) =>
    api.get<any>(`/admin/disputes?page=${page}&size=${size}`),
  adminRefundEscrow: (escrowId: number, reason: string) =>
    api.post(`/api/stripe/escrow/${escrowId}/refund`, { reason: sanitizeInput(reason) }),
};

// Export SecureStorage for auth module
export { SecureStorage };

// Types (keeping existing types)
export interface ComplianceCheckRequest {
  originCountry: string;
  destinationCountry: string;
  productCategory?: string;
  hsCode?: string;
  productId?: number;
}

export interface ComplianceCheckResponse {
  originCountry: string;
  destinationCountry: string;
  productCategory: string | null;
  hsCode: string | null;
  isCompliant: boolean;
  hasRestrictions: boolean;
  requiresLicense: boolean;
  requiresPermit: boolean;
  applicableRules: ComplianceRule[];
  restrictions: RestrictedProduct[];
  requiredDocuments: string[];
  warnings: ComplianceWarning[];
}

export interface ComplianceRule {
  id: number;
  originCountry: string | null;
  destinationCountry: string | null;
  productCategory: string | null;
  ruleType: string;
  title: string;
  description: string | null;
  requiredDocuments: string[];
  licenseRequired: boolean;
  permitRequired: boolean;
  severityLevel: 'INFO' | 'WARNING' | 'CRITICAL' | 'BLOCKING';
}

export interface ComplianceWarning {
  severity: 'INFO' | 'WARNING' | 'CRITICAL' | 'BLOCKING';
  title: string;
  message: string;
  legalReference?: string;
}

export interface RestrictedProduct {
  id: number;
  name: string;
  description: string | null;
  hsCode: string | null;
  restrictionType: string;
  restrictedCountries: string[];
  restrictionReason: string | null;
}

export interface CreateComplianceRuleRequest {
  originCountry?: string;
  destinationCountry?: string;
  productCategory?: string;
  ruleType: string;
  title: string;
  description?: string;
  requiredDocuments?: string[];
  licenseRequired?: boolean;
  permitRequired?: boolean;
  severityLevel?: string;
}

export interface TrustScore {
  id: number;
  companyId: number;
  companyName: string;
  overallScore: number;
  transactionScore: number;
  complianceScore: number;
  reviewScore: number;
  disputeScore: number;
  completedTransactions: number;
  totalTransactions: number;
  badges: Badge[];
}

export interface TrustScoreSummary {
  companyId: number;
  companyName: string;
  overallScore: number;
  scoreLevel: string;
  badgeCount: number;
  isVerified: boolean;
  topBadges: string[];
}

export interface Badge {
  id: number;
  companyId: number;
  badgeType: string;
  badgeName: string;
  badgeDescription: string;
  awardedAt: string;
  isActive: boolean;
}

export interface AwardBadgeRequest {
  companyId: number;
  badgeType: string;
  reason?: string;
}

export interface AdminOverrideRequest {
  companyId: number;
  overrideScore: number;
  reason?: string;
}

export interface Dispute {
  id: number;
  openedById: number;
  openedByName: string;
  againstCompanyId: number;
  againstCompanyName: string;
  relatedTo: string;
  relatedId: number | null;
  disputeType: string;
  title: string;
  description: string;
  status: string;
  resolution: string | null;
  messages: DisputeMessage[];
  files: DisputeFile[];
  createdAt: string;
}

export interface DisputeMessage {
  id: number;
  senderId: number;
  senderName: string;
  content: string;
  isAdminMessage: boolean;
  createdAt: string;
}

export interface DisputeFile {
  id: number;
  fileName: string;
  fileUrl: string;
  createdAt: string;
}

export interface CreateDisputeRequest {
  againstCompanyId: number;
  relatedTo: string;
  relatedId?: number;
  disputeType: string;
  title: string;
  description: string;
}

export interface UpdateDisputeStatusRequest {
  status: string;
  notes?: string;
}

export interface ResolveDisputeRequest {
  resolution: string;
  resolutionNotes?: string;
}

export interface Notification {
  id: number;
  notificationType: string;
  title: string;
  message: string;
  isRead: boolean;
  actionUrl: string | null;
  createdAt: string;
}

export interface NotificationListResponse {
  notifications: Notification[];
  unreadCount: number;
  totalPages: number;
  totalElements: number;
}

export interface EscrowPayment {
  id: number;
  rfqId: number | null;
  payerId: number;
  payerName: string;
  payeeId: number;
  payeeName: string;
  totalAmount: number;
  releasedAmount: number;
  heldAmount: number;
  currency: string;
  status: string;
  milestones: Milestone[];
}

export interface Milestone {
  id: number;
  milestoneType: string;
  name: string;
  amount: number;
  percentage: number;
  sequenceOrder: number;
  status: string;
  completedAt: string | null;
  releasedAt: string | null;
}

export interface CreateEscrowRequest {
  rfqId?: number;
  payeeId: number;
  totalAmount: number;
  currency?: string;
}
