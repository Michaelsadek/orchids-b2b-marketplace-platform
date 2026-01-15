"use client";

import React from 'react';
import { TrendingUp, Users, Building, DollarSign, PieChart, ArrowUpRight } from 'lucide-react';

const stats = [
    { name: 'Monthly GMV', value: '$1.2M', change: '+12.5%', icon: DollarSign, color: 'text-emerald-400' },
    { name: 'Active Companies', value: '4,231', change: '+8.2%', icon: Building, color: 'text-blue-400' },
    { name: 'Active Users', value: '12,840', change: '+15.1%', icon: Users, color: 'text-purple-400' },
    { name: 'RFQ → Deal Ratio', value: '18.4%', change: '+2.4%', icon: PieChart, color: 'text-orange-400' },
];

export default function InvestorDashboard() {
    return (
        <div className="min-h-screen bg-slate-950 text-white p-8">
            <div className="max-w-7xl mx-auto">
                <div className="flex justify-between items-end mb-12">
                    <div>
                        <h1 className="text-3xl font-bold mb-2">Investor Analytics</h1>
                        <p className="text-slate-400">Real-time growth and revenue metrics</p>
                    </div>
                    <button className="bg-emerald-500 text-slate-950 px-6 py-2 rounded-lg font-bold flex items-center gap-2 hover:bg-emerald-400 transition-colors">
                        Download Report <ArrowUpRight className="w-4 h-4" />
                    </button>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-12">
                    {stats.map((stat) => (
                        <div key={stat.name} className="bg-slate-900/50 border border-slate-800 p-6 rounded-2xl backdrop-blur-sm">
                            <div className="flex justify-between items-start mb-4">
                                <div className={`p-3 rounded-xl bg-slate-800 ${stat.color}`}>
                                    <stat.icon className="w-6 h-6" />
                                </div>
                                <span className="text-emerald-400 text-sm font-bold flex items-center gap-1">
                                    <TrendingUp className="w-4 h-4" /> {stat.change}
                                </span>
                            </div>
                            <h3 className="text-slate-400 text-sm mb-1">{stat.name}</h3>
                            <p className="text-3xl font-bold">{stat.value}</p>
                        </div>
                    ))}
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <div className="lg:col-span-2 bg-slate-900/50 border border-slate-800 rounded-2xl p-8">
                        <h3 className="text-xl font-bold mb-6">GMV Growth (Last 6 Months)</h3>
                        <div className="h-64 w-full bg-slate-800/20 rounded-xl flex items-end justify-between p-4 gap-2">
                            {[40, 60, 45, 80, 75, 95].map((height, i) => (
                                <div
                                    key={i}
                                    className="w-full bg-gradient-to-t from-emerald-600/20 to-emerald-400 rounded-t-lg transition-all hover:opacity-80 cursor-pointer"
                                    style={{ height: `${height}%` }}
                                />
                            ))}
                        </div>
                        <div className="flex justify-between mt-4 text-sm text-slate-500 px-2">
                            <span>Aug</span><span>Sep</span><span>Oct</span><span>Nov</span><span>Dec</span><span>Jan</span>
                        </div>
                    </div>

                    <div className="bg-slate-900/50 border border-slate-800 rounded-2xl p-8">
                        <h3 className="text-xl font-bold mb-6">Revenue Breakdown</h3>
                        <div className="space-y-6">
                            {[
                                { label: 'Commission Fees', value: '45%', color: 'bg-emerald-400' },
                                { label: 'Subscription Plans', value: '35%', color: 'bg-blue-400' },
                                { label: 'Escrow Service', value: '15%', color: 'bg-purple-400' },
                                { label: 'Featured Boosts', value: '5%', color: 'bg-orange-400' },
                            ].map((item) => (
                                <div key={item.label}>
                                    <div className="flex justify-between text-sm mb-2">
                                        <span className="text-slate-400">{item.label}</span>
                                        <span className="font-bold">{item.value}</span>
                                    </div>
                                    <div className="w-full bg-slate-800 h-2 rounded-full overflow-hidden">
                                        <div className={`${item.color} h-full`} style={{ width: item.value }} />
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
