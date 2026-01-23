'use client';

import React from 'react';
import TradeEventCalendar from '@/components/events/TradeEventCalendar';
import { Calendar } from 'lucide-react';

export default function EventsPage() {
    return (
        <div className="space-y-6">
            <div className="flex justify-between items-center">
                <div>
                    <h1 className="text-2xl font-bold text-gray-900">Trade Calendar</h1>
                    <p className="text-gray-500 mt-1">Discover and register for industry events, expos, and conferences.</p>
                </div>
                <div className="flex items-center gap-2 px-3 py-1 bg-indigo-50 text-indigo-700 rounded-full text-sm font-medium">
                    <Calendar className="w-4 h-4" />
                    <span>350+ Global Events</span>
                </div>
            </div>

            <TradeEventCalendar />
        </div>
    );
}
