import { api } from './api'

export interface ApiResponse<T> { success: boolean; data: T; message?: string }

export interface Page<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export interface StockItemResponse {
  id: string
  productId: string
  productName: string
  productSku: string
  warehouseId: string
  warehouseName: string
  locationId: string
  locationName: string
  quantityOnHand: number
  quantityReserved: number
  availableQuantity: number
  status?: string
  lastMovementDate?: string
  createdAt?: string
  updatedAt?: string
}

export interface StockItemSearchRequest {
  query?: string
  warehouseId?: string
  locationId?: string
  status?: string
  productId?: string
}

export interface StockMovementResponse {
  id: string
  movementType: string
  productId: string
  warehouseId: string
  quantity: number
  referenceType?: string
  reference?: string
  movementDate: string
}

export interface StockMovementSearchRequest {
  productId?: string
  warehouseId?: string
  type?: string
  referenceType?: string
}

export const inventoryApi = {
  searchStockItems: (params: StockItemSearchRequest = {}, page = 0, size = 20) => {
    return api.get<ApiResponse<Page<StockItemResponse>>>('/v1/inventory/stock-items', { params: { ...params, page, size } })
  },

  getInventorySummary: () => {
    return api.get<ApiResponse<{ totalProducts: number; activeProducts: number; lowStockProducts: number; totalInventoryValue: number }>>('/v1/inventory/summary')
  },

  getStockMovements: (params: StockMovementSearchRequest = {}, page = 0, size = 20) => {
    return api.get<ApiResponse<Page<StockMovementResponse>>>('/v1/inventory/movements', { params: { ...params, page, size } })
  }
}

export type { StockItemSearchRequest as InventorySearchParams }


