'use client';

import React, { createContext, useContext, useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';

interface User {
  id: string;
  email: string;
  name?: string;
  role: string | string[];
}

interface AuthContextType {
  user: User | null;
  token: string | null;
  login: (token: string, refreshToken: string, user: User) => void;
  logout: () => void;
  isAuthenticated: boolean;
  isAdmin: boolean;
  isLoading: boolean;
}

// Cookie utility functions
function setCookie(name: string, value: string, days = 7) {
  const expires = new Date(Date.now() + days * 864e5).toUTCString();
  document.cookie = `${name}=${encodeURIComponent(value)}; expires=${expires}; path=/; SameSite=Lax`;
}

function deleteCookie(name: string) {
  document.cookie = `${name}=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/`;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [mounted, setMounted] = useState(false);
  const router = useRouter();

  // Mark as mounted after hydration
  useEffect(() => {
    setMounted(true);
  }, []);

  // Load stored auth data after mount
  useEffect(() => {
    if (!mounted) return;

    try {
      const storedToken = localStorage.getItem('token');
      const storedUser = localStorage.getItem('user');
      if (storedToken && storedUser) {
        setToken(storedToken);
        const parsedUser = JSON.parse(storedUser);
        setUser(parsedUser);

        // Re-set cookies on page load for middleware
        setCookie('refresh_token', storedToken);
        const role = Array.isArray(parsedUser.role) ? parsedUser.role[0] : parsedUser.role;
        setCookie('user_role', role);
      }
    } catch (error) {
      console.error('Error loading auth state:', error);
    } finally {
      setIsLoading(false);
    }
  }, [mounted]);

  const login = (accessToken: string, refreshToken: string, userData: User) => {
    setToken(accessToken);
    setUser(userData);

    // Store in localStorage
    localStorage.setItem('token', accessToken);
    localStorage.setItem('user', JSON.stringify(userData));

    // Set cookies for middleware
    setCookie('refresh_token', refreshToken);
    const role = Array.isArray(userData.role) ? userData.role[0] : userData.role;
    setCookie('user_role', role);

    // Redirect based on role
    if (role === 'ADMIN') {
      router.push('/admin/enterprise');
    } else {
      router.push('/dashboard');
    }
  };

  const logout = () => {
    setToken(null);
    setUser(null);

    // Clear localStorage
    localStorage.removeItem('token');
    localStorage.removeItem('user');

    // Clear cookies
    deleteCookie('refresh_token');
    deleteCookie('user_role');

    router.push('/login');
  };

  const isAdmin = user ? (Array.isArray(user.role) ? user.role.includes('ADMIN') : user.role === 'ADMIN') : false;

  // Prevent hydration mismatch by only rendering after mount
  if (!mounted) {
    return (
      <AuthContext.Provider value={{
        user: null,
        token: null,
        login,
        logout,
        isAuthenticated: false,
        isAdmin: false,
        isLoading: true
      }}>
        {children}
      </AuthContext.Provider>
    );
  }

  return (
    <AuthContext.Provider value={{
      user,
      token,
      login,
      logout,
      isAuthenticated: !!token,
      isAdmin,
      isLoading
    }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

