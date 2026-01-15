'use client';

import React, { useState, useEffect } from 'react';
import api from '@/lib/api/api';
import { useAuth } from '@/lib/AuthContext';

export const RfqDetails = ({ rfqId }: { rfqId: string }) => {
  const [rfq, setRfq] = useState<any>(null);
  const [bids, setBids] = useState<any[]>([]);
  const [bidAmount, setBidAmount] = useState(0);
  const { user } = useAuth();

  useEffect(() => {
    fetchData();
  }, [rfqId]);

  const fetchData = async () => {
    const [rfqRes, bidsRes] = await Promise.all([
      api.get(`/marketplace/rfqs/${rfqId}`),
      api.get(`/marketplace/rfqs/${rfqId}/bids`)
    ]);
    setRfq(rfqRes.data);
    setBids(bidsRes.data);
  };

  const handlePlaceBid = async () => {
    try {
      await api.post(`/marketplace/rfqs/${rfqId}/bids`, { offeredPrice: bidAmount });
      alert('Bid placed successfully');
      fetchData();
    } catch (error) {
      alert('Failed to place bid');
    }
  };

  const handleAcceptBid = async (bidId: string) => {
    try {
      await api.post(`/marketplace/bids/${bidId}/accept`);
      alert('Bid accepted! Escrow transaction initiated.');
      fetchData();
    } catch (error) {
      alert('Failed to accept bid');
    }
  };

  if (!rfq) return <div>Loading...</div>;

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      <div className="bg-white p-8 rounded shadow">
        <h1 className="text-3xl font-bold mb-4">{rfq.title}</h1>
        <p className="text-gray-700 text-lg mb-6">{rfq.description}</p>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
          <div className="bg-gray-100 p-3 rounded">
            <span className="block text-gray-500 uppercase">Quantity</span>
            <span className="font-bold">{rfq.quantity} {rfq.unit}</span>
          </div>
          <div className="bg-gray-100 p-3 rounded">
            <span className="block text-gray-500 uppercase">Target Price</span>
            <span className="font-bold">${rfq.targetPrice}</span>
          </div>
          <div className="bg-gray-100 p-3 rounded">
            <span className="block text-gray-500 uppercase">Category</span>
            <span className="font-bold">{rfq.productCategory}</span>
          </div>
          <div className="bg-gray-100 p-3 rounded">
            <span className="block text-gray-500 uppercase">Destination</span>
            <span className="font-bold">{rfq.destinationCountry}</span>
          </div>
        </div>
      </div>

      <div className="bg-white p-8 rounded shadow">
        <h2 className="text-2xl font-bold mb-6">Bids</h2>
        <div className="space-y-4">
          {bids.map((bid) => (
            <div key={bid.id} className="flex justify-between items-center border-b pb-4">
              <div>
                <span className="font-bold text-lg">${bid.offeredPrice}</span>
                <span className="text-gray-500 ml-4">by {bid.bidder.email}</span>
              </div>
              {rfq.creator.id === user?.id && rfq.status === 'OPEN' && (
                <button 
                  onClick={() => handleAcceptBid(bid.id)}
                  className="bg-green-600 text-white px-4 py-2 rounded"
                >
                  Accept Bid
                </button>
              )}
            </div>
          ))}
        </div>

        {user?.id !== rfq.creator.id && rfq.status === 'OPEN' && (
          <div className="mt-8 border-t pt-8">
            <h3 className="text-xl font-bold mb-4">Place a Bid</h3>
            <div className="flex space-x-4">
              <input 
                type="number" 
                placeholder="Your Price" 
                className="border p-2 rounded w-48"
                onChange={(e) => setBidAmount(parseFloat(e.target.value))}
              />
              <button 
                onClick={handlePlaceBid}
                className="bg-blue-600 text-white px-6 py-2 rounded"
              >
                Submit Bid
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
