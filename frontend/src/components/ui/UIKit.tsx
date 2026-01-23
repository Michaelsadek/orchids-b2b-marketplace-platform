'use client';

/**
 * TELEPORT B2B MARKETPLACE - UI COMPONENT LIBRARY
 * Production-ready, accessible, and enterprise-grade components
 */

import React, { forwardRef, ReactNode, ButtonHTMLAttributes, InputHTMLAttributes } from 'react';
import Link from 'next/link';

// ============================================================
// BUTTON COMPONENT
// ============================================================

type ButtonVariant = 'primary' | 'secondary' | 'accent' | 'outline' | 'ghost' | 'danger';
type ButtonSize = 'sm' | 'md' | 'lg';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
    variant?: ButtonVariant;
    size?: ButtonSize;
    loading?: boolean;
    icon?: ReactNode;
    iconPosition?: 'left' | 'right';
    fullWidth?: boolean;
}

const buttonVariants: Record<ButtonVariant, string> = {
    primary: 'bg-primary-500 text-white hover:bg-primary-600 focus:ring-primary-400 shadow-md hover:shadow-lg',
    secondary: 'bg-gray-100 text-gray-700 hover:bg-gray-200 focus:ring-gray-300',
    accent: 'bg-teal-600 text-white hover:bg-teal-700 focus:ring-teal-500 shadow-md hover:shadow-lg',
    outline: 'border-2 border-gray-200 text-gray-700 hover:bg-gray-50 focus:ring-gray-200',
    ghost: 'text-gray-600 hover:bg-gray-100 focus:ring-gray-200',
    danger: 'bg-red-600 text-white hover:bg-red-700 focus:ring-red-500',
};

const buttonSizes: Record<ButtonSize, string> = {
    sm: 'px-3 py-1.5 text-xs rounded-lg',
    md: 'px-4 py-2.5 text-sm rounded-xl',
    lg: 'px-6 py-3 text-base rounded-xl',
};

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
    ({
        variant = 'primary',
        size = 'md',
        loading = false,
        icon,
        iconPosition = 'left',
        fullWidth = false,
        children,
        className = '',
        disabled,
        ...props
    }, ref) => {
        return (
            <button
                ref={ref}
                className={`
          inline-flex items-center justify-center gap-2 font-medium 
          transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2
          disabled:opacity-50 disabled:cursor-not-allowed
          ${buttonVariants[variant]}
          ${buttonSizes[size]}
          ${fullWidth ? 'w-full' : ''}
          ${className}
        `}
                disabled={disabled || loading}
                {...props}
            >
                {loading && (
                    <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24">
                        <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" opacity="0.25" />
                        <path fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" opacity="0.75" />
                    </svg>
                )}
                {!loading && icon && iconPosition === 'left' && icon}
                {children}
                {!loading && icon && iconPosition === 'right' && icon}
            </button>
        );
    }
);

Button.displayName = 'Button';

// ============================================================
// INPUT COMPONENT
// ============================================================

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
    label?: string;
    error?: string;
    hint?: string;
    icon?: ReactNode;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
    ({ label, error, hint, icon, className = '', ...props }, ref) => {
        return (
            <div className="w-full">
                {label && (
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        {label}
                        {props.required && <span className="text-red-500 ml-1">*</span>}
                    </label>
                )}
                <div className="relative">
                    {icon && (
                        <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
                            {icon}
                        </div>
                    )}
                    <input
                        ref={ref}
                        className={`
              w-full px-4 py-3 rounded-xl border bg-white text-gray-900 
              placeholder-gray-400 focus:outline-none focus:ring-2 
              focus:border-transparent transition-all duration-200
              ${icon ? 'pl-10' : ''}
              ${error
                                ? 'border-red-300 focus:ring-red-500'
                                : 'border-gray-200 focus:ring-primary-500'
                            }
              ${className}
            `}
                        {...props}
                    />
                </div>
                {error && (
                    <p className="mt-1.5 text-sm text-red-600 flex items-center gap-1">
                        <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                            <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                        </svg>
                        {error}
                    </p>
                )}
                {hint && !error && (
                    <p className="mt-1.5 text-sm text-gray-500">{hint}</p>
                )}
            </div>
        );
    }
);

Input.displayName = 'Input';

// ============================================================
// CARD COMPONENT
// ============================================================

