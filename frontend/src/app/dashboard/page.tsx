'use client';

import { DashboardShell } from '@/components/dashboard/DashboardShell';
import { CompanyDashboard } from '@/components/dashboard/CompanyDashboard';

export default function DashboardPage() {
    return (
        <DashboardShell type="company">
            <CompanyDashboard />
        </DashboardShell>
    );
}
