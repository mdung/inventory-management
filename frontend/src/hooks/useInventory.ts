import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'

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

// Mock API functions - replace with actual API calls
const inventoryApi = {
  getStockItems: async (filters?: InventoryFilters): Promise<StockItem[]> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockStockItems: StockItem[] = [
      {
        id: '1',
        productId: '1',
        productName: 'Laptop Dell XPS 13',
        productCode: 'LAP-DELL-XPS13-001',
        productDescription: '13-inch premium laptop with Intel i7 processor',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        locationId: '1',
        locationName: 'Storage Area A-01',
        quantity: 25,
        availableQuantity: 20,
        reservedQuantity: 5,
        unitCost: 899.99,
        totalValue: 22499.75,
        reorderPoint: 10,
        maxStock: 50,
        minStock: 5,
        leadTime: 14,
        lastMovementDate: '2024-01-15T10:30:00Z',
        lastCountDate: '2024-01-10T09:00:00Z',
        status: 'IN_STOCK',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-15T10:30:00Z'
      },
      {
        id: '2',
        productId: '2',
        productName: 'Wireless Mouse Logitech MX Master',
        productCode: 'ACC-LOG-MXMASTER-001',
        productDescription: 'Ergonomic wireless mouse with precision tracking',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        locationId: '2',
        locationName: 'Picking Zone P-01',
        quantity: 8,
        availableQuantity: 8,
        reservedQuantity: 0,
        unitCost: 45.99,
        totalValue: 367.92,
        reorderPoint: 20,
        maxStock: 150,
        minStock: 10,
        leadTime: 7,
        lastMovementDate: '2024-01-14T14:15:00Z',
        lastCountDate: '2024-01-12T11:00:00Z',
        status: 'LOW_STOCK',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-14T14:15:00Z'
      },
      {
        id: '3',
        productId: '3',
        productName: 'USB-C Cable 3.1',
        productCode: 'CAB-USB-C-31-001',
        productDescription: 'High-speed USB-C cable for data transfer and charging',
        warehouseId: '2',
        warehouseName: 'Fulfillment Center East',
        locationId: '3',
        locationName: 'Storage Area B-01',
        quantity: 0,
        availableQuantity: 0,
        reservedQuantity: 0,
        unitCost: 8.99,
        totalValue: 0,
        reorderPoint: 20,
        maxStock: 500,
        minStock: 15,
        leadTime: 3,
        lastMovementDate: '2024-01-13T16:45:00Z',
        lastCountDate: '2024-01-11T10:00:00Z',
        status: 'OUT_OF_STOCK',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-13T16:45:00Z'
      }
    ]
    
    let filtered = mockStockItems
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(item => 
        item.productName.toLowerCase().includes(searchLower) ||
        item.productCode.toLowerCase().includes(searchLower) ||
        item.warehouseName.toLowerCase().includes(searchLower) ||
        item.locationName.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.warehouseId) {
      filtered = filtered.filter(item => item.warehouseId === filters.warehouseId)
    }
    
    if (filters?.locationId) {
      filtered = filtered.filter(item => item.locationId === filters.locationId)
    }
    
    if (filters?.status) {
      filtered = filtered.filter(item => item.status === filters.status)
    }
    
    if (filters?.lowStock) {
      filtered = filtered.filter(item => item.quantity <= item.reorderPoint)
    }
    
    if (filters?.outOfStock) {
      filtered = filtered.filter(item => item.quantity === 0)
    }
    
    return filtered
  },
  
  getStockMovements: async (filters?: MovementFilters): Promise<StockMovement[]> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    
    const mockMovements: StockMovement[] = [
      {
        id: '1',
        type: 'RECEIPT',
        productId: '1',
        productName: 'Laptop Dell XPS 13',
        productCode: 'LAP-DELL-XPS13-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        toLocationId: '1',
        toLocationName: 'Storage Area A-01',
        quantity: 10,
        unitCost: 899.99,
        totalCost: 8999.90,
        referenceType: 'PURCHASE_ORDER',
        referenceNumber: 'PO-2024-001',
        notes: 'Initial stock receipt',
        movementDate: '2024-01-15T10:30:00Z',
        userId: '1',
        userName: 'John Smith',
        createdAt: '2024-01-15T10:30:00Z'
      },
      {
        id: '2',
        type: 'ISSUE',
        productId: '2',
        productName: 'Wireless Mouse Logitech MX Master',
        productCode: 'ACC-LOG-MXMASTER-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        fromLocationId: '2',
        fromLocationName: 'Picking Zone P-01',
        toLocationId: '2',
        toLocationName: 'Picking Zone P-01',
        quantity: 5,
        unitCost: 45.99,
        totalCost: 229.95,
        referenceType: 'SALES_ORDER',
        referenceNumber: 'SO-2024-001',
        notes: 'Customer order fulfillment',
        movementDate: '2024-01-14T14:15:00Z',
        userId: '2',
        userName: 'Sarah Johnson',
        createdAt: '2024-01-14T14:15:00Z'
      }
    ]
    
    let filtered = mockMovements
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(movement => 
        movement.productName.toLowerCase().includes(searchLower) ||
        movement.productCode.toLowerCase().includes(searchLower) ||
        movement.referenceNumber.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.type) {
      filtered = filtered.filter(movement => movement.type === filters.type)
    }
    
    if (filters?.warehouseId) {
      filtered = filtered.filter(movement => movement.warehouseId === filters.warehouseId)
    }
    
    if (filters?.productId) {
      filtered = filtered.filter(movement => movement.productId === filters.productId)
    }
    
    if (filters?.referenceType) {
      filtered = filtered.filter(movement => movement.referenceType === filters.referenceType)
    }
    
    return filtered
  },
  
  getStockReservations: async (): Promise<StockReservation[]> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return [
      {
        id: '1',
        productId: '1',
        productName: 'Laptop Dell XPS 13',
        productCode: 'LAP-DELL-XPS13-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        locationId: '1',
        locationName: 'Storage Area A-01',
        quantity: 5,
        type: 'SALES_ORDER',
        status: 'ACTIVE',
        referenceType: 'SALES_ORDER',
        referenceNumber: 'SO-2024-001',
        customerId: '1',
        customerName: 'Acme Corp',
        expectedShipDate: '2024-01-20',
        notes: 'Customer requested specific configuration',
        createdAt: '2024-01-15T09:00:00Z',
        updatedAt: '2024-01-15T09:00:00Z'
      }
    ]
  },
  
  createStockMovement: async (data: CreateStockMovementRequest): Promise<StockMovement> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    const newMovement: StockMovement = {
      id: Math.random().toString(36).substr(2, 9),
      type: data.type as any,
      productId: data.productId,
      productName: 'Product Name',
      productCode: 'PROD-001',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      fromLocationId: data.fromLocationId,
      fromLocationName: data.fromLocationId ? 'From Location' : undefined,
      toLocationId: data.toLocationId,
      toLocationName: 'To Location',
      quantity: data.quantity,
      unitCost: data.unitCost,
      totalCost: data.quantity * data.unitCost,
      referenceType: data.referenceType as any,
      referenceNumber: data.referenceNumber,
      notes: data.notes,
      movementDate: new Date().toISOString(),
      userId: '1',
      userName: 'Current User',
      createdAt: new Date().toISOString()
    }
    
    return newMovement
  },
  
  updateStockMovement: async (data: UpdateStockMovementRequest): Promise<StockMovement> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const updatedMovement: StockMovement = {
      id: data.id,
      type: data.type as any || 'RECEIPT',
      productId: data.productId || '1',
      productName: 'Product Name',
      productCode: 'PROD-001',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      fromLocationId: data.fromLocationId,
      fromLocationName: data.fromLocationId ? 'From Location' : undefined,
      toLocationId: data.toLocationId || '1',
      toLocationName: 'To Location',
      quantity: data.quantity || 0,
      unitCost: data.unitCost || 0,
      totalCost: (data.quantity || 0) * (data.unitCost || 0),
      referenceType: data.referenceType as any || 'PURCHASE_ORDER',
      referenceNumber: data.referenceNumber || 'REF-001',
      notes: data.notes,
      movementDate: new Date().toISOString(),
      userId: '1',
      userName: 'Current User',
      createdAt: '2024-01-01T00:00:00Z'
    }
    
    return updatedMovement
  },
  
  deleteStockMovement: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    console.log(`Deleting stock movement with ID: ${id}`)
  },
  
  createStockReservation: async (data: CreateStockReservationRequest): Promise<StockReservation> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const newReservation: StockReservation = {
      id: Math.random().toString(36).substr(2, 9),
      productId: data.productId,
      productName: 'Product Name',
      productCode: 'PROD-001',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      locationId: data.locationId,
      locationName: 'Location Name',
      quantity: data.quantity,
      type: data.type as any,
      status: 'ACTIVE',
      referenceType: data.referenceType,
      referenceNumber: data.referenceNumber,
      customerId: data.customerId,
      customerName: data.customerId ? 'Customer Name' : undefined,
      expectedShipDate: data.expectedShipDate,
      notes: data.notes,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newReservation
  },
  
  updateStockReservation: async (data: UpdateStockReservationRequest): Promise<StockReservation> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    
    const updatedReservation: StockReservation = {
      id: data.id,
      productId: data.productId || '1',
      productName: 'Product Name',
      productCode: 'PROD-001',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      locationId: data.locationId || '1',
      locationName: 'Location Name',
      quantity: data.quantity || 0,
      type: data.type as any || 'SALES_ORDER',
      status: 'ACTIVE',
      referenceType: data.referenceType || 'SALES_ORDER',
      referenceNumber: data.referenceNumber || 'REF-001',
      customerId: data.customerId,
      customerName: data.customerId ? 'Customer Name' : undefined,
      expectedShipDate: data.expectedShipDate,
      notes: data.notes,
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedReservation
  },
  
  deleteStockReservation: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    console.log(`Deleting stock reservation with ID: ${id}`)
  },
  
  adjustStock: async (data: StockAdjustmentRequest): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 700))
    console.log(`Adjusting stock for item ${data.stockItemId}: ${data.adjustmentType} ${data.quantity}`)
  },
  
  getInventorySummary: async (): Promise<{
    totalItems: number
    totalValue: number
    lowStockItems: number
    outOfStockItems: number
    totalMovements: number
    totalReservations: number
  }> => {
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return {
      totalItems: 3,
      totalValue: 22867.67,
      lowStockItems: 1,
      outOfStockItems: 1,
      totalMovements: 2,
      totalReservations: 1
    }
  }
}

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
    queryFn: () => inventoryApi.getStockItems(filters),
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
    queryFn: () => inventoryApi.getStockMovements(),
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
    queryFn: () => inventoryApi.getInventorySummary(),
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