interface CardProps {
    children: ReactNode;
    className?: string;
    interactive?: boolean;
    elevated?: boolean;
    padding?: 'none' | 'sm' | 'md' | 'lg';
    onClick?: () => void;
}

const cardPadding = {
    none: '',
    sm: 'p-4',
    md: 'p-6',
    lg: 'p-8',
};

export const Card: React.FC<CardProps> = ({
    children,
    className = '',
    interactive = false,
    elevated = false,
    padding = 'md',
    onClick
}) => {
    return (
        <div
            className={`
        bg-white rounded-2xl 
        ${elevated ? 'shadow-lg' : 'border border-gray-100 shadow-sm'}
        ${interactive ? 'hover:shadow-xl hover:-translate-y-1 cursor-pointer' : ''}
        ${cardPadding[padding]}
        transition-all duration-300
        ${className}
      `}
            onClick={onClick}
        >
            {children}
        </div>
    );
};

// ============================================================
// BADGE COMPONENT
// ============================================================

type BadgeVariant = 'default' | 'verified' | 'pending' | 'rejected' | 'new' | 'success' | 'warning' | 'error';

interface BadgeProps {
    children: ReactNode;
    variant?: BadgeVariant;
    icon?: ReactNode;
    dot?: boolean;
    size?: 'sm' | 'md';
}

const badgeVariants: Record<BadgeVariant, string> = {
    default: 'bg-gray-100 text-gray-700',
    verified: 'bg-teal-100 text-teal-700',
    pending: 'bg-amber-100 text-amber-700',
    rejected: 'bg-red-100 text-red-700',
    new: 'bg-primary-100 text-primary-700',
    success: 'bg-green-100 text-green-700',
    warning: 'bg-yellow-100 text-yellow-700',
    error: 'bg-red-100 text-red-700',
};

const badgeDots: Record<BadgeVariant, string> = {
    default: 'bg-gray-400',
    verified: 'bg-teal-500',
    pending: 'bg-amber-500',
    rejected: 'bg-red-500',
    new: 'bg-primary-500',
    success: 'bg-green-500',
    warning: 'bg-yellow-500',
    error: 'bg-red-500',
};

export const Badge: React.FC<BadgeProps> = ({
    children,
    variant = 'default',
    icon,
    dot = false,
    size = 'md'
}) => {
    return (
        <span className={`
      inline-flex items-center gap-1.5 rounded-full font-medium
      ${badgeVariants[variant]}
      ${size === 'sm' ? 'px-2 py-0.5 text-xs' : 'px-2.5 py-1 text-xs'}
    `}>
            {dot && <span className={`w-1.5 h-1.5 rounded-full ${badgeDots[variant]}`} />}
            {icon}
            {children}
        </span>
    );
};

// ============================================================
// VERIFICATION BADGE COMPONENT
// ============================================================

type VerificationStatus = 'VERIFIED' | 'PENDING' | 'NOT_STARTED' | 'REJECTED' | 'IN_PROGRESS';

interface VerificationBadgeProps {
    status: VerificationStatus;
    showLabel?: boolean;
    size?: 'sm' | 'md' | 'lg';
}

const verificationConfig: Record<VerificationStatus, { label: string; icon: ReactNode; variant: BadgeVariant }> = {
    VERIFIED: {
        label: 'Verified',
        variant: 'verified',
        icon: (
            <svg className="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                <path fillRule="evenodd" d="M6.267 3.455a3.066 3.066 0 001.745-.723 3.066 3.066 0 013.976 0 3.066 3.066 0 001.745.723 3.066 3.066 0 012.812 2.812c.051.643.304 1.254.723 1.745a3.066 3.066 0 010 3.976 3.066 3.066 0 00-.723 1.745 3.066 3.066 0 01-2.812 2.812 3.066 3.066 0 00-1.745.723 3.066 3.066 0 01-3.976 0 3.066 3.066 0 00-1.745-.723 3.066 3.066 0 01-2.812-2.812 3.066 3.066 0 00-.723-1.745 3.066 3.066 0 010-3.976 3.066 3.066 0 00.723-1.745 3.066 3.066 0 012.812-2.812zm7.44 5.252a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
            </svg>
        ),
    },
    PENDING: {
        label: 'Pending Review',
        variant: 'pending',
        icon: (
            <svg className="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" clipRule="evenodd" />
            </svg>
        ),
    },
    IN_PROGRESS: {
        label: 'In Progress',
        variant: 'pending',
        icon: (
            <svg className="w-3.5 h-3.5 animate-spin" fill="none" viewBox="0 0 24 24">
                <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" opacity="0.25" />
                <path fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" opacity="0.75" />
            </svg>
        ),
    },
    NOT_STARTED: {
        label: 'Not Started',
        variant: 'default',
        icon: (
            <svg className="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-11a1 1 0 10-2 0v3.586L7.707 9.293a1 1 0 00-1.414 1.414l3 3a1 1 0 001.414 0l3-3a1 1 0 00-1.414-1.414L11 10.586V7z" clipRule="evenodd" />
            </svg>
        ),
    },
    REJECTED: {
        label: 'Rejected',
        variant: 'rejected',
        icon: (
            <svg className="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
            </svg>
        ),
    },
};

