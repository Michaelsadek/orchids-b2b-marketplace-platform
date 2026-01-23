'use client';

import React, { useState, useEffect } from 'react';
import { Button, Card, Input, Badge } from '../ui/UIKit';
import { marketplaceService, UnclaimedCargo } from '@/services/marketplace';
import { Search, MapPin, Package, Clock, DollarSign, Tag, ArrowRight, Filter } from 'lucide-react';
import Image from 'next/image';

export default function UnclaimedCargoMarketplace() {
    const [featured, setFeatured] = useState<UnclaimedCargo[]>([]);
    const [listings, setListings] = useState<UnclaimedCargo[]>([]);
    const [loading, setLoading] = useState(true);
    const [searchQuery, setSearchQuery] = useState('');
    const [activeCategory, setActiveCategory] = useState<string>('ALL');

    useEffect(() => {
        loadData();
    }, []);

    const loadData = async () => {
        setLoading(true);
        try {
            const [featuredData, searchData] = await Promise.all([
                marketplaceService.getFeatured(),
                marketplaceService.search({ size: 12 })
            ]);
            setFeatured(featuredData || []);
            // API returns a Page object, we need content
            setListings(searchData.content || []);
        } catch (error) {
            console.error('Failed to load marketplace data', error);
            // Fallback mock data
            setFeatured(MOCK_CARGO.slice(0, 2));
            setListings(MOCK_CARGO);
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = async () => {
        setLoading(true);
        try {
            const result = await marketplaceService.search({
                query: searchQuery,
                category: activeCategory !== 'ALL' ? activeCategory : undefined
            });
            setListings(result.content || []);
        } catch (error) {
            console.error('Search failed', error);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="space-y-8">
            {/* Hero / Search Section */}
            <div className="bg-white rounded-2xl p-8 border border-gray-100 shadow-sm relative overflow-hidden">
                <div className="absolute top-0 right-0 w-64 h-64 bg-primary-50 rounded-full -mr-32 -mt-32 opacity-50 pointer-events-none"></div>
                <div className="relative z-10 max-w-3xl">
                    <h2 className="text-3xl font-bold text-gray-900 mb-2">Unclaimed Cargo Marketplace</h2>
                    <p className="text-gray-500 mb-6 text-lg">
                        Discover distressed and surplus cargo at up to 70% off.
                        Direct from ports and bonded warehouses.
                    </p>

                    <div className="flex gap-2">
                        <div className="flex-1">
                            <Input
                                placeholder="Search by commodity, port, or HS code..."
                                value={searchQuery}
                                onChange={(e) => setSearchQuery(e.target.value)}
                                icon={<Search className="w-5 h-5 text-gray-400" />}
                            />
                        </div>
                        <Button onClick={handleSearch} disabled={loading}>
                            Search Cargo
                        </Button>
                    </div>

                    <div className="flex gap-2 mt-4 overflow-x-auto pb-2">
                        {['ALL', 'ELECTRONICS', 'TEXTILES', 'RAW_MATERIALS', 'MACHINERY', 'FOOD'].map(cat => (
                            <button
                                key={cat}
                                onClick={() => setActiveCategory(cat)}
                                className={`px-4 py-1.5 rounded-full text-xs font-semibold whitespace-nowrap transition-colors ${activeCategory === cat
                                        ? 'bg-primary-600 text-white'
                                        : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                                    }`}
                            >
                                {cat.replace('_', ' ')}
                            </button>
                        ))}
                    </div>
                </div>
            </div>

            {/* Featured Section */}
            {featured.length > 0 && (
                <section>
                    <div className="flex items-center justify-between mb-4">
                        <h3 className="text-xl font-bold text-gray-900 flex items-center gap-2">
                            <Tag className="w-5 h-5 text-red-500" />
                            Hot Deals
                        </h3>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {featured.map(item => (
                            <FeaturedCard key={item.id} item={item} />
                        ))}
                    </div>
                </section>
            )}

            {/* Main Grid */}
            <section>
                <div className="flex items-center justify-between mb-4">
                    <h3 className="text-xl font-bold text-gray-900">Recent Listings</h3>
                    <div className="flex items-center gap-2 text-sm text-gray-500">
                        <Filter className="w-4 h-4" />
                        <span>Filter</span>
                    </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {listings.map(item => (
                        <ListingCard key={item.id} item={item} />
                    ))}
                </div>

                {listings.length === 0 && !loading && (
                    <div className="text-center py-12 text-gray-500">
                        No listings found matching your criteria.
                    </div>
                )}
            </section>
        </div>
    );
}

function FeaturedCard({ item }: { item: UnclaimedCargo }) {
    return (
        <div className="bg-white rounded-xl border border-gray-200 overflow-hidden hover:shadow-md transition-shadow flex flex-col sm:flex-row h-full">
            <div className="sm:w-2/5 md:w-1/2 relative min-h-[200px] sm:min-h-0 bg-gray-100">
                {item.images && item.images.length > 0 ? (
                    <img
                        src={item.images[0]}
                        alt={item.title}
                        className="w-full h-full object-cover absolute inset-0"
                    />
                ) : (
                    <div className="flex items-center justify-center h-full text-gray-400">
                        <Package className="w-12 h-12" />
                    </div>
                )}
                <div className="absolute top-2 left-2 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded">
                    -{item.discountPercent}%
                </div>
            </div>
            <div className="p-6 flex flex-col justify-between flex-1">
                <div>
                    <div className="flex justify-between items-start mb-2">
                        <Badge variant="warning" size="sm">{item.condition}</Badge>
                        <span className="text-xs text-gray-500 flex items-center gap-1">
                            <Clock className="w-3 h-3" /> {item.daysAtLocation} days at port
                        </span>
                    </div>
                    <h4 className="font-bold text-gray-900 text-lg mb-2 line-clamp-2">{item.title}</h4>
                    <div className="flex items-center gap-2 text-sm text-gray-600 mb-4">
                        <MapPin className="w-4 h-4" />
                        {item.portName}, {item.location}
                    </div>
                </div>

                <div className="flex items-center justify-between mt-4 border-t border-gray-100 pt-4">
                    <div>
                        <p className="text-xs text-gray-500 line-through">{item.currency} {item.originalValue.toLocaleString()}</p>
                        <p className="text-xl font-bold text-primary-600">
                            {item.currency} {item.discountedPrice.toLocaleString()}
                        </p>
                    </div>
                    <Button size="sm">View Details</Button>
                </div>
            </div>
        </div>
    );
}

function ListingCard({ item }: { item: UnclaimedCargo }) {
    return (
        <Card className="flex flex-col h-full hover:border-primary-200 transition-colors group p-0 overflow-hidden border border-gray-200 shadow-sm">
            <div className="h-48 bg-gray-100 relative">
                {item.images && item.images.length > 0 ? (
                    <img
                        src={item.images[0]}
                        alt={item.title}
                        className="w-full h-full object-cover"
                    />
                ) : (
                    <div className="flex items-center justify-center h-full text-gray-400">
                        <Package className="w-10 h-10" />
                    </div>
                )}
                <div className="absolute bottom-0 left-0 right-0 bg-gradient-to-t from-black/60 to-transparent p-4">
                    <p className="text-white font-medium truncate">{item.title}</p>
                </div>
                <div className="absolute top-2 right-2 flex gap-1">
                    <span className="bg-white/90 text-gray-900 text-xs font-bold px-2 py-1 rounded shadow-sm">
                        {item.quantity} {item.quantityUnit}
                    </span>
                </div>
            </div>
            <div className="p-5 flex flex-col flex-1">
                <div className="flex justify-between items-start mb-3">
                    <div className="flex items-center gap-1 text-xs text-gray-500">
                        <MapPin className="w-3 h-3" />
                        <span className="truncate max-w-[120px]">{item.portName}</span>
                    </div>
                    <Badge variant={item.isNegotiable ? 'success' : 'default'} size="sm">
                        {item.isNegotiable ? 'Negotiable' : 'Fixed'}
                    </Badge>
                </div>

                <p className="text-sm text-gray-600 line-clamp-2 mb-4 flex-1">
                    {item.description}
                </p>

                <div className="flex items-center justify-between mt-auto">
                    <div>
                        <span className="text-lg font-bold text-gray-900">{item.currency} {item.discountedPrice.toLocaleString()}</span>
                        {item.discountPercent > 0 && (
                            <span className="text-xs text-red-500 font-medium ml-2">
                                Save {item.discountPercent}%
                            </span>
                        )}
                    </div>
                    <button className="text-primary-600 hover:text-primary-700 p-2 rounded-full hover:bg-primary-50 transition-colors">
                        <ArrowRight className="w-5 h-5" />
                    </button>
                </div>
            </div>
        </Card>
    );
}

const MOCK_CARGO: UnclaimedCargo[] = [
    {
        id: 1,
        title: "20ft Container of Cotton Textiles",
        description: "High quality cotton fabrics, varying colors. Abandoned due to consignee bankruptcy. All documents available.",
        category: "TEXTILES",
        commodityCode: "5208",
        condition: "NEW",
        conditionNotes: "Sealed container, inspection verified good condition.",
        images: ["/placeholder_textile.jpg"],
        originalValue: 45000,
        discountedPrice: 28000,
        discountPercent: 38,
        currency: "USD",
        isNegotiable: true,
        weight: 18000,
        weightUnit: "KG",
        volume: 33,
        volumeUnit: "CBM",
        quantity: 1,
        quantityUnit: "CONTAINER",
        location: "Port of Long Beach, USA",
        portName: "Long Beach",
        warehouseName: "Bonded Warehouse A",
        daysAtLocation: 45,
        demurragePerDay: 150,
        availableUntil: "2026-03-01",
        status: "AVAILABLE",
        viewCount: 124,
        inquiryCount: 5,
        createdAt: "2026-01-10",
        updatedAt: "2026-01-15"
    },
    {
        id: 2,
        title: "Industrial Generator Sets (3 Units)",
        description: "Diesel generators, 500kVA. Minor packaging damage, units untested but visually intact.",
        category: "MACHINERY",
        commodityCode: "8502",
        condition: "LIKE_NEW",
        conditionNotes: "Crating damaged, equipment appears fine.",
        images: [],
        originalValue: 120000,
        discountedPrice: 75000,
        discountPercent: 37.5,
        currency: "USD",
        isNegotiable: true,
        weight: 4500,
        weightUnit: "KG",
        volume: 12,
        volumeUnit: "CBM",
        quantity: 3,
        quantityUnit: "UNITS",
        location: "Rotterdam, Netherlands",
        portName: "Rotterdam",
        warehouseName: "Logistics Hub C",
        daysAtLocation: 60,
        demurragePerDay: 200,
        availableUntil: "2026-02-28",
        status: "AVAILABLE",
        viewCount: 89,
        inquiryCount: 2,
        createdAt: "2026-01-05",
        updatedAt: "2026-01-05"
    },
    {
        id: 3,
        title: "Consumer Electronics - Bluetooth Speakers",
        description: "5000 units of portable speakers. Brand cancelled order. Retail ready packaging.",
        category: "ELECTRONICS",
        commodityCode: "8518",
        condition: "NEW",
        conditionNotes: "Perfect condition.",
        images: [],
        originalValue: 50000,
        discountedPrice: 20000,
        discountPercent: 60,
        currency: "USD",
        isNegotiable: false,
        weight: 2500,
        weightUnit: "KG",
        volume: 15,
        volumeUnit: "CBM",
        quantity: 5000,
        quantityUnit: "UNITS",
        location: "Jebel Ali, UAE",
        portName: "Jebel Ali",
        warehouseName: "Free Zone Warehouse",
        daysAtLocation: 90,
        demurragePerDay: 100,
        availableUntil: "2026-02-15",
        status: "AVAILABLE",
        viewCount: 210,
        inquiryCount: 12,
        createdAt: "2025-12-20",
        updatedAt: "2026-01-18"
    }
];
