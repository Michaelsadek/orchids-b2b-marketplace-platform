'use client';

import React, { useState, useEffect } from 'react';
import { Card, Button, Badge, ProgressSteps } from '@/components/ui/UIKit';
import {
    Check,
    X,
    Crown,
    Zap,
    ShieldCheck,
    CreditCard,
    AlertCircle,
    Clock,
    RefreshCw
} from 'lucide-react';
import { subscriptionService, SubscriptionPlan, CompanySubscription } from '@/services/subscription';
import { toast } from 'react-hot-toast';

export const SubscriptionManagement: React.FC = () => {
    const [plans, setPlans] = useState<SubscriptionPlan[]>([]);
    const [currentSub, setCurrentSub] = useState<CompanySubscription | null>(null);
    const [loading, setLoading] = useState(true);
    const [subscribing, setSubscribing] = useState<string | null>(null);

    useEffect(() => {
        fetchSubscriptionData();
    }, []);

    const fetchSubscriptionData = async () => {
        try {
            setLoading(true);
            const [plansData, currentSubData] = await Promise.all([
                subscriptionService.getPlans(),
                subscriptionService.getCurrentSubscription()
            ]);

            setPlans(Array.isArray(plansData) ? plansData : []);
            if (currentSubData?.success) {
                setCurrentSub(currentSubData.data);
            }
        } catch (error) {
            console.error('Error fetching subscription data:', error);
            toast.error('Failed to load subscription information');
        } finally {
            setLoading(false);
        }
    };

    const handleSubscribe = async (planName: string) => {
        try {
            setSubscribing(planName);
            const response = await subscriptionService.subscribe(planName);
            if (response?.success) {
                toast.success(`Successfully subscribed to ${planName}!`);
                setCurrentSub(response.data);
            } else {
                toast.error(response?.message || 'Subscription failed');
            }
        } catch (error) {
            console.error('Subscription error:', error);
            toast.error('An unexpected error occurred during subscription');
        } finally {
            setSubscribing(null);
        }
    };

    const parseFeatures = (featuresJson: string): string[] => {
        try {
            return JSON.parse(featuresJson);
        } catch (e) {
            return [];
        }
    };

    if (loading) {
        return (
            <div className="flex items-center justify-center p-12">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
            </div>
        );
    }

    return (
        <div className="space-y-8">
            {/* Current Subscription Header */}
            {currentSub ? (
                <Card className="bg-gradient-to-r from-primary-900 to-primary-800 text-white border-none overflow-hidden relative">
                    <div className="absolute top-[-20px] right-[-20px] opacity-10">
                        <Crown size={200} />
                    </div>
                    <div className="p-6 relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
                        <div>
                            <div className="flex items-center gap-2 mb-2">
                                <Badge className="bg-primary-500 hover:bg-primary-500 text-white border-none">
                                    Active {currentSub.planName} Plan
                                </Badge>
                                {currentSub.status === 'ACTIVE' && (
                                    <Badge className="bg-green-500/20 text-green-300 border-green-500/30">
                                        <RefreshCw size={12} className="mr-1" /> Auto-renews
                                    </Badge>
                                )}
                            </div>
                            <h2 className="text-3xl font-bold mb-1">Your Enterprise Access</h2>
                            <p className="text-primary-100 flex items-center gap-2">
                                <Clock size={16} />
                                Renewing on {new Date(currentSub.endDate).toLocaleDateString()}
                            </p>
                        </div>

                        <div className="flex gap-3">
                            <Button variant="outline" className="text-white border-white/20 hover:bg-white/10">
                                Manage Billing
                            </Button>
                            <Button className="bg-white text-primary-900 hover:bg-primary-50">
                                Upgrade Plan
                            </Button>
                        </div>
                    </div>
                </Card>
            ) : (
                <Card className="p-6 bg-amber-50 dark:bg-amber-900/10 border-amber-200 dark:border-amber-900/30">
                    <div className="flex items-center gap-4">
                        <div className="p-3 bg-amber-100 dark:bg-amber-900/30 rounded-full text-amber-600 dark:text-amber-400">
                            <AlertCircle size={24} />
                        </div>
                        <div>
                            <h3 className="text-lg font-semibold text-amber-900 dark:text-amber-100">No Active Subscription</h3>
                            <p className="text-amber-700 dark:text-amber-300">Choose a plan below to unlock full marketplace features and start trading.</p>
                        </div>
                    </div>
                </Card>
            )}

            {/* Plans Comparison */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
                {plans.map((plan) => {
                    const isCurrent = currentSub?.planName === plan.name;
                    const features = parseFeatures(plan.featuresJson);

                    return (
                        <Card key={plan.id} className={`flex flex-col h-full relative ${isCurrent ? 'ring-2 ring-primary-500 border-primary-500' : ''}`}>
                            {isCurrent && (
                                <div className="absolute top-0 left-1/2 transform -translate-x-1/2 -translate-y-1/2 px-4 py-1 bg-primary-500 text-white text-xs font-bold rounded-full">
                                    CURRENT PLAN
                                </div>
                            )}

                            <div className="p-6 border-b border-gray-100 dark:border-gray-800">
                                <h3 className="text-xl font-bold mb-1 uppercase tracking-wider">{plan.name}</h3>
                                <div className="mt-4 flex items-baseline">
                                    <span className="text-4xl font-extrabold tracking-tight">${plan.monthlyPrice}</span>
                                    <span className="ml-1 text-xl font-semibold text-gray-500">/mo</span>
                                </div>
                                <p className="mt-2 text-sm text-gray-500 font-medium">
                                    {plan.yearlyPrice ? `or $${plan.yearlyPrice}/year` : 'Standard rates apply'}
                                </p>
                            </div>

                            <div className="p-6 flex-grow space-y-4">
                                <div className="text-sm font-semibold text-gray-400 uppercase tracking-widest">Included Features</div>
                                <ul className="space-y-3">
                                    <li className="flex items-start gap-2">
                                        <Check size={18} className="text-green-500 flex-shrink-0 mt-0.5" />
                                        <span className="text-gray-700 dark:text-gray-300">
                                            <strong>{plan.rfqLimit}</strong> RFQs per month
                                        </span>
                                    </li>
                                    <li className="flex items-start gap-2">
                                        <Check size={18} className="text-green-500 flex-shrink-0 mt-0.5" />
                                        <span className="text-gray-700 dark:text-gray-300">
                                            Up to <strong>{plan.productLimit}</strong> products
                                        </span>
                                    </li>
                                    <li className="flex items-start gap-2">
                                        <Check size={18} className="text-green-500 flex-shrink-0 mt-0.5" />
                                        <span className="text-gray-700 dark:text-gray-300">
                                            <strong>{(plan.commissionRate * 100).toFixed(1)}%</strong> Transaction fee
                                        </span>
                                    </li>
                                    {features.map((feature, idx) => (
                                        <li key={idx} className="flex items-start gap-2">
                                            <Check size={18} className="text-green-500 flex-shrink-0 mt-0.5" />
                                            <span className="text-gray-700 dark:text-gray-300">{feature}</span>
                                        </li>
                                    ))}
                                </ul>
                            </div>

                            <div className="p-6 bg-gray-50 dark:bg-gray-800/50 mt-auto rounded-b-xl">
                                <Button
                                    className="w-full"
                                    variant={isCurrent ? 'outline' : 'primary'}
                                    disabled={isCurrent || subscribing !== null}
                                    onClick={() => handleSubscribe(plan.name)}
                                >
                                    {subscribing === plan.name ? 'Processing...' : isCurrent ? 'Active' : `Subscribe to ${plan.name}`}
                                </Button>
                            </div>
                        </Card>
                    );
                })}
            </div>

            {/* Usage Analytics Placeholder */}
            <h3 className="text-xl font-bold pt-4">Usage Analytics</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <Card className="p-6">
                    <div className="flex justify-between items-center mb-4">
                        <h4 className="font-semibold text-gray-500">RFQ Monthly Limit</h4>
                        <span className="text-sm font-bold">{currentSub ? '12 / ' + plans.find(p => p.name === currentSub.planName)?.rfqLimit : '0 / 0'}</span>
                    </div>
                    <div className="w-full bg-gray-200 dark:bg-gray-700 rounded-full h-2">
                        <div className="bg-primary-500 h-2 rounded-full" style={{ width: '40%' }}></div>
                    </div>
                </Card>
                <Card className="p-6">
                    <div className="flex justify-between items-center mb-4">
                        <h4 className="font-semibold text-gray-500">Product Listings</h4>
                        <span className="text-sm font-bold">{currentSub ? '45 / ' + plans.find(p => p.name === currentSub.planName)?.productLimit : '0 / 0'}</span>
                    </div>
                    <div className="w-full bg-gray-200 dark:bg-gray-700 rounded-full h-2">
                        <div className="bg-blue-500 h-2 rounded-full" style={{ width: '15%' }}></div>
                    </div>
                </Card>
            </div>
        </div>
    );
};

export default SubscriptionManagement;
