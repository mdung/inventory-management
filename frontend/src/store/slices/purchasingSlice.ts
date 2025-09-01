import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'

export interface Supplier {
  id: string
  code: string
  name: string
  contactPerson: string
  email: string
  phone: string
  address: string
  city: string
  country: string
  status: 'ACTIVE' | 'INACTIVE' | 'BLACKLISTED'
  paymentTerms: string
  rating: number
  createdAt: string
  updatedAt: string
}

export interface PurchaseOrderItem {
  id: string
  productId: string
  productName: string
  productSku: string
  quantity: number
  unitCost: number
  totalCost: number
  receivedQuantity: number
  status: 'PENDING' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED' | 'CANCELLED'
}

export interface PurchaseOrder {
  id: string
  orderNumber: string
  supplierId: string
  supplierName: string
  orderDate: string
  expectedDeliveryDate: string
  status: 'DRAFT' | 'PENDING_APPROVAL' | 'APPROVED' | 'ORDERED' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED' | 'CANCELLED'
  totalAmount: number
  currency: string
  notes: string
  items: PurchaseOrderItem[]
  createdBy: string
  approvedBy?: string
  approvedAt?: string
  createdAt: string
  updatedAt: string
}

export interface GoodsReceiptNote {
  id: string
  grnNumber: string
  purchaseOrderId: string
  purchaseOrderNumber: string
  supplierId: string
  supplierName: string
  receiptDate: string
  warehouseId: string
  warehouseName: string
  status: 'DRAFT' | 'RECEIVED' | 'VERIFIED' | 'POSTED'
  totalQuantity: number
  totalValue: number
  notes: string
  receivedBy: string
  verifiedBy?: string
  createdAt: string
  updatedAt: string
}

export interface PurchasingState {
  purchaseOrders: PurchaseOrder[]
  suppliers: Supplier[]
  goodsReceiptNotes: GoodsReceiptNote[]
  loading: boolean
  error: string | null
  filters: {
    search: string
    status: string
    supplier: string
    dateFrom: string
    dateTo: string
  }
  pagination: {
    page: number
    pageSize: number
    total: number
  }
  selectedPurchaseOrder: PurchaseOrder | null
  selectedSupplier: Supplier | null
  selectedGRN: GoodsReceiptNote | null
}

const initialState: PurchasingState = {
  purchaseOrders: [],
  suppliers: [],
  goodsReceiptNotes: [],
  loading: false,
  error: null,
  filters: {
    search: '',
    status: '',
    supplier: '',
    dateFrom: '',
    dateTo: '',
  },
  pagination: {
    page: 1,
    pageSize: 20,
    total: 0,
  },
  selectedPurchaseOrder: null,
  selectedSupplier: null,
  selectedGRN: null,
}

// Async thunks
export const fetchPurchaseOrders = createAsyncThunk(
  'purchasing/fetchPurchaseOrders',
  async (_, { getState, rejectWithValue }) => {
    try {
      const state = getState() as { purchasing: PurchasingState }
      const { filters, pagination } = state.purchasing
      
      // Mock API call - replace with actual API
      const response = await fetch('/api/purchasing/purchase-orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ filters, pagination }),
      })
      
      if (!response.ok) throw new Error('Failed to fetch purchase orders')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch purchase orders')
    }
  }
)

export const fetchSuppliers = createAsyncThunk(
  'purchasing/fetchSuppliers',
  async (_, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/purchasing/suppliers')
      
      if (!response.ok) throw new Error('Failed to fetch suppliers')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch suppliers')
    }
  }
)

export const createPurchaseOrder = createAsyncThunk(
  'purchasing/createPurchaseOrder',
  async (purchaseOrder: Omit<PurchaseOrder, 'id' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/purchasing/purchase-orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(purchaseOrder),
      })
      
      if (!response.ok) throw new Error('Failed to create purchase order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to create purchase order')
    }
  }
)

