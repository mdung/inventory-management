import { api } from './api'

// Local API response wrappers (align with backend ApiResponse/Page)
interface ApiResponse<T> {
  success?: boolean
  message?: string
  data: T
}

interface Page<T> {
  content: T[]
  totalElements?: number
  totalPages?: number
  number?: number
  size?: number
}

// Backend DTOs (matching backend structure)
export interface BackendPurchaseOrderResponse {
  id: string
  poNumber: string
  supplierId: string
  supplierName: string
  warehouseId: string
  warehouseName: string
  orderDate: string
  expectedDeliveryDate: string
  status: string
  totalAmount: number
  totalQuantity: number
  notes: string
  lines: BackendPurchaseOrderLineResponse[]
  createdAt: string
  updatedAt: string
}

export interface BackendPurchaseOrderLineResponse {
  id: string
  productId: string
  productName: string
  productSku: string
  quantity: number
  quantityReceived: number
  unitPrice: number
  totalPrice: number
  notes: string
}

export interface BackendPurchaseOrderSummaryResponse {
  totalPurchaseOrders: number
  pendingApprovalCount: number
  orderedCount: number
  receivedCount: number
  totalValue: number
  averageOrderValue: number
}

// Frontend types (simplified for UI consumption)
export interface PurchaseOrder {
  id: string
  poNumber: string
  supplierName: string
  supplierId: string
  orderDate: string
  expectedDeliveryDate: string
  status: 'DRAFT' | 'PENDING_APPROVAL' | 'APPROVED' | 'ORDERED' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED' | 'CANCELLED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  totalAmount: number
  currency: string
  warehouseName: string
  buyerName: string
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  approvedBy?: string
  approvedAt?: string
  items: PurchaseOrderItem[]
  notes: string
  lastUpdated: string
}

export interface PurchaseOrderItem {
  id: string
  productName: string
  productCode: string
  quantity: number
  receivedQuantity: number
  unitPrice: number
  lineTotal: number
  expectedDeliveryDate: string
  status: 'PENDING' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED'
}

export interface PurchaseOrderSummary {
  totalPurchaseOrders: number
  pendingApprovalCount: number
  orderedCount: number
  receivedCount: number
  totalValue: number
  averageOrderValue: number
}

export interface PurchaseOrderSearchRequest {
  supplierId?: string
  status?: string
  dateFrom?: string
  dateTo?: string
  poNumber?: string
}

// API functions
export const purchasingApi = {
  // Get purchase orders with search and pagination
  getPurchaseOrders: async (filters?: PurchaseOrderSearchRequest, page = 0, size = 20) => {
    const response = await api.get<ApiResponse<Page<BackendPurchaseOrderResponse>>>('/api/v1/purchase-orders', {
      params: { ...filters, page, size },
    })
    return response.data.data.content.map(mapBackendPurchaseOrderToFrontend)
  },

  // Get purchase order by ID
  getPurchaseOrderById: async (id: string) => {
    const response = await api.get<ApiResponse<BackendPurchaseOrderResponse>>(`/api/v1/purchase-orders/${id}`)
    return mapBackendPurchaseOrderToFrontend(response.data.data)
  },

  // Get purchase order by PO number
  getPurchaseOrderByPoNumber: async (poNumber: string) => {
    const response = await api.get<ApiResponse<BackendPurchaseOrderResponse>>(`/api/v1/purchase-orders/po-number/${poNumber}`)
    return mapBackendPurchaseOrderToFrontend(response.data.data)
  },

  // Get purchase orders by supplier
  getPurchaseOrdersBySupplier: async (supplierId: string) => {
    const response = await api.get<ApiResponse<BackendPurchaseOrderResponse[]>>(`/api/v1/purchase-orders/supplier/${supplierId}`)
    return response.data.data.map(mapBackendPurchaseOrderToFrontend)
  },

  // Get purchase orders by status
  getPurchaseOrdersByStatus: async (status: string) => {
    const response = await api.get<ApiResponse<BackendPurchaseOrderResponse[]>>(`/api/v1/purchase-orders/status/${status}`)
    return response.data.data.map(mapBackendPurchaseOrderToFrontend)
  },

  // Get purchase order summary
  getPurchaseOrderSummary: async () => {
    const response = await api.get<ApiResponse<BackendPurchaseOrderSummaryResponse>>('/api/v1/purchase-orders/summary')
    return mapBackendPurchaseOrderSummaryToFrontend(response.data.data)
  },

  // Create purchase order
  createPurchaseOrder: async (data: any) => {
    const response = await api.post<ApiResponse<BackendPurchaseOrderResponse>>('/api/v1/purchase-orders', data)
    return mapBackendPurchaseOrderToFrontend(response.data.data)
  },

  // Update purchase order
  updatePurchaseOrder: async (id: string, data: any) => {
    const response = await api.put<ApiResponse<BackendPurchaseOrderResponse>>(`/api/v1/purchase-orders/${id}`, data)
    return mapBackendPurchaseOrderToFrontend(response.data.data)
  },

  // Delete purchase order
  deletePurchaseOrder: async (id: string) => {
    await api.delete<ApiResponse<void>>(`/api/v1/purchase-orders/${id}`)
  },

  // Update purchase order status
  updatePurchaseOrderStatus: async (id: string, status: string) => {
    await api.patch<ApiResponse<void>>(`/api/v1/purchase-orders/${id}/status`, null, {
      params: { status }
    })
  },

  // Receive purchase order
  receivePurchaseOrder: async (id: string, data: any) => {
    await api.post<ApiResponse<void>>(`/api/v1/purchase-orders/${id}/receive`, data)
  },
}

