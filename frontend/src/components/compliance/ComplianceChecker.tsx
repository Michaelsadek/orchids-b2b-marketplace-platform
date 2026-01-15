'use client';

import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { complianceApi, ComplianceCheckRequest, ComplianceCheckResponse } from '@/lib/api';
import { 
  ShieldCheckIcon, 
  ExclamationTriangleIcon, 
  XCircleIcon,
  DocumentTextIcon,
  CheckCircleIcon
} from '@heroicons/react/24/outline';

const COUNTRIES = [
  'United States', 'China', 'Germany', 'United Kingdom', 'Japan', 'India',
  'France', 'Italy', 'Canada', 'South Korea', 'Russia', 'Brazil',
  'Australia', 'Spain', 'Mexico', 'Indonesia', 'Turkey', 'Saudi Arabia',
  'United Arab Emirates', 'Egypt', 'South Africa', 'Nigeria'
];

const CATEGORIES = [
  'Electronics', 'Textiles', 'Machinery', 'Chemicals', 'Agricultural Products',
  'Food & Beverages', 'Pharmaceuticals', 'Automotive Parts', 'Steel & Metals',
  'Plastics', 'Paper Products', 'Construction Materials'
];

export default function ComplianceChecker() {
  const [result, setResult] = useState<ComplianceCheckResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const { register, handleSubmit, formState: { errors } } = useForm<ComplianceCheckRequest>();

  const onSubmit = async (data: ComplianceCheckRequest) => {
    setLoading(true);
    setError(null);
    try {
      const response = await complianceApi.checkCompliance(data);
      setResult(response.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to check compliance');
    } finally {
      setLoading(false);
    }
  };

  const getSeverityColor = (severity: string) => {
    switch (severity) {
      case 'INFO': return 'bg-blue-100 text-blue-800 border-blue-300';
      case 'WARNING': return 'bg-yellow-100 text-yellow-800 border-yellow-300';
      case 'CRITICAL': return 'bg-orange-100 text-orange-800 border-orange-300';
      case 'BLOCKING': return 'bg-red-100 text-red-800 border-red-300';
      default: return 'bg-gray-100 text-gray-800 border-gray-300';
    }
  };

  const getSeverityIcon = (severity: string) => {
    switch (severity) {
      case 'INFO': return <ShieldCheckIcon className="w-5 h-5 text-blue-500" />;
      case 'WARNING': return <ExclamationTriangleIcon className="w-5 h-5 text-yellow-500" />;
      case 'CRITICAL': return <ExclamationTriangleIcon className="w-5 h-5 text-orange-500" />;
      case 'BLOCKING': return <XCircleIcon className="w-5 h-5 text-red-500" />;
      default: return null;
    }
  };

  return (
    <div className="max-w-4xl mx-auto">
      <div className="bg-white rounded-lg shadow-lg p-6">
        <h2 className="text-2xl font-bold text-gray-900 mb-6 flex items-center gap-2">
          <ShieldCheckIcon className="w-8 h-8 text-primary-600" />
          Trade Compliance Checker
        </h2>
        
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Origin Country *
              </label>
              <select
                {...register('originCountry', { required: 'Origin country is required' })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
              >
                <option value="">Select origin country</option>
                {COUNTRIES.map(country => (
                  <option key={country} value={country}>{country}</option>
                ))}
              </select>
              {errors.originCountry && (
                <p className="text-red-500 text-sm mt-1">{errors.originCountry.message}</p>
              )}
            </div>
            
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Destination Country *
              </label>
              <select
                {...register('destinationCountry', { required: 'Destination country is required' })}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
              >
                <option value="">Select destination country</option>
                {COUNTRIES.map(country => (
                  <option key={country} value={country}>{country}</option>
                ))}
              </select>
              {errors.destinationCountry && (
                <p className="text-red-500 text-sm mt-1">{errors.destinationCountry.message}</p>
              )}
            </div>
            
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Product Category
              </label>
              <select
                {...register('productCategory')}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
              >
                <option value="">Select category (optional)</option>
                {CATEGORIES.map(category => (
                  <option key={category} value={category}>{category}</option>
                ))}
              </select>
            </div>
            
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                HS Code
              </label>
              <input
                type="text"
                {...register('hsCode')}
                placeholder="e.g., 8471.30"
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
              />
            </div>
          </div>
          
          <button
            type="submit"
            disabled={loading}
            className="w-full bg-primary-600 text-white py-3 px-4 rounded-lg hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors font-medium"
          >
            {loading ? 'Checking Compliance...' : 'Check Compliance'}
          </button>
        </form>
        
        {error && (
          <div className="mt-6 p-4 bg-red-50 border border-red-200 rounded-lg text-red-700">
            {error}
          </div>
        )}
        
        {result && (
          <div className="mt-8 space-y-6">
            {/* Compliance Status */}
            <div className={`p-6 rounded-lg border-2 ${result.isCompliant ? 'bg-green-50 border-green-300' : 'bg-red-50 border-red-300'}`}>
              <div className="flex items-center gap-3">
                {result.isCompliant ? (
                  <CheckCircleIcon className="w-10 h-10 text-green-600" />
                ) : (
                  <XCircleIcon className="w-10 h-10 text-red-600" />
                )}
                <div>
                  <h3 className={`text-xl font-bold ${result.isCompliant ? 'text-green-800' : 'text-red-800'}`}>
                    {result.isCompliant ? 'Trade is Compliant' : 'Trade Has Restrictions'}
                  </h3>
                  <p className={`text-sm ${result.isCompliant ? 'text-green-600' : 'text-red-600'}`}>
                    {result.originCountry} → {result.destinationCountry}
                    {result.productCategory && ` | ${result.productCategory}`}
                  </p>
                </div>
              </div>
            </div>
            
            {/* Requirements Summary */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className={`p-4 rounded-lg ${result.requiresLicense ? 'bg-yellow-50 border border-yellow-200' : 'bg-gray-50 border border-gray-200'}`}>
                <p className="text-sm text-gray-600">License Required</p>
                <p className={`font-bold ${result.requiresLicense ? 'text-yellow-700' : 'text-green-700'}`}>
                  {result.requiresLicense ? 'Yes' : 'No'}
                </p>
              </div>
              <div className={`p-4 rounded-lg ${result.requiresPermit ? 'bg-yellow-50 border border-yellow-200' : 'bg-gray-50 border border-gray-200'}`}>
                <p className="text-sm text-gray-600">Permit Required</p>
                <p className={`font-bold ${result.requiresPermit ? 'text-yellow-700' : 'text-green-700'}`}>
                  {result.requiresPermit ? 'Yes' : 'No'}
                </p>
              </div>
              <div className={`p-4 rounded-lg ${result.hasRestrictions ? 'bg-red-50 border border-red-200' : 'bg-gray-50 border border-gray-200'}`}>
                <p className="text-sm text-gray-600">Has Restrictions</p>
                <p className={`font-bold ${result.hasRestrictions ? 'text-red-700' : 'text-green-700'}`}>
                  {result.hasRestrictions ? 'Yes' : 'No'}
                </p>
              </div>
            </div>
            
            {/* Warnings */}
            {result.warnings.length > 0 && (
              <div>
                <h4 className="text-lg font-semibold text-gray-800 mb-3">Warnings & Alerts</h4>
                <div className="space-y-3">
                  {result.warnings.map((warning, idx) => (
                    <div key={idx} className={`p-4 rounded-lg border ${getSeverityColor(warning.severity)}`}>
                      <div className="flex items-start gap-3">
                        {getSeverityIcon(warning.severity)}
                        <div>
                          <p className="font-semibold">{warning.title}</p>
                          <p className="text-sm mt-1">{warning.message}</p>
                          {warning.legalReference && (
                            <p className="text-xs mt-2 opacity-75">Ref: {warning.legalReference}</p>
                          )}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}
            
            {/* Required Documents */}
            {result.requiredDocuments.length > 0 && (
              <div>
                <h4 className="text-lg font-semibold text-gray-800 mb-3 flex items-center gap-2">
                  <DocumentTextIcon className="w-5 h-5" />
                  Required Documents
                </h4>
                <ul className="bg-blue-50 border border-blue-200 rounded-lg p-4 space-y-2">
                  {result.requiredDocuments.map((doc, idx) => (
                    <li key={idx} className="flex items-center gap-2 text-blue-800">
                      <CheckCircleIcon className="w-4 h-4" />
                      {doc}
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
