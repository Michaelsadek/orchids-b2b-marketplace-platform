'use client';

import React from 'react';
import Link from 'next/link';
import {
    Card,
    Badge,
    Button,
    StatCard,
    VerificationBadge,
    Avatar,
    EmptyState
} from '@/components/ui/UIKit';

// ============================================================
// COMPANY DASHBOARD - Main Overview
// ============================================================

export const CompanyDashboard: React.FC = () => {
    // Mock data
    const stats = {
        totalOrders: 24,
        pendingOrders: 3,
        activeRfqs: 8,
        escrowBalance: 125000,
        pendingPayments: 2,
        messagesUnread: 5,
    };

    const recentOrders = [
        {
            id: 'ORD-2026-001234',
            product: 'Industrial Steel Bolts M10',
            supplier: 'Shanghai Fasteners Co.',
            amount: 45000,
            status: 'in_transit',
            date: '2026-01-18',
        },
        {
            id: 'ORD-2026-001233',
            product: 'Electronic Components Set',
            supplier: 'Shenzhen Electronics Ltd.',
            amount: 28500,
            status: 'processing',
            date: '2026-01-17',
        },
        {
            id: 'ORD-2026-001232',
            product: 'Textile Raw Materials',
            supplier: 'India Textiles Pvt.',
            amount: 15200,
            status: 'delivered',
            date: '2026-01-15',
        },
    ];

    const pendingRfqs = [
        {
            id: 'RFQ-2026-000456',
            title: 'Stainless Steel Pipes',
            quotes: 5,
            deadline: '2026-01-25',
            status: 'active',
        },
        {
            id: 'RFQ-2026-000455',
            title: 'Automotive Parts',
            quotes: 3,
            deadline: '2026-01-28',
            status: 'active',
        },
    ];

    const pendingActions = [
        {
            type: 'document',
            message: 'Upload Import License for Order #ORD-2026-001234',
            action: 'Upload Now',
            href: '/dashboard/documents/upload',
            urgent: true,
        },
        {
            type: 'escrow',
            message: 'Confirm receipt for Milestone 2 - Production Complete',
            action: 'Confirm',
            href: '/dashboard/escrow/release?id=ESC-001',
            urgent: false,
        },
        {
            type: 'verification',
            message: 'Your Tax Certificate verification is pending',
            action: 'View Status',
            href: '/dashboard/verification',
            urgent: false,
        },
    ];

    const getOrderStatusBadge = (status: string) => {
        switch (status) {
            case 'in_transit':
                return <Badge variant="pending" dot>In Transit</Badge>;
            case 'processing':
                return <Badge variant="default" dot>Processing</Badge>;
            case 'delivered':
                return <Badge variant="verified" dot>Delivered</Badge>;
            default:
                return <Badge variant="default">{status}</Badge>;
        }
    };

    return (
        <div className="space-y-6">
            {/* Welcome Header */}
            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-gray-900">Welcome back, Acme Corp</h1>
                    <p className="text-gray-600 mt-1">Here's what's happening with your trade operations</p>
                </div>
                <div className="flex gap-3">
                    <Link href="/dashboard/rfqs/create">
                        <Button variant="primary">
                            <svg className="w-4 h-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                            </svg>
                            Create RFQ
                        </Button>
                    </Link>
                </div>
            </div>

            {/* Stats Grid */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <StatCard
                    label="Active Orders"
                    value={stats.totalOrders}
                    change={{ value: 12, trend: 'up' }}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
                        </svg>
                    }
                />
                <StatCard
                    label="Active RFQs"
                    value={stats.activeRfqs}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
                        </svg>
                    }
                />
                <StatCard
                    label="Escrow Balance"
                    value={`$${(stats.escrowBalance / 1000).toFixed(0)}k`}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                        </svg>
                    }
                />
                <StatCard
                    label="Unread Messages"
                    value={stats.messagesUnread}
                    icon={
                        <svg className="w-6 h-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-5 5v-5z" />
                        </svg>
                    }
                />
            </div>

            {/* Pending Actions Alert */}
            {pendingActions.length > 0 && (
                <Card className="border-amber-200 bg-amber-50" padding="md">
                    <div className="flex items-start gap-3">
                        <div className="w-10 h-10 rounded-xl bg-amber-100 flex items-center justify-center flex-shrink-0">
                            <svg className="w-5 h-5 text-amber-600" fill="currentColor" viewBox="0 0 20 20">
                                <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                            </svg>
                        </div>
                        <div className="flex-1">
                            <h3 className="font-medium text-amber-800">Action Required</h3>
                            <p className="text-sm text-amber-700 mt-1">
                                You have {pendingActions.length} pending actions that require your attention
                            </p>
                            <div className="mt-4 space-y-2">
                                {pendingActions.map((action, index) => (
                                    <div
                                        key={index}
                                        className="flex items-center justify-between p-3 bg-white rounded-lg"
                                    >
                                        <div className="flex items-center gap-3">
                                            {action.urgent && (
                                                <Badge variant="error" size="sm">Urgent</Badge>
                                            )}
                                            <span className="text-sm text-gray-700">{action.message}</span>
                                        </div>
                                        <Link href={action.href}>
                                            <Button variant="ghost" size="sm">{action.action}</Button>
                                        </Link>
                                    </div>
                                ))}
                            </div>
                        </div>
                    </div>
                </Card>
            )}

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Recent Orders */}
                <Card padding="none">
                    <div className="p-4 border-b border-gray-100 flex items-center justify-between">
                        <h2 className="font-semibold text-gray-900">Recent Orders</h2>
                        <Link href="/dashboard/orders" className="text-sm text-indigo-600 hover:text-indigo-700 font-medium">
                            View All
                        </Link>
                    </div>
                    <div className="divide-y divide-gray-100">
                        {recentOrders.map(order => (
                            <Link
                                key={order.id}
                                href={`/dashboard/orders/${order.id}`}
                                className="block p-4 hover:bg-gray-50 transition-colors"
                            >
                                <div className="flex items-start justify-between">
                                    <div>
                                        <p className="font-medium text-gray-900">{order.product}</p>
                                        <p className="text-sm text-gray-500 mt-0.5">{order.supplier}</p>
                                        <div className="flex items-center gap-2 mt-2">
                                            {getOrderStatusBadge(order.status)}
                                            <span className="text-xs text-gray-400">{order.id}</span>
                                        </div>
                                    </div>
                                    <div className="text-right">
                                        <p className="font-semibold text-gray-900">${order.amount.toLocaleString()}</p>
                                        <p className="text-xs text-gray-500 mt-1">{order.date}</p>
                                    </div>
                                </div>
                            </Link>
                        ))}
                    </div>
                </Card>

                {/* Active RFQs */}
                <Card padding="none">
                    <div className="p-4 border-b border-gray-100 flex items-center justify-between">
                        <h2 className="font-semibold text-gray-900">Active RFQs</h2>
                        <Link href="/dashboard/rfqs" className="text-sm text-indigo-600 hover:text-indigo-700 font-medium">
                            View All
                        </Link>
                    </div>
                    <div className="divide-y divide-gray-100">
                        {pendingRfqs.map(rfq => (
                            <Link
                                key={rfq.id}
                                href={`/dashboard/rfqs/${rfq.id}`}
                                className="block p-4 hover:bg-gray-50 transition-colors"
                            >
                                <div className="flex items-start justify-between">
                                    <div>
                                        <p className="font-medium text-gray-900">{rfq.title}</p>
                                        <p className="text-sm text-gray-500 mt-0.5">{rfq.id}</p>
                                        <div className="flex items-center gap-2 mt-2">
                                            <Badge variant="success" size="sm">{rfq.quotes} quotes</Badge>
                                        </div>
                                    </div>
                                    <div className="text-right">
                                        <Badge variant="pending">Active</Badge>
                                        <p className="text-xs text-gray-500 mt-2">Deadline: {rfq.deadline}</p>
                                    </div>
                                </div>
                            </Link>
                        ))}
                    </div>
                    <div className="p-4 bg-gray-50 border-t border-gray-100">
                        <Link href="/dashboard/rfqs/create">
                            <Button variant="outline" fullWidth>
                                <svg className="w-4 h-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                                </svg>
                                Create New RFQ
                            </Button>
                        </Link>
                    </div>
                </Card>
            </div>

            {/* Shipment Tracking */}
            <Card>
                <div className="flex items-center justify-between mb-4">
                    <h2 className="font-semibold text-gray-900">Active Shipments</h2>
                    <Link href="/dashboard/shipments" className="text-sm text-indigo-600 hover:text-indigo-700 font-medium">
                        View All
                    </Link>
                </div>

                <div className="bg-gradient-to-r from-indigo-50 to-purple-50 rounded-xl p-6">
                    <div className="flex items-center gap-4 mb-6">
                        <div className="w-12 h-12 rounded-xl bg-white shadow-md flex items-center justify-center">
                            <svg className="w-6 h-6 text-indigo-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 17a2 2 0 11-4 0 2 2 0 014 0zM19 17a2 2 0 11-4 0 2 2 0 014 0zM13 16h-1v-4H4v4h1m10 0V7a2 2 0 00-2-2H5a2 2 0 00-2 2v9m14 0h1m-1 0a2 2 0 002-2v-3.586a1 1 0 00-.293-.707l-2.414-2.414A1 1 0 0017.586 9H14" />
                            </svg>
                        </div>
                        <div>
                            <p className="font-semibold text-gray-900">Order #ORD-2026-001234</p>
                            <p className="text-sm text-gray-600">Industrial Steel Bolts M10</p>
                        </div>
                        <div className="ml-auto">
                            <Badge variant="pending" dot>In Transit</Badge>
                        </div>
                    </div>

                    {/* Shipment Progress */}
                    <div className="relative">
                        <div className="absolute top-4 left-4 right-4 h-0.5 bg-gray-200">
                            <div className="h-full bg-indigo-600 w-2/3 transition-all duration-500" />
                        </div>
                        <div className="relative flex justify-between">
                            {['Picked Up', 'Departed Port', 'In Transit', 'Arrived Port', 'Delivered'].map((step, index) => {
                                const isComplete = index < 3;
                                const isCurrent = index === 2;
                                return (
                                    <div key={step} className="flex flex-col items-center">
                                        <div className={`
                      w-8 h-8 rounded-full flex items-center justify-center z-10
                      ${isComplete ? 'bg-indigo-600 text-white' :
                                                isCurrent ? 'bg-indigo-600 text-white ring-4 ring-indigo-100' :
                                                    'bg-white border-2 border-gray-200 text-gray-400'
                                            }
                    `}>
                                            {isComplete ? (
                                                <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                                                    <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                                                </svg>
                                            ) : (
                                                <span className="text-xs font-medium">{index + 1}</span>
                                            )}
                                        </div>
                                        <p className={`text-xs mt-2 ${isComplete || isCurrent ? 'text-gray-900 font-medium' : 'text-gray-400'}`}>
                                            {step}
                                        </p>
                                    </div>
                                );
                            })}
                        </div>
                    </div>

                    <div className="mt-6 flex items-center justify-between text-sm">
                        <div>
                            <p className="text-gray-500">Estimated Arrival</p>
                            <p className="font-semibold text-gray-900">Jan 25, 2026</p>
                        </div>
                        <Link href="/dashboard/shipments/SHIP-001">
                            <Button variant="secondary" size="sm">
                                Track Shipment
                            </Button>
                        </Link>
                    </div>
                </div>
            </Card>

            {/* Quick Actions */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                {[
                    { icon: '📦', label: 'Browse Products', href: '/marketplace', color: 'from-blue-50 to-indigo-50' },
                    { icon: '📄', label: 'Documents', href: '/dashboard/documents', color: 'from-green-50 to-teal-50' },
                    { icon: '💬', label: 'Messages', href: '/dashboard/messages', color: 'from-purple-50 to-pink-50' },
                    { icon: '⚙️', label: 'Settings', href: '/dashboard/settings', color: 'from-orange-50 to-amber-50' },
                ].map(action => (
                    <Link key={action.label} href={action.href}>
                        <Card
                            interactive
                            className={`text-center bg-gradient-to-br ${action.color}`}
                            padding="md"
                        >
                            <span className="text-3xl">{action.icon}</span>
                            <p className="mt-2 font-medium text-gray-900">{action.label}</p>
                        </Card>
                    </Link>
                ))}
            </div>
        </div>
    );
};

export default CompanyDashboard;
