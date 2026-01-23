'use client';

import React from 'react';
import { MyRFQsList } from '@/components/rfq/MyRFQsList';
import {
    Button,
    Container,
} from '@/components/ui/UIKit';
import Link from 'next/link';

export default function RFQsPage() {
    return (
        <Container size="md" className="py-8 space-y-8">
            <div className="flex justify-between items-center">
                <div>
                    <h1 className="text-3xl font-extrabold text-gray-900">Request for Quotations</h1>
                    <p className="text-gray-500 mt-1">Manage your RFQs and track supplier offers</p>
                </div>
                <Link href="/dashboard/rfqs/new">
                    <Button variant="primary">Create New RFQ</Button>
                </Link>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
                <div className="md:col-span-3 space-y-6">
                    <section>
                        <h2 className="text-xl font-bold text-gray-900 mb-4">My RFQs</h2>
                        <MyRFQsList />
                    </section>
                </div>

                <div className="space-y-6">
                    <div className="bg-indigo-600 rounded-3xl p-6 text-white shadow-xl shadow-indigo-200">
                        <h3 className="font-bold text-lg mb-2">Want to Export?</h3>
                        <p className="text-indigo-100 text-sm mb-4">
                            You can also browse open RFQs from other importers to find partnership opportunities.
                        </p>
                        <Button variant="outline" className="text-white border-white hover:bg-white hover:text-indigo-600 w-full">
                            Switch to Export Mode
                        </Button>
                    </div>

                    <div className="bg-white border border-gray-100 rounded-3xl p-6 shadow-sm">
                        <h3 className="font-bold text-gray-900 mb-4">RFQ Performance</h3>
                        <div className="space-y-4">
                            <div>
                                <div className="flex justify-between text-sm mb-1">
                                    <span className="text-gray-500">Avg. Bids per RFQ</span>
                                    <span className="font-bold text-gray-900">4.2</span>
                                </div>
                                <div className="h-1.5 bg-gray-100 rounded-full overflow-hidden">
                                    <div className="h-full bg-green-500 w-[65%]"></div>
                                </div>
                            </div>
                            <div>
                                <div className="flex justify-between text-sm mb-1">
                                    <span className="text-gray-500">Savings from Target</span>
                                    <span className="font-bold text-gray-900">12%</span>
                                </div>
                                <div className="h-1.5 bg-gray-100 rounded-full overflow-hidden">
                                    <div className="h-full bg-blue-500 w-[45%]"></div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </Container>
    );
}
