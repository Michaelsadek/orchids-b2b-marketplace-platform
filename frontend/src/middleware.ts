import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

// Routes that require authentication
const PROTECTED_ROUTES = ['/dashboard', '/rfq', '/payments', '/shipments', '/trust', '/compliance'];

// Routes that require ADMIN role
const ADMIN_ROUTES = ['/admin'];

// Auth routes (login/register) - redirect away if already logged in
const AUTH_ROUTES = ['/login', '/register'];

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  // Check for session/auth tokens
  const hasSession = request.cookies.has('refresh_token');
  const userRole = request.cookies.get('user_role')?.value;

  // Admin routes require ADMIN role
  if (ADMIN_ROUTES.some(route => pathname.startsWith(route))) {
    // First check if user has a session
    if (!hasSession) {
      const url = new URL('/login', request.url);
      url.searchParams.set('callbackUrl', encodeURI(pathname));
      url.searchParams.set('error', 'admin_required');
      return NextResponse.redirect(url);
    }

    // Check if user has ADMIN role (if role cookie is set)
    // Note: In production, this should be verified server-side via JWT claims
    if (userRole && userRole !== 'ADMIN') {
      // User is logged in but not an admin
      const url = new URL('/dashboard', request.url);
      url.searchParams.set('error', 'unauthorized');
      return NextResponse.redirect(url);
    }

    return NextResponse.next();
  }

  // If trying to access a protected route without a session, redirect to login
  if (PROTECTED_ROUTES.some(route => pathname.startsWith(route)) && !hasSession) {
    const url = new URL('/login', request.url);
    url.searchParams.set('callbackUrl', encodeURI(pathname));
    return NextResponse.redirect(url);
  }

  // If trying to access auth routes while already logged in, redirect to dashboard
  if (AUTH_ROUTES.some(route => pathname.startsWith(route)) && hasSession) {
    return NextResponse.redirect(new URL('/dashboard', request.url));
  }

  return NextResponse.next();
}

export const config = {
  matcher: [
    /*
     * Match all request paths except for the ones starting with:
     * - api (API routes)
     * - _next/static (static files)
     * - _next/image (image optimization files)
     * - favicon.ico (favicon file)
     */
    '/((?!api|_next/static|_next/image|favicon.ico).*)',
  ],
};
