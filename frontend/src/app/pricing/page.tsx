"use client";

import React from 'react';
import { Check } from 'lucide-react';

const plans = [
    {
        name: 'Free',
        price: '$0',
        description: 'Perfect for exploring the marketplace',
        features: ['5 RFQs per month', '10 Product listings', '5% Commission rate', 'Community support'],
        cta: 'Get Started',
        premium: false
    },
    {
        name: 'Pro',
        price: '$99',
        description: 'Designed for serious traders',
        features: ['50 RFQs per month', '100 Product listings', '3% Commission rate', 'Priority support', 'Verified badge'],
        cta: 'Upgrade to Pro',
        premium: true
    },
    {
        name: 'Enterprise',
        price: '$499',
        description: 'Full power for global operations',
        features: ['Unlimited RFQs', 'Unlimited listings', '2% Commission rate', 'Dedicated manager', 'API access'],
        cta: 'Contact Sales',
        premium: false
    }
];

export default function PricingPage() {
    return (
        <div className="min-h-screen bg-slate-950 text-white py-20 px-4">
            <div className="max-w-7xl mx-auto text-center mb-16">
                <h1 className="text-4xl md:text-6xl font-extrabold mb-6 bg-gradient-to-r from-blue-400 to-emerald-400 bg-clip-text text-transparent">
                    Simple, Transparent Pricing
                </h1>
                <p className="text-xl text-slate-400 max-w-2xl mx-auto">
                    Choose the plan that fits your business needs. Scale as you grow with TradeHub.
                </p>
            </div>

            <div className="grid md:grid-cols-3 gap-8 max-w-6xl mx-auto">
                {plans.map((plan) => (
                    <div
                        key={plan.name}
                        className={`relative p-8 rounded-3xl border ${plan.premium
                                ? 'bg-gradient-to-b from-blue-600/20 to-emerald-600/20 border-emerald-500/50 scale-105 shadow-2xl shadow-emerald-500/20'
                                : 'bg-slate-900/50 border-slate-800'
                            } backdrop-blur-xl transition-all hover:translate-y-[-8px]`}
                    >
                        {plan.premium && (
                            <span className="absolute -top-4 left-1/2 -translate-x-1/2 bg-emerald-500 text-slate-950 px-4 py-1 rounded-full text-sm font-bold">
                                MOST POPULAR
                            </span>
                        )}
                        <h3 className="text-2xl font-bold mb-2">{plan.name}</h3>
                        <div className="flex items-baseline gap-1 mb-4">
                            <span className="text-4xl font-extrabold">{plan.price}</span>
                            <span className="text-slate-400">/month</span>
                        </div>
                        <p className="text-slate-400 mb-8">{plan.description}</p>

                        <ul className="space-y-4 mb-10 text-left">
                            {plan.features.map((feature) => (
                                <li key={feature} className="flex items-center gap-3">
                                    <div className="bg-emerald-500/10 p-1 rounded-full">
                                        <Check className="w-4 h-4 text-emerald-500" />
                                    </div>
                                    <span>{feature}</span>
                                </li>
                            ))}
                        </ul>

                        <button className={`w-full py-4 rounded-xl font-bold transition-all ${plan.premium
                                ? 'bg-emerald-500 text-slate-950 hover:bg-emerald-400'
                                : 'bg-slate-800 text-white hover:bg-slate-700'
                            }`}>
                            {plan.cta}
                        </button>
                    </div>
                ))}
            </div>
        </div>
    );
}
