import { api } from '@/lib/api';
import { PageResponse } from '@/types';

export enum RfqStatus {
    OPEN = 'OPEN',
    CLOSED = 'CLOSED',
    CANCELLED = 'CANCELLED',
    AWARDED = 'AWARDED'
}

export enum BidStatus {
    PENDING = 'PENDING',
    ACCEPTED = 'ACCEPTED',
    REJECTED = 'REJECTED'
}

export interface RFQ {
    id: number;
    importerId: number;
    importerName: string;
    title: string;
    description: string;
    productCategory: string;
    quantity: number;
    unit: string;
    targetPrice?: number;
    currency?: string;
    destinationCountry: string;
    deliveryDate?: string;
    status: RfqStatus;
    closingDate?: string;
    bidsCount: number;
    createdAt: string;
    bids?: Bid[];
}

export interface Bid {
    id: number;
    rfqId: number;
    exporterId: number;
    exporterName: string;
    companyName?: string;
    price: number;
    currency: string;
    deliveryTime: string;
    validUntil?: string;
    notes?: string;
    status: BidStatus;
    createdAt: string;
}

export interface CreateRFQRequest {
    title: string;
    description: string;
    productCategory: string;
    quantity: number;
    unit: string;
    targetPrice?: number;
    currency?: string;
    destinationCountry: string;
    deliveryDate?: string;
    closingDate?: string;
    specialRequirements?: string;
}

export interface CreateBidRequest {
    price: number;
    currency?: string;
    deliveryTime: string;
    validUntil?: string;
    notes?: string;
}

export const rfqService = {
    getAllRFQs: (page = 0, size = 20) =>
        api.get<PageResponse<RFQ>>(`/api/rfq?page=${page}&size=${size}`).then(res => res.data),

    getOpenRFQs: (page = 0, size = 20) =>
        api.get<PageResponse<RFQ>>(`/api/rfq/open?page=${page}&size=${size}`).then(res => res.data),

    getMyRFQs: (page = 0, size = 20) =>
        api.get<PageResponse<RFQ>>(`/api/rfq/my?page=${page}&size=${size}`).then(res => res.data),

    getRFQById: (id: number) =>
        api.get<{ success: boolean; data: RFQ }>(`/api/rfq/${id}`).then(res => res.data),

    createRFQ: (request: CreateRFQRequest) =>
        api.post<{ success: boolean; data: RFQ }>('/api/rfq', request).then(res => res.data),

    updateRFQStatus: (id: number, status: RfqStatus) =>
        api.patch<{ success: boolean; data: RFQ }>(`/api/rfq/${id}/status?status=${status}`).then(res => res.data),

    getBidsByRFQ: (rfqId: number) =>
        api.get<{ success: boolean; data: Bid[] }>(`/api/rfq/${rfqId}/bids`).then(res => res.data),

    submitBid: (rfqId: number, request: CreateBidRequest) =>
        api.post<{ success: boolean; data: Bid }>(`/api/rfq/${rfqId}/bids`, request).then(res => res.data),

    updateBidStatus: (bidId: number, status: BidStatus) =>
        api.patch<{ success: boolean; data: Bid }>(`/api/rfq/bids/${bidId}/status?status=${status}`).then(res => res.data),

    initiateEscrow: (bidId: number) =>
        api.post<{ id: number; rfqId: number; amount: number; escrowStatus: string }>('/api/escrow/initiate', { bidId }).then(res => res.data),
};