export const VerificationBadge: React.FC<VerificationBadgeProps> = ({
    status,
    showLabel = true,
    size = 'md'
}) => {
    const config = verificationConfig[status];

    return (
        <Badge variant={config.variant} icon={config.icon} size={size === 'lg' ? 'md' : 'sm'}>
            {showLabel && config.label}
        </Badge>
    );
};

// ============================================================
// PROGRESS STEPS COMPONENT
// ============================================================

interface Step {
    id: string;
    label: string;
    description?: string;
}

interface ProgressStepsProps {
    steps: Step[];
    currentStep: number;
    onStepClick?: (stepIndex: number) => void;
}

export const ProgressSteps: React.FC<ProgressStepsProps> = ({ steps, currentStep, onStepClick }) => {
    return (
        <div className="w-full">
            <div className="flex items-center justify-between">
                {steps.map((step, index) => (
                    <React.Fragment key={step.id}>
                        {/* Step Circle */}
                        <div
                            className={`
                flex flex-col items-center relative
                ${onStepClick ? 'cursor-pointer' : ''}
              `}
                            onClick={() => onStepClick?.(index)}
                        >
                            <div className={`
                w-10 h-10 rounded-full flex items-center justify-center font-semibold text-sm
                transition-all duration-300
                ${index < currentStep
                                    ? 'bg-primary-500 text-white'
                                    : index === currentStep
                                        ? 'bg-primary-500 text-white ring-4 ring-primary-100'
                                        : 'bg-gray-100 text-gray-400'
                                }
              `}>
                                {index < currentStep ? (
                                    <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                                        <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                                    </svg>
                                ) : (
                                    index + 1
                                )}
                            </div>
                            <div className="mt-3 text-center">
                                <p className={`text-sm font-medium ${index <= currentStep ? 'text-gray-900' : 'text-gray-400'}`}>
                                    {step.label}
                                </p>
                                {step.description && (
                                    <p className="text-xs text-gray-500 mt-0.5 max-w-[120px]">{step.description}</p>
                                )}
                            </div>
                        </div>

                        {/* Connector */}
                        {index < steps.length - 1 && (
                            <div className="flex-1 mx-4 mt-[-24px]">
                                <div className={`
                  h-0.5 w-full transition-all duration-300
                  ${index < currentStep ? 'bg-primary-500' : 'bg-gray-200'}
                `} />
                            </div>
                        )}
                    </React.Fragment>
                ))}
            </div>
        </div>
    );
};

// ============================================================
// FILE UPLOAD COMPONENT
// ============================================================

interface FileUploadProps {
    label?: string;
    accept?: string;
    multiple?: boolean;
    maxSize?: number; // in MB
    onUpload: (files: File[]) => void;
    uploading?: boolean;
    error?: string;
    hint?: string;
}

