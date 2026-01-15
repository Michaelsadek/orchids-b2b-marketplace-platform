'use client';

import React from 'react';
import { AuthProvider, useAuth } from '@/lib/AuthContext';
import Link from 'next/link';

const Navbar = () => {
  const { user, logout, isAuthenticated } = useAuth();

  return (
    <nav className="bg-gray-800 text-white p-4">
      <div className="container mx-auto flex justify-between items-center">
        <Link href="/" className="text-xl font-bold">TradeHub B2B</Link>
        <div className="space-x-4">
          {isAuthenticated ? (
            <>
              <Link href="/marketplace">Marketplace</Link>
              <Link href="/onboarding">Verification</Link>
              {user?.role.includes('ROLE_ADMIN') && <Link href="/admin">Admin</Link>}
              <button onClick={logout} className="bg-red-600 px-3 py-1 rounded">Logout</button>
            </>
          ) : (
            <>
              <Link href="/login">Login</Link>
              <Link href="/register">Register</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export const AppLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  return (
    <AuthProvider>
      <div className="min-h-screen bg-gray-100">
        <Navbar />
        <main className="container mx-auto p-4">
          {children}
        </main>
      </div>
    </AuthProvider>
  );
};
