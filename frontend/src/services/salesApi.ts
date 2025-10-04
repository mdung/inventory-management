import { api } from './api'
import { ApiResponse, PageResponse } from '../types/api'

// Backend DTOs (matching the Java backend)
export interface BackendSalesOrderResponse {
  id: string
  orderNumber: string
  customerId: string
  customerName: string
  warehouseId: string
  warehouseName: string
  orderDate: string
  expectedShipDate: string
  status: string
  totalAmount: number
  totalQuantity: number
  notes?: string
  lines: BackendSalesOrderLineResponse[]
  createdAt: string
  updatedAt: string
}

export interface BackendSalesOrderLineResponse {
  id: string
  productId: string
  productName: string
  productSku: string
  quantity: number
  quantityShipped: number
  unitPrice: number
  totalPrice: number
  notes?: string
}

// Frontend DTOs (matching the existing frontend interface)
export interface SalesOrder {
  id: string
  orderNumber: string
  customerName: string
  customerId: string
  orderDate: string
  requestedDeliveryDate: string
  status: 'DRAFT' | 'CONFIRMED' | 'PROCESSING' | 'PICKING' | 'PACKED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  totalAmount: number
  currency: string
  warehouseName: string
  salespersonName: string
  items: SalesOrderItem[]
  shippingAddress: {
    addressLine1: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  notes: string
  lastUpdated: string
}

export interface SalesOrderItem {
  id: string
  productName: string
  productCode: string
  quantity: number
  pickedQuantity: number
  packedQuantity: number
  shippedQuantity: number
  unitPrice: number
  lineTotal: number
  status: 'PENDING' | 'PICKING' | 'PICKED' | 'PACKED' | 'SHIPPED'
}

export interface SalesOrderSearchRequest {
  customerId?: string
  status?: string
  dateFrom?: string
  dateTo?: string
  orderNumber?: string
}

export interface CreateSalesOrderRequest {
  soNumber: string
  customerId: string
  warehouseId: string
  orderDate?: string
  expectedShipDate?: string
  notes?: string
  lines: CreateSalesOrderLineRequest[]
}

export interface CreateSalesOrderLineRequest {
  productId: string
  quantity: number
  unitPrice: number
  notes?: string
}

export interface UpdateSalesOrderRequest {
  expectedShipDate?: string
  notes?: string
  lines?: CreateSalesOrderLineRequest[]
}

export interface ShipSalesOrderRequest {
  lines: ShipLineRequest[]
}

export interface ShipLineRequest {
  lineId: string
  quantityShipped: number
  locationId?: string
  notes?: string
}

// Mapping functions
const mapBackendSalesOrderToFrontend = (backend: BackendSalesOrderResponse): SalesOrder => {
  // Map backend status to frontend status
  const statusMap: Record<string, SalesOrder['status']> = {
    'DRAFT': 'DRAFT',
    'CONFIRMED': 'APPROVED',
    'ALLOCATED': 'PROCESSING',
    'PICKING': 'PROCESSING',
    'PICKED': 'PROCESSING',
    'PACKING': 'PROCESSING',
    'PACKED': 'PARTIALLY_SHIPPED',
    'SHIPPED': 'FULLY_SHIPPED',
    'DELIVERED': 'FULLY_SHIPPED',
    'CANCELLED': 'CANCELLED',
    'RETURNED': 'CANCELLED'
  }

  // Map backend lines to frontend items
  const items: SalesOrderItem[] = backend.lines.map(line => ({
    id: line.id,
    productName: line.productName,
    productCode: line.productSku,
    quantity: line.quantity,
    pickedQuantity: 0, // Not available in backend response
    packedQuantity: 0, // Not available in backend response
    shippedQuantity: line.quantityShipped,
    unitPrice: line.unitPrice,
    lineTotal: line.totalPrice,
    status: line.quantityShipped >= line.quantity ? 'SHIPPED' : 
            line.quantityShipped > 0 ? 'PACKED' : 'PENDING'
  }))

  return {
    id: backend.id,
    orderNumber: backend.orderNumber,
    customerName: backend.customerName,
    customerId: backend.customerId,
    orderDate: backend.orderDate,
    requestedDeliveryDate: backend.expectedShipDate,
    status: statusMap[backend.status] || 'DRAFT',
    priority: 'MEDIUM', // Default priority, not available in backend
    totalAmount: backend.totalAmount,
    currency: 'USD', // Default currency, not available in backend
    warehouseName: backend.warehouseName,
    salespersonName: 'System', // Default salesperson, not available in backend
    items,
    shippingAddress: {
      addressLine1: 'N/A', // Not available in backend response
      city: 'N/A',
      state: 'N/A',
      postalCode: 'N/A',
      country: 'N/A'
    },
    notes: backend.notes || '',
    lastUpdated: backend.updatedAt
  }
}

// API functions
export const salesApi = {
  // Get sales orders with search and pagination
  getSalesOrders: async (filters?: SalesOrderSearchRequest, page = 0, size = 20) => {
    const response = await api.get<ApiResponse<PageResponse<BackendSalesOrderResponse>>>('/v1/sales-orders', {
      params: { ...filters, page, size },
    })
    return response.data.data.content.map(mapBackendSalesOrderToFrontend)
  },

  // Get sales order by ID
  getSalesOrderById: async (id: string) => {
    const response = await api.get<ApiResponse<BackendSalesOrderResponse>>(`/v1/sales-orders/${id}`)
    return mapBackendSalesOrderToFrontend(response.data.data)
  },

  // Get sales order by order number
  getSalesOrderByOrderNumber: async (orderNumber: string) => {
    const response = await api.get<ApiResponse<BackendSalesOrderResponse>>(`/v1/sales-orders/order-number/${orderNumber}`)
    return mapBackendSalesOrderToFrontend(response.data.data)
  },

  // Get sales orders by customer
  getSalesOrdersByCustomer: async (customerId: string) => {
    const response = await api.get<ApiResponse<BackendSalesOrderResponse[]>>(`/v1/sales-orders/customer/${customerId}`)
    return response.data.data.map(mapBackendSalesOrderToFrontend)
  },

  // Get sales orders by status
  getSalesOrdersByStatus: async (status: string) => {
    const response = await api.get<ApiResponse<BackendSalesOrderResponse[]>>(`/v1/sales-orders/status/${status}`)
    return response.data.data.map(mapBackendSalesOrderToFrontend)
  },

  // Create sales order
  createSalesOrder: async (request: CreateSalesOrderRequest) => {
    const response = await api.post<ApiResponse<BackendSalesOrderResponse>>('/v1/sales-orders', request)
    return mapBackendSalesOrderToFrontend(response.data.data)
  },

  // Update sales order
  updateSalesOrder: async (id: string, request: UpdateSalesOrderRequest) => {
    const response = await api.put<ApiResponse<BackendSalesOrderResponse>>(`/v1/sales-orders/${id}`, request)
    return mapBackendSalesOrderToFrontend(response.data.data)
  },

  // Delete sales order
  deleteSalesOrder: async (id: string) => {
    await api.delete<ApiResponse<void>>(`/v1/sales-orders/${id}`)
  },

  // Update sales order status
  updateSalesOrderStatus: async (id: string, status: string) => {
    await api.patch<ApiResponse<void>>(`/v1/sales-orders/${id}/status`, null, {
      params: { status }
    })
  },

  // Ship sales order
  shipSalesOrder: async (id: string, request: ShipSalesOrderRequest) => {
    await api.post<ApiResponse<void>>(`/v1/sales-orders/${id}/ship`, request)
  }
}

