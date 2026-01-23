'use client';

import React from 'react';
import { Card } from '@/components/ui/UIKit';

export default function MessagesPage() {
    return (
        <div className="space-y-6">
            <div>
                <h1 className="text-2xl font-bold text-gray-900">Messages</h1>
                <p className="text-gray-500 mt-1">Chat securely with buyers, sellers, and support.</p>
            </div>

            <Card>
                <div className="flex items-center justify-center p-12 text-gray-400">
                    Messenger feature coming soon
                </div>
            </Card>
        </div>
    );
}
