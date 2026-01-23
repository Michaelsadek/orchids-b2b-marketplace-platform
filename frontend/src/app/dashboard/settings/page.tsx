'use client';

import React, { useState } from 'react';
import { Card } from '@/components/ui/UIKit';
import { SubscriptionManagement } from '@/components/settings/SubscriptionManagement';
import { User, Building, Shield, Bell, CreditCard } from 'lucide-react';

export default function SettingsPage() {
    const [activeTab, setActiveTab] = useState('subscription');

    const tabs = [
        { id: 'profile', name: 'Profile', icon: User },
        { id: 'company', name: 'Company', icon: Building },
        { id: 'security', name: 'Security', icon: Shield },
        { id: 'subscription', name: 'Subscription', icon: CreditCard },
        { id: 'notifications', name: 'Notifications', icon: Bell },
    ];

    return (
        <div className="space-y-6">
            <div>
                <h1 className="text-2xl font-bold text-gray-900">Settings</h1>
                <p className="text-gray-500 mt-1">Manage your account preferences and company profile.</p>
            </div>

            <div className="flex flex-col md:flex-row gap-8">
                {/* Sidebar Navigation */}
                <aside className="w-full md:w-64 space-y-1">
                    {tabs.map((tab) => {
                        const Icon = tab.icon;
                        return (
                            <button
                                key={tab.id}
                                onClick={() => setActiveTab(tab.id)}
                                className={`w-full flex items-center gap-3 px-4 py-2 text-sm font-medium rounded-lg transition-colors ${activeTab === tab.id
                                        ? 'bg-primary-50 text-primary-700 dark:bg-primary-900/20 dark:text-primary-400'
                                        : 'text-gray-600 hover:bg-gray-50 dark:text-gray-400 dark:hover:bg-gray-800'
                                    }`}
                            >
                                <Icon size={18} />
                                {tab.name}
                            </button>
                        );
                    })}
                </aside>

                {/* Main Content Area */}
                <div className="flex-1">
                    {activeTab === 'subscription' ? (
                        <SubscriptionManagement />
                    ) : (
                        <Card className="min-h-[400px] flex items-center justify-center text-center p-12">
                            <div className="max-w-xs">
                                <div className="mx-auto w-12 h-12 bg-gray-100 dark:bg-gray-800 rounded-full flex items-center justify-center text-gray-400 mb-4">
                                    {React.createElement(tabs.find(t => t.id === activeTab)?.icon || User, { size: 24 })}
                                </div>
                                <h3 className="text-lg font-semibold text-gray-900 dark:text-gray-100 mb-2">
                                    {tabs.find(t => t.id === activeTab)?.name} Settings
                                </h3>
                                <p className="text-gray-500 text-sm">
                                    We're working hard to bring you more customization options. This section will be available soon.
                                </p>
                            </div>
                        </Card>
                    )}
                </div>
            </div>
        </div>
    );
}
