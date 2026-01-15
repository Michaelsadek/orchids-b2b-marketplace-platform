"use client";

import React, { useState } from 'react';
import { Share2, Copy, CheckCircle2, Gift } from 'lucide-react';

export default function ReferralSystem() {
    const [copied, setCopied] = useState(false);
    const referralCode = "ORCHID-B2B-2025-X89";

    const handleCopy = () => {
        navigator.clipboard.writeText(referralCode);
        setCopied(true);
        setTimeout(() => setCopied(false), 2000);
    };

    return (
        <div className="bg-gradient-to-br from-blue-900/40 via-slate-900 to-emerald-900/40 border border-slate-800 rounded-3xl p-8 backdrop-blur-xl relative overflow-hidden">
            <div className="absolute top-0 right-0 p-4 opacity-10">
                <Gift className="w-32 h-32" />
            </div>

            <div className="relative z-10">
                <h2 className="text-3xl font-bold mb-4 bg-gradient-to-r from-blue-400 to-emerald-400 bg-clip-text text-transparent">
                    Grow Your Network, Earn Rewards
                </h2>
                <p className="text-slate-400 max-w-lg mb-8">
                    Invite other businesses to join TradeHub. When they verify their company, you both receive $50 in platform credits and priority listing for 30 days.
                </p>

                <div className="flex flex-col md:flex-row gap-4 items-center mb-10">
                    <div className="w-full md:w-auto bg-slate-950/50 border border-slate-700 px-6 py-4 rounded-2xl flex items-center gap-4 group">
                        <span className="text-xl font-mono font-bold tracking-widest text-emerald-400">{referralCode}</span>
                        <button
                            onClick={handleCopy}
                            className="p-2 hover:bg-slate-800 rounded-lg transition-colors"
                        >
                            {copied ? <CheckCircle2 className="w-5 h-5 text-emerald-400" /> : <Copy className="w-5 h-5 text-slate-500" />}
                        </button>
                    </div>
                    <button className="w-full md:w-auto bg-emerald-500 text-slate-950 px-8 py-4 rounded-2xl font-bold flex items-center justify-center gap-2 hover:bg-emerald-400 transition-all shadow-lg shadow-emerald-500/20">
                        <Share2 className="w-5 h-5" /> Invite Companies
                    </button>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                    {[
                        { label: 'Total Referrals', value: '12' },
                        { label: 'Pending Credits', value: '$100' },
                        { label: 'Earned Rewards', value: '$450' },
                    ].map((stat) => (
                        <div key={stat.label} className="bg-slate-800/20 border border-slate-700/50 p-4 rounded-2xl">
                            <p className="text-xs text-slate-500 uppercase font-bold tracking-wider mb-1">{stat.label}</p>
                            <p className="text-2xl font-bold">{stat.value}</p>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}
