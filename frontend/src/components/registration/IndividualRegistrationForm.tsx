'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { Button, Input, Card } from '@/components/ui/UIKit';

// ============================================================
// INDIVIDUAL USER REGISTRATION
// Social login + email registration for individual users
// ============================================================

export const IndividualRegistrationForm: React.FC = () => {
    const router = useRouter();
    const [isLoading, setIsLoading] = useState(false);
    const [showEmailForm, setShowEmailForm] = useState(false);
    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
        confirmPassword: '',
        acceptTerms: false,
    });
    const [errors, setErrors] = useState<Record<string, string>>({});

    const handleSocialLogin = async (provider: 'google' | 'microsoft' | 'apple') => {
        setIsLoading(true);
        try {
            // Redirect to OAuth provider
            window.location.href = `/api/auth/oauth/${provider}`;
        } catch (error) {
            console.error('Social login failed:', error);
        } finally {
            setIsLoading(false);
        }
    };

    const validateForm = () => {
        const newErrors: Record<string, string> = {};

        if (!formData.name) newErrors.name = 'Name is required';
        if (!formData.email) newErrors.email = 'Email is required';
        else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
            newErrors.email = 'Invalid email format';
        }

        if (!formData.password) newErrors.password = 'Password is required';
        else if (formData.password.length < 8) {
            newErrors.password = 'Password must be at least 8 characters';
        }

        if (formData.password !== formData.confirmPassword) {
            newErrors.confirmPassword = 'Passwords do not match';
        }

        if (!formData.acceptTerms) {
            newErrors.acceptTerms = 'You must accept the terms';
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleEmailRegister = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!validateForm()) return;

        setIsLoading(true);
        try {
            // Simulate API call
            await new Promise(resolve => setTimeout(resolve, 1500));
            router.push('/dashboard');
        } catch (error) {
            console.error('Registration failed:', error);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex items-center justify-center p-4">
            <div className="w-full max-w-md">
                {/* Logo */}
                <div className="text-center mb-8">
                    <Link href="/" className="inline-flex items-center gap-3">
                        <div className="w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center">
                            <span className="text-white font-bold text-xl">T</span>
                        </div>
                        <span className="font-bold text-2xl text-gray-900">Teleport</span>
                    </Link>
                </div>

                <Card className="p-8">
                    <div className="text-center mb-8">
                        <h1 className="text-2xl font-bold text-gray-900">Create Your Account</h1>
                        <p className="text-gray-600 mt-2">
                            Join the world's largest B2B marketplace
                        </p>
                    </div>

                    {!showEmailForm ? (
                        <>
                            {/* Social Login Buttons */}
                            <div className="space-y-3">
                                <button
                                    onClick={() => handleSocialLogin('google')}
                                    disabled={isLoading}
                                    className="w-full flex items-center justify-center gap-3 px-4 py-3 border-2 border-gray-200 rounded-xl hover:bg-gray-50 transition-colors disabled:opacity-50"
                                >
                                    <svg className="w-5 h-5" viewBox="0 0 24 24">
                                        <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" />
                                        <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" />
                                        <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" />
                                        <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" />
                                    </svg>
                                    <span className="font-medium text-gray-700">Continue with Google</span>
                                </button>

                                <button
                                    onClick={() => handleSocialLogin('microsoft')}
                                    disabled={isLoading}
                                    className="w-full flex items-center justify-center gap-3 px-4 py-3 border-2 border-gray-200 rounded-xl hover:bg-gray-50 transition-colors disabled:opacity-50"
                                >
                                    <svg className="w-5 h-5" viewBox="0 0 24 24">
                                        <path fill="#F25022" d="M1 1h10v10H1z" />
                                        <path fill="#00A4EF" d="M1 13h10v10H1z" />
                                        <path fill="#7FBA00" d="M13 1h10v10H13z" />
                                        <path fill="#FFB900" d="M13 13h10v10H13z" />
                                    </svg>
                                    <span className="font-medium text-gray-700">Continue with Microsoft</span>
                                </button>

                                <button
                                    onClick={() => handleSocialLogin('apple')}
                                    disabled={isLoading}
                                    className="w-full flex items-center justify-center gap-3 px-4 py-3 border-2 border-gray-200 rounded-xl hover:bg-gray-50 transition-colors disabled:opacity-50"
                                >
                                    <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M17.569 12.625c-.021-2.309 1.887-3.421 1.973-3.475-1.074-1.571-2.747-1.786-3.343-1.812-1.423-.144-2.779.838-3.502.838-.722 0-1.839-.817-3.022-.795-1.556.023-2.991.904-3.792 2.297-1.617 2.805-.414 6.96 1.162 9.235.771 1.115 1.69 2.366 2.898 2.322 1.162-.047 1.601-.752 3.006-.752 1.406 0 1.798.752 3.024.728 1.251-.021 2.048-1.135 2.812-2.255.886-1.292 1.251-2.545 1.273-2.611-.028-.013-2.441-.937-2.465-3.72h-.024z" />
                                        <path d="M15.233 5.505c.641-.776 1.073-1.853.955-2.928-.923.037-2.041.615-2.703 1.391-.593.687-1.113 1.784-.973 2.837 1.032.08 2.085-.523 2.721-1.3z" />
                                    </svg>
                                    <span className="font-medium text-gray-700">Continue with Apple</span>
                                </button>
                            </div>

                            {/* Divider */}
                            <div className="flex items-center gap-4 my-6">
                                <div className="flex-1 h-px bg-gray-200" />
                                <span className="text-sm text-gray-500">or</span>
                                <div className="flex-1 h-px bg-gray-200" />
                            </div>

                            {/* Email Option */}
                            <Button
                                variant="outline"
                                fullWidth
                                onClick={() => setShowEmailForm(true)}
                            >
                                Continue with Email
                            </Button>
                        </>
                    ) : (
                        <>
                            {/* Email Registration Form */}
                            <form onSubmit={handleEmailRegister} className="space-y-4">
                                <Input
                                    label="Full Name"
                                    placeholder="John Doe"
                                    value={formData.name}
                                    onChange={(e) => setFormData(prev => ({ ...prev, name: e.target.value }))}
                                    error={errors.name}
                                    required
                                />

                                <Input
                                    label="Email"
                                    type="email"
                                    placeholder="john@example.com"
                                    value={formData.email}
                                    onChange={(e) => setFormData(prev => ({ ...prev, email: e.target.value }))}
                                    error={errors.email}
                                    required
                                />

                                <Input
                                    label="Password"
                                    type="password"
                                    placeholder="Create a password"
                                    value={formData.password}
                                    onChange={(e) => setFormData(prev => ({ ...prev, password: e.target.value }))}
                                    error={errors.password}
                                    hint="At least 8 characters"
                                    required
                                />

                                <Input
                                    label="Confirm Password"
                                    type="password"
                                    placeholder="Confirm your password"
                                    value={formData.confirmPassword}
                                    onChange={(e) => setFormData(prev => ({ ...prev, confirmPassword: e.target.value }))}
                                    error={errors.confirmPassword}
                                    required
                                />

                                <div className="flex items-start gap-3 pt-2">
                                    <input
                                        type="checkbox"
                                        id="terms"
                                        checked={formData.acceptTerms}
                                        onChange={(e) => setFormData(prev => ({ ...prev, acceptTerms: e.target.checked }))}
                                        className="w-4 h-4 mt-1 text-indigo-600 border-gray-300 rounded focus:ring-indigo-500"
                                    />
                                    <label htmlFor="terms" className="text-sm text-gray-600">
                                        I agree to the{' '}
                                        <Link href="/terms" className="text-indigo-600 hover:underline">Terms of Service</Link>
                                        {' '}and{' '}
                                        <Link href="/privacy" className="text-indigo-600 hover:underline">Privacy Policy</Link>
                                    </label>
                                </div>
                                {errors.acceptTerms && (
                                    <p className="text-sm text-red-600">{errors.acceptTerms}</p>
                                )}

                                <div className="pt-4 space-y-3">
                                    <Button
                                        type="submit"
                                        variant="primary"
                                        fullWidth
                                        loading={isLoading}
                                    >
                                        Create Account
                                    </Button>

                                    <Button
                                        type="button"
                                        variant="ghost"
                                        fullWidth
                                        onClick={() => setShowEmailForm(false)}
                                    >
                                        Back to social login
                                    </Button>
                                </div>
                            </form>
                        </>
                    )}

                    {/* Company Registration Link */}
                    <div className="mt-6 pt-6 border-t border-gray-100 text-center">
                        <p className="text-sm text-gray-600 mb-3">
                            Registering a company?
                        </p>
                        <Link href="/register/company">
                            <Button variant="secondary" size="sm">
                                <svg className="w-4 h-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
                                </svg>
                                Company Registration
                            </Button>
                        </Link>
                    </div>

                    {/* Login Link */}
                    <p className="text-center mt-6 text-gray-600">
                        Already have an account?{' '}
                        <Link href="/login" className="text-indigo-600 font-medium hover:text-indigo-500">
                            Sign in
                        </Link>
                    </p>
                </Card>
            </div>
        </div>
    );
};

export default IndividualRegistrationForm;
