'use client';

import { useEffect, ReactNode } from 'react';
import { useRouter, usePathname } from 'next/navigation';
import { useAuthStore, User, hasRole, initializeAuth, startTokenRefresh, stopTokenRefresh } from '@/lib/auth';

interface ProtectedRouteProps {
  children: ReactNode;
  requiredRoles?: string[];
  fallbackPath?: string;
}

/**
 * Protects routes that require authentication.
 * Redirects to login if user is not authenticated.
 */
export function ProtectedRoute({ 
  children, 
  requiredRoles = [], 
  fallbackPath = '/login' 
}: ProtectedRouteProps) {
  const router = useRouter();
  const pathname = usePathname();
  const { isAuthenticated, user, isLoading } = useAuthStore();
  
  useEffect(() => {
    // Initialize auth on mount
    initializeAuth();
    
    if (isAuthenticated) {
      startTokenRefresh();
    }
    
    return () => {
      stopTokenRefresh();
    };
  }, [isAuthenticated]);
  
  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      // Save the current path to redirect back after login
      sessionStorage.setItem('redirectAfterLogin', pathname);
      router.push(fallbackPath);
    }
  }, [isAuthenticated, isLoading, router, pathname, fallbackPath]);
  
  useEffect(() => {
    // Check role-based access
    if (isAuthenticated && requiredRoles.length > 0 && !hasRole(user, ...requiredRoles)) {
      router.push('/unauthorized');
    }
  }, [isAuthenticated, user, requiredRoles, router]);
  
  // Show loading state
  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }
  
  // Don't render children if not authenticated or unauthorized
  if (!isAuthenticated) {
    return null;
  }
  
  if (requiredRoles.length > 0 && !hasRole(user, ...requiredRoles)) {
    return null;
  }
  
  return <>{children}</>;
}

/**
 * Component that renders only for specific roles.
 */
export function RoleGate({ 
  children, 
  roles, 
  fallback = null 
}: { 
  children: ReactNode; 
  roles: string[]; 
  fallback?: ReactNode;
}) {
  const { user } = useAuthStore();
  
  if (!user || !hasRole(user, ...roles)) {
    return <>{fallback}</>;
  }
  
  return <>{children}</>;
}

/**
 * Component that renders only for authenticated users.
 */
export function AuthenticatedOnly({ 
  children, 
  fallback = null 
}: { 
  children: ReactNode; 
  fallback?: ReactNode;
}) {
  const { isAuthenticated } = useAuthStore();
  
  if (!isAuthenticated) {
    return <>{fallback}</>;
  }
  
  return <>{children}</>;
}

/**
 * Component that renders only for guests (unauthenticated users).
 */
export function GuestOnly({ 
  children, 
  redirectTo = '/dashboard' 
}: { 
  children: ReactNode; 
  redirectTo?: string;
}) {
  const router = useRouter();
  const { isAuthenticated, isLoading } = useAuthStore();
  
  useEffect(() => {
    if (!isLoading && isAuthenticated) {
      router.push(redirectTo);
    }
  }, [isAuthenticated, isLoading, router, redirectTo]);
  
  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }
  
  if (isAuthenticated) {
    return null;
  }
  
  return <>{children}</>;
}

/**
 * Higher-order component for protecting pages.
 */
export function withAuth<P extends object>(
  Component: React.ComponentType<P>,
  requiredRoles?: string[]
) {
  return function AuthenticatedComponent(props: P) {
    return (
      <ProtectedRoute requiredRoles={requiredRoles}>
        <Component {...props} />
      </ProtectedRoute>
    );
  };
}

/**
 * Hook for checking permissions in components.
 */
export function usePermissions() {
  const { user, isAuthenticated } = useAuthStore();
  
  return {
    isAuthenticated,
    user,
    hasRole: (...roles: string[]) => hasRole(user, ...roles),
    isAdmin: hasRole(user, 'ADMIN'),
    isImporter: hasRole(user, 'IMPORTER'),
    isExporter: hasRole(user, 'EXPORTER'),
    isShippingCompany: hasRole(user, 'SHIPPING_COMPANY'),
    canAccessCompany: (companyId: number) => {
      if (!user) return false;
      if (hasRole(user, 'ADMIN')) return true;
      return user.companyId === companyId;
    }
  };
}

/**
 * Redirect after successful login.
 */
export function useLoginRedirect() {
  const router = useRouter();
  const { isAuthenticated } = useAuthStore();
  
  useEffect(() => {
    if (isAuthenticated) {
      const redirectPath = sessionStorage.getItem('redirectAfterLogin') || '/dashboard';
      sessionStorage.removeItem('redirectAfterLogin');
      router.push(redirectPath);
    }
  }, [isAuthenticated, router]);
}
