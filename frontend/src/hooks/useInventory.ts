import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { inventoryApi } from '@/services/inventoryApi'

// Types
export interface StockItem {
  id: string
  productId: string
  productName: string
  productCode: string
  productDescription?: string
  warehouseId: string
  warehouseName: string
  locationId: string
  locationName: string
  quantity: number
  availableQuantity: number
  reservedQuantity: number
  unitCost: number
  totalValue: number
  reorderPoint: number
  maxStock: number
  minStock: number
  leadTime: number
  lastMovementDate: string
  lastCountDate?: string
  status: 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK' | 'OVERSTOCK' | 'EXPIRED' | 'DAMAGED'
  lotNumber?: string
  serialNumber?: string
  expiryDate?: string
  createdAt: string
  updatedAt: string
}

export interface StockMovement {
  id: string
  type: 'RECEIPT' | 'ISSUE' | 'TRANSFER' | 'ADJUSTMENT' | 'RETURN' | 'DAMAGED' | 'EXPIRED'
  productId: string
  productName: string
  productCode: string
  warehouseId: string
  warehouseName: string
  fromLocationId?: string
  fromLocationName?: string
  toLocationId: string
  toLocationName: string
  quantity: number
  unitCost: number
  totalCost: number
  referenceType: 'PURCHASE_ORDER' | 'SALES_ORDER' | 'TRANSFER_ORDER' | 'ADJUSTMENT' | 'COUNT' | 'RETURN'
  referenceNumber: string
  notes?: string
  movementDate: string
  userId: string
  userName: string
  createdAt: string
}

export interface StockReservation {
  id: string
  productId: string
  productName: string
  productCode: string
  warehouseId: string
  warehouseName: string
  locationId: string
  locationName: string
  quantity: number
  type: 'SALES_ORDER' | 'TRANSFER' | 'HOLD' | 'QUARANTINE'
  status: 'ACTIVE' | 'FULFILLED' | 'CANCELLED' | 'EXPIRED'
  referenceType: string
  referenceNumber: string
  customerId?: string
  customerName?: string
  expectedShipDate?: string
  notes?: string
  createdAt: string
  updatedAt: string
}

export interface InventoryFilters {
  search?: string
  warehouseId?: string
  locationId?: string
  status?: string
  category?: string
  supplierId?: string
  minStock?: number
  maxStock?: number
  lowStock?: boolean
  outOfStock?: boolean
  expired?: boolean
}

export interface MovementFilters {
  search?: string
  type?: string
  warehouseId?: string
  locationId?: string
  productId?: string
  referenceType?: string
  dateFrom?: string
  dateTo?: string
  userId?: string
}

export interface CreateStockMovementRequest {
  type: string
  productId: string
  warehouseId: string
  fromLocationId?: string
  toLocationId: string
  quantity: number
  unitCost: number
  referenceType: string
  referenceNumber: string
  notes?: string
  lotNumber?: string
  serialNumber?: string
  expiryDate?: string
}

export interface UpdateStockMovementRequest extends Partial<CreateStockMovementRequest> {
  id: string
}

export interface CreateStockReservationRequest {
  productId: string
  warehouseId: string
  locationId: string
  quantity: number
  type: string
  referenceType: string
  referenceNumber: string
  customerId?: string
  expectedShipDate?: string
  notes?: string
}

export interface UpdateStockReservationRequest extends Partial<CreateStockReservationRequest> {
  id: string
}

export interface StockAdjustmentRequest {
  stockItemId: string
  adjustmentType: 'POSITIVE' | 'NEGATIVE'
  quantity: number
  reason: string
  notes?: string
  lotNumber?: string
  serialNumber?: string
  expiryDate?: string
}

// Replace internal mocks with real API calls via services/inventoryApi

