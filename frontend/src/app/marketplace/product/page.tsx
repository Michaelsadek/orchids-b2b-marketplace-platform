'use client';

import { useState, useEffect, Suspense } from 'react';
import { useSearchParams, useRouter } from 'next/navigation';
import Image from 'next/image';
import Link from 'next/link';
import { productApi, Product } from '@/lib/api/product-service';
import { trustApi, TrustScore } from '@/lib/api';
import TrustScoreCard from '@/components/trust/TrustScoreCard';
import ComplianceChecker from '@/components/compliance/ComplianceChecker';
import {
    ShieldCheckIcon,
    MapPinIcon,
    CubeIcon,
    ClockIcon,
    TruckIcon,
    DocumentTextIcon,
    ChatBubbleLeftRightIcon,
    ChevronLeftIcon,
    ChevronRightIcon,
    CheckCircleIcon,
    InformationCircleIcon
} from '@heroicons/react/24/outline';

const BULK_PRICING_TIERS = [
    { minQty: 1, maxQty: 9, discount: 0 },
    { minQty: 10, maxQty: 49, discount: 5 },
    { minQty: 50, maxQty: 99, discount: 10 },
    { minQty: 100, maxQty: 499, discount: 15 },
    { minQty: 500, maxQty: undefined, discount: 20 },
];

