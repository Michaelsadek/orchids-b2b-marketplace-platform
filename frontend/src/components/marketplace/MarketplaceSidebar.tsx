'use client';

import { useState, useEffect } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { productApi, Category } from '@/lib/api/product-service';
import { ChevronDownIcon, ChevronRightIcon, XMarkIcon } from '@heroicons/react/24/outline';

const COUNTRIES = [
  'United States', 'China', 'Germany', 'United Kingdom', 'Japan', 'India',
  'France', 'Italy', 'Canada', 'South Korea', 'Brazil', 'Australia'
];

const PRICE_RANGES = [
  { label: 'Under $100', min: 0, max: 100 },
  { label: '$100 - $500', min: 100, max: 500 },
  { label: '$500 - $1,000', min: 500, max: 1000 },
  { label: '$1,000 - $5,000', min: 1000, max: 5000 },
  { label: '$5,000 - $10,000', min: 5000, max: 10000 },
  { label: 'Over $10,000', min: 10000, max: undefined },
];

const MOQ_RANGES = [
  { label: '1 - 10 units', min: 1, max: 10 },
  { label: '10 - 50 units', min: 10, max: 50 },
  { label: '50 - 100 units', min: 50, max: 100 },
  { label: '100 - 500 units', min: 100, max: 500 },
  { label: '500+ units', min: 500, max: undefined },
];

