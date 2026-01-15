"use client";

import React, { useState } from 'react';
import { ShieldCheck, AlertCircle, Clock, Zap, Settings, ShieldAlert } from 'lucide-react';

export default function OperationalDashboard() {
    const [flags, setFlags] = useState({
        maintenance_mode: false,
        referral_system: true,
        promo_codes: true,
        onboarding_incentives: true
    });

    const toggleFlag = (key: keyof typeof flags) => {
        setFlags(prev => ({ ...prev, [key]: !prev[key] }));
    };

    return (
        <div className="min-h-screen bg-slate-950 text-white p-8">
            <div className="max-w-7xl mx-auto">
                <header className="mb-12">
                    <h1 className="text-3xl font-bold mb-2">Operational Readiness</h1>
                    <p className="text-slate-400">System health, SLA tracking, and feature controls</p>
                </header>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                    {/* Main Controls */}
                    <div className="lg:col-span-2 space-y-8">
                        <section className="bg-slate-900/50 border border-slate-800 rounded-2xl p-6">
                            <h3 className="text-xl font-bold mb-6 flex items-center gap-2">
                                <ShieldCheck className="text-emerald-400" /> Active Service Level Agreements (SLA)
                            </h3>
                            <div className="space-y-4">
                                {[
                                    { label: 'KYC/KYB Verification', target: '24h', current: '18.5h', status: 'ON_TARGET' },
                                    { label: 'Dispute Resolution', target: '72h', current: '94h', status: 'DANGER' },
                                    { label: 'Support Reponse', target: '4h', current: '2.1h', status: 'ON_TARGET' },
                                ].map((sla) => (
                                    <div key={sla.label} className="flex items-center justify-between p-4 bg-slate-800/30 rounded-xl">
                                        <div>
                                            <h4 className="font-medium">{sla.label}</h4>
                                            <p className="text-sm text-slate-500">Target: {sla.target}</p>
                                        </div>
                                        <div className="text-right">
                                            <p className={`font-bold ${sla.status === 'DANGER' ? 'text-red-400' : 'text-emerald-400'}`}>
                                                {sla.current}
                                            </p>
                                            <span className="text-[10px] bg-slate-800 px-2 py-0.5 rounded uppercase tracking-wider">
                                                {sla.status}
                                            </span>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </section>

                        <section className="bg-slate-900/50 border border-slate-800 rounded-2xl p-6">
                            <h3 className="text-xl font-bold mb-6 flex items-center gap-2">
                                <AlertCircle className="text-blue-400" /> Administrative Workload
                            </h3>
                            <div className="grid grid-cols-3 gap-4">
                                <div className="bg-slate-800/20 p-4 rounded-xl text-center border border-slate-800">
                                    <p className="text-slate-400 text-xs mb-1 uppercase">Pending KYC</p>
                                    <p className="text-2xl font-bold">14</p>
                                </div>
                                <div className="bg-slate-800/20 p-4 rounded-xl text-center border border-slate-800">
                                    <p className="text-slate-400 text-xs mb-1 uppercase">Active Disputes</p>
                                    <p className="text-2xl font-bold">3</p>
                                </div>
                                <div className="bg-slate-800/20 p-4 rounded-xl text-center border border-slate-800">
                                    <p className="text-slate-400 text-xs mb-1 uppercase">Withdrawal Requests</p>
                                    <p className="text-2xl font-bold">8</p>
                                </div>
                            </div>
                        </section>
                    </div>

                    {/* Feature Flags & Controls */}
                    <aside className="space-y-6">
                        <div className="bg-slate-900/50 border border-slate-800 rounded-2xl p-6">
                            <h3 className="text-xl font-bold mb-6 flex items-center gap-2">
                                <Zap className="text-yellow-400" /> Feature Flags
                            </h3>
                            <div className="space-y-4">
                                {Object.entries(flags).map(([key, enabled]) => (
                                    <div key={key} className="flex items-center justify-between p-3 bg-slate-800/20 rounded-lg">
                                        <span className="text-sm font-medium capitalize prose-slate">{key.replace(/_/g, ' ')}</span>
                                        <button
                                            onClick={() => toggleFlag(key as keyof typeof flags)}
                                            className={`relative w-12 h-6 rounded-full transition-colors ${enabled ? 'bg-emerald-500' : 'bg-slate-700'}`}
                                        >
                                            <div className={`absolute top-1 w-4 h-4 bg-white rounded-full transition-all ${enabled ? 'right-1' : 'left-1'}`} />
                                        </button>
                                    </div>
                                ))}
                            </div>
                        </div>

                        <div className="bg-red-950/20 border border-red-500/20 rounded-2xl p-6">
                            <h3 className="text-xl font-bold mb-4 text-red-400 flex items-center gap-2">
                                <ShieldAlert className="w-5 h-5" /> Danger Zone
                            </h3>
                            <button className="w-full py-3 bg-red-500 hover:bg-red-600 text-white rounded-xl font-bold transition-all mb-3">
                                Enable Maintenance Mode
                            </button>
                            <button className="w-full py-3 border border-red-500/50 text-red-500 hover:bg-red-500/10 rounded-xl font-bold transition-all">
                                Manual System Lockdown
                            </button>
                        </div>
                    </aside>
                </div>
            </div>
        </div>
    );
}
