'use client';

import React from 'react';
import { Card, Button } from '@/components/ui/UIKit';
import { ShipmentsList } from '@/components/shipment/ShipmentsList';
import { Container } from '@/components/ui/UIKit';

export default function ShipmentsPage() {
    return (
        <Container size="lg" className="py-8 space-y-8">
            <div className="flex justify-between items-center">
                <div>
                    <h1 className="text-3xl font-extrabold text-gray-900">Active Shipments</h1>
                    <p className="text-gray-500 mt-1">Real-time tracking of your global freight operations</p>
                </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
                <div className="lg:col-span-3">
                    <ShipmentsList />
                </div>

                <div className="space-y-6">
                    <Card className="bg-gradient-to-br from-indigo-500 to-purple-600 text-white p-6 shadow-xl shadow-indigo-100">
                        <h3 className="font-bold text-lg mb-2">Freight Calculator</h3>
                        <p className="text-indigo-100 text-sm mb-4">
                            Get instant quotes for your next shipment from leading global carriers.
                        </p>
                        <Button variant="outline" className="text-white border-white hover:bg-white hover:text-indigo-600 w-full">
                            Calculate Freight
                        </Button>
                    </Card>

                    <Card className="p-6">
                        <h3 className="font-bold text-gray-900 mb-4">Logistics Summary</h3>
                        <div className="space-y-4">
                            <div className="flex justify-between text-sm">
                                <span className="text-gray-500">In Transit</span>
                                <span className="font-bold text-gray-900">12</span>
                            </div>
                            <div className="flex justify-between text-sm">
                                <span className="text-gray-500">In Customs</span>
                                <span className="font-bold text-gray-900">3</span>
                            </div>
                            <div className="flex justify-between text-sm">
                                <span className="text-gray-500">Delivered (MTD)</span>
                                <span className="font-bold text-gray-900">45</span>
                            </div>
                        </div>
                    </Card>
                </div>
            </div>
        </Container>
    );
}
