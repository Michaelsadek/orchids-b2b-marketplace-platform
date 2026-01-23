'use client';

import React, { useState } from 'react';
import { Container, Card, Badge, Button, ProgressSteps } from '@/components/ui/UIKit';
import ShipmentTimeline from '@/components/shipment/ShipmentTimeline';
import {
    TruckIcon,
    ShieldCheckIcon,
    DocumentIcon,
    CurrencyDollarIcon,
    InformationCircleIcon,
    ArrowLeftIcon
} from '@heroicons/react/24/outline';
import Link from 'next/link';
import { useParams } from 'next/navigation';

export default function ShipmentDetailPage() {
    const params = useParams();
    const id = params.id;

    // Mock data for detail view
    const shipment = {
        id,
        orderNumber: 'ORD-2026-001',
        trackingNumber: 'MAEU123456789',
        carrierName: 'Maersk Line',
        status: 'IN_TRANSIT',
        origin: 'Shanghai, China',
        destination: 'Hamburg, Germany',
        estimatedDelivery: '2026-02-15',
        progress: 65,
        escrow: {
            totalAmount: 12500.00,
            releasedAmount: 6250.00,
            remainingAmount: 6250.00,
            status: 'IN_TRANSIT'
        },
        cargo: {
            description: 'Electronic components and sensors',
            weight: '1,250 kg',
            volume: '4.5 CBM',
            container: 'LCL 20ft'
        },
        milestones: [
            { milestone: 'ORDER_CONFIRMED', status: 'completed', timestamp: '2026-01-10T09:00:00Z', isCompleted: true, isCurrent: false },
            { milestone: 'PAYMENT_RECEIVED', status: 'completed', timestamp: '2026-01-11T14:30:00Z', isCompleted: true, isCurrent: false },
            { milestone: 'PRODUCTION_STARTED', status: 'completed', timestamp: '2026-01-15T08:00:00Z', isCompleted: true, isCurrent: false },
            { milestone: 'GOODS_READY', status: 'completed', timestamp: '2026-01-18T16:00:00Z', isCompleted: true, isCurrent: false },
            { milestone: 'SHIPPED', status: 'completed', timestamp: '2026-01-20T10:00:00Z', isCompleted: true, isCurrent: false, location: 'Port of Shanghai' },
            { milestone: 'IN_TRANSIT', status: 'current', timestamp: '2026-01-22T14:00:00Z', isCompleted: false, isCurrent: true, location: 'East China Sea' },
            { milestone: 'ARRIVED_AT_PORT', status: 'pending', isCompleted: false, isCurrent: false },
            { milestone: 'CUSTOMS_CLEARED', status: 'pending', isCompleted: false, isCurrent: false },
            { milestone: 'DELIVERED', status: 'pending', isCompleted: false, isCurrent: false },
        ]
    };

    return (
        <Container size="lg" className="py-8 space-y-8">
            <div className="flex items-center gap-4">
                <Link href="/dashboard/shipments">
                    <button className="p-2 hover:bg-gray-100 rounded-full transition-colors">
                        <ArrowLeftIcon className="w-6 h-6 text-gray-600" />
                    </button>
                </Link>
                <div>
                    <div className="flex items-center gap-3">
                        <h1 className="text-3xl font-extrabold text-gray-900">{shipment.trackingNumber}</h1>
                        <Badge variant="info">{shipment.status.replace('_', ' ')}</Badge>
                    </div>
                    <p className="text-gray-500">Linked to Order {shipment.orderNumber}</p>
                </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                {/* Left Column: Timeline & Details */}
                <div className="lg:col-span-2 space-y-8">
                    <ShipmentTimeline events={shipment.milestones} currentStatus={shipment.status} />

                    <Card className="p-8">
                        <h3 className="text-xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                            <InformationCircleIcon className="w-6 h-6 text-indigo-500" />
                            Cargo & Logistics Details
                        </h3>
                        <div className="grid grid-cols-2 md:grid-cols-4 gap-8">
                            <div>
                                <p className="text-xs text-gray-400 uppercase font-bold mb-1">Carrier</p>
                                <p className="text-gray-900 font-medium">{shipment.carrierName}</p>
                            </div>
                            <div>
                                <p className="text-xs text-gray-400 uppercase font-bold mb-1">Service Type</p>
                                <p className="text-gray-900 font-medium">{shipment.cargo.container}</p>
                            </div>
                            <div>
                                <p className="text-xs text-gray-400 uppercase font-bold mb-1">Total Weight</p>
                                <p className="text-gray-900 font-medium">{shipment.cargo.weight}</p>
                            </div>
                            <div>
                                <p className="text-xs text-gray-400 uppercase font-bold mb-1">Volume</p>
                                <p className="text-gray-900 font-medium">{shipment.cargo.volume}</p>
                            </div>
                        </div>
                        <div className="mt-8 pt-8 border-t border-gray-100">
                            <p className="text-xs text-gray-400 uppercase font-bold mb-2">Description</p>
                            <p className="text-gray-700">{shipment.cargo.description}</p>
                        </div>
                    </Card>
                </div>

                {/* Right Column: Escrow & Actions */}
                <div className="space-y-8">
                    <Card className="p-6 border-2 border-indigo-50 shadow-lg">
                        <h3 className="text-xl font-bold text-gray-900 mb-6 flex items-center gap-2">
                            <ShieldCheckIcon className="w-6 h-6 text-green-500" />
                            Escrow Protection
                        </h3>

                        <div className="space-y-6">
                            <div className="bg-gray-50 rounded-2xl p-4">
                                <div className="flex justify-between items-end mb-2">
                                    <span className="text-sm text-gray-500">Total Escrowed</span>
                                    <span className="text-2xl font-black text-gray-900">${shipment.escrow.totalAmount.toLocaleString()}</span>
                                </div>
                                <div className="h-2 bg-gray-200 rounded-full overflow-hidden">
                                    <div
                                        className="h-full bg-green-500"
                                        style={{ width: `${(shipment.escrow.releasedAmount / shipment.escrow.totalAmount) * 100}%` }}
                                    />
                                </div>
                                <div className="flex justify-between text-xs mt-2 font-medium">
                                    <span className="text-green-600">Released: ${shipment.escrow.releasedAmount.toLocaleString()}</span>
                                    <span className="text-gray-400">Remaining: ${shipment.escrow.remainingAmount.toLocaleString()}</span>
                                </div>
                            </div>

                            <div className="space-y-3">
                                <p className="text-sm text-gray-600 italic">
                                    * Next release (20%) scheduled upon <span className="font-bold">Arrived at Port</span> milestone confirmation.
                                </p>
                                <Button className="w-full py-4 text-lg" variant="primary">
                                    Approve Current Milestone
                                </Button>
                                <Button className="w-full" variant="outline">
                                    Report a Problem
                                </Button>
                            </div>
                        </div>
                    </Card>

                    <Card className="p-6">
                        <h3 className="text-lg font-bold text-gray-900 mb-4 flex items-center gap-2">
                            <DocumentIcon className="w-5 h-5 text-gray-400" />
                            Trade Documents
                        </h3>
                        <div className="space-y-3">
                            <div className="flex items-center justify-between p-3 border border-gray-100 rounded-xl hover:bg-gray-50 cursor-pointer transition-colors">
                                <div className="flex items-center gap-3">
                                    <DocumentIcon className="w-5 h-5 text-indigo-500" />
                                    <span className="text-sm font-medium">Bill of Lading</span>
                                </div>
                                <Badge variant="success">Verified</Badge>
                            </div>
                            <div className="flex items-center justify-between p-3 border border-gray-100 rounded-xl hover:bg-gray-50 cursor-pointer transition-colors">
                                <div className="flex items-center gap-3">
                                    <DocumentIcon className="w-5 h-5 text-indigo-500" />
                                    <span className="text-sm font-medium">Commercial Invoice</span>
                                </div>
                                <Badge variant="success">Verified</Badge>
                            </div>
                            <div className="flex items-center justify-between p-3 border border-gray-100 rounded-xl hover:bg-gray-50 cursor-pointer transition-colors">
                                <div className="flex items-center gap-3">
                                    <DocumentIcon className="w-5 h-5 text-indigo-500" />
                                    <span className="text-sm font-medium">Packing List</span>
                                </div>
                                <Badge variant="info">Pending</Badge>
                            </div>
                        </div>
                    </Card>
                </div>
            </div>
        </Container>
    );
}