// Hook
export const useInventory = (filters?: InventoryFilters) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState('')
  const [warehouseFilter, setWarehouseFilter] = useState('')
  const [locationFilter, setLocationFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [lowStockFilter, setLowStockFilter] = useState(false)
  const [outOfStockFilter, setOutOfStockFilter] = useState(false)

  // Query for stock items
  const {
    data: stockItems = [],
    isLoading: stockItemsLoading,
    error: stockItemsError,
    refetch: refetchStockItems
  } = useQuery({
    queryKey: ['stock-items', filters],
    queryFn: async () => {
      const params: any = {
        query: filters?.search,
        warehouseId: filters?.warehouseId,
        locationId: filters?.locationId,
        status: filters?.status
      }
      const { data } = await inventoryApi.searchStockItems(params, 0, 50)
      const items = data.data.content.map((it: any) => ({
        id: it.id,
        productId: it.productId,
        productName: it.productName,
        productCode: it.productSku,
        warehouseId: it.warehouseId,
        warehouseName: it.warehouseName,
        locationId: it.locationId,
        locationName: it.locationName,
        quantity: Number(it.quantityOnHand || 0),
        availableQuantity: Number(it.availableQuantity || 0),
        reservedQuantity: Number(it.quantityReserved || 0),
        unitCost: 0,
        totalValue: 0,
        reorderPoint: it.reorderPoint || 0,
        maxStock: it.maxStock || 0,
        minStock: 0,
        leadTime: 0,
        lastMovementDate: it.lastMovementDate,
        status: (it.status as any) || 'IN_STOCK',
        createdAt: '',
        updatedAt: ''
      }))
      return items as StockItem[]
    },
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for stock movements
  const {
    data: stockMovements = [],
    isLoading: movementsLoading,
    error: movementsError,
    refetch: refetchMovements
  } = useQuery({
    queryKey: ['stock-movements'],
    queryFn: async () => {
      const { data } = await inventoryApi.getStockMovements({}, 0, 20)
      return data.data.content.map((m: any) => ({
        id: m.id,
        type: m.movementType,
        productId: m.productId,
        productName: '',
        productCode: '',
        warehouseId: m.warehouseId,
        warehouseName: '',
        fromLocationId: m.locationId,
        fromLocationName: '',
        toLocationId: undefined,
        toLocationName: '',
        quantity: m.quantity,
        unitCost: 0,
        totalCost: Number(m.quantity || 0) * 0,
        referenceType: m.referenceType,
        referenceNumber: m.reference,
        notes: m.notes,
        movementDate: m.movementDate,
        userId: '',
        userName: '',
        createdAt: m.movementDate
      })) as StockMovement[]
    },
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for stock reservations
  const {
    data: stockReservations = [],
    isLoading: reservationsLoading,
    error: reservationsError,
    refetch: refetchReservations
  } = useQuery({
    queryKey: ['stock-reservations'],
    queryFn: () => inventoryApi.getStockReservations(),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for inventory summary
  const {
    data: inventorySummary,
    isLoading: summaryLoading,
    error: summaryError,
    refetch: refetchSummary
  } = useQuery({
    queryKey: ['inventory-summary'],
    queryFn: async () => {
      const { data } = await inventoryApi.getInventorySummary()
      const s = data.data
      return {
        totalItems: s.totalProducts,
        totalValue: s.totalInventoryValue,
        lowStockItems: s.lowStockProducts,
        outOfStockItems: undefined,
      } as any
    },
    staleTime: 1 * 60 * 1000, // 1 minute
    gcTime: 2 * 60 * 1000, // 2 minutes
  })

  // Create stock movement mutation
  const createStockMovementMutation = useMutation({
    mutationFn: inventoryApi.createStockMovement,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-movements'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Update stock movement mutation
  const updateStockMovementMutation = useMutation({
    mutationFn: inventoryApi.updateStockMovement,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-movements'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Delete stock movement mutation
  const deleteStockMovementMutation = useMutation({
    mutationFn: inventoryApi.deleteStockMovement,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-movements'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Create stock reservation mutation
  const createStockReservationMutation = useMutation({
    mutationFn: inventoryApi.createStockReservation,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-reservations'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Update stock reservation mutation
  const updateStockReservationMutation = useMutation({
    mutationFn: inventoryApi.updateStockReservation,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-reservations'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Delete stock reservation mutation
  const deleteStockReservationMutation = useMutation({
    mutationFn: inventoryApi.deleteStockReservation,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-reservations'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Stock adjustment mutation
  const adjustStockMutation = useMutation({
    mutationFn: inventoryApi.adjustStock,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock-items'] })
      queryClient.invalidateQueries({ queryKey: ['stock-movements'] })
      queryClient.invalidateQueries({ queryKey: ['inventory-summary'] })
    },
  })

  // Filtered stock items
  const filteredStockItems = useMemo(() => {
    let filtered = stockItems

    if (searchTerm) {
      const searchLower = searchTerm.toLowerCase()
      filtered = filtered.filter(item => 
        item.productName.toLowerCase().includes(searchLower) ||
        item.productCode.toLowerCase().includes(searchLower) ||
        item.warehouseName.toLowerCase().includes(searchLower) ||
        item.locationName.toLowerCase().includes(searchLower)
      )
    }

    if (warehouseFilter) {
      filtered = filtered.filter(item => item.warehouseId === warehouseFilter)
    }

    if (locationFilter) {
      filtered = filtered.filter(item => item.locationId === locationFilter)
    }

    if (statusFilter) {
      filtered = filtered.filter(item => item.status === statusFilter)
    }

    if (lowStockFilter) {
      filtered = filtered.filter(item => item.quantity <= item.reorderPoint)
    }

    if (outOfStockFilter) {
      filtered = filtered.filter(item => item.quantity === 0)
    }

    return filtered
  }, [stockItems, searchTerm, warehouseFilter, locationFilter, statusFilter, lowStockFilter, outOfStockFilter])

  // Actions
  const createStockMovement = useCallback(async (data: CreateStockMovementRequest) => {
    try {
      const result = await createStockMovementMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createStockMovementMutation])

  const updateStockMovement = useCallback(async (data: UpdateStockMovementRequest) => {
    try {
      const result = await updateStockMovementMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateStockMovementMutation])

  const deleteStockMovement = useCallback(async (id: string) => {
    try {
      await deleteStockMovementMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteStockMovementMutation])

  const createStockReservation = useCallback(async (data: CreateStockReservationRequest) => {
    try {
      const result = await createStockReservationMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createStockReservationMutation])

  const updateStockReservation = useCallback(async (data: UpdateStockReservationRequest) => {
    try {
      const result = await updateStockReservationMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateStockReservationMutation])

  const deleteStockReservation = useCallback(async (id: string) => {
    try {
      await deleteStockReservationMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteStockReservationMutation])

  const adjustStock = useCallback(async (data: StockAdjustmentRequest) => {
    try {
      await adjustStockMutation.mutateAsync(data)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [adjustStockMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setWarehouseFilter('')
    setLocationFilter('')
    setStatusFilter('')
    setLowStockFilter(false)
    setOutOfStockFilter(false)
  }, [])

  const refetchAll = useCallback(() => {
    refetchStockItems()
    refetchMovements()
    refetchReservations()
    refetchSummary()
  }, [refetchStockItems, refetchMovements, refetchReservations, refetchSummary])

  return {
    // Data
    stockItems: filteredStockItems,
    stockMovements,
    stockReservations,
    inventorySummary,
    
    // Loading states
    isLoading: stockItemsLoading || movementsLoading || reservationsLoading || summaryLoading,
    stockItemsLoading,
    movementsLoading,
    reservationsLoading,
    summaryLoading,
    
    // Errors
    error: stockItemsError || movementsError || reservationsError || summaryError,
    stockItemsError,
    movementsError,
    reservationsError,
    summaryError,
    
    // Filters
    searchTerm,
    setSearchTerm,
    warehouseFilter,
    setWarehouseFilter,
    locationFilter,
    setLocationFilter,
    statusFilter,
    setStatusFilter,
    lowStockFilter,
    setLowStockFilter,
    outOfStockFilter,
    setOutOfStockFilter,
    clearFilters,
    
    // Actions
    createStockMovement,
    updateStockMovement,
    deleteStockMovement,
    createStockReservation,
    updateStockReservation,
    deleteStockReservation,
    adjustStock,
    refetchAll,
    
    // Mutation states
    isCreatingMovement: createStockMovementMutation.isPending,
    isUpdatingMovement: updateStockMovementMutation.isPending,
    isDeletingMovement: deleteStockMovementMutation.isPending,
    isCreatingReservation: createStockReservationMutation.isPending,
    isUpdatingReservation: updateStockReservationMutation.isPending,
    isDeletingReservation: deleteStockReservationMutation.isPending,
    isAdjustingStock: adjustStockMutation.isPending,
    
    // Mutation errors
    createMovementError: createStockMovementMutation.error,
    updateMovementError: updateStockMovementMutation.error,
    deleteMovementError: deleteStockMovementMutation.error,
    createReservationError: createStockReservationMutation.error,
    updateReservationError: updateStockReservationMutation.error,
    deleteReservationError: deleteStockReservationMutation.error,
    adjustStockError: adjustStockMutation.error,
  }
}


