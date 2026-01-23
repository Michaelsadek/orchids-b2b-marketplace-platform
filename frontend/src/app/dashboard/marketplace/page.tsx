'use client';

import React from 'react';
import UnclaimedCargoMarketplace from '@/components/marketplace/UnclaimedCargoMarketplace';
import { ShoppingBag } from 'lucide-react';

export default function MarketplacePage() {
    return (
        <div className="space-y-6">
            <div className="flex justify-between items-center">
                <div>
                    <h1 className="text-2xl font-bold text-gray-900">Unclaimed Cargo Marketplace</h1>
                    <p className="text-gray-500 mt-1">Exclusive access to distressed and surplus cargo worldwide.</p>
                </div>
                <div className="flex items-center gap-2 px-3 py-1 bg-amber-50 text-amber-700 rounded-full text-sm font-medium">
                    <ShoppingBag className="w-4 h-4" />
                    <span>Verified Listings</span>
                </div>
            </div>

            <UnclaimedCargoMarketplace />
        </div>
    );
}
