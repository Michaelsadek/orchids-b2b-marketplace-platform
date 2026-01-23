'use client';

import React from 'react';
import { RFQCreationFlow } from '@/components/rfq/RFQCreationFlow';

export default function NewRFQPage() {
    return (
        <div className="bg-gray-50 min-h-screen">
            <RFQCreationFlow />
        </div>
    );
}
