'use client';

import React, { useState } from 'react';
import api from '@/lib/api/api';

export const EscrowPayment = ({ bidId, amount }: { bidId: string, amount: number }) => {
  const [loading, setLoading] = useState(false);

  const handlePay = async () => {
    setLoading(true);
    try {
      const response = await api.post('/escrow/initiate', { bidId });
      const { stripePaymentIntentId } = response.data;
      
      // In a real app, integrate with Stripe Elements/Checkout here
      alert(`Stripe Payment Intent ${stripePaymentIntentId} created. In a real flow, you would now be redirected to Stripe.`);
      
      // Simulate successful payment capture for demo purposes
      await api.post(`/escrow/${response.data.id}/release`);
      alert('Funds captured and held in escrow!');
    } catch (error) {
      alert('Payment initiation failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white p-6 rounded shadow max-w-md">
      <h2 className="text-xl font-bold mb-4">Secure Escrow Payment</h2>
      <p className="text-gray-600 mb-6">
        You are paying <span className="font-bold">${amount}</span> into a secure escrow account. 
        Funds will only be released once goods are delivered and documents are verified.
      </p>
      <button 
        onClick={handlePay}
        disabled={loading}
        className="w-full bg-indigo-600 text-white py-3 rounded-lg font-bold hover:bg-indigo-700 disabled:bg-gray-400"
      >
        {loading ? 'Processing...' : `Pay $${amount} via Stripe`}
      </button>
      <div className="mt-4 flex items-center justify-center space-x-2 text-sm text-gray-500">
        <span>🔒 SSL Secure</span>
        <span>💳 Stripe Protected</span>
      </div>
    </div>
  );
};
