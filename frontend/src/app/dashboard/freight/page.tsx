'use client';

import React from 'react';
import FreightCalculator from '@/components/freight/FreightCalculator';
import { Truck } from 'lucide-react';

export default function FreightPage() {
    return (
        <div className="space-y-6">
            <div className="flex justify-between items-center">
                <div>
                    <h1 className="text-2xl font-bold text-gray-900">Freight & Logistics</h1>
                    <p className="text-gray-500 mt-1">Get instant shipping quotes and optimize your cargo loads.</p>
                </div>
                <div className="flex items-center gap-2 px-3 py-1 bg-blue-50 text-blue-700 rounded-full text-sm font-medium">
                    <Truck className="w-4 h-4" />
                    <span>Global Network Active</span>
                </div>
            </div>

            <FreightCalculator />
        </div>
    );
}
