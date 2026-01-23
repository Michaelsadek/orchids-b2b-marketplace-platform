'use client';

import { DashboardShell } from '@/components/dashboard/DashboardShell';
import { AdminVerificationDashboard } from '@/components/admin/AdminVerificationDashboard';

export default function AdminVerificationsPage() {
    return (
        <DashboardShell type="admin">
            <AdminVerificationDashboard />
        </DashboardShell>
    );
}
