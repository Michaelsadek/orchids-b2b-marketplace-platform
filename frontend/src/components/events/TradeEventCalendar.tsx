'use client';

import React, { useState, useEffect } from 'react';
import { Button, Card, Input, Badge } from '../ui/UIKit';
import { eventService, TradeEvent } from '@/services/events';
import { Calendar, MapPin, Users, Globe, Search, Filter, Star, ExternalLink, Video } from 'lucide-react';
import Image from 'next/image';

export default function TradeEventCalendar() {
    const [featured, setFeatured] = useState<TradeEvent[]>([]);
    const [events, setEvents] = useState<TradeEvent[]>([]);
    const [loading, setLoading] = useState(true);
    const [searchQuery, setSearchQuery] = useState('');
    const [activeIndustry, setActiveIndustry] = useState<string>('ALL');

    useEffect(() => {
        loadData();
    }, []);

    const loadData = async () => {
        setLoading(true);
        try {
            const [featuredData, searchData] = await Promise.all([
                eventService.getFeatured(),
                eventService.search({ size: 10 })
            ]);
            setFeatured(featuredData || []);
            setEvents(searchData.content || []);
        } catch (error) {
            console.error('Failed to load events', error);
            // Fallback mock data
            setFeatured(MOCK_EVENTS.filter(e => e.isFeatured));
            setEvents(MOCK_EVENTS);
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = async () => {
        setLoading(true);
        try {
            const result = await eventService.search({
                query: searchQuery,
                industry: activeIndustry !== 'ALL' ? activeIndustry : undefined
            });
            setEvents(result.content || []);
        } catch (error) {
            console.error('Search failed', error);
        } finally {
            setLoading(false);
        }
    };

    const handleRegister = async (id: number) => {
        try {
            await eventService.register(id);
            // Update local state to reflect registration
            setEvents(events.map(e => e.id === id ? { ...e, hasRegistered: true } : e));
            setFeatured(featured.map(e => e.id === id ? { ...e, hasRegistered: true } : e));
        } catch (error) {
            console.error("Failed to register", error);
        }
    };

    return (
        <div className="space-y-8">
            {/* Header / Search */}
            <div className="flex flex-col md:flex-row gap-6 justify-between items-start md:items-center">
                <div>
                    <h2 className="text-xl font-bold text-gray-900">Upcoming Trade Events</h2>
                    <p className="text-gray-500 text-sm">Connect with industry leaders at these global expos and conferences.</p>
                </div>

                <div className="flex gap-2 w-full md:w-auto">
                    <Input
                        placeholder="Search events..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                        icon={<Search className="w-4 h-4 text-gray-400" />}
                        className="w-full md:w-64"
                    />
                    <Button onClick={handleSearch} disabled={loading}>
                        Search
                    </Button>
                </div>
            </div>

            {/* Categories */}
            <div className="flex gap-2 overflow-x-auto pb-2">
                {['ALL', 'AUTOMOTIVE', 'TEXTILES', 'ELECTRONICS', 'AGRICULTURE', 'LOGISTICS'].map(ind => (
                    <button
                        key={ind}
                        onClick={() => setActiveIndustry(ind)}
                        className={`px-4 py-1.5 rounded-full text-xs font-semibold whitespace-nowrap transition-colors ${activeIndustry === ind
                                ? 'bg-indigo-600 text-white'
                                : 'bg-white border border-gray-200 text-gray-600 hover:bg-gray-50'
                            }`}
                    >
                        {ind.replace('_', ' ')}
                    </button>
                ))}
            </div>

            {/* Featured Events */}
            {featured.length > 0 && (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                    {featured.map(event => (
                        <FeaturedEventCard key={event.id} event={event} onRegister={() => handleRegister(event.id)} />
                    ))}
                </div>
            )}

            {/* Event List */}
            <div className="space-y-4">
                <h3 className="font-semibold text-gray-900 flex items-center gap-2">
                    <Calendar className="w-5 h-5 text-gray-500" />
                    Calendar
                </h3>

                {events.map(event => (
                    <EventRow key={event.id} event={event} onRegister={() => handleRegister(event.id)} />
                ))}

                {events.length === 0 && !loading && (
                    <div className="text-center py-12 text-gray-500 bg-gray-50 rounded-xl border border-dashed border-gray-200">
                        No events found matching your criteria.
                    </div>
                )}
            </div>
        </div>
    );
}

function FeaturedEventCard({ event, onRegister }: { event: TradeEvent, onRegister: () => void }) {
    return (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden shadow-md flex flex-col h-full relative group">
            <div className="h-48 bg-gradient-to-r from-indigo-900 to-purple-800 relative">
                {event.bannerUrl && (
                    <img src={event.bannerUrl} alt={event.title} className="w-full h-full object-cover opacity-50 mix-blend-overlay" />
                )}
                <div className="absolute top-4 left-4">
                    <Badge variant="new">Featured</Badge>
                </div>
                {event.isPartnerEvent && (
                    <div className="absolute top-4 right-4">
                        <Badge variant="verified">Official Partner</Badge>
                    </div>
                )}
                <div className="absolute bottom-4 left-4 text-white">
                    <h3 className="text-xl font-bold">{event.title}</h3>
                    <p className="text-indigo-100 text-sm flex items-center gap-2 mt-1">
                        <MapPin className="w-3 h-3" /> {event.city}, {event.country}
                    </p>
                </div>
            </div>

            <div className="p-6 flex flex-col flex-1">
                <div className="flex gap-4 mb-4 text-sm text-gray-600">
                    <div className="flex items-center gap-1">
                        <Calendar className="w-4 h-4 text-indigo-500" />
                        <span>{new Date(event.startDate).toLocaleDateString()}</span>
                    </div>
                    <div className="flex items-center gap-1">
                        <Users className="w-4 h-4 text-indigo-500" />
                        <span>{event.attendeeCount}+ Attendees</span>
                    </div>
                </div>

                <p className="text-gray-600 text-sm mb-6 flex-1 line-clamp-3">
                    {event.description}
                </p>

                <div className="flex items-center justify-between mt-auto pt-4 border-t border-gray-100">
                    <div className="text-xs text-gray-500">
                        Organized by <span className="font-semibold text-gray-700">{event.organizerName}</span>
                    </div>
                    <Button onClick={onRegister} disabled={event.hasRegistered} variant={event.hasRegistered ? 'secondary' : 'primary'}>
                        {event.hasRegistered ? 'Registered' : 'Register Now'}
                    </Button>
                </div>
            </div>
        </div>
    );
}

function EventRow({ event, onRegister }: { event: TradeEvent, onRegister: () => void }) {
    const isPast = new Date(event.endDate) < new Date();

    return (
        <Card className="hover:border-indigo-200 transition-colors p-4 md:p-6 opacity-90 hover:opacity-100">
            <div className="flex flex-col md:flex-row gap-6 items-start md:items-center">
                {/* Date Box */}
                <div className="flex-shrink-0 w-16 h-16 bg-indigo-50 rounded-lg flex flex-col items-center justify-center text-indigo-700 border border-indigo-100">
                    <span className="text-xs font-bold uppercase">{new Date(event.startDate).toLocaleString('default', { month: 'short' })}</span>
                    <span className="text-2xl font-bold">{new Date(event.startDate).getDate()}</span>
                </div>

                {/* Content */}
                <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 mb-1">
                        <h4 className={`font-bold text-lg ${isPast ? 'text-gray-500' : 'text-gray-900'}`}>{event.title}</h4>
                        {event.isVirtual && <Badge variant="pending" size="sm" icon={<Video className="w-3 h-3" />}>Virtual</Badge>}
                    </div>

                    <div className="flex flex-wrap gap-x-4 gap-y-1 text-sm text-gray-500 mb-2">
                        <div className="flex items-center gap-1">
                            <MapPin className="w-3 h-3" />
                            {event.city}, {event.country}
                        </div>
                        <div className="flex items-center gap-1">
                            <Tag className="w-3 h-3" />
                            {event.category} • {event.industry}
                        </div>
                    </div>

                    <p className="text-sm text-gray-600 line-clamp-1">{event.description}</p>
                </div>

                {/* Action */}
                <div className="flex-shrink-0 w-full md:w-auto mt-4 md:mt-0">
                    {isPast ? (
                        <Button variant="secondary" size="sm" disabled>Event Ended</Button>
                    ) : (
                        <div className="flex gap-2">
                            <a href={event.websiteUrl} target="_blank" rel="noreferrer" className="flex items-center justify-center w-9 h-9 rounded-lg border border-gray-200 text-gray-500 hover:bg-gray-50 hover:text-gray-700 transition-colors">
                                <ExternalLink className="w-4 h-4" />
                            </a>
                            <Button onClick={onRegister} size="sm" disabled={event.hasRegistered} variant={event.hasRegistered ? 'secondary' : 'primary'}>
                                {event.hasRegistered ? 'Registered' : 'Details & RSVP'}
                            </Button>
                        </div>
                    )}
                </div>
            </div>
        </Card>
    );
}

// Icon helper
function Tag({ className }: { className?: string }) {
    return (
        <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z" />
        </svg>
    )
}

const MOCK_EVENTS: TradeEvent[] = [
    {
        id: 1,
        title: "Global Supply Chain Expo 2026",
        description: "The world's leading event for supply chain management and logistics innovation. Meet top carriers and tech providers.",
        category: "EXPO",
        industry: "LOGISTICS",
        venueName: "Excel London",
        city: "London",
        country: "UK",
        isVirtual: false,
        virtualLink: "",
        startDate: "2026-03-15",
        endDate: "2026-03-18",
        timezone: "GMT",
        organizerName: "Trade Events Ltd",
        websiteUrl: "https://example.com",
        logoUrl: "",
        bannerUrl: "",
        attendeeCount: 15000,
        exhibitorCount: 500,
        isFeatured: true,
        isPartnerEvent: true
    },
    {
        id: 2,
        title: "TechTextil North America",
        description: "Premier trade show for technical textiles and nonwovens. Discover the latest materials and manufacturing tech.",
        category: "CONFERENCE",
        industry: "TEXTILES",
        venueName: "Georgia World Congress Center",
        city: "Atlanta",
        country: "USA",
        isVirtual: false,
        virtualLink: "",
        startDate: "2026-04-10",
        endDate: "2026-04-12",
        timezone: "EST",
        organizerName: "Messe Frankfurt",
        websiteUrl: "https://example.com",
        logoUrl: "",
        bannerUrl: "",
        attendeeCount: 8000,
        exhibitorCount: 350,
        isFeatured: true,
        isPartnerEvent: false
    },
    {
        id: 3,
        title: "Future of Automotive Manufacturing",
        description: "Virtual summit discussing EV production lines and automation.",
        category: "SEMINAR",
        industry: "AUTOMOTIVE",
        venueName: "Online",
        city: "Virtual",
        country: "Global",
        isVirtual: true,
        virtualLink: "https://zoom.us/...",
        startDate: "2026-02-28",
        endDate: "2026-02-28",
        timezone: "GMT",
        organizerName: "AutoTech Daily",
        websiteUrl: "https://example.com",
        logoUrl: "",
        bannerUrl: "",
        attendeeCount: 2500,
        exhibitorCount: 0,
        isFeatured: false,
        isPartnerEvent: false
    }
];
