'use client';

import { useState, useRef } from 'react';
import { DocumentType, EntityType, documentApi } from '@/lib/api/verification-service';
import { CloudArrowUpIcon, CheckCircleIcon, XMarkIcon, DocumentIcon } from '@heroicons/react/24/outline';

interface DocumentUploadProps {
  documentType: DocumentType;
  entityType: EntityType;
  entityId: number;
  label: string;
  onUploadComplete: () => void;
  accept?: string;
}

export default function DocumentUpload({
  documentType,
  entityType,
  entityId,
  label,
  onUploadComplete,
  accept = 'image/jpeg,image/png,application/pdf'
}: DocumentUploadProps) {
  const [uploading, setUploading] = useState(false);
  const [uploaded, setUploaded] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fileName, setFileName] = useState<string | null>(null);
  const [dragActive, setDragActive] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);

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
    
    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      handleFile(e.dataTransfer.files[0]);
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      handleFile(e.target.files[0]);
    }
  };

  const handleFile = async (file: File) => {
    const maxSize = 10 * 1024 * 1024;
    if (file.size > maxSize) {
      setError('File size must be less than 10MB');
      return;
    }

    const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'application/pdf'];
    if (!allowedTypes.includes(file.type)) {
      setError('Only JPEG, PNG, GIF, and PDF files are allowed');
      return;
    }

    setUploading(true);
    setError(null);
    setFileName(file.name);

    try {
      await documentApi.upload(file, documentType, entityType, entityId);
      setUploaded(true);
      onUploadComplete();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to upload document');
      setFileName(null);
    } finally {
      setUploading(false);
    }
  };

  const handleRemove = () => {
    setUploaded(false);
    setFileName(null);
    setError(null);
    if (inputRef.current) {
      inputRef.current.value = '';
    }
  };

  if (uploaded) {
    return (
      <div className="border border-green-200 bg-green-50 rounded-lg p-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-green-100 rounded-lg flex items-center justify-center">
              <CheckCircleIcon className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="font-medium text-green-900">{label}</p>
              <p className="text-sm text-green-700">{fileName}</p>
            </div>
          </div>
          <button
            onClick={handleRemove}
            className="text-green-600 hover:text-green-800 p-1"
          >
            <XMarkIcon className="w-5 h-5" />
          </button>
        </div>
      </div>
    );
  }

  return (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>
      
      <div
        className={`border-2 border-dashed rounded-lg p-6 text-center transition-colors ${
          dragActive 
            ? 'border-primary-500 bg-primary-50' 
            : error 
              ? 'border-red-300 bg-red-50' 
              : 'border-gray-300 hover:border-gray-400'
        }`}
        onDragEnter={handleDrag}
        onDragLeave={handleDrag}
        onDragOver={handleDrag}
        onDrop={handleDrop}
      >
        <input
          ref={inputRef}
          type="file"
          accept={accept}
          onChange={handleChange}
          className="hidden"
          id={`upload-${documentType}`}
        />
        
        {uploading ? (
          <div className="py-4">
            <div className="animate-spin w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full mx-auto mb-2"></div>
            <p className="text-gray-600">Uploading {fileName}...</p>
          </div>
        ) : (
          <label htmlFor={`upload-${documentType}`} className="cursor-pointer">
            <CloudArrowUpIcon className="w-12 h-12 text-gray-400 mx-auto mb-2" />
            <p className="text-gray-600 mb-1">
              Drag and drop your file here, or{' '}
              <span className="text-primary-600 font-medium">browse</span>
            </p>
            <p className="text-sm text-gray-500">
              JPEG, PNG, GIF, or PDF (max 10MB)
            </p>
          </label>
        )}
      </div>
      
      {error && (
        <p className="mt-2 text-sm text-red-600">{error}</p>
      )}
    </div>
  );
}
