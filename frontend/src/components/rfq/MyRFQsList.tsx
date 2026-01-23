'use client';

import React, { useState, useEffect } from 'react';
import Link from 'next/link';
import { rfqService, RFQ, RfqStatus } from '@/services/rfq';
import {
    Card,
    Badge,
    Button,
} from '@/components/ui/UIKit';
import { toast } from 'react-hot-toast';

export const MyRFQsList: React.FC = () => {
    const [rfqs, setRfqs] = useState<RFQ[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchRFQs = async () => {
            try {
                const res = await rfqService.getMyRFQs();
                setRfqs(res.content);
            } catch (error) {
                console.error('Failed to fetch RFQs:', error);
                toast.error('Failed to load your RFQs');
            } finally {
                setLoading(false);
            }
        };

        fetchRFQs();
    }, []);

    if (loading) {
        return (
            <div className="space-y-4">
                {[1, 2, 3].map(i => (
                    <div key={i} className="h-24 bg-gray-100 animate-pulse rounded-xl"></div>
                ))}
            </div>
        );
    }

    if (rfqs.length === 0) {
        return (
            <Card className="p-8 text-center border-dashed border-2">
                <h3 className="text-lg font-medium text-gray-900">No RFQs yet</h3>
                <p className="text-gray-500 mt-1 mb-6">Create your first Request for Quote to start receiving offers.</p>
                <Link href="/dashboard/rfqs/new">
                    <Button variant="primary">Create RFQ</Button>
                </Link>
            </Card>
        );
    }

    return (
        <div className="space-y-4">
            {rfqs.map((rfq) => (
                <Link key={rfq.id} href={`/dashboard/rfqs/${rfq.id}`}>
                    <Card className="hover:border-indigo-300 transition-all cursor-pointer group">
                        <div className="flex justify-between items-start">
                            <div>
                                <div className="flex items-center gap-2">
                                    <h4 className="font-bold text-gray-900 group-hover:text-indigo-600 transition-colors">
                                        {rfq.title}
                                    </h4>
                                    <Badge variant={rfq.status === RfqStatus.OPEN ? 'success' : 'default'}>
                                        {rfq.status}
                                    </Badge>
                                </div>
                                <div className="flex items-center gap-4 mt-2 text-sm text-gray-500">
                                    <span className="flex items-center gap-1">
                                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
                                        </svg>
                                        {rfq.quantity} {rfq.unit}
                                    </span>
                                    <span className="flex items-center gap-1">
                                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" />
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" />
                                        </svg>
                                        {rfq.destinationCountry}
                                    </span>
                                    <span className="flex items-center gap-1">
                                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                                        </svg>
                                        {new Date(rfq.createdAt).toLocaleDateString()}
                                    </span>
                                </div>
                            </div>
                            <div className="text-right">
                                <div className="text-lg font-bold text-indigo-600">
                                    {rfq.bidsCount || 0}
                                </div>
                                <div className="text-xs text-gray-500 uppercase font-semibold">Bids Received</div>
                            </div>
                        </div>
                    </Card>
                </Link>
            ))}
        </div>
    );
};
