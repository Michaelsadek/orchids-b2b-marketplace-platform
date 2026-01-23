import { api } from '@/lib/api';

export interface SubscriptionPlan {
    id: number;
    name: string;
    monthlyPrice: number;
    yearlyPrice: number;
    rfqLimit: number;
    productLimit: number;
    commissionRate: number;
    featuresJson: string;
    isActive: boolean;
}

export interface CompanySubscription {
    planName: string;
    status: string;
    startDate: string;
    endDate: string;
    autoRenew: boolean;
}

export const subscriptionService = {
    getPlans: async () => {
        return api.get<SubscriptionPlan[]>('/subscriptions/plans').then(res => res.data);
    },

    getCurrentSubscription: async () => {
        return api.get<any>('/subscriptions/current').then(res => res.data);
    },

    subscribe: async (planName: string) => {
        return api.post<any>('/subscriptions/subscribe', { planName }).then(res => res.data);
    }
};
