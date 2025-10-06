import { api } from './api'

export interface ApiResponse<T> {
  success: boolean
  data: T
  message?: string
}

export interface Page<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export interface ProductResponse {
  id: string
  sku: string
  name: string
  description?: string
  brandId?: string
  brandName?: string
  categoryId?: string
  categoryName?: string
  unitOfMeasure?: string
  costingMethod?: string
  standardCost?: number
  listPrice?: number
  minOrderQuantity?: number
  maxOrderQuantity?: number
  reorderPoint?: number
  economicOrderQuantity?: number
  leadTimeDays?: number
  isSerialized?: boolean
  isLotTracked?: boolean
  isExpiryTracked?: boolean
  shelfLifeDays?: number
  weight?: number
  dimensions?: string
  status?: string
  createdAt?: string
  updatedAt?: string
}

export interface ProductSearchRequest {
  query?: string
  status?: string
  categoryId?: string
  brandId?: string
}

export const productApi = {
  // Backend ProductController is at @RequestMapping('/v1/products')
  // Our axios baseURL is 'http://localhost:8080/api', so we call '/v1/products'
  search: (params: ProductSearchRequest = {}, page = 0, size = 20) => {
    return api.get<ApiResponse<Page<ProductResponse>>>(
      '/v1/products',
      { params: { ...params, page, size } }
    )
  },
  
  getProductById: (id: string) => {
    return api.get<ApiResponse<ProductResponse>>(`/v1/products/${id}`)
  },

  // Get active products (for dropdowns)
  getActiveProducts: async () => {
    const response = await api.get<ApiResponse<ProductResponse[]>>('/v1/products/active')
    return response.data.data
  },
}
