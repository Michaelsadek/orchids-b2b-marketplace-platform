'use client';

import React, { useState, useEffect } from 'react';
import { useParams } from 'next/navigation';
import { rfqService, RFQ, RfqStatus } from '@/services/rfq';
import { BidComparisonTool } from '@/components/rfq/BidComparisonTool';
import {
    Card,
    Badge,
    Button,
    Container,
} from '@/components/ui/UIKit';
import { toast } from 'react-hot-toast';

export default function RFQDetailsPage() {
    const params = useParams();
    const id = parseInt(params.id as string);
    const [rfq, setRfq] = useState<RFQ | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchRFQ = async () => {
            try {
                const res = await rfqService.getRFQById(id);
                if (res.success) {
                    setRfq(res.data);
                } else {
                    toast.error('RFQ not found');
                }
            } catch (error) {
                console.error('Failed to fetch RFQ:', error);
                toast.error('Failed to load RFQ details');
            } finally {
                setLoading(false);
            }
        };

        if (id) fetchRFQ();
    }, [id]);

    if (loading) {
        return (
            <div className="flex justify-center items-center h-screen">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div>
            </div>
        );
    }

    if (!rfq) {
        return (
            <div className="py-20 text-center">
                <h1 className="text-2xl font-bold text-gray-900">RFQ Not Found</h1>
                <Button variant="primary" className="mt-4" onClick={() => window.history.back()}>
                    Go Back
                </Button>
            </div>
        );
    }

    return (
        <div className="py-8 px-4 max-w-7xl mx-auto space-y-8">
            {/* Header */}
            <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                <div>
                    <div className="flex items-center gap-3">
                        <h1 className="text-3xl font-extrabold text-gray-900">{rfq.title}</h1>
                        <Badge variant={rfq.status === RfqStatus.OPEN ? 'success' : 'default'}>
                            {rfq.status}
                        </Badge>
                    </div>
                    <p className="text-gray-500 mt-2">
                        RFQ #{rfq.id} • Posted on {new Date(rfq.createdAt).toLocaleDateString()} by {rfq.importerName}
                    </p>
                </div>
                <div className="flex gap-3">
                    <Button variant="outline">Edit RFQ</Button>
                    <Button variant="danger" variant="outline" className="text-red-600 border-red-200 hover:bg-red-50">Cancel RFQ</Button>
                </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                {/* Main Content */}
                <div className="lg:col-span-2 space-y-8">
                    {/* Description */}
                    <Card title="Description" padding="lg">
                        <p className="text-gray-700 whitespace-pre-line leading-relaxed">
                            {rfq.description}
                        </p>
                    </Card>

                    {/* Bid Comparison Tool */}
                    <BidComparisonTool rfqId={rfq.id} />
                </div>

                {/* Sidebar Details */}
                <div className="space-y-6">
                    <Card title="Order Specifications" padding="lg">
                        <dl className="space-y-4">
                            <div>
                                <dt className="text-sm text-gray-500">Category</dt>
                                <dd className="text-sm font-semibold text-gray-900">{rfq.productCategory}</dd>
                            </div>
                            <div>
                                <dt className="text-sm text-gray-500">Quantity</dt>
                                <dd className="text-sm font-semibold text-gray-900">{rfq.quantity} {rfq.unit}</dd>
                            </div>
                            <div>
                                <dt className="text-sm text-gray-500">Target Price</dt>
                                <dd className="text-sm font-semibold text-gray-900">
                                    {rfq.targetPrice ? `${rfq.currency} ${rfq.targetPrice}` : 'Open to offers'}
                                </dd>
                            </div>
                            <div>
                                <dt className="text-sm text-gray-500">Destination</dt>
                                <dd className="text-sm font-semibold text-gray-900">{rfq.destinationCountry}</dd>
                            </div>
                            {rfq.deliveryDate && (
                                <div>
                                    <dt className="text-sm text-gray-500">Required Delivery</dt>
                                    <dd className="text-sm font-semibold text-gray-900">{rfq.deliveryDate}</dd>
                                </div>
                            )}
                            {rfq.closingDate && (
                                <div>
                                    <dt className="text-sm text-gray-500">RFQ Closing Date</dt>
                                    <dd className="text-sm font-semibold text-gray-900">{rfq.closingDate}</dd>
                                </div>
                            )}
                        </dl>
                    </Card>

                    <Card title="Quick Actions" padding="lg">
                        <div className="space-y-3">
                            <Button variant="ghost" fullWidth className="justify-start">
                                <svg className="w-5 h-5 mr-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" />
                                </svg>
                                Share RFQ
                            </Button>
                            <Button variant="ghost" fullWidth className="justify-start">
                                <svg className="w-5 h-5 mr-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                                </svg>
                                Export as PDF
                            </Button>
                        </div>
                    </Card>
                </div>
            </div>
        </div>
    );
}