function ProductDetailContent() {
    const searchParams = useSearchParams();
    const router = useRouter();
    const productId = parseInt(searchParams.get('id') || '0');

    const [product, setProduct] = useState<Product | null>(null);
    const [trustScore, setTrustScore] = useState<TrustScore | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [selectedImage, setSelectedImage] = useState(0);
    const [quantity, setQuantity] = useState(1);
    const [showCompliance, setShowCompliance] = useState(false);
    const [activeTab, setActiveTab] = useState<'description' | 'specs' | 'compliance'>('description');

    useEffect(() => {
        const fetchProduct = async () => {
            setLoading(true);
            try {
                const response = await productApi.getProductById(productId);
                setProduct(response.data.data);

                if (response.data.data.companyId) {
                    try {
                        const trustResponse = await trustApi.getTrustScore(response.data.data.companyId);
                        setTrustScore(trustResponse.data);
                    } catch (e) {
                    }
                }
            } catch (err: any) {
                setError(err.response?.data?.message || 'Product not found');
            } finally {
                setLoading(false);
            }
        };

        if (productId) {
            fetchProduct();
        }
    }, [productId]);

    const formatPrice = (price: number, currency: string = 'USD') => {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency,
            minimumFractionDigits: 0,
            maximumFractionDigits: 2,
        }).format(price);
    };

    const calculateDiscountedPrice = (basePrice: number, qty: number) => {
        const tier = BULK_PRICING_TIERS.find(
            t => qty >= t.minQty && (t.maxQty === undefined || qty <= t.maxQty)
        );
        if (tier && tier.discount > 0) {
            return basePrice * (1 - tier.discount / 100);
        }
        return basePrice;
    };

    if (loading) {
        return (
            <div className="min-h-screen bg-gray-50 py-8">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="animate-pulse">
                        <div className="h-8 bg-gray-200 rounded w-1/4 mb-8" />
                        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
                            <div className="aspect-square bg-gray-200 rounded-lg" />
                            <div className="space-y-4">
                                <div className="h-8 bg-gray-200 rounded w-3/4" />
                                <div className="h-4 bg-gray-200 rounded w-1/2" />
                                <div className="h-12 bg-gray-200 rounded w-1/3" />
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    if (error || !product) {
        return (
            <div className="min-h-screen bg-gray-50 flex items-center justify-center">
                <div className="text-center">
                    <h2 className="text-2xl font-bold text-gray-900 mb-2">Product Not Found</h2>
                    <p className="text-gray-500 mb-4">{error}</p>
                    <Link href="/marketplace" className="text-primary-600 hover:text-primary-700">
                        Back to Marketplace
                    </Link>
                </div>
            </div>
        );
    }

    const discountedPrice = calculateDiscountedPrice(product.priceMin, quantity);
    const currentTier = BULK_PRICING_TIERS.find(
        t => quantity >= t.minQty && (t.maxQty === undefined || quantity <= t.maxQty)
    );

    return (
        <div className="min-h-screen bg-gray-50">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                <nav className="flex items-center gap-2 text-sm text-gray-500 mb-6">
                    <Link href="/marketplace" className="hover:text-primary-600">Marketplace</Link>
                    <span>/</span>
                    {product.categoryName && (
                        <>
                            <Link href={`/marketplace?category=${product.categoryId}`} className="hover:text-primary-600">
                                {product.categoryName}
                            </Link>
                            <span>/</span>
                        </>
                    )}
                    <span className="text-gray-900">{product.title}</span>
                </nav>

                <div className="grid grid-cols-1 lg:grid-cols-2 gap-8 mb-12">
                    <div className="space-y-4">
                        <div className="aspect-square relative bg-white rounded-lg overflow-hidden shadow">
                            {product.images && product.images.length > 0 ? (
                                <Image
                                    src={product.images[selectedImage]}
                                    alt={product.title}
                                    fill
                                    className="object-contain"
                                />
                            ) : (
                                <div className="w-full h-full flex items-center justify-center">
                                    <CubeIcon className="w-32 h-32 text-gray-300" />
                                </div>
                            )}
                            {product.images && product.images.length > 1 && (
                                <>
                                    <button
                                        onClick={() => setSelectedImage(Math.max(0, selectedImage - 1))}
                                        className="absolute left-2 top-1/2 -translate-y-1/2 bg-white/80 rounded-full p-2 shadow hover:bg-white"
                                    >
                                        <ChevronLeftIcon className="w-5 h-5" />
                                    </button>
                                    <button
                                        onClick={() => setSelectedImage(Math.min(product.images.length - 1, selectedImage + 1))}
                                        className="absolute right-2 top-1/2 -translate-y-1/2 bg-white/80 rounded-full p-2 shadow hover:bg-white"
                                    >
                                        <ChevronRightIcon className="w-5 h-5" />
                                    </button>
                                </>
                            )}
                        </div>

                        {product.images && product.images.length > 1 && (
                            <div className="flex gap-2 overflow-x-auto pb-2">
                                {product.images.map((image, idx) => (
                                    <button
                                        key={idx}
                                        onClick={() => setSelectedImage(idx)}
                                        className={`w-20 h-20 flex-shrink-0 rounded-lg overflow-hidden border-2 transition-colors ${idx === selectedImage ? 'border-primary-600' : 'border-transparent'
                                            }`}
                                    >
                                        <Image
                                            src={image}
                                            alt={`${product.title} ${idx + 1}`}
                                            width={80}
                                            height={80}
                                            className="w-full h-full object-cover"
                                        />
                                    </button>
                                ))}
                            </div>
                        )}
                    </div>

                    <div className="space-y-6">
                        <div>
                            {product.isPromoted && (
                                <span className="inline-block bg-yellow-100 text-yellow-800 text-xs px-2 py-1 rounded-full font-medium mb-2">
                                    Featured Product
                                </span>
                            )}
                            <h1 className="text-2xl font-bold text-gray-900 mb-2">{product.title}</h1>

                            <div className="flex items-center gap-4 text-sm">
                                <Link
                                    href={`/company/${product.companyId}`}
                                    className="flex items-center gap-1 text-primary-600 hover:text-primary-700"
                                >
                                    <ShieldCheckIcon className="w-4 h-4" />
                                    {product.companyName}
                                </Link>
                                {product.originCountry && (
                                    <span className="flex items-center gap-1 text-gray-500">
                                        <MapPinIcon className="w-4 h-4" />
                                        {product.originCountry}
                                    </span>
                                )}
                            </div>
                        </div>

                        <div className="bg-primary-50 rounded-lg p-4">
                            <div className="flex items-baseline gap-2">
                                <span className="text-3xl font-bold text-primary-600">
                                    {formatPrice(discountedPrice, product.currency)}
                                </span>
                                {currentTier && currentTier.discount > 0 && (
                                    <>
                                        <span className="text-lg text-gray-400 line-through">
                                            {formatPrice(product.priceMin, product.currency)}
                                        </span>
                                        <span className="bg-green-100 text-green-700 text-xs px-2 py-0.5 rounded-full font-medium">
                                            {currentTier.discount}% OFF
                                        </span>
                                    </>
                                )}
                            </div>
                            {product.priceMax && product.priceMax !== product.priceMin && (
                                <p className="text-sm text-gray-500 mt-1">
                                    Price range: {formatPrice(product.priceMin)} - {formatPrice(product.priceMax)}
                                </p>
                            )}
                        </div>

                        <div className="bg-white rounded-lg shadow p-4">
                            <h3 className="font-semibold text-gray-900 mb-3 flex items-center gap-2">
                                <DocumentTextIcon className="w-5 h-5 text-primary-600" />
                                Bulk Pricing Tiers
                            </h3>
                            <div className="space-y-2">
                                {BULK_PRICING_TIERS.map((tier, idx) => (
                                    <div
                                        key={idx}
                                        className={`flex items-center justify-between p-2 rounded ${currentTier === tier ? 'bg-primary-50 border border-primary-200' : 'bg-gray-50'
                                            }`}
                                    >
                                        <span className="text-sm text-gray-700">
                                            {tier.minQty} - {tier.maxQty ?? '∞'} units
                                        </span>
                                        <span className={`text-sm font-medium ${tier.discount > 0 ? 'text-green-600' : 'text-gray-500'}`}>
                                            {tier.discount > 0 ? `${tier.discount}% discount` : 'Base price'}
                                        </span>
                                    </div>
                                ))}
                            </div>
                        </div>

                        <div className="flex items-center gap-4">
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">Quantity</label>
                                <div className="flex items-center border border-gray-300 rounded-lg">
                                    <button
                                        onClick={() => setQuantity(Math.max(product.moq || 1, quantity - 1))}
                                        className="px-3 py-2 hover:bg-gray-100"
                                    >
                                        -
                                    </button>
                                    <input
                                        type="number"
                                        value={quantity}
                                        onChange={(e) => setQuantity(Math.max(product.moq || 1, parseInt(e.target.value) || 1))}
                                        className="w-20 text-center border-x border-gray-300 py-2"
                                    />
                                    <button
                                        onClick={() => setQuantity(quantity + 1)}
                                        className="px-3 py-2 hover:bg-gray-100"
                                    >
                                        +
                                    </button>
                                </div>
                                {product.moq && (
                                    <p className="text-xs text-gray-500 mt-1">MOQ: {product.moq} units</p>
                                )}
                            </div>

                            <div className="flex-1 space-y-2">
                                <button className="w-full bg-primary-600 text-white py-3 px-4 rounded-lg hover:bg-primary-700 font-medium transition-colors">
                                    Request Quote
                                </button>
                                <button className="w-full bg-white text-primary-600 py-3 px-4 rounded-lg border border-primary-600 hover:bg-primary-50 font-medium transition-colors flex items-center justify-center gap-2">
                                    <ChatBubbleLeftRightIcon className="w-5 h-5" />
                                    Contact Supplier
                                </button>
                            </div>
                        </div>

                        <div className="grid grid-cols-3 gap-4 text-center">
                            <div className="bg-gray-50 rounded-lg p-3">
                                <TruckIcon className="w-6 h-6 text-gray-400 mx-auto mb-1" />
                                <p className="text-xs text-gray-600">Fast Shipping</p>
                            </div>
                            <div className="bg-gray-50 rounded-lg p-3">
                                <ShieldCheckIcon className="w-6 h-6 text-gray-400 mx-auto mb-1" />
                                <p className="text-xs text-gray-600">Trade Assurance</p>
                            </div>
                            <div className="bg-gray-50 rounded-lg p-3">
                                <ClockIcon className="w-6 h-6 text-gray-400 mx-auto mb-1" />
                                <p className="text-xs text-gray-600">24h Response</p>
                            </div>
                        </div>
                    </div>
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                    <div className="lg:col-span-2">
                        <div className="bg-white rounded-lg shadow">
                            <div className="border-b">
                                <nav className="flex">
                                    {(['description', 'specs', 'compliance'] as const).map((tab) => (
                                        <button
                                            key={tab}
                                            onClick={() => setActiveTab(tab)}
                                            className={`px-6 py-4 text-sm font-medium border-b-2 transition-colors ${activeTab === tab
                                                ? 'border-primary-600 text-primary-600'
                                                : 'border-transparent text-gray-500 hover:text-gray-700'
                                                }`}
                                        >
                                            {tab === 'description' && 'Description'}
                                            {tab === 'specs' && 'Specifications'}
                                            {tab === 'compliance' && 'Compliance Check'}
                                        </button>
                                    ))}
                                </nav>
                            </div>

                            <div className="p-6">
                                {activeTab === 'description' && (
                                    <div className="prose max-w-none">
                                        <p className="text-gray-700 whitespace-pre-wrap">
                                            {product.description || 'No description available.'}
                                        </p>

                                        {product.hsCode && (
                                            <div className="mt-6 p-4 bg-blue-50 rounded-lg">
                                                <h4 className="font-medium text-blue-900 flex items-center gap-2">
                                                    <InformationCircleIcon className="w-5 h-5" />
                                                    HS Code
                                                </h4>
                                                <p className="text-blue-700 mt-1">{product.hsCode}</p>
                                            </div>
                                        )}
                                    </div>
                                )}

                                {activeTab === 'specs' && (
                                    <div>
                                        {product.specifications && Object.keys(product.specifications).length > 0 ? (
                                            <dl className="divide-y">
                                                {Object.entries(product.specifications).map(([key, value]) => (
                                                    <div key={key} className="py-3 flex">
                                                        <dt className="w-1/3 text-sm font-medium text-gray-500">{key}</dt>
                                                        <dd className="w-2/3 text-sm text-gray-900">{value}</dd>
                                                    </div>
                                                ))}
                                            </dl>
                                        ) : (
                                            <p className="text-gray-500">No specifications available.</p>
                                        )}
                                    </div>
                                )}

                                {activeTab === 'compliance' && (
                                    <ComplianceChecker />
                                )}
                            </div>
                        </div>
                    </div>

                    <div className="space-y-6">
                        {trustScore && (
                            <TrustScoreCard trustScore={trustScore} />
                        )}

                        <div className="bg-white rounded-lg shadow p-4">
                            <h3 className="font-semibold text-gray-900 mb-3">Supplier Information</h3>
                            <div className="space-y-3">
                                <div className="flex items-center gap-3">
                                    <div className="w-12 h-12 bg-primary-100 rounded-full flex items-center justify-center">
                                        <span className="text-xl font-bold text-primary-600">
                                            {product.companyName?.charAt(0)}
                                        </span>
                                    </div>
                                    <div>
                                        <p className="font-medium text-gray-900">{product.companyName}</p>
                                        {product.originCountry && (
                                            <p className="text-sm text-gray-500">{product.originCountry}</p>
                                        )}
                                    </div>
                                </div>

                                <div className="space-y-2 text-sm">
                                    <div className="flex items-center gap-2 text-green-600">
                                        <CheckCircleIcon className="w-4 h-4" />
                                        Verified Supplier
                                    </div>
                                    <div className="flex items-center gap-2 text-green-600">
                                        <CheckCircleIcon className="w-4 h-4" />
                                        Trade Assurance
                                    </div>
                                </div>

                                <Link
                                    href={`/company/${product.companyId}`}
                                    className="block w-full text-center py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors"
                                >
                                    View Supplier Profile
                                </Link>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default function ProductDetailPage() {
    return (
        <Suspense fallback={<div className="min-h-screen bg-gray-50 flex items-center justify-center"><div className="animate-spin w-8 h-8 border-4 border-primary-500 border-t-transparent rounded-full"></div></div>}>
            <ProductDetailContent />
        </Suspense>
    );
}
