import { api } from './api'
import { ApiResponse, PageResponse } from '../types/api'

export interface Warehouse {
  id: string
  code: string
  name: string
  description?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  phone?: string
  email?: string
  contactPerson?: string
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface WarehouseSearchRequest {
  name?: string
  status?: string
}

export interface CreateWarehouseRequest {
  code: string
  name: string
  description?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  phone?: string
  email?: string
  contactPerson?: string
  isActive?: boolean
}

export interface UpdateWarehouseRequest {
  code: string
  name: string
  description?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  phone?: string
  email?: string
  contactPerson?: string
  isActive?: boolean
}

export const warehouseApi = {
  // Get warehouses with search and pagination
  getWarehouses: async (filters?: WarehouseSearchRequest, page = 0, size = 20) => {
    const response = await api.get<ApiResponse<PageResponse<Warehouse>>>('/api/v1/warehouses', {
      params: { ...filters, page, size },
    })
    return response.data.data.content
  },

  // Get active warehouses (for dropdowns)
  getActiveWarehouses: async () => {
    const response = await api.get<ApiResponse<Warehouse[]>>('/api/v1/warehouses/active')
    return response.data.data
  },

  // Get warehouse by ID
  getWarehouseById: async (id: string) => {
    const response = await api.get<ApiResponse<Warehouse>>(`/api/v1/warehouses/${id}`)
    return response.data.data
  },

  // Get warehouse by code
  getWarehouseByCode: async (code: string) => {
    const response = await api.get<ApiResponse<Warehouse>>(`/api/v1/warehouses/code/${code}`)
    return response.data.data
  },

  // Create warehouse
  createWarehouse: async (request: CreateWarehouseRequest) => {
    const response = await api.post<ApiResponse<Warehouse>>('/api/v1/warehouses', request)
    return response.data.data
  },

  // Update warehouse
  updateWarehouse: async (id: string, request: UpdateWarehouseRequest) => {
    const response = await api.put<ApiResponse<Warehouse>>(`/api/v1/warehouses/${id}`, request)
    return response.data.data
  },

  // Delete warehouse
  deleteWarehouse: async (id: string) => {
    await api.delete<ApiResponse<void>>(`/api/v1/warehouses/${id}`)
  },

  // Update warehouse status
  updateWarehouseStatus: async (id: string, isActive: boolean) => {
    await api.patch<ApiResponse<void>>(`/api/v1/warehouses/${id}/status`, null, {
      params: { isActive }
    })
  }
}









