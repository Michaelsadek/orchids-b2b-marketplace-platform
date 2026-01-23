'use client';

import Link from 'next/link';
import Image from 'next/image';
import { Product } from '@/lib/api/product-service';
import { ShieldCheckIcon, MapPinIcon, CubeIcon } from '@heroicons/react/24/outline';
import { StarIcon } from '@heroicons/react/24/solid';

interface ProductCardProps {
  product: Product;
  viewMode?: 'grid' | 'list';
}

export default function ProductCard({ product, viewMode = 'grid' }: ProductCardProps) {
  const formatPrice = (price: number, currency: string = 'USD') => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency,
      minimumFractionDigits: 0,
      maximumFractionDigits: 2,
    }).format(price);
  };

  if (viewMode === 'list') {
    return (
      <Link href={`/marketplace/product?id=${product.id}`}>
        <div className="bg-white rounded-lg shadow hover:shadow-md transition-shadow p-4 flex gap-4">
          <div className="w-40 h-32 relative flex-shrink-0 bg-gray-100 rounded-lg overflow-hidden">
            {product.images && product.images.length > 0 ? (
              <Image
                src={product.images[0]}
                alt={product.title}
                fill
                className="object-cover"
              />
            ) : (
              <div className="w-full h-full flex items-center justify-center">
                <CubeIcon className="w-12 h-12 text-gray-400" />
              </div>
            )}
            {product.isPromoted && (
              <span className="absolute top-2 left-2 bg-yellow-500 text-white text-xs px-2 py-0.5 rounded-full font-medium">
                Featured
              </span>
            )}
          </div>

          <div className="flex-1 min-w-0">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h3 className="font-semibold text-gray-900 truncate">{product.title}</h3>
                <p className="text-sm text-gray-500 mt-1 line-clamp-2">{product.description}</p>
              </div>
              <div className="text-right flex-shrink-0">
                <p className="text-lg font-bold text-primary-600">
                  {formatPrice(product.priceMin, product.currency)}
                  {product.priceMax && product.priceMax !== product.priceMin && (
                    <span className="text-gray-500 font-normal"> - {formatPrice(product.priceMax, product.currency)}</span>
                  )}
                </p>
                {product.moq && (
                  <p className="text-xs text-gray-500">MOQ: {product.moq} units</p>
                )}
              </div>
            </div>

            <div className="mt-3 flex items-center gap-4 text-sm">
              <span className="flex items-center gap-1 text-gray-600">
                <ShieldCheckIcon className="w-4 h-4 text-green-500" />
                {product.companyName}
              </span>
              {product.originCountry && (
                <span className="flex items-center gap-1 text-gray-500">
                  <MapPinIcon className="w-4 h-4" />
                  {product.originCountry}
                </span>
              )}
              {product.categoryName && (
                <span className="bg-gray-100 text-gray-600 px-2 py-0.5 rounded text-xs">
                  {product.categoryName}
                </span>
              )}
            </div>
          </div>
        </div>
      </Link>
    );
  }

  return (
    <Link href={`/marketplace/product?id=${product.id}`}>
      <div className="bg-white rounded-lg shadow hover:shadow-lg transition-shadow overflow-hidden group">
        <div className="aspect-[4/3] relative bg-gray-100">
          {product.images && product.images.length > 0 ? (
            <Image
              src={product.images[0]}
              alt={product.title}
              fill
              className="object-cover group-hover:scale-105 transition-transform duration-300"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center">
              <CubeIcon className="w-16 h-16 text-gray-400" />
            </div>
          )}
          {product.isPromoted && (
            <span className="absolute top-3 left-3 bg-yellow-500 text-white text-xs px-2 py-1 rounded-full font-medium">
              Featured
            </span>
          )}
        </div>

        <div className="p-4">
          <h3 className="font-semibold text-gray-900 line-clamp-2 mb-2 group-hover:text-primary-600 transition-colors">
            {product.title}
          </h3>

          <div className="flex items-center gap-1 mb-2">
            <ShieldCheckIcon className="w-4 h-4 text-green-500" />
            <span className="text-sm text-gray-600 truncate">{product.companyName}</span>
          </div>

          <div className="flex items-baseline gap-1">
            <span className="text-lg font-bold text-primary-600">
              {formatPrice(product.priceMin, product.currency)}
            </span>
            {product.priceMax && product.priceMax !== product.priceMin && (
              <span className="text-sm text-gray-500">
                - {formatPrice(product.priceMax, product.currency)}
              </span>
            )}
          </div>

          <div className="mt-2 flex items-center justify-between text-xs text-gray-500">
            {product.moq && <span>MOQ: {product.moq}</span>}
            {product.originCountry && (
              <span className="flex items-center gap-1">
                <MapPinIcon className="w-3 h-3" />
                {product.originCountry}
              </span>
            )}
          </div>
        </div>
      </div>
    </Link>
  );
}
