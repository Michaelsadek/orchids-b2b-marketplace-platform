'use client';

import React, { useState, useEffect } from 'react';
import api from '@/lib/api/api';
import Link from 'next/link';

export const Marketplace = () => {
  const [rfqs, setRfqs] = useState<any[]>([]);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newRfq, setNewRfq] = useState({
    title: '',
    description: '',
    productCategory: '',
    quantity: 0,
    unit: 'pcs',
    targetPrice: 0,
    destinationCountry: '',
  });

  useEffect(() => {
    fetchRfqs();
  }, []);

  const fetchRfqs = async () => {
    try {
      const response = await api.get('/marketplace/rfqs');
      setRfqs(response.data);
    } catch (error) {
      console.error('Failed to fetch RFQs');
    }
  };

  const handleCreateRfq = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await api.post('/marketplace/rfqs', newRfq);
      setShowCreateModal(false);
      fetchRfqs();
    } catch (error) {
      alert('Failed to create RFQ. Ensure you are verified.');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h1 className="text-3xl font-bold">Import-Export Marketplace</h1>
        <button 
          onClick={() => setShowCreateModal(true)}
          className="bg-blue-600 text-white px-4 py-2 rounded"
        >
          Create New RFQ
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {rfqs.map((rfq) => (
          <div key={rfq.id} className="bg-white p-6 rounded shadow hover:shadow-md transition">
            <h3 className="text-xl font-semibold mb-2">{rfq.title}</h3>
            <p className="text-gray-600 mb-4 line-clamp-2">{rfq.description}</p>
            <div className="flex justify-between items-center">
              <span className="bg-gray-200 px-2 py-1 rounded text-sm">{rfq.productCategory}</span>
              <Link href={`/marketplace/${rfq.id}`} className="text-blue-600 font-medium">View Details →</Link>
            </div>
          </div>
        ))}
      </div>

      {showCreateModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4">
          <div className="bg-white p-8 rounded-lg max-w-xl w-full">
            <h2 className="text-2xl font-bold mb-4">Create RFQ</h2>
            <form onSubmit={handleCreateRfq} className="space-y-4">
              <input 
                placeholder="Title" 
                className="w-full border p-2 rounded"
                onChange={(e) => setNewRfq({ ...newRfq, title: e.target.value })}
                required
              />
              <textarea 
                placeholder="Description" 
                className="w-full border p-2 rounded"
                onChange={(e) => setNewRfq({ ...newRfq, description: e.target.value })}
                required
              />
              <div className="grid grid-cols-2 gap-4">
                <input 
                  placeholder="Category" 
                  className="border p-2 rounded"
                  onChange={(e) => setNewRfq({ ...newRfq, productCategory: e.target.value })}
                  required
                />
                <input 
                  placeholder="Destination Country" 
                  className="border p-2 rounded"
                  onChange={(e) => setNewRfq({ ...newRfq, destinationCountry: e.target.value })}
                  required
                />
              </div>
              <div className="grid grid-cols-3 gap-4">
                <input 
                  type="number" 
                  placeholder="Quantity" 
                  className="border p-2 rounded"
                  onChange={(e) => setNewRfq({ ...newRfq, quantity: parseInt(e.target.value) })}
                  required
                />
                <input 
                  placeholder="Unit" 
                  className="border p-2 rounded"
                  onChange={(e) => setNewRfq({ ...newRfq, unit: e.target.value })}
                  required
                />
                <input 
                  type="number" 
                  placeholder="Target Price" 
                  className="border p-2 rounded"
                  onChange={(e) => setNewRfq({ ...newRfq, targetPrice: parseFloat(e.target.value) })}
                  required
                />
              </div>
              <div className="flex justify-end space-x-4 pt-4">
                <button type="button" onClick={() => setShowCreateModal(false)} className="text-gray-600">Cancel</button>
                <button type="submit" className="bg-blue-600 text-white px-6 py-2 rounded">Submit RFQ</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
