'use client';

import { useState, useEffect } from 'react';
import { loadStripe } from '@stripe/stripe-js';
import {
  Elements,
  PaymentElement,
  useStripe,
  useElements,
} from '@stripe/react-stripe-js';
import { stripeApi } from '@/lib/api/stripe-service';
import { EscrowPayment } from '@/lib/api';
import { 
  CreditCardIcon,
  ShieldCheckIcon,
  LockClosedIcon,
  ExclamationCircleIcon,
  CheckCircleIcon,
  ArrowPathIcon
} from '@heroicons/react/24/outline';

const stripePromise = loadStripe(process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY || '');

interface EscrowPaymentFormProps {
  escrow: EscrowPayment;
  onSuccess: () => void;
  onCancel: () => void;
}

export default function EscrowPaymentForm({ escrow, onSuccess, onCancel }: EscrowPaymentFormProps) {
  const [clientSecret, setClientSecret] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const initPayment = async () => {
      try {
        setLoading(true);
        const response = await stripeApi.createPaymentIntent(escrow.id);
        setClientSecret(response.data.clientSecret);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Failed to initialize payment');
      } finally {
        setLoading(false);
      }
    };

    initPayment();
  }, [escrow.id]);

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: escrow.currency || 'USD'
    }).format(amount);
  };

  if (loading) {
    return (
      <div className="bg-slate-900 rounded-2xl p-8 text-center">
        <ArrowPathIcon className="w-12 h-12 text-amber-500 animate-spin mx-auto mb-4" />
        <p className="text-slate-300">Initializing secure payment...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-slate-900 rounded-2xl p-8">
        <div className="flex items-center gap-3 text-red-400 mb-4">
          <ExclamationCircleIcon className="w-6 h-6" />
          <p>{error}</p>
        </div>
        <button
          onClick={onCancel}
          className="w-full py-3 bg-slate-700 text-white rounded-xl hover:bg-slate-600 transition-colors"
        >
          Go Back
        </button>
      </div>
    );
  }

  if (!clientSecret) {
    return null;
  }

  return (
    <div className="bg-slate-900 rounded-2xl overflow-hidden">
      <div className="bg-gradient-to-r from-amber-600 to-orange-600 p-6">
        <div className="flex items-center gap-3 text-white">
          <CreditCardIcon className="w-8 h-8" />
          <div>
            <h2 className="text-xl font-bold">Escrow Payment</h2>
            <p className="text-amber-100 text-sm">Secure milestone-based payment</p>
          </div>
        </div>
      </div>

      <div className="p-6 space-y-6">
        <div className="bg-slate-800/50 rounded-xl p-4">
          <div className="flex justify-between items-center mb-2">
            <span className="text-slate-400">Transaction ID</span>
            <span className="text-white font-mono">ESC-{escrow.id}</span>
          </div>
          <div className="flex justify-between items-center mb-2">
            <span className="text-slate-400">Seller</span>
            <span className="text-white">{escrow.payeeName}</span>
          </div>
          <div className="flex justify-between items-center">
            <span className="text-slate-400">Total Amount</span>
            <span className="text-2xl font-bold text-amber-500">{formatCurrency(escrow.totalAmount)}</span>
          </div>
        </div>

        <div className="flex items-center gap-2 text-slate-400 text-sm bg-slate-800/30 rounded-lg p-3">
          <ShieldCheckIcon className="w-5 h-5 text-green-500" />
          <span>Funds held securely until milestones are approved</span>
        </div>

        <Elements stripe={stripePromise} options={{ clientSecret, appearance: { theme: 'night', variables: { colorPrimary: '#f59e0b' } } }}>
          <CheckoutForm onSuccess={onSuccess} onCancel={onCancel} amount={escrow.totalAmount} currency={escrow.currency} />
        </Elements>
      </div>
    </div>
  );
}

function CheckoutForm({ 
  onSuccess, 
  onCancel,
  amount,
  currency 
}: { 
  onSuccess: () => void;
  onCancel: () => void;
  amount: number;
  currency: string;
}) {
  const stripe = useStripe();
  const elements = useElements();
  const [processing, setProcessing] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [succeeded, setSucceeded] = useState(false);

  const formatCurrency = (amt: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency || 'USD'
    }).format(amt);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (!stripe || !elements) {
      return;
    }

    setProcessing(true);
    setError(null);

    const { error: submitError, paymentIntent } = await stripe.confirmPayment({
      elements,
      confirmParams: {
        return_url: `${window.location.origin}/escrow/payment-success`,
      },
      redirect: 'if_required',
    });

    if (submitError) {
      setError(submitError.message || 'Payment failed');
      setProcessing(false);
    } else if (paymentIntent && paymentIntent.status === 'succeeded') {
      setSucceeded(true);
      setTimeout(onSuccess, 1500);
    }
  };

  if (succeeded) {
    return (
      <div className="text-center py-8">
        <div className="w-16 h-16 bg-green-500/20 rounded-full flex items-center justify-center mx-auto mb-4">
          <CheckCircleIcon className="w-10 h-10 text-green-500" />
        </div>
        <h3 className="text-xl font-bold text-white mb-2">Payment Successful!</h3>
        <p className="text-slate-400">Your funds are now held in escrow</p>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <div className="bg-slate-800 rounded-xl p-4 max-h-96 overflow-y-auto">
        <PaymentElement options={{ layout: 'accordion' }} />
      </div>

      {error && (
        <div className="flex items-center gap-2 text-red-400 text-sm bg-red-500/10 rounded-lg p-3">
          <ExclamationCircleIcon className="w-5 h-5" />
          <span>{error}</span>
        </div>
      )}

      <div className="flex gap-3">
        <button
          type="button"
          onClick={onCancel}
          disabled={processing}
          className="flex-1 py-3 bg-slate-700 text-white rounded-xl hover:bg-slate-600 transition-colors disabled:opacity-50"
        >
          Cancel
        </button>
        <button
          type="submit"
          disabled={!stripe || processing}
          className="flex-1 py-3 bg-gradient-to-r from-amber-500 to-orange-500 text-white font-semibold rounded-xl hover:from-amber-600 hover:to-orange-600 transition-all disabled:opacity-50 flex items-center justify-center gap-2"
        >
          {processing ? (
            <>
              <ArrowPathIcon className="w-5 h-5 animate-spin" />
              Processing...
            </>
          ) : (
            <>
              <LockClosedIcon className="w-5 h-5" />
              Pay {formatCurrency(amount)}
            </>
          )}
        </button>
      </div>

      <div className="flex items-center justify-center gap-2 text-slate-500 text-xs">
        <LockClosedIcon className="w-4 h-4" />
        <span>Secured by Stripe</span>
      </div>
    </form>
  );
}
