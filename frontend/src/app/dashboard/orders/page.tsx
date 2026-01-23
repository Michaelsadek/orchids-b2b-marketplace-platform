'use client';

import React from 'react';
import { Card } from '@/components/ui/UIKit';

export default function OrdersPage() {
    return (
        <div className="space-y-6">
            <div>
                <h1 className="text-2xl font-bold text-gray-900">Orders</h1>
                <p className="text-gray-500 mt-1">Manage your purchase and sales orders.</p>
            </div>

            <Card>
                <div className="flex items-center justify-center p-12 text-gray-400">
                    Order Management coming soon
                </div>
            </Card>
        </div>
    );
}
