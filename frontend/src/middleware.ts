import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

const PROTECTED_ROUTES = ['/dashboard', '/rfq', '/payments', '/shipments', '/trust', '/compliance'];
const AUTH_ROUTES = ['/login', '/register'];

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;
  
  // Note: Middleware runs on the server, so we can't access localStorage here.
  // In a real app, we'd use a cookie for the access token or session.
  // For now, we'll check for a 'session' cookie as a proxy.
  const hasSession = request.cookies.has('refresh_token');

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
