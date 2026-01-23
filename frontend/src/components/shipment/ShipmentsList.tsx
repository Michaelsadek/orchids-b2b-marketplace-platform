'use client';

import React from 'react';
import { Card, Badge, Button } from '@/components/ui/UIKit';
import { TruckIcon, MapPinIcon, CalendarIcon } from '@heroicons/react/24/outline';
import Link from 'next/link';

interface Shipment {
    id: string | number;
    orderNumber: string;
    trackingNumber: string;
    carrierName: string;
    status: string;
    origin: string;
    destination: string;
    estimatedDelivery: string;
    progress: number;
}

const mockShipments: Shipment[] = [
    {
        id: 1,
        orderNumber: 'ORD-2026-001',
        trackingNumber: 'MAEU123456789',
        carrierName: 'Maersk Line',
        status: 'IN_TRANSIT',
        origin: 'Shanghai, China',
        destination: 'Hamburg, Germany',
        estimatedDelivery: '2026-02-15',
        progress: 65,
    },
    {
        id: 2,
        orderNumber: 'ORD-2026-005',
        trackingNumber: 'TRIU987654321',
        carrierName: 'MSC',
        status: 'SHIPPED',
        origin: 'Ho Chi Minh, Vietnam',
        destination: 'Rotterdam, Netherlands',
        estimatedDelivery: '2026-03-01',
        progress: 30,
    }
];

export function ShipmentsList() {
    return (
        <div className="space-y-4">
            {mockShipments.map((shipment) => (
                <Card key={shipment.id} className="hover:border-indigo-300 transition-colors">
                    <div className="p-6">
                        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-4">
                            <div className="flex items-center gap-3">
                                <div className="bg-indigo-100 p-2 rounded-lg">
                                    <TruckIcon className="w-6 h-6 text-indigo-600" />
                                </div>
                                <div>
                                    <h3 className="font-bold text-gray-900">{shipment.trackingNumber || 'No Tracking yet'}</h3>
                                    <p className="text-sm text-gray-500">Order: {shipment.orderNumber}</p>
                                </div>
                            </div>
                            <div className="flex items-center gap-4">
                                <Badge variant={shipment.status === 'DELIVERED' ? 'success' : 'info'}>
                                    {shipment.status.replace('_', ' ')}
                                </Badge>
                                <Link href={`/dashboard/shipments/${shipment.id}`}>
                                    <Button variant="outline" size="sm">Track Details</Button>
                                </Link>
                            </div>
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-6">
                            <div className="flex items-start gap-2">
                                <MapPinIcon className="w-5 h-5 text-gray-400 mt-0.5" />
                                <div>
                                    <p className="text-xs text-gray-400 uppercase font-semibold">Route</p>
                                    <p className="text-sm text-gray-700">{shipment.origin} → {shipment.destination}</p>
                                </div>
                            </div>
                            <div className="flex items-start gap-2">
                                <CalendarIcon className="w-5 h-5 text-gray-400 mt-0.5" />
                                <div>
                                    <p className="text-xs text-gray-400 uppercase font-semibold">Est. Delivery</p>
                                    <p className="text-sm text-gray-700">{new Date(shipment.estimatedDelivery).toLocaleDateString()}</p>
                                </div>
                            </div>
                            <div className="flex items-start gap-2">
                                <TruckIcon className="w-5 h-5 text-gray-400 mt-0.5" />
                                <div>
                                    <p className="text-xs text-gray-400 uppercase font-semibold">Carrier</p>
                                    <p className="text-sm text-gray-700">{shipment.carrierName}</p>
                                </div>
                            </div>
                        </div>

                        <div>
                            <div className="flex items-center justify-between text-sm mb-1">
                                <span className="text-gray-500 font-medium">Progress</span>
                                <span className="text-indigo-600 font-bold">{shipment.progress}%</span>
                            </div>
                            <div className="h-2 bg-gray-100 rounded-full overflow-hidden">
                                <div
                                    className="h-full bg-indigo-500 transition-all duration-500"
                                    style={{ width: `${shipment.progress}%` }}
                                />
                            </div>
                        </div>
                    </div>
                </Card>
            ))}
        </div>
    );
}
