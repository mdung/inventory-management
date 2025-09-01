import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'

export interface StockItem {
  id: string
  productId: string
  productName: string
  productSku: string
  warehouseId: string
  warehouseName: string
  locationId: string
  locationName: string
  quantity: number
  availableQuantity: number
  reservedQuantity: number
  unitCost: number
  totalValue: number
  lastMovementDate: string
  status: 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK' | 'OVERSTOCK'
}

export interface StockMovement {
  id: string
  productId: string
  productName: string
  warehouseId: string
  warehouseName: string
  locationId: string
  locationName: string
  movementType: 'RECEIPT' | 'ISSUE' | 'TRANSFER' | 'ADJUSTMENT' | 'RESERVATION' | 'RELEASE'
  quantity: number
  unitCost: number
  totalValue: number
  reference: string
  referenceType: 'PURCHASE_ORDER' | 'SALES_ORDER' | 'TRANSFER_ORDER' | 'ADJUSTMENT' | 'CYCLE_COUNT'
  notes: string
  createdAt: string
  createdBy: string
}

export interface InventoryState {
  stockItems: StockItem[]
  stockMovements: StockMovement[]
  loading: boolean
  error: string | null
  filters: {
    search: string
    warehouse: string
    location: string
    status: string
    minQuantity: number | null
    maxQuantity: number | null
  }
  pagination: {
    page: number
    pageSize: number
    total: number
  }
  selectedStockItem: StockItem | null
  selectedMovement: StockMovement | null
}

const initialState: InventoryState = {
  stockItems: [],
  stockMovements: [],
  loading: false,
  error: null,
  filters: {
    search: '',
    warehouse: '',
    location: '',
    status: '',
    minQuantity: null,
    maxQuantity: null,
  },
  pagination: {
    page: 1,
    pageSize: 20,
    total: 0,
  },
  selectedStockItem: null,
  selectedMovement: null,
}

// Async thunks
export const fetchStockItems = createAsyncThunk(
  'inventory/fetchStockItems',
  async (_, { getState, rejectWithValue }) => {
    try {
      const state = getState() as { inventory: InventoryState }
      const { filters, pagination } = state.inventory
      
      // Mock API call - replace with actual API
      const response = await fetch('/api/inventory/stock-items', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ filters, pagination }),
      })
      
      if (!response.ok) throw new Error('Failed to fetch stock items')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch stock items')
    }
  }
)

export const fetchStockMovements = createAsyncThunk(
  'inventory/fetchStockMovements',
  async (_, { getState, rejectWithValue }) => {
    try {
      const state = getState() as { inventory: InventoryState }
      const { filters, pagination } = state.inventory
      
      // Mock API call - replace with actual API
      const response = await fetch('/api/inventory/stock-movements', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ filters, pagination }),
      })
      
      if (!response.ok) throw new Error('Failed to fetch stock movements')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch stock movements')
    }
  }
)

export const adjustStock = createAsyncThunk(
  'inventory/adjustStock',
  async (adjustment: {
    productId: string
    warehouseId: string
    locationId: string
    quantity: number
    reason: string
    notes: string
  }, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/inventory/adjust', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(adjustment),
      })
      
      if (!response.ok) throw new Error('Failed to adjust stock')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to adjust stock')
    }
  }
)

export const transferStock = createAsyncThunk(
  'inventory/transferStock',
  async (transfer: {
    productId: string
    fromWarehouseId: string
    fromLocationId: string
    toWarehouseId: string
    toLocationId: string
    quantity: number
    notes: string
  }, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/inventory/transfer', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(transfer),
      })
      
      if (!response.ok) throw new Error('Failed to transfer stock')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to transfer stock')
    }
  }
)

const inventorySlice = createSlice({
  name: 'inventory',
  initialState,
  reducers: {
    setFilters: (state, action: PayloadAction<Partial<InventoryState['filters']>>) => {
      state.filters = { ...state.filters, ...action.payload }
      state.pagination.page = 1
    },
    setPagination: (state, action: PayloadAction<Partial<InventoryState['pagination']>>) => {
      state.pagination = { ...state.pagination, ...action.payload }
    },
    setSelectedStockItem: (state, action: PayloadAction<StockItem | null>) => {
      state.selectedStockItem = action.payload
    },
    setSelectedMovement: (state, action: PayloadAction<StockMovement | null>) => {
      state.selectedMovement = action.payload
    },
    clearFilters: (state) => {
      state.filters = initialState.filters
      state.pagination.page = 1
    },
    clearError: (state) => {
      state.error = null
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch stock items
      .addCase(fetchStockItems.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchStockItems.fulfilled, (state, action) => {
        state.loading = false
        state.stockItems = action.payload.stockItems
        state.pagination.total = action.payload.total
      })
      .addCase(fetchStockItems.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch stock movements
      .addCase(fetchStockMovements.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchStockMovements.fulfilled, (state, action) => {
        state.loading = false
        state.stockMovements = action.payload.stockMovements
        state.pagination.total = action.payload.total
      })
      .addCase(fetchStockMovements.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Stock adjustments and transfers
      .addCase(adjustStock.fulfilled, (state, action) => {
        // Update stock items and add movement
        const { stockItem, movement } = action.payload
        const index = state.stockItems.findIndex(item => 
          item.productId === stockItem.productId && 
          item.warehouseId === stockItem.warehouseId &&
          item.locationId === stockItem.locationId
        )
        if (index !== -1) {
          state.stockItems[index] = stockItem
        }
        state.stockMovements.unshift(movement)
      })
      .addCase(transferStock.fulfilled, (state, action) => {
        // Update stock items and add movements
        const { fromStockItem, toStockItem, movements } = action.payload
        
        // Update source location
        const fromIndex = state.stockItems.findIndex(item => 
          item.productId === fromStockItem.productId && 
          item.warehouseId === fromStockItem.warehouseId &&
          item.locationId === fromStockItem.locationId
        )
        if (fromIndex !== -1) {
          state.stockItems[fromIndex] = fromStockItem
        }
        
        // Update destination location
        const toIndex = state.stockItems.findIndex(item => 
          item.productId === toStockItem.productId && 
          item.warehouseId === toStockItem.warehouseId &&
          item.locationId === toStockItem.locationId
        )
        if (toIndex !== -1) {
          state.stockItems[toIndex] = toStockItem
        }
        
        // Add movements
        state.stockMovements.unshift(...movements)
      })
  },
})

export const {
  setFilters,
  setPagination,
  setSelectedStockItem,
  setSelectedMovement,
  clearFilters,
  clearError,
} = inventorySlice.actions

export default inventorySlice.reducer