export const FileUpload: React.FC<FileUploadProps> = ({
    label,
    accept = '*',
    multiple = false,
    maxSize = 10,
    onUpload,
    uploading = false,
    error,
    hint,
}) => {
    const [dragActive, setDragActive] = React.useState(false);
    const inputRef = React.useRef<HTMLInputElement>(null);

    const handleDrag = (e: React.DragEvent) => {
        e.preventDefault();
        e.stopPropagation();
        if (e.type === 'dragenter' || e.type === 'dragover') {
            setDragActive(true);
        } else if (e.type === 'dragleave') {
            setDragActive(false);
        }
    };

    const handleDrop = (e: React.DragEvent) => {
        e.preventDefault();
        e.stopPropagation();
        setDragActive(false);

        if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
            handleFiles(Array.from(e.dataTransfer.files));
        }
    };

    const handleFiles = (files: File[]) => {
        const validFiles = files.filter(file => file.size <= maxSize * 1024 * 1024);
        if (validFiles.length > 0) {
            onUpload(multiple ? validFiles : [validFiles[0]]);
        }
    };

    return (
        <div>
            {label && (
                <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>
            )}
            <div
                className={`
          relative border-2 border-dashed rounded-xl p-8 text-center transition-all duration-200
          ${dragActive ? 'border-primary-500 bg-primary-50' : 'border-gray-200 hover:border-gray-300'}
          ${error ? 'border-red-300 bg-red-50' : ''}
          ${uploading ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer'}
        `}
                onDragEnter={handleDrag}
                onDragLeave={handleDrag}
                onDragOver={handleDrag}
                onDrop={handleDrop}
                onClick={() => !uploading && inputRef.current?.click()}
            >
                <input
                    ref={inputRef}
                    type="file"
                    accept={accept}
                    multiple={multiple}
                    className="hidden"
                    onChange={(e) => e.target.files && handleFiles(Array.from(e.target.files))}
                    disabled={uploading}
                />

                <div className="flex flex-col items-center">
                    {uploading ? (
                        <svg className="w-12 h-12 text-primary-500 animate-spin" fill="none" viewBox="0 0 24 24">
                            <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" opacity="0.25" />
                            <path fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" opacity="0.75" />
                        </svg>
                    ) : (
                        <svg className="w-12 h-12 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                        </svg>
                    )}

                    <p className="mt-4 text-sm text-gray-600">
                        <span className="font-semibold text-primary-500">Click to upload</span> or drag and drop
                    </p>
                    <p className="mt-1 text-xs text-gray-500">
                        {hint || `Max file size: ${maxSize}MB`}
                    </p>
                </div>
            </div>

            {error && (
                <p className="mt-2 text-sm text-red-600 flex items-center gap-1">
                    <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                        <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                    </svg>
                    {error}
                </p>
            )}
        </div>
    );
};

// ============================================================
// EMPTY STATE COMPONENT
// ============================================================

interface EmptyStateProps {
    icon?: ReactNode;
    title: string;
    description?: string;
    action?: {
        label: string;
        onClick: () => void;
    };
}

export const EmptyState: React.FC<EmptyStateProps> = ({ icon, title, description, action }) => {
    return (
        <div className="flex flex-col items-center justify-center py-16 px-4 text-center">
            {icon && (
                <div className="w-16 h-16 rounded-full bg-gray-100 flex items-center justify-center text-gray-400 mb-4">
                    {icon}
                </div>
            )}
            <h3 className="text-lg font-semibold text-gray-900">{title}</h3>
            {description && (
                <p className="mt-2 text-sm text-gray-500 max-w-sm">{description}</p>
            )}
            {action && (
                <Button variant="primary" className="mt-6" onClick={action.onClick}>
                    {action.label}
                </Button>
            )}
        </div>
    );
};

// ============================================================
// STAT CARD COMPONENT
// ============================================================

interface StatCardProps {
    label: string;
    value: string | number;
    change?: {
        value: number;
        trend: 'up' | 'down' | 'neutral';
    };
    icon?: ReactNode;
}

export const StatCard: React.FC<StatCardProps> = ({ label, value, change, icon }) => {
    return (
        <Card padding="md" className="relative overflow-hidden">
            <div className="flex items-start justify-between">
                <div>
                    <p className="text-sm font-medium text-gray-500">{label}</p>
                    <p className="mt-2 text-3xl font-bold text-gray-900">{value}</p>
                    {change && (
                        <div className={`mt-2 flex items-center text-sm ${change.trend === 'up' ? 'text-green-600' :
                            change.trend === 'down' ? 'text-red-600' : 'text-gray-500'
                            }`}>
                            {change.trend === 'up' && (
                                <svg className="w-4 h-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                                    <path fillRule="evenodd" d="M5.293 9.707a1 1 0 010-1.414l4-4a1 1 0 011.414 0l4 4a1 1 0 01-1.414 1.414L11 7.414V15a1 1 0 11-2 0V7.414L6.707 9.707a1 1 0 01-1.414 0z" clipRule="evenodd" />
                                </svg>
                            )}
                            {change.trend === 'down' && (
                                <svg className="w-4 h-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                                    <path fillRule="evenodd" d="M14.707 10.293a1 1 0 010 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 111.414-1.414L9 12.586V5a1 1 0 012 0v7.586l2.293-2.293a1 1 0 011.414 0z" clipRule="evenodd" />
                                </svg>
                            )}
                            <span>{Math.abs(change.value)}%</span>
                        </div>
                    )}
                </div>
                {icon && (
                    <div className="p-3 rounded-xl bg-primary-50 text-primary-500">
                        {icon}
                    </div>
                )}
            </div>
        </Card>
    );
};

