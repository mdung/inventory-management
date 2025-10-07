import { api } from './api'

// Types for inventory trends
export interface TrendDataPoint {
  timestamp: string
  value: number
  label: string
}

export interface TrendSummary {
  totalInventoryValue: number
  averageInventoryValue: number
  peakInventoryValue: number
  lowestInventoryValue: number
  totalMovements: number
  totalLowStockEvents: number
  inventoryTurnoverRate: number
  stockVelocity: number
  trendDirection: 'INCREASING' | 'DECREASING' | 'STABLE'
  trendPercentage: number
}

export interface InventoryTrendsResponse {
  inventoryValueTrend: TrendDataPoint[]
  stockLevelTrend: TrendDataPoint[]
  movementTrend: TrendDataPoint[]
  lowStockTrend: TrendDataPoint[]
  categoryBreakdown: Record<string, number>
  warehouseBreakdown: Record<string, number>
  summary: TrendSummary
  generatedAt: string
}

export interface InventoryTrendsRequest {
  startDate: string
  endDate: string
  period?: 'DAILY' | 'WEEKLY' | 'MONTHLY'
  warehouseId?: string
  categoryId?: string
}

// Reporting API functions
export const reportingApi = {
  // Get inventory trends
  getInventoryTrends: async (params: InventoryTrendsRequest): Promise<InventoryTrendsResponse> => {
    const response = await api.get('/v1/reports/inventory/trends', {
      params: {
        startDate: params.startDate,
        endDate: params.endDate,
        period: params.period || 'DAILY',
        warehouseId: params.warehouseId,
        categoryId: params.categoryId,
      }
    })
    return response.data.data
  },

  // Get dashboard summary
  getDashboardSummary: async () => {
    const response = await api.get('/v1/reports/dashboard')
    return response.data.data
  },

  // Get inventory summary
  getInventorySummary: async () => {
    const response = await api.get('/v1/reports/inventory/summary')
    return response.data.data
  },

  // Get low stock report
  getLowStockReport: async () => {
    const response = await api.get('/v1/reports/inventory/low-stock')
    return response.data.data
  }
}
