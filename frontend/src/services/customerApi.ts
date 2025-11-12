import { api } from './api'
import { ApiResponse, PageResponse } from '../types/api'

export interface Customer {
  id: string
  code: string
  name: string
  email?: string
  phone?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  contactPerson?: string
  status: string
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface CustomerSearchRequest {
  name?: string
  status?: string
}

export interface CreateCustomerRequest {
  code: string
  name: string
  email?: string
  phone?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  contactPerson?: string
  status?: string
  isActive?: boolean
}

export interface UpdateCustomerRequest {
  code: string
  name: string
  email?: string
  phone?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  contactPerson?: string
  status?: string
  isActive?: boolean
}

export const customerApi = {
  // Get customers with search and pagination
  getCustomers: async (filters?: CustomerSearchRequest, page = 0, size = 20) => {
    const response = await api.get<ApiResponse<PageResponse<Customer>>>('/api/v1/customers', {
      params: { ...filters, page, size },
    })
    return response.data.data.content
  },

  // Get active customers (for dropdowns)
  getActiveCustomers: async () => {
    const response = await api.get<ApiResponse<Customer[]>>('/api/v1/customers/active')
    return response.data.data
  },

  // Get customer by ID
  getCustomerById: async (id: string) => {
    const response = await api.get<ApiResponse<Customer>>(`/api/v1/customers/${id}`)
    return response.data.data
  },

  // Create customer
  createCustomer: async (request: CreateCustomerRequest) => {
    const response = await api.post<ApiResponse<Customer>>('/api/v1/customers', request)
    return response.data.data
  },

  // Update customer
  updateCustomer: async (id: string, request: UpdateCustomerRequest) => {
    const response = await api.put<ApiResponse<Customer>>(`/api/v1/customers/${id}`, request)
    return response.data.data
  },

  // Delete customer
  deleteCustomer: async (id: string) => {
    await api.delete<ApiResponse<void>>(`/api/v1/customers/${id}`)
  }
}









