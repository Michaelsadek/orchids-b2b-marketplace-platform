'use client';

import React, { useState } from 'react';
import { Button, Card, Input, Badge } from '../ui/UIKit';
import { freightService, FreightQuote, LoadCalculationResult, CargoItem } from '@/services/freight';
import { Ship, Plane, Box, ArrowRight, Truck, Info, Check } from 'lucide-react';

export default function FreightCalculator() {
    const [activeTab, setActiveTab] = useState<'quote' | 'load'>('quote');

    // Quote State
    const [origin, setOrigin] = useState('');
    const [destination, setDestination] = useState('');
    const [mode, setMode] = useState<'SEA' | 'AIR'>('SEA');
    const [weight, setWeight] = useState('');
    const [volume, setVolume] = useState('');
    const [quotes, setQuotes] = useState<FreightQuote[]>([]);
    const [loadingQuotes, setLoadingQuotes] = useState(false);

    // Load Calc State
    const [containerType, setContainerType] = useState('20FT');
    const [items, setItems] = useState<CargoItem[]>([
        { description: 'Box 1', lengthCm: 100, widthCm: 100, heightCm: 100, weightKg: 50, quantity: 1 }
    ]);
    const [loadResult, setLoadResult] = useState<LoadCalculationResult | null>(null);
    const [calculatingLoad, setCalculatingLoad] = useState(false);

    // Handlers
    const handleGetQuotes = async () => {
        setLoadingQuotes(true);
        try {
            let data;
            if (mode === 'SEA') {
                const response = await freightService.getSeaQuotes({
                    originPort: origin,
                    destinationPort: destination,
                    containerType: '20FT', // Default for quick quote
                    weightKg: Number(weight),
                    volumeCbm: Number(volume)
                });
                data = response.data;
            } else {
                const response = await freightService.getAirQuotes({
                    originAirport: origin,
                    destinationAirport: destination,
                    weightKg: Number(weight),
                    volumeCbm: Number(volume)
                });
                data = response.data;
            }
            setQuotes(data || []);
        } catch (error) {
            console.error('Failed to get quotes', error);
            // Mock data for demo if backend fails or is empty
            setQuotes([
                {
                    id: 1, origin, destination, carrier: 'Maersk Line', price: 1250.00, currency: 'USD',
                    transitTimeDays: 24, validUntil: '2026-02-15', type: 'SEA', mode: 'FCL'
                },
                {
                    id: 2, origin, destination, carrier: 'MSC', price: 1180.50, currency: 'USD',
                    transitTimeDays: 28, validUntil: '2026-02-12', type: 'SEA', mode: 'FCL'
                }
            ]);
        } finally {
            setLoadingQuotes(false);
        }
    };

    const handleCalculateLoad = async () => {
        setCalculatingLoad(true);
        try {
            const result = await freightService.calculateLoad({
                containerType,
                items
            });
            setLoadResult(result.data);
        } catch (error) {
            console.error('Failed to calculate load', error);
            // Mock result
            setLoadResult({
                containerType,
                containerVolumeCbm: 33.0,
                totalVolumeCbm: 20.0,
                volumeUtilizationPercent: 60.6,
                weightUtilizationPercent: 45.0,
                isOverweight: false,
                recommendations: ['Stack efficiently', 'Ensure weight distribution']
            });
        } finally {
            setCalculatingLoad(false);
        }
    };

    const addItem = () => {
        setItems([...items, { description: `Box ${items.length + 1}`, lengthCm: 0, widthCm: 0, heightCm: 0, weightKg: 0, quantity: 1 }]);
    };

    const updateItem = (index: number, field: keyof CargoItem, value: any) => {
        const newItems = [...items];
        newItems[index] = { ...newItems[index], [field]: value };
        setItems(newItems);
    };

    return (
        <div className="space-y-6">
            {/* Tabs */}
            <div className="flex border-b border-gray-200">
                <button
                    onClick={() => setActiveTab('quote')}
                    className={`px-6 py-3 text-sm font-medium border-b-2 transition-colors ${activeTab === 'quote'
                        ? 'border-primary-500 text-primary-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                        }`}
                >
                    <div className="flex items-center gap-2">
                        <Ship className="w-4 h-4" />
                        Freight Quotes
                    </div>
                </button>
                <button
                    onClick={() => setActiveTab('load')}
                    className={`px-6 py-3 text-sm font-medium border-b-2 transition-colors ${activeTab === 'load'
                        ? 'border-primary-500 text-primary-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                        }`}
                >
                    <div className="flex items-center gap-2">
                        <Box className="w-4 h-4" />
                        Load Calculator
                    </div>
                </button>
            </div>

            {activeTab === 'quote' && (
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <Card className="lg:col-span-1 h-fit">
                        <div className="space-y-4">
                            <h3 className="text-lg font-semibold text-gray-900">Shipment Details</h3>

                            <div className="grid grid-cols-2 gap-2">
                                <button
                                    onClick={() => setMode('SEA')}
                                    className={`p-3 rounded-lg border text-sm font-medium flex flex-col items-center gap-2 transition-all ${mode === 'SEA' ? 'border-primary-500 bg-primary-50 text-primary-700' : 'border-gray-200 text-gray-600 hover:border-gray-300'
                                        }`}
                                >
                                    <Ship className="w-5 h-5" />
                                    Sea
                                </button>
                                <button
                                    onClick={() => setMode('AIR')}
                                    className={`p-3 rounded-lg border text-sm font-medium flex flex-col items-center gap-2 transition-all ${mode === 'AIR' ? 'border-primary-500 bg-primary-50 text-primary-700' : 'border-gray-200 text-gray-600 hover:border-gray-300'
                                        }`}
                                >
                                    <Plane className="w-5 h-5" />
                                    Air
                                </button>
                            </div>

                            <div className="space-y-3">
                                <Input
                                    label="Origin"
                                    placeholder={mode === 'SEA' ? "Port (e.g. Shanghai)" : "Airport (e.g. PVG)"}
                                    value={origin}
                                    onChange={(e) => setOrigin(e.target.value)}
                                />
                                <Input
                                    label="Destination"
                                    placeholder={mode === 'SEA' ? "Port (e.g. Hamburg)" : "Airport (e.g. HAM)"}
                                    value={destination}
                                    onChange={(e) => setDestination(e.target.value)}
                                />
                            </div>

                            <div className="grid grid-cols-2 gap-4">
                                <Input
                                    label="Weight (kg)"
                                    type="number"
                                    value={weight}
                                    onChange={(e) => setWeight(e.target.value)}
                                />
                                <Input
                                    label="Volume (cbm)"
                                    type="number"
                                    value={volume}
                                    onChange={(e) => setVolume(e.target.value)}
                                />
                            </div>

                            <Button
                                fullWidth
                                onClick={handleGetQuotes}
                                loading={loadingQuotes}
                                disabled={!origin || !destination}
                            >
                                Get Quotes
                            </Button>
                        </div>
                    </Card>

                    <div className="lg:col-span-2 space-y-4">
                        {quotes.length === 0 && !loadingQuotes ? (
                            <div className="text-center py-12 bg-gray-50 rounded-xl border border-dashed border-gray-300">
                                <div className="inline-flex items-center justify-center w-12 h-12 rounded-full bg-gray-100 mb-4">
                                    <Ship className="w-6 h-6 text-gray-400" />
                                </div>
                                <h3 className="text-gray-900 font-medium">No quotes yet</h3>
                                <p className="text-gray-500 text-sm mt-1">Enter shipment details to search for rates</p>
                            </div>
                        ) : (
                            <div className="space-y-4">
                                {quotes.map((quote) => (
                                    <Card key={quote.id} className="hover:border-primary-200 transition-colors cursor-pointer group">
                                        <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
                                            <div className="flex items-center gap-4">
                                                <div className="w-12 h-12 rounded-lg bg-blue-50 flex items-center justify-center flex-shrink-0">
                                                    <Ship className="w-6 h-6 text-blue-600" />
                                                </div>
                                                <div>
                                                    <div className="flex items-center gap-2">
                                                        <h4 className="font-semibold text-gray-900">{quote.carrier}</h4>
                                                        <Badge variant="success" size="sm">{quote.mode}</Badge>
                                                    </div>
                                                    <div className="flex items-center gap-2 text-sm text-gray-500 mt-1">
                                                        <span>{quote.origin}</span>
                                                        <ArrowRight className="w-3 h-3" />
                                                        <span>{quote.destination}</span>
                                                        <span className="w-1 h-1 rounded-full bg-gray-300 mx-1"></span>
                                                        <span>{quote.transitTimeDays} days</span>
                                                    </div>
                                                </div>
                                            </div>

                                            <div className="flex flex-col items-end gap-2 w-full sm:w-auto">
                                                <div className="text-2xl font-bold text-gray-900">
                                                    {quote.currency} {quote.price.toLocaleString()}
                                                </div>
                                                <Button size="sm" className="w-full sm:w-auto">Book Now</Button>
                                            </div>
                                        </div>
                                    </Card>
                                ))}
                            </div>
                        )}
                    </div>
                </div>
            )}

            {activeTab === 'load' && (
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <Card className="lg:col-span-2">
                        <h3 className="text-lg font-semibold text-gray-900 mb-4">Cargo Items</h3>
                        <div className="space-y-4">
                            <div className="grid grid-cols-7 gap-2 text-xs font-medium text-gray-500 uppercase px-2">
                                <div className="col-span-2">Description</div>
                                <div>L (cm)</div>
                                <div>W (cm)</div>
                                <div>H (cm)</div>
                                <div>Kg</div>
                                <div>Qty</div>
                            </div>

                            {items.map((item, idx) => (
                                <div key={idx} className="grid grid-cols-7 gap-2">
                                    <div className="col-span-2">
                                        <input
                                            className="w-full px-3 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none text-sm"
                                            value={item.description}
                                            onChange={(e) => updateItem(idx, 'description', e.target.value)}
                                            placeholder="Item name"
                                        />
                                    </div>
                                    <input
                                        className="w-full px-3 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none text-sm"
                                        type="number" value={item.lengthCm} onChange={(e) => updateItem(idx, 'lengthCm', Number(e.target.value))}
                                    />
                                    <input
                                        className="w-full px-3 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none text-sm"
                                        type="number" value={item.widthCm} onChange={(e) => updateItem(idx, 'widthCm', Number(e.target.value))}
                                    />
                                    <input
                                        className="w-full px-3 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none text-sm"
                                        type="number" value={item.heightCm} onChange={(e) => updateItem(idx, 'heightCm', Number(e.target.value))}
                                    />
                                    <input
                                        className="w-full px-3 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none text-sm"
                                        type="number" value={item.weightKg} onChange={(e) => updateItem(idx, 'weightKg', Number(e.target.value))}
                                    />
                                    <input
                                        className="w-full px-3 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none text-sm"
                                        type="number" value={item.quantity} onChange={(e) => updateItem(idx, 'quantity', Number(e.target.value))}
                                    />
                                </div>
                            ))}

                            <button
                                onClick={addItem}
                                className="text-sm text-primary-600 font-medium hover:text-primary-700 flex items-center gap-1"
                            >
                                + Add Line Item
                            </button>
                        </div>
                    </Card>

                    <div className="space-y-6">
                        <Card>
                            <label className="block text-sm font-medium text-gray-700 mb-2">Container Type</label>
                            <select
                                value={containerType}
                                onChange={(e) => setContainerType(e.target.value)}
                                className="w-full px-4 py-2 rounded-lg border border-gray-300 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 outline-none bg-white"
                            >
                                <option value="20FT">20ft Standard</option>
                                <option value="40FT">40ft Standard</option>
                                <option value="40HC">40ft High Cube</option>
                            </select>

                            <div className="mt-6">
                                <Button fullWidth onClick={handleCalculateLoad} loading={calculatingLoad}>
                                    Optimize Load
                                </Button>
                            </div>
                        </Card>

                        {loadResult && (
                            <Card className="bg-gradient-to-br from-gray-900 to-gray-800 text-white border-0">
                                <div className="flex justify-between items-start mb-4">
                                    <div>
                                        <h4 className="font-semibold text-lg">{loadResult.containerType} Utilization</h4>
                                        <p className="text-gray-400 text-sm">{loadResult.isOverweight ? 'Overweight Warning' : 'Weight within limits'}</p>
                                    </div>
                                    {loadResult.isOverweight ? (
                                        <Badge variant="error">Overweight</Badge>
                                    ) : (
                                        <Badge variant="success">Optimal</Badge>
                                    )}
                                </div>

                                <div className="space-y-4">
                                    <div>
                                        <div className="flex justify-between text-sm mb-1">
                                            <span className="text-gray-300">Volume</span>
                                            <span className="font-medium">{loadResult.volumeUtilizationPercent}%</span>
                                        </div>
                                        <div className="h-2 bg-gray-700 rounded-full overflow-hidden">
                                            <div className="h-full bg-blue-500 rounded-full" style={{ width: `${Math.min(loadResult.volumeUtilizationPercent, 100)}%` }}></div>
                                        </div>
                                    </div>

                                    <div>
                                        <div className="flex justify-between text-sm mb-1">
                                            <span className="text-gray-300">Weight</span>
                                            <span className="font-medium">{loadResult.weightUtilizationPercent}%</span>
                                        </div>
                                        <div className="h-2 bg-gray-700 rounded-full overflow-hidden">
                                            <div
                                                className={`h-full rounded-full ${loadResult.isOverweight ? 'bg-red-500' : 'bg-green-500'}`}
                                                style={{ width: `${Math.min(loadResult.weightUtilizationPercent, 100)}%` }}
                                            ></div>
                                        </div>
                                    </div>
                                </div>
                            </Card>
                        )}
                    </div>
                </div>
            )}
        </div>
    );
}
