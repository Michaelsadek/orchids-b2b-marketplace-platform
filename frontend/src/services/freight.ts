import { api } from '@/lib/api';

export interface FreightQuote {
    id: number;
    origin: string; // Port or Airport
    destination: string;
    carrier: string;
    price: number;
    currency: string;
    transitTimeDays: number;
    validUntil: string;
    type: 'SEA' | 'AIR';
    mode: string; // FCL, LCL, etc.
}

export interface LoadCalculationResult {
    containerType: string;
    containerVolumeCbm: number;
    totalVolumeCbm: number;
    volumeUtilizationPercent: number;
    weightUtilizationPercent: number;
    isOverweight: boolean;
    recommendations: string[];
}

export interface CargoItem {
    description: string;
    lengthCm: number;
    widthCm: number;
    heightCm: number;
    weightKg: number;
    quantity: number;
}

export const freightService = {
    getSeaQuotes: async (params: {
        originPort: string;
        destinationPort: string;
        containerType: string;
        weightKg: number;
        volumeCbm?: number;
        rfqId?: number;
    }) => {
        return api.get<FreightQuote[]>('/freight/quotes/sea', { params });
    },

    getAirQuotes: async (params: {
        originAirport: string;
        destinationAirport: string;
        weightKg: number;
        volumeCbm?: number;
        isHazardous?: boolean;
        rfqId?: number;
    }) => {
        return api.get<FreightQuote[]>('/freight/quotes/air', { params });
    },

    calculateLoad: async (data: {
        containerType: string;
        items: CargoItem[];
    }) => {
        return api.post<LoadCalculationResult>('/freight/calculator/load', data);
    },

    bookFreight: async (quoteId: number, orderId: number) => {
        return api.post('/freight/bookings', { quoteId, orderId });
    },
};