// Mapping functions
const mapBackendPurchaseOrderToFrontend = (backendPO: BackendPurchaseOrderResponse): PurchaseOrder => ({
  id: backendPO.id,
  poNumber: backendPO.poNumber,
  supplierName: backendPO.supplierName || 'Unknown Supplier',
  supplierId: backendPO.supplierId,
  orderDate: backendPO.orderDate,
  expectedDeliveryDate: backendPO.expectedDeliveryDate || '',
  status: mapStatusToFrontend(backendPO.status),
  priority: 'MEDIUM', // Default priority since backend doesn't have this field
  totalAmount: backendPO.totalAmount || 0,
  currency: 'USD', // Default currency
  warehouseName: backendPO.warehouseName || 'Unknown Warehouse',
  buyerName: 'System User', // Default buyer since backend doesn't have this field
  approvalStatus: mapApprovalStatus(backendPO.status),
  approvedBy: undefined,
  approvedAt: undefined,
  items: backendPO.lines?.map(mapBackendPurchaseOrderLineToFrontend) || [],
  notes: backendPO.notes || '',
  lastUpdated: backendPO.updatedAt || backendPO.createdAt,
})

const mapBackendPurchaseOrderLineToFrontend = (backendLine: BackendPurchaseOrderLineResponse): PurchaseOrderItem => ({
  id: backendLine.id,
  productName: backendLine.productName || 'Unknown Product',
  productCode: backendLine.productSku || 'Unknown Code',
  quantity: backendLine.quantity || 0,
  receivedQuantity: backendLine.quantityReceived || 0,
  unitPrice: backendLine.unitPrice || 0,
  lineTotal: backendLine.totalPrice || 0,
  expectedDeliveryDate: '', // Not available in backend line response
  status: mapItemStatus(backendLine.quantity, backendLine.quantityReceived),
})

const mapBackendPurchaseOrderSummaryToFrontend = (backendSummary: BackendPurchaseOrderSummaryResponse): PurchaseOrderSummary => ({
  totalPurchaseOrders: backendSummary.totalPurchaseOrders,
  pendingApprovalCount: backendSummary.pendingApprovalCount,
  orderedCount: backendSummary.orderedCount,
  receivedCount: backendSummary.receivedCount,
  totalValue: backendSummary.totalValue || 0,
  averageOrderValue: backendSummary.averageOrderValue || 0,
})

// Helper functions for status mapping
const mapStatusToFrontend = (backendStatus: string): PurchaseOrder['status'] => {
  switch (backendStatus?.toUpperCase()) {
    case 'DRAFT':
      return 'DRAFT'
    case 'PENDING_APPROVAL':
      return 'PENDING_APPROVAL'
    case 'APPROVED':
      return 'APPROVED'
    case 'ORDERED':
      return 'ORDERED'
    case 'PARTIALLY_RECEIVED':
      return 'PARTIALLY_RECEIVED'
    case 'FULLY_RECEIVED':
      return 'FULLY_RECEIVED'
    case 'CANCELLED':
      return 'CANCELLED'
    default:
      return 'DRAFT'
  }
}

const mapApprovalStatus = (backendStatus: string): PurchaseOrder['approvalStatus'] => {
  switch (backendStatus?.toUpperCase()) {
    case 'PENDING_APPROVAL':
      return 'PENDING'
    case 'APPROVED':
    case 'ORDERED':
    case 'PARTIALLY_RECEIVED':
    case 'FULLY_RECEIVED':
      return 'APPROVED'
    case 'CANCELLED':
      return 'REJECTED'
    default:
      return 'PENDING'
  }
}

const mapItemStatus = (quantity: number, receivedQuantity: number): PurchaseOrderItem['status'] => {
  if (receivedQuantity >= quantity) {
    return 'FULLY_RECEIVED'
  } else if (receivedQuantity > 0) {
    return 'PARTIALLY_RECEIVED'
  } else {
    return 'PENDING'
  }
}

