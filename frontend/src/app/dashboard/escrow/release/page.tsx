'use client';

import { Suspense } from 'react';
import { useSearchParams } from 'next/navigation';
import { DashboardShell } from '@/components/dashboard/DashboardShell';
import { EscrowReleaseFlow } from '@/components/escrow/EscrowReleaseFlow';

function EscrowReleaseContent() {
    const searchParams = useSearchParams();
    const escrowId = searchParams.get('id') || undefined;

    return <EscrowReleaseFlow escrowId={escrowId} />;
}

export default function EscrowReleasePage() {
    return (
        <DashboardShell type="company">
            <Suspense fallback={<div>Loading...</div>}>
                <EscrowReleaseContent />
            </Suspense>
        </DashboardShell>
    );
}
