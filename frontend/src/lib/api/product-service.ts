import { api } from '../api';

export interface Product {
  id: number;
  companyId: number;
  companyName: string;
  title: string;
  description: string;
  categoryId: number;
  categoryName: string;
  images: string[];
  videos: string[];
  priceMin: number;
  priceMax: number;
  currency: string;
  moq: number;
  originCountry: string;
  hsCode: string;
  specifications: Record<string, string>;
  isPromoted: boolean;
  promotedUntil: string | null;
  isActive: boolean;
  viewCount: number;
  createdAt: string;
}

export interface ProductSearchRequest {
  query?: string;
  categoryId?: number;
  country?: string;
  minPrice?: number;
  maxPrice?: number;
  minMoq?: number;
  maxMoq?: number;
  verified?: boolean;
  sortBy?: string;
  sortDir?: string;
  page?: number;
  size?: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface CreateProductRequest {
  title: string;
  description?: string;
  categoryId?: number;
  images?: string[];
  videos?: string[];
  priceMin: number;
  priceMax?: number;
  currency?: string;
  moq?: number;
  originCountry?: string;
  hsCode?: string;
  specifications?: Record<string, string>;
}

export interface UpdateProductRequest {
  title?: string;
  description?: string;
  categoryId?: number;
  images?: string[];
  videos?: string[];
  priceMin?: number;
  priceMax?: number;
  currency?: string;
  moq?: number;
  originCountry?: string;
  hsCode?: string;
  specifications?: Record<string, string>;
  isActive?: boolean;
}

export interface Category {
  id: number;
  name: string;
  slug: string;
  parentId: number | null;
  children?: Category[];
}

export const productApi = {
  getProducts: (page = 0, size = 20, sortBy = 'createdAt', sortDir = 'desc') =>
    api.get<ApiResponse<PageResponse<Product>>>(`/products?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`),

  getProductById: (id: number) =>
    api.get<ApiResponse<Product>>(`/products/${id}`),

  getProductsByCompany: (companyId: number, page = 0, size = 20) =>
    api.get<ApiResponse<PageResponse<Product>>>(`/products/company/${companyId}?page=${page}&size=${size}`),

  getProductsByCategory: (categoryId: number, page = 0, size = 20) =>
    api.get<ApiResponse<PageResponse<Product>>>(`/products/category/${categoryId}?page=${page}&size=${size}`),

  searchProducts: (request: ProductSearchRequest) =>
    api.post<ApiResponse<PageResponse<Product>>>('/products/search', request),

  getFeaturedProducts: () =>
    api.get<ApiResponse<Product[]>>('/products/featured'),

  createProduct: (data: CreateProductRequest) =>
    api.post<ApiResponse<Product>>('/products', data),

  updateProduct: (id: number, data: UpdateProductRequest) =>
    api.put<ApiResponse<Product>>(`/products/${id}`, data),

  deleteProduct: (id: number) =>
    api.delete<ApiResponse<void>>(`/products/${id}`),

  getCategories: () =>
    api.get<ApiResponse<Category[]>>('/categories'),
};