export const updatePurchaseOrder = createAsyncThunk(
  'purchasing/updatePurchaseOrder',
  async (purchaseOrder: Partial<PurchaseOrder> & { id: string }, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/purchasing/purchase-orders/${purchaseOrder.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(purchaseOrder),
      })
      
      if (!response.ok) throw new Error('Failed to update purchase order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to update purchase order')
    }
  }
)

export const approvePurchaseOrder = createAsyncThunk(
  'purchasing/approvePurchaseOrder',
  async (purchaseOrderId: string, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/purchasing/purchase-orders/${purchaseOrderId}/approve`, {
        method: 'POST',
      })
      
      if (!response.ok) throw new Error('Failed to approve purchase order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to approve purchase order')
    }
  }
)

export const receiveGoods = createAsyncThunk(
  'purchasing/receiveGoods',
  async (grn: Omit<GoodsReceiptNote, 'id' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/purchasing/goods-receipt', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(grn),
      })
      
      if (!response.ok) throw new Error('Failed to receive goods')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to receive goods')
    }
  }
)

const purchasingSlice = createSlice({
  name: 'purchasing',
  initialState,
  reducers: {
    setFilters: (state, action: PayloadAction<Partial<PurchasingState['filters']>>) => {
      state.filters = { ...state.filters, ...action.payload }
      state.pagination.page = 1
    },
    setPagination: (state, action: PayloadAction<Partial<PurchasingState['pagination']>>) => {
      state.pagination = { ...state.pagination, ...action.payload }
    },
    setSelectedPurchaseOrder: (state, action: PayloadAction<PurchaseOrder | null>) => {
      state.selectedPurchaseOrder = action.payload
    },
    setSelectedSupplier: (state, action: PayloadAction<Supplier | null>) => {
      state.selectedSupplier = action.payload
    },
    setSelectedGRN: (state, action: PayloadAction<GoodsReceiptNote | null>) => {
      state.selectedGRN = action.payload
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
      // Fetch purchase orders
      .addCase(fetchPurchaseOrders.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchPurchaseOrders.fulfilled, (state, action) => {
        state.loading = false
        state.purchaseOrders = action.payload.purchaseOrders
        state.pagination.total = action.payload.total
      })
      .addCase(fetchPurchaseOrders.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch suppliers
      .addCase(fetchSuppliers.fulfilled, (state, action) => {
        state.suppliers = action.payload.suppliers
      })
      // Create purchase order
      .addCase(createPurchaseOrder.fulfilled, (state, action) => {
        state.purchaseOrders.unshift(action.payload)
        state.pagination.total += 1
      })
      // Update purchase order
      .addCase(updatePurchaseOrder.fulfilled, (state, action) => {
        const index = state.purchaseOrders.findIndex(po => po.id === action.payload.id)
        if (index !== -1) {
          state.purchaseOrders[index] = action.payload
        }
        if (state.selectedPurchaseOrder?.id === action.payload.id) {
          state.selectedPurchaseOrder = action.payload
        }
      })
      // Approve purchase order
      .addCase(approvePurchaseOrder.fulfilled, (state, action) => {
        const index = state.purchaseOrders.findIndex(po => po.id === action.payload.id)
        if (index !== -1) {
          state.purchaseOrders[index] = action.payload
        }
        if (state.selectedPurchaseOrder?.id === action.payload.id) {
          state.selectedPurchaseOrder = action.payload
        }
      })
      // Receive goods
      .addCase(receiveGoods.fulfilled, (state, action) => {
        const { grn, updatedPurchaseOrder } = action.payload
        state.goodsReceiptNotes.unshift(grn)
        
        // Update purchase order status
        const index = state.purchaseOrders.findIndex(po => po.id === updatedPurchaseOrder.id)
        if (index !== -1) {
          state.purchaseOrders[index] = updatedPurchaseOrder
        }
        if (state.selectedPurchaseOrder?.id === updatedPurchaseOrder.id) {
          state.selectedPurchaseOrder = updatedPurchaseOrder
        }
      })
  },
})

export const {
  setFilters,
  setPagination,
  setSelectedPurchaseOrder,
  setSelectedSupplier,
  setSelectedGRN,
  clearFilters,
  clearError,
} = purchasingSlice.actions

export default purchasingSlice.reducer