// ============================================================
// AVATAR COMPONENT
// ============================================================

interface AvatarProps {
    src?: string;
    name?: string;
    size?: 'sm' | 'md' | 'lg' | 'xl';
    verified?: boolean;
}

const avatarSizes = {
    sm: 'w-8 h-8 text-xs',
    md: 'w-10 h-10 text-sm',
    lg: 'w-12 h-12 text-base',
    xl: 'w-16 h-16 text-lg',
};

export const Avatar: React.FC<AvatarProps> = ({ src, name, size = 'md', verified = false }) => {
    const initials = name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2) || '?';

    return (
        <div className="relative inline-block">
            {src ? (
                <img
                    src={src}
                    alt={name || 'Avatar'}
                    className={`${avatarSizes[size]} rounded-full object-cover ring-2 ring-white`}
                />
            ) : (
                <div className={`
          ${avatarSizes[size]} rounded-full bg-gradient-to-br from-primary-500 to-primary-700 
          flex items-center justify-center text-white font-semibold ring-2 ring-white
        `}>
                    {initials}
                </div>
            )}
            {verified && (
                <div className="absolute -bottom-0.5 -right-0.5 w-4 h-4 bg-teal-500 rounded-full flex items-center justify-center ring-2 ring-white">
                    <svg className="w-2.5 h-2.5 text-white" fill="currentColor" viewBox="0 0 20 20">
                        <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                    </svg>
                </div>
            )}
        </div>
    );
};

// ============================================================
// LOADING SPINNER
// ============================================================

interface LoadingSpinnerProps {
    size?: 'sm' | 'md' | 'lg';
    className?: string;
}

const spinnerSizes = {
    sm: 'w-4 h-4',
    md: 'w-8 h-8',
    lg: 'w-12 h-12',
};

export const LoadingSpinner: React.FC<LoadingSpinnerProps> = ({ size = 'md', className = '' }) => {
    return (
        <svg
            className={`animate-spin text-primary-500 ${spinnerSizes[size]} ${className}`}
            fill="none"
            viewBox="0 0 24 24"
        >
            <circle cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" opacity="0.25" />
            <path fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" opacity="0.75" />
        </svg>
    );
};

// ============================================================
// SKELETON LOADER
// ============================================================

interface SkeletonProps {
    className?: string;
    variant?: 'text' | 'circular' | 'rectangular';
    width?: string | number;
    height?: string | number;
}

export const Skeleton: React.FC<SkeletonProps> = ({
    className = '',
    variant = 'rectangular',
    width,
    height
}) => {
    const variantClasses = {
        text: 'rounded h-4',
        circular: 'rounded-full',
        rectangular: 'rounded-lg',
    };

    return (
        <div
            className={`
        bg-gradient-to-r from-gray-200 via-gray-100 to-gray-200 
        bg-[length:1000px_100%] animate-[shimmer_2s_infinite_linear]
        ${variantClasses[variant]}
        ${className}
      `}
            style={{ width, height }}
        />
    );
};

// ============================================================
// CONTAINER COMPONENT
// ============================================================

interface ContainerProps {
    children: ReactNode;
    size?: 'sm' | 'md' | 'lg' | 'xl' | 'full';
    className?: string;
}

const containerSizes = {
    sm: 'max-w-3xl',
    md: 'max-w-5xl',
    lg: 'max-w-7xl',
    xl: 'max-w-[1440px]',
    full: 'max-w-full',
};

export const Container: React.FC<ContainerProps> = ({ children, size = 'lg', className = '' }) => {
    return (
        <div className={`mx-auto px-4 sm:px-6 lg:px-8 ${containerSizes[size]} ${className}`}>
            {children}
        </div>
    );
};

export default {
    Button,
    Input,
    Card,
    Badge,
    VerificationBadge,
    ProgressSteps,
    FileUpload,
    EmptyState,
    StatCard,
    Avatar,
    LoadingSpinner,
    Skeleton,
    Container,
};
