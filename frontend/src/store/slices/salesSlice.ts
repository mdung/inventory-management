import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'

export interface Customer {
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
  creditLimit: number
  paymentTerms: string
  rating: number
  createdAt: string
  updatedAt: string
}

export interface SalesOrderItem {
  id: string
  productId: string
  productName: string
  productSku: string
  quantity: number
  unitPrice: number
  totalPrice: number
  pickedQuantity: number
  shippedQuantity: number
  status: 'PENDING' | 'PARTIALLY_PICKED' | 'FULLY_PICKED' | 'PARTIALLY_SHIPPED' | 'FULLY_SHIPPED' | 'CANCELLED'
}

export interface SalesOrder {
  id: string
  orderNumber: string
  customerId: string
  customerName: string
  orderDate: string
  expectedShipDate: string
  status: 'DRAFT' | 'PENDING_APPROVAL' | 'APPROVED' | 'PROCESSING' | 'PARTIALLY_SHIPPED' | 'FULLY_SHIPPED' | 'CANCELLED'
  totalAmount: number
  currency: string
  shippingAddress: string
  billingAddress: string
  notes: string
  items: SalesOrderItem[]
  createdBy: string
  approvedBy?: string
  approvedAt?: string
  createdAt: string
  updatedAt: string
}

export interface PickingOrder {
  id: string
  pickingNumber: string
  salesOrderId: string
  salesOrderNumber: string
  customerId: string
  customerName: string
  warehouseId: string
  warehouseName: string
  status: 'DRAFT' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'
  totalItems: number
  pickedItems: number
  assignedTo: string
  startedAt?: string
  completedAt?: string
  createdAt: string
  updatedAt: string
}

export interface ShippingOrder {
  id: string
  shippingNumber: string
  salesOrderId: string
  salesOrderNumber: string
  customerId: string
  customerName: string
  warehouseId: string
  warehouseName: string
  carrier: string
  trackingNumber: string
  status: 'DRAFT' | 'PACKED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
  shippedDate?: string
  deliveredDate?: string
  shippingCost: number
  notes: string
  createdBy: string
  createdAt: string
  updatedAt: string
}

export interface SalesState {
  salesOrders: SalesOrder[]
  customers: Customer[]
  pickingOrders: PickingOrder[]
  shippingOrders: ShippingOrder[]
  loading: boolean
  error: string | null
  filters: {
    search: string
    status: string
    customer: string
    dateFrom: string
    dateTo: string
  }
  pagination: {
    page: number
    pageSize: number
    total: number
  }
  selectedSalesOrder: SalesOrder | null
  selectedCustomer: Customer | null
  selectedPickingOrder: PickingOrder | null
  selectedShippingOrder: ShippingOrder | null
}

const initialState: SalesState = {
  salesOrders: [],
  customers: [],
  pickingOrders: [],
  shippingOrders: [],
  loading: false,
  error: null,
  filters: {
    search: '',
    status: '',
    customer: '',
    dateFrom: '',
    dateTo: '',
  },
  pagination: {
    page: 1,
    pageSize: 20,
    total: 0,
  },
  selectedSalesOrder: null,
  selectedCustomer: null,
  selectedPickingOrder: null,
  selectedShippingOrder: null,
}

// Async thunks
export const fetchSalesOrders = createAsyncThunk(
  'sales/fetchSalesOrders',
  async (_, { getState, rejectWithValue }) => {
    try {
      const state = getState() as { sales: SalesState }
      const { filters, pagination } = state.sales
      
      // Mock API call - replace with actual API
      const response = await fetch('/api/sales/sales-orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ filters, pagination }),
      })
      
      if (!response.ok) throw new Error('Failed to fetch sales orders')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch sales orders')
    }
  }
)

export const fetchCustomers = createAsyncThunk(
  'sales/fetchCustomers',
  async (_, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/sales/customers')
      
      if (!response.ok) throw new Error('Failed to fetch customers')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch customers')
    }
  }
)

export const createSalesOrder = createAsyncThunk(
  'sales/createSalesOrder',
  async (salesOrder: Omit<SalesOrder, 'id' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/sales/sales-orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(salesOrder),
      })
      
      if (!response.ok) throw new Error('Failed to create sales order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to create sales order')
    }
  }
)

