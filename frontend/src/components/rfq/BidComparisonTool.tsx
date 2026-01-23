'use client';

import React, { useState, useEffect } from 'react';
import { rfqService, Bid, RFQ, BidStatus } from '@/services/rfq';
import {
    Card,
    Button,
    Badge,
    VerificationBadge,
} from '@/components/ui/UIKit';
import { toast } from 'react-hot-toast';

interface BidComparisonToolProps {
    rfqId: number;
    onBidAccepted?: (bid: Bid) => void;
}

export const BidComparisonTool: React.FC<BidComparisonToolProps> = ({ rfqId, onBidAccepted }) => {
    const [bids, setBids] = useState<Bid[]>([]);
    const [rfq, setRfq] = useState<RFQ | null>(null);
    const [loading, setLoading] = useState(true);
    const [acceptingBidId, setAcceptingBidId] = useState<number | null>(null);

    useEffect(() => {
        const fetchData = async () => {
            setLoading(true);
            try {
                const [rfqRes, bidsRes] = await Promise.all([
                    rfqService.getRFQById(rfqId),
                    rfqService.getBidsByRFQ(rfqId)
                ]);

                if (rfqRes.success) setRfq(rfqRes.data);
                if (bidsRes.success) setBids(bidsRes.data);
            } catch (error) {
                console.error('Failed to fetch bids:', error);
                toast.error('Failed to load bids for comparison');
            } finally {
                setLoading(false);
            }
        };

        fetchData();
    }, [rfqId]);

    const handleAcceptBid = async (bid: Bid) => {
        if (!window.confirm(`Are you sure you want to accept the bid from ${bid.exporterName} for ${bid.currency} ${bid.price}?`)) {
            return;
        }

        setAcceptingBidId(bid.id);
        try {
            const res = await rfqService.updateBidStatus(bid.id, BidStatus.ACCEPTED);
            if (res.success) {
                toast.success('Bid accepted successfully!');

                // Refresh bids
                const bidsRes = await rfqService.getBidsByRFQ(rfqId);
                if (bidsRes.success) setBids(bidsRes.data);

                if (onBidAccepted) onBidAccepted(res.data);
            }
        } catch (error) {
            console.error('Failed to accept bid:', error);
            toast.error('Failed to accept bid');
        } finally {
            setAcceptingBidId(null);
        }
    };

    const handleInitiateEscrow = async (bidId: number) => {
        try {
            toast.loading('Initiating secure escrow...');
            const res = await rfqService.initiateEscrow(bidId);
            toast.dismiss();
            toast.success('Escrow initiated! Redirecting to payment...');
            // In a real app, redirect to Stripe/Payment page
            // window.location.href = `/dashboard/payments/escrow/${res.id}`;
        } catch (error) {
            toast.dismiss();
            console.error('Failed to initiate escrow:', error);
            toast.error('Failed to initiate escrow payment');
        }
    };

    if (loading) {
        return (
            <div className="flex justify-center items-center py-20">
                <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-indigo-600"></div>
            </div>
        );
    }

    if (bids.length === 0) {
        return (
            <Card className="p-10 text-center">
                <div className="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <svg className="w-8 h-8 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
                    </svg>
                </div>
                <h3 className="text-lg font-medium text-gray-900">No bids yet</h3>
                <p className="text-gray-500 mt-1">Once suppliers submit quotes, they will appear here for comparison.</p>
            </Card>
        );
    }

    return (
        <div className="space-y-6">
            <div className="flex justify-between items-end">
                <div>
                    <h2 className="text-xl font-bold text-gray-900">Bid Comparison Tool</h2>
                    <p className="text-gray-600">Compare and select the best offer for "{rfq?.title}"</p>
                </div>
                <Badge variant="outline">{bids.length} Offers Received</Badge>
            </div>

            <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                    <thead>
                        <tr className="border-b border-gray-200">
                            <th className="py-4 px-4 font-semibold text-gray-900">Supplier</th>
                            <th className="py-4 px-4 font-semibold text-gray-900">Price</th>
                            <th className="py-4 px-4 font-semibold text-gray-900">Delivery</th>
                            <th className="py-4 px-4 font-semibold text-gray-900">Validity</th>
                            <th className="py-4 px-4 font-semibold text-gray-900">Status</th>
                            <th className="py-4 px-4 font-semibold text-gray-900 text-right">Actions</th>
                        </tr>
                    </thead>
                    <tbody className="divide-y divide-gray-100">
                        {bids.map((bid) => (
                            <tr key={bid.id} className={`hover:bg-gray-50 transition-colors ${bid.status === BidStatus.ACCEPTED ? 'bg-green-50' : ''}`}>
                                <td className="py-4 px-4">
                                    <div className="flex items-center gap-3">
                                        <div className="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-700 font-bold">
                                            {bid.exporterName?.charAt(0)}
                                        </div>
                                        <div>
                                            <div className="flex items-center gap-1">
                                                <span className="font-medium text-gray-900">{bid.companyName || bid.exporterName}</span>
                                                <VerificationBadge status="APPROVED" size="sm" />
                                            </div>
                                            <p className="text-sm text-gray-500">{bid.exporterName}</p>
                                        </div>
                                    </div>
                                </td>
                                <td className="py-4 px-4">
                                    <span className="text-lg font-bold text-gray-900">
                                        {bid.currency} {bid.price.toLocaleString()}
                                    </span>
                                    {rfq?.targetPrice && (
                                        <p className={`text-xs mt-1 ${bid.price <= rfq.targetPrice ? 'text-green-600' : 'text-orange-600'}`}>
                                            {bid.price <= rfq.targetPrice
                                                ? `Within target (${Math.round((1 - bid.price / rfq.targetPrice) * 100)}% lower)`
                                                : `${Math.round((bid.price / rfq.targetPrice - 1) * 100)}% above target`}
                                        </p>
                                    )}
                                </td>
                                <td className="py-4 px-4">
                                    <span className="text-sm text-gray-700 font-medium">{bid.deliveryTime}</span>
                                </td>
                                <td className="py-4 px-4">
                                    <span className="text-sm text-gray-600">{bid.validUntil || 'Not specified'}</span>
                                </td>
                                <td className="py-4 px-4">
                                    <Badge variant={
                                        bid.status === BidStatus.ACCEPTED ? 'success' :
                                            bid.status === BidStatus.REJECTED ? 'danger' : 'default'
                                    }>
                                        {bid.status}
                                    </Badge>
                                </td>
                                <td className="py-4 px-4 text-right">
                                    {bid.status === BidStatus.PENDING && (
                                        <div className="flex justify-end gap-2">
                                            <Button
                                                variant="ghost"
                                                size="sm"
                                                onClick={() => {/* Show Details Modal */ }}
                                            >
                                                Details
                                            </Button>
                                            <Button
                                                variant="primary"
                                                size="sm"
                                                loading={acceptingBidId === bid.id}
                                                onClick={() => handleAcceptBid(bid)}
                                            >
                                                Accept
                                            </Button>
                                        </div>
                                    )}
                                    {bid.status === BidStatus.ACCEPTED && (
                                        <Button
                                            variant="success"
                                            size="sm"
                                            onClick={() => handleInitiateEscrow(bid.id)}
                                        >
                                            Fund Escrow
                                        </Button>
                                    )}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {/* Comparison Insights */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mt-8">
                <div className="bg-indigo-50 border border-indigo-100 rounded-2xl p-4">
                    <p className="text-xs font-semibold text-indigo-600 uppercase tracking-wider">Lowest Offer</p>
                    <p className="text-2xl font-bold text-indigo-900 mt-1">
                        {bids[0].currency} {Math.min(...bids.map(b => b.price)).toLocaleString()}
                    </p>
                </div>
                <div className="bg-purple-50 border border-purple-100 rounded-2xl p-4">
                    <p className="text-xs font-semibold text-purple-600 uppercase tracking-wider">Average Offer</p>
                    <p className="text-2xl font-bold text-purple-900 mt-1">
                        {bids[0].currency} {Math.round(bids.reduce((acc, b) => acc + b.price, 0) / bids.length).toLocaleString()}
                    </p>
                </div>
                <div className="bg-blue-50 border border-blue-100 rounded-2xl p-4">
                    <p className="text-xs font-semibold text-blue-600 uppercase tracking-wider">Fastest Delivery</p>
                    <p className="text-2xl font-bold text-blue-900 mt-1">
                        {bids.some(b => b.deliveryTime.toLowerCase().includes('day')) ? 'Top Ranked' : 'See Details'}
                    </p>
                </div>
            </div>
        </div>
    );
};
