import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { api } from './api';

// Types
export interface User {
  id: number;
  email: string;
  name: string;
  role: 'ADMIN' | 'IMPORTER' | 'EXPORTER' | 'SHIPPING_COMPANY';
  companyId: number | null;
}

export interface AuthState {
  user: User | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
  
  // Actions
  login: (email: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  refreshToken: () => Promise<boolean>;
  clearError: () => void;
  setUser: (user: User | null) => void;
}

// Secure token storage (using memory + localStorage with encryption consideration)
class SecureTokenStorage {
  private static ACCESS_TOKEN_KEY = 'at';
  private static TOKEN_EXPIRY_KEY = 'te';
  
  static setAccessToken(token: string, expiresIn: number): void {
    // Store in memory and localStorage
    // In production, consider using HttpOnly cookies instead
    localStorage.setItem(this.ACCESS_TOKEN_KEY, token);
    localStorage.setItem(this.TOKEN_EXPIRY_KEY, String(Date.now() + expiresIn));
  }
  
  static getAccessToken(): string | null {
    const token = localStorage.getItem(this.ACCESS_TOKEN_KEY);
    const expiry = localStorage.getItem(this.TOKEN_EXPIRY_KEY);
    
    if (!token || !expiry) return null;
    
    // Check if token is expired
    if (Date.now() >= parseInt(expiry)) {
      this.clearTokens();
      return null;
    }
    
    return token;
  }
  
  static clearTokens(): void {
    localStorage.removeItem(this.ACCESS_TOKEN_KEY);
    localStorage.removeItem(this.TOKEN_EXPIRY_KEY);
  }
  
  static isTokenExpiringSoon(): boolean {
    const expiry = localStorage.getItem(this.TOKEN_EXPIRY_KEY);
    if (!expiry) return true;
    
    // Consider token expiring if less than 5 minutes left
    return Date.now() >= parseInt(expiry) - (5 * 60 * 1000);
  }
}

// Auth store with Zustand
export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      user: null,
      accessToken: null,
      isAuthenticated: false,
      isLoading: false,
      error: null,
      
      login: async (email: string, password: string) => {
        set({ isLoading: true, error: null });
        
        try {
          const response = await api.post('/auth/login', { email, password });
          const { accessToken, expiresIn, user } = response.data;
          
          // Store token securely
          SecureTokenStorage.setAccessToken(accessToken, expiresIn);
          
          // Update API client default header
          api.defaults.headers.common['Authorization'] = `Bearer ${accessToken}`;
          
          set({
            user,
            accessToken,
            isAuthenticated: true,
            isLoading: false,
            error: null
          });
        } catch (error: any) {
          const message = error.response?.data?.message || 'Login failed';
          set({ 
            isLoading: false, 
            error: message,
            isAuthenticated: false,
            user: null,
            accessToken: null
          });
          throw new Error(message);
        }
      },
      
      logout: async () => {
        try {
          await api.post('/auth/logout');
        } catch (error) {
          // Continue with logout even if API call fails
          console.error('Logout API error:', error);
        } finally {
          // Clear all auth state
          SecureTokenStorage.clearTokens();
          delete api.defaults.headers.common['Authorization'];
          
          set({
            user: null,
            accessToken: null,
            isAuthenticated: false,
            error: null
          });
        }
      },
      
      refreshToken: async () => {
        try {
          const response = await api.post('/auth/refresh');
          const { accessToken, expiresIn } = response.data;
          
          SecureTokenStorage.setAccessToken(accessToken, expiresIn);
          api.defaults.headers.common['Authorization'] = `Bearer ${accessToken}`;
          
          set({ accessToken });
          return true;
        } catch (error) {
          // Token refresh failed, logout
          get().logout();
          return false;
        }
      },
      
      clearError: () => set({ error: null }),
      
      setUser: (user: User | null) => set({ user })
    }),
    {
      name: 'auth-storage',
      partialize: (state) => ({ 
        user: state.user,
        isAuthenticated: state.isAuthenticated 
      })
    }
  )
);

// Initialize auth state from stored token
export const initializeAuth = () => {
  const token = SecureTokenStorage.getAccessToken();
  if (token) {
    api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    useAuthStore.setState({ accessToken: token, isAuthenticated: true });
    
    // Refresh token if expiring soon
    if (SecureTokenStorage.isTokenExpiringSoon()) {
      useAuthStore.getState().refreshToken();
    }
  }
};

// Auto-refresh token before expiration
let refreshInterval: NodeJS.Timeout | null = null;

export const startTokenRefresh = () => {
  if (refreshInterval) clearInterval(refreshInterval);
  
  // Check every minute if token needs refresh
  refreshInterval = setInterval(() => {
    const { isAuthenticated, refreshToken } = useAuthStore.getState();
    if (isAuthenticated && SecureTokenStorage.isTokenExpiringSoon()) {
      refreshToken();
    }
  }, 60000);
};

export const stopTokenRefresh = () => {
  if (refreshInterval) {
    clearInterval(refreshInterval);
    refreshInterval = null;
  }
};

// Role-based access helpers
export const hasRole = (user: User | null, ...roles: string[]): boolean => {
  if (!user) return false;
  return roles.includes(user.role);
};

export const isAdmin = (user: User | null): boolean => {
  return hasRole(user, 'ADMIN');
};

export const isImporter = (user: User | null): boolean => {
  return hasRole(user, 'IMPORTER');
};

export const isExporter = (user: User | null): boolean => {
  return hasRole(user, 'EXPORTER');
};

export const isShippingCompany = (user: User | null): boolean => {
  return hasRole(user, 'SHIPPING_COMPANY');
};

// Permission checks
export const canAccessCompany = (user: User | null, companyId: number): boolean => {
  if (!user) return false;
  if (isAdmin(user)) return true;
  return user.companyId === companyId;
};

export const canManageRFQ = (user: User | null): boolean => {
  return hasRole(user, 'IMPORTER', 'ADMIN');
};

export const canSubmitBid = (user: User | null): boolean => {
  return hasRole(user, 'EXPORTER', 'ADMIN');
};

export const canManageShipment = (user: User | null): boolean => {
  return hasRole(user, 'SHIPPING_COMPANY', 'ADMIN');
};
