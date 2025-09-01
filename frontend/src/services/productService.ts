import axios from 'axios';
import { Product } from '../types/product';
import { getAuthHeader } from '../utils/auth';
import { ApiResponse, PageResponse } from '../types/api';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1';

interface ProductSearchParams {
  search?: string;
  status?: string;
  categoryId?: string;
  brandId?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export const getProducts = async (params?: ProductSearchParams): Promise<PageResponse<Product>> => {
  const response = await axios.get<ApiResponse<PageResponse<Product>>>(`${API_URL}/products`, {
    params,
    headers: getAuthHeader(),
  });
  return response.data.data;
};

export const getProduct = async (id: string): Promise<Product> => {
  const response = await axios.get<ApiResponse<Product>>(`${API_URL}/products/${id}`, {
    headers: getAuthHeader(),
  });
  return response.data.data;
};

export const getProductBySku = async (sku: string): Promise<Product> => {
  const response = await axios.get<ApiResponse<Product>>(`${API_URL}/products/sku/${sku}`, {
    headers: getAuthHeader(),
  });
  return response.data.data;
};

export interface CreateProductRequest {
  sku: string;
  name: string;
  description?: string;
  brandId: string;
  categoryId: string;
  unitOfMeasure: string;
  standardCost: number;
  listPrice: number;
  minOrderQuantity?: number;
  maxOrderQuantity?: number;
  reorderPoint?: number;
  isSerialized: boolean;
  isLotTracked: boolean;
  isExpiryTracked: boolean;
  weight?: number;
  dimensions?: string;
  barcode?: string;
  notes?: string;
}

export const createProduct = async (product: CreateProductRequest): Promise<Product> => {
  const response = await axios.post<ApiResponse<Product>>(
    `${API_URL}/products`,
    product,
    { headers: getAuthHeader() }
  );
  return response.data.data;
};

export interface UpdateProductRequest extends Partial<CreateProductRequest> {
  status?: string;
}

export const updateProduct = async (id: string, product: UpdateProductRequest): Promise<Product> => {
  const response = await axios.put<ApiResponse<Product>>(
    `${API_URL}/products/${id}`,
    product,
    { headers: getAuthHeader() }
  );
  return response.data.data;
};

export const deleteProduct = async (id: string): Promise<void> => {
  await axios.delete(`${API_URL}/products/${id}`, {
    headers: getAuthHeader(),
  });
};

export const updateProductStatus = async (id: string, status: string): Promise<void> => {
  await axios.patch(
    `${API_URL}/products/${id}/status`,
    { status },
    { headers: getAuthHeader() }
  );
};

export const getProductsByCategory = async (categoryId: string): Promise<Product[]> => {
  const response = await axios.get<ApiResponse<Product[]>>(
    `${API_URL}/products/category/${categoryId}`,
    { headers: getAuthHeader() }
  );
  return response.data.data;
};

export const getProductsByBrand = async (brandId: string): Promise<Product[]> => {
  const response = await axios.get<ApiResponse<Product[]>>(
    `${API_URL}/products/brand/${brandId}`,
    { headers: getAuthHeader() }
  );
  return response.data.data;
};

export const getLowStockProducts = async (): Promise<Product[]> => {
  const response = await axios.get<ApiResponse<Product[]>>(
    `${API_URL}/products/low-stock`,
    { headers: getAuthHeader() }
  );
  return response.data.data;
};
