'use client';

import { DashboardShell } from '@/components/dashboard/DashboardShell';
import { RFQCreationFlow } from '@/components/rfq/RFQCreationFlow';

export default function CreateRFQPage() {
    return (
        <DashboardShell type="company">
            <RFQCreationFlow />
        </DashboardShell>
    );
}