export const updateSalesOrder = createAsyncThunk(
  'sales/updateSalesOrder',
  async (salesOrder: Partial<SalesOrder> & { id: string }, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/sales/sales-orders/${salesOrder.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(salesOrder),
      })
      
      if (!response.ok) throw new Error('Failed to update sales order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to update sales order')
    }
  }
)

export const approveSalesOrder = createAsyncThunk(
  'sales/approveSalesOrder',
  async (salesOrderId: string, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/sales/sales-orders/${salesOrderId}/approve`, {
        method: 'POST',
      })
      
      if (!response.ok) throw new Error('Failed to approve sales order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to approve sales order')
    }
  }
)

export const createPickingOrder = createAsyncThunk(
  'sales/createPickingOrder',
  async (pickingOrder: Omit<PickingOrder, 'id' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/sales/picking-orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(pickingOrder),
      })
      
      if (!response.ok) throw new Error('Failed to create picking order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to create picking order')
    }
  }
)

export const createShippingOrder = createAsyncThunk(
  'sales/createShippingOrder',
  async (shippingOrder: Omit<ShippingOrder, 'id' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/sales/shipping-orders', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(shippingOrder),
      })
      
      if (!response.ok) throw new Error('Failed to create shipping order')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to create shipping order')
    }
  }
)

const salesSlice = createSlice({
  name: 'sales',
  initialState,
  reducers: {
    setFilters: (state, action: PayloadAction<Partial<SalesState['filters']>>) => {
      state.filters = { ...state.filters, ...action.payload }
      state.pagination.page = 1
    },
    setPagination: (state, action: PayloadAction<Partial<SalesState['pagination']>>) => {
      state.pagination = { ...state.pagination, ...action.payload }
    },
    setSelectedSalesOrder: (state, action: PayloadAction<SalesOrder | null>) => {
      state.selectedSalesOrder = action.payload
    },
    setSelectedCustomer: (state, action: PayloadAction<Customer | null>) => {
      state.selectedCustomer = action.payload
    },
    setSelectedPickingOrder: (state, action: PayloadAction<PickingOrder | null>) => {
      state.selectedPickingOrder = action.payload
    },
    setSelectedShippingOrder: (state, action: PayloadAction<ShippingOrder | null>) => {
      state.selectedShippingOrder = action.payload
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
      // Fetch sales orders
      .addCase(fetchSalesOrders.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchSalesOrders.fulfilled, (state, action) => {
        state.loading = false
        state.salesOrders = action.payload.salesOrders
        state.pagination.total = action.payload.total
      })
      .addCase(fetchSalesOrders.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch customers
      .addCase(fetchCustomers.fulfilled, (state, action) => {
        state.customers = action.payload.customers
      })
      // Create sales order
      .addCase(createSalesOrder.fulfilled, (state, action) => {
        state.salesOrders.unshift(action.payload)
        state.pagination.total += 1
      })
      // Update sales order
      .addCase(updateSalesOrder.fulfilled, (state, action) => {
        const index = state.salesOrders.findIndex(so => so.id === action.payload.id)
        if (index !== -1) {
          state.salesOrders[index] = action.payload
        }
        if (state.selectedSalesOrder?.id === action.payload.id) {
          state.selectedSalesOrder = action.payload
        }
      })
      // Approve sales order
      .addCase(approveSalesOrder.fulfilled, (state, action) => {
        const index = state.salesOrders.findIndex(so => so.id === action.payload.id)
        if (index !== -1) {
          state.salesOrders[index] = action.payload
        }
        if (state.selectedSalesOrder?.id === action.payload.id) {
          state.selectedSalesOrder = action.payload
        }
      })
      // Create picking order
      .addCase(createPickingOrder.fulfilled, (state, action) => {
        state.pickingOrders.unshift(action.payload)
      })
      // Create shipping order
      .addCase(createShippingOrder.fulfilled, (state, action) => {
        state.shippingOrders.unshift(action.payload)
      })
  },
})

export const {
  setFilters,
  setPagination,
  setSelectedSalesOrder,
  setSelectedCustomer,
  setSelectedPickingOrder,
  setSelectedShippingOrder,
  clearFilters,
  clearError,
} = salesSlice.actions

export default salesSlice.reducer


