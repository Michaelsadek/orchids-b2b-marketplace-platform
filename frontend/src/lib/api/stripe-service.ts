import { api } from '../api';

export interface PaymentIntentResponse {
  clientSecret: string;
  paymentIntentId: string;
  transferGroup: string;
}

export interface StripeOnboardingResponse {
  url: string;
  accountId: string;
  expiresAt: string;
}

export interface StripeAccountStatus {
  hasAccount: boolean;
  accountId?: string;
  onboardingComplete: boolean;
  chargesEnabled: boolean;
  payoutsEnabled: boolean;
  detailsSubmitted?: boolean;
  currentlyDue?: string[];
  eventuallyDue?: string[];
  pastDue?: string[];
}

export interface StripeDashboardLink {
  url: string;
}

export const stripeApi = {
  createPaymentIntent: (escrowId: number) =>
    api.post<PaymentIntentResponse>(`/stripe/escrow/${escrowId}/payment-intent`),

  releaseMilestonePayment: (milestoneId: number) =>
    api.post(`/stripe/milestone/${milestoneId}/release`),

  processRefund: (escrowId: number, reason: string) =>
    api.post(`/stripe/escrow/${escrowId}/refund`, { reason }),

  startOnboarding: () =>
    api.post<StripeOnboardingResponse>('/stripe/connect/onboard'),

  getOnboardingStatus: () =>
    api.get<StripeAccountStatus>('/stripe/connect/status'),

  refreshOnboardingLink: () =>
    api.post<StripeOnboardingResponse>('/stripe/connect/refresh-link'),

  getDashboardLink: () =>
    api.get<StripeDashboardLink>('/stripe/connect/dashboard'),
};