export default function MarketplaceSidebar() {
  const router = useRouter();
  const searchParams = useSearchParams();
  
  const [categories, setCategories] = useState<Category[]>([]);
  const [expandedCategories, setExpandedCategories] = useState<Set<number>>(new Set());
  const [loading, setLoading] = useState(true);

  const selectedCategory = searchParams.get('category');
  const selectedCountry = searchParams.get('country');
  const minPrice = searchParams.get('minPrice');
  const maxPrice = searchParams.get('maxPrice');
  const minMoq = searchParams.get('minMoq');
  const maxMoq = searchParams.get('maxMoq');

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await productApi.getCategories();
        setCategories(response.data.data || []);
      } catch (err) {
        setCategories([
          { id: 1, name: 'Electronics', slug: 'electronics', parentId: null },
          { id: 2, name: 'Textiles', slug: 'textiles', parentId: null },
          { id: 3, name: 'Machinery', slug: 'machinery', parentId: null },
          { id: 4, name: 'Chemicals', slug: 'chemicals', parentId: null },
          { id: 5, name: 'Food & Beverages', slug: 'food-beverages', parentId: null },
          { id: 6, name: 'Agricultural', slug: 'agricultural', parentId: null },
          { id: 7, name: 'Automotive', slug: 'automotive', parentId: null },
          { id: 8, name: 'Construction', slug: 'construction', parentId: null },
        ]);
      } finally {
        setLoading(false);
      }
    };
    fetchCategories();
  }, []);

  const updateFilter = (key: string, value: string | null) => {
    const params = new URLSearchParams(searchParams.toString());
    if (value) {
      params.set(key, value);
    } else {
      params.delete(key);
    }
    params.set('page', '0');
    router.push(`/marketplace?${params.toString()}`);
  };

  const setPriceRange = (min?: number, max?: number) => {
    const params = new URLSearchParams(searchParams.toString());
    if (min !== undefined) {
      params.set('minPrice', min.toString());
    } else {
      params.delete('minPrice');
    }
    if (max !== undefined) {
      params.set('maxPrice', max.toString());
    } else {
      params.delete('maxPrice');
    }
    params.set('page', '0');
    router.push(`/marketplace?${params.toString()}`);
  };

  const setMoqRange = (min?: number, max?: number) => {
    const params = new URLSearchParams(searchParams.toString());
    if (min !== undefined) {
      params.set('minMoq', min.toString());
    } else {
      params.delete('minMoq');
    }
    if (max !== undefined) {
      params.set('maxMoq', max.toString());
    } else {
      params.delete('maxMoq');
    }
    params.set('page', '0');
    router.push(`/marketplace?${params.toString()}`);
  };

  const clearAllFilters = () => {
    router.push('/marketplace');
  };

  const hasActiveFilters = selectedCategory || selectedCountry || minPrice || maxPrice || minMoq || maxMoq;

  const toggleCategory = (categoryId: number) => {
    const newExpanded = new Set(expandedCategories);
    if (newExpanded.has(categoryId)) {
      newExpanded.delete(categoryId);
    } else {
      newExpanded.add(categoryId);
    }
    setExpandedCategories(newExpanded);
  };

  return (
    <div className="bg-white rounded-lg shadow p-4 space-y-6">
      {hasActiveFilters && (
        <div className="flex items-center justify-between">
          <span className="text-sm font-medium text-gray-700">Active Filters</span>
          <button
            onClick={clearAllFilters}
            className="text-sm text-primary-600 hover:text-primary-700 flex items-center gap-1"
          >
            <XMarkIcon className="w-4 h-4" />
            Clear All
          </button>
        </div>
      )}

      <div>
        <h3 className="text-sm font-semibold text-gray-900 mb-3">Categories</h3>
        {loading ? (
          <div className="space-y-2">
            {[...Array(5)].map((_, i) => (
              <div key={i} className="h-6 bg-gray-200 rounded animate-pulse" />
            ))}
          </div>
        ) : (
          <ul className="space-y-1">
            {categories.map((category) => (
              <li key={category.id}>
                <button
                  onClick={() => updateFilter('category', selectedCategory === category.id.toString() ? null : category.id.toString())}
                  className={`w-full text-left px-2 py-1.5 rounded text-sm transition-colors ${
                    selectedCategory === category.id.toString()
                      ? 'bg-primary-50 text-primary-700 font-medium'
                      : 'text-gray-700 hover:bg-gray-50'
                  }`}
                >
                  {category.name}
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>

      <div className="border-t pt-4">
        <h3 className="text-sm font-semibold text-gray-900 mb-3">Price Range</h3>
        <ul className="space-y-1">
          {PRICE_RANGES.map((range, idx) => {
            const isSelected = 
              minPrice === range.min?.toString() && 
              (range.max === undefined ? !maxPrice : maxPrice === range.max?.toString());
            return (
              <li key={idx}>
                <button
                  onClick={() => isSelected ? setPriceRange(undefined, undefined) : setPriceRange(range.min, range.max)}
                  className={`w-full text-left px-2 py-1.5 rounded text-sm transition-colors ${
                    isSelected
                      ? 'bg-primary-50 text-primary-700 font-medium'
                      : 'text-gray-700 hover:bg-gray-50'
                  }`}
                >
                  {range.label}
                </button>
              </li>
            );
          })}
        </ul>
      </div>

      <div className="border-t pt-4">
        <h3 className="text-sm font-semibold text-gray-900 mb-3">Minimum Order (MOQ)</h3>
        <ul className="space-y-1">
          {MOQ_RANGES.map((range, idx) => {
            const isSelected = 
              minMoq === range.min?.toString() && 
              (range.max === undefined ? !maxMoq : maxMoq === range.max?.toString());
            return (
              <li key={idx}>
                <button
                  onClick={() => isSelected ? setMoqRange(undefined, undefined) : setMoqRange(range.min, range.max)}
                  className={`w-full text-left px-2 py-1.5 rounded text-sm transition-colors ${
                    isSelected
                      ? 'bg-primary-50 text-primary-700 font-medium'
                      : 'text-gray-700 hover:bg-gray-50'
                  }`}
                >
                  {range.label}
                </button>
              </li>
            );
          })}
        </ul>
      </div>

      <div className="border-t pt-4">
        <h3 className="text-sm font-semibold text-gray-900 mb-3">Origin Country</h3>
        <select
          value={selectedCountry || ''}
          onChange={(e) => updateFilter('country', e.target.value || null)}
          className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary-500"
        >
          <option value="">All Countries</option>
          {COUNTRIES.map((country) => (
            <option key={country} value={country}>{country}</option>
          ))}
        </select>
      </div>

      <div className="border-t pt-4">
        <h3 className="text-sm font-semibold text-gray-900 mb-3">Supplier Type</h3>
        <div className="space-y-2">
          <label className="flex items-center gap-2 text-sm text-gray-700">
            <input
              type="checkbox"
              className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
            />
            Verified Suppliers
          </label>
          <label className="flex items-center gap-2 text-sm text-gray-700">
            <input
              type="checkbox"
              className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
            />
            Trade Assurance
          </label>
          <label className="flex items-center gap-2 text-sm text-gray-700">
            <input
              type="checkbox"
              className="rounded border-gray-300 text-primary-600 focus:ring-primary-500"
            />
            Ready to Ship
          </label>
        </div>
      </div>
    </div>
  );
}
