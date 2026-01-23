import { api } from '@/lib/api';

export interface TradeEvent {
    id: number;
    title: string;
    description: string;
    category: string;
    industry: string;
    venueName: string;
    city: string;
    country: string;
    isVirtual: boolean;
    virtualLink: string;
    startDate: string;
    endDate: string;
    timezone: string;
    organizerName: string;
    websiteUrl: string;
    logoUrl: string;
    bannerUrl: string;
    attendeeCount: number;
    exhibitorCount: number;
    isFeatured: boolean;
    isPartnerEvent: boolean;
    hasRegistered?: boolean;
}

export interface EventFilter {
    query?: string;
    industry?: string;
    country?: string;
    startDate?: string;
    page?: number;
    size?: number;
}

export const eventService = {
    search: async (filter: EventFilter) => {
        return api.get<any>('/events', { params: filter });
    },

    getFeatured: async () => {
        return api.get<TradeEvent[]>('/events/featured');
    },

    getDetails: async (id: number) => {
        return api.get<TradeEvent>(`/events/${id}`);
    },

    register: async (id: number) => {
        return api.post(`/events/${id}/register`);
    },

    cancelRegistration: async (id: number) => {
        return api.post(`/events/${id}/cancel`);
    }
};
