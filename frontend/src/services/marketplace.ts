import { api } from '@/lib/api';

export interface UnclaimedCargo {
    id: number;
    title: string;
    description: string;
    category: string;
    commodityCode: string;
    condition: string; // NEW, LIKE_NEW, DAMAGED, UNKNOWN
    conditionNotes: string;
    images: string[];
    originalValue: number;
    discountedPrice: number;
    discountPercent: number;
    currency: string;
    isNegotiable: boolean;
    weight: number;
    weightUnit: string;
    volume: number;
    volumeUnit: string;
    quantity: number;
    quantityUnit: string;
    location: string;
    portName: string;
    warehouseName: string;
    daysAtLocation: number;
    demurragePerDay: number;
    availableUntil: string;
    status: 'AVAILABLE' | 'RESERVED' | 'SOLD' | 'WITHDRAWN';
    viewCount: number;
    inquiryCount: number;
    createdAt: string;
    updatedAt: string;
}

export interface CargoFilter {
    query?: string;
    category?: string;
    minPrice?: number;
    maxPrice?: number;
    page?: number;
    size?: number;
}

export const marketplaceService = {
    search: async (filter: CargoFilter) => {
        return api.get<any>('/marketplace/cargo/search', { params: filter });
    },

    getFeatured: async () => {
        return api.get<UnclaimedCargo[]>('/marketplace/cargo/featured');
    },

    getDetails: async (id: number) => {
        return api.get<UnclaimedCargo>(`/marketplace/cargo/${id}`);
    },

    inquire: async (id: number, message: string) => {
        return api.post(`/marketplace/cargo/${id}/inquire`, { message });
    }
};
