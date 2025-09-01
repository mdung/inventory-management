import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'

export interface Location {
  id: string
  warehouseId: string
  code: string
  name: string
  description: string
  type: 'STORAGE' | 'PICKING' | 'RECEIVING' | 'SHIPPING' | 'COLD_STORAGE' | 'HAZARDOUS'
  capacity: number
  currentUtilization: number
  status: 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE'
  parentLocationId?: string
  createdAt: string
  updatedAt: string
}

export interface Warehouse {
  id: string
  code: string
  name: string
  description: string
  address: string
  city: string
  state: string
  country: string
  postalCode: string
  phone: string
  email: string
  manager: string
  status: 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE'
  type: 'DISTRIBUTION' | 'PRODUCTION' | 'COLD_STORAGE' | 'HAZARDOUS' | 'BONDED'
  totalCapacity: number
  currentUtilization: number
  locations: Location[]
  createdAt: string
  updatedAt: string
}

export interface WarehousesState {
  warehouses: Warehouse[]
  locations: Location[]
  loading: boolean
  error: string | null
  filters: {
    search: string
    status: string
    type: string
    city: string
    country: string
  }
  pagination: {
    page: number
    pageSize: number
    total: number
  }
  selectedWarehouse: Warehouse | null
  selectedLocation: Location | null
}

const initialState: WarehousesState = {
  warehouses: [],
  locations: [],
  loading: false,
  error: null,
  filters: {
    search: '',
    status: '',
    type: '',
    city: '',
    country: '',
  },
  pagination: {
    page: 1,
    pageSize: 20,
    total: 0,
  },
  selectedWarehouse: null,
  selectedLocation: null,
}

// Async thunks
export const fetchWarehouses = createAsyncThunk(
  'warehouses/fetchWarehouses',
  async (_, { getState, rejectWithValue }) => {
    try {
      const state = getState() as { warehouses: WarehousesState }
      const { filters, pagination } = state.warehouses
      
      // Mock API call - replace with actual API
      const response = await fetch('/api/warehouses', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ filters, pagination }),
      })
      
      if (!response.ok) throw new Error('Failed to fetch warehouses')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch warehouses')
    }
  }
)

export const fetchLocations = createAsyncThunk(
  'warehouses/fetchLocations',
  async (warehouseId?: string, { rejectWithValue }) => {
    try {
      const url = warehouseId 
        ? `/api/warehouses/${warehouseId}/locations`
        : '/api/locations'
      
      const response = await fetch(url)
      
      if (!response.ok) throw new Error('Failed to fetch locations')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to fetch locations')
    }
  }
)

export const createWarehouse = createAsyncThunk(
  'warehouses/createWarehouse',
  async (warehouse: Omit<Warehouse, 'id' | 'locations' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/warehouses', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(warehouse),
      })
      
      if (!response.ok) throw new Error('Failed to create warehouse')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to create warehouse')
    }
  }
)

export const updateWarehouse = createAsyncThunk(
  'warehouses/updateWarehouse',
  async (warehouse: Partial<Warehouse> & { id: string }, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/warehouses/${warehouse.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(warehouse),
      })
      
      if (!response.ok) throw new Error('Failed to update warehouse')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to update warehouse')
    }
  }
)

export const deleteWarehouse = createAsyncThunk(
  'warehouses/deleteWarehouse',
  async (warehouseId: string, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/warehouses/${warehouseId}`, {
        method: 'DELETE',
      })
      
      if (!response.ok) throw new Error('Failed to delete warehouse')
      
      return warehouseId
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to delete warehouse')
    }
  }
)

export const createLocation = createAsyncThunk(
  'warehouses/createLocation',
  async (location: Omit<Location, 'id' | 'createdAt' | 'updatedAt'>, { rejectWithValue }) => {
    try {
      const response = await fetch('/api/locations', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(location),
      })
      
      if (!response.ok) throw new Error('Failed to create location')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to create location')
    }
  }
)

export const updateLocation = createAsyncThunk(
  'warehouses/updateLocation',
  async (location: Partial<Location> & { id: string }, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/locations/${location.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(location),
      })
      
      if (!response.ok) throw new Error('Failed to update location')
      
      const data = await response.json()
      return data
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to update location')
    }
  }
)

export const deleteLocation = createAsyncThunk(
  'warehouses/deleteLocation',
  async (locationId: string, { rejectWithValue }) => {
    try {
      const response = await fetch(`/api/locations/${locationId}`, {
        method: 'DELETE',
      })
      
      if (!response.ok) throw new Error('Failed to delete location')
      
      return locationId
    } catch (error) {
      return rejectWithValue(error instanceof Error ? error.message : 'Failed to delete location')
    }
  }
)

const warehousesSlice = createSlice({
  name: 'warehouses',
  initialState,
  reducers: {
    setFilters: (state, action: PayloadAction<Partial<WarehousesState['filters']>>) => {
      state.filters = { ...state.filters, ...action.payload }
      state.pagination.page = 1
    },
    setPagination: (state, action: PayloadAction<Partial<WarehousesState['pagination']>>) => {
      state.pagination = { ...state.pagination, ...action.payload }
    },
    setSelectedWarehouse: (state, action: PayloadAction<Warehouse | null>) => {
      state.selectedWarehouse = action.payload
    },
    setSelectedLocation: (state, action: PayloadAction<Location | null>) => {
      state.selectedLocation = action.payload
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
      // Fetch warehouses
      .addCase(fetchWarehouses.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchWarehouses.fulfilled, (state, action) => {
        state.loading = false
        state.warehouses = action.payload.warehouses
        state.pagination.total = action.payload.total
      })
      .addCase(fetchWarehouses.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload as string
      })
      // Fetch locations
      .addCase(fetchLocations.fulfilled, (state, action) => {
        state.locations = action.payload.locations
      })
      // Create warehouse
      .addCase(createWarehouse.fulfilled, (state, action) => {
        state.warehouses.unshift(action.payload)
        state.pagination.total += 1
      })
      // Update warehouse
      .addCase(updateWarehouse.fulfilled, (state, action) => {
        const index = state.warehouses.findIndex(w => w.id === action.payload.id)
        if (index !== -1) {
          state.warehouses[index] = action.payload
        }
        if (state.selectedWarehouse?.id === action.payload.id) {
          state.selectedWarehouse = action.payload
        }
      })
      // Delete warehouse
      .addCase(deleteWarehouse.fulfilled, (state, action) => {
        state.warehouses = state.warehouses.filter(w => w.id !== action.payload)
        state.pagination.total -= 1
        if (state.selectedWarehouse?.id === action.payload) {
          state.selectedWarehouse = null
        }
      })
      // Create location
      .addCase(createLocation.fulfilled, (state, action) => {
        state.locations.unshift(action.payload)
      })
      // Update location
      .addCase(updateLocation.fulfilled, (state, action) => {
        const index = state.locations.findIndex(l => l.id === action.payload.id)
        if (index !== -1) {
          state.locations[index] = action.payload
        }
        if (state.selectedLocation?.id === action.payload.id) {
          state.selectedLocation = action.payload
        }
      })
      // Delete location
      .addCase(deleteLocation.fulfilled, (state, action) => {
        state.locations = state.locations.filter(l => l.id !== action.payload)
        if (state.selectedLocation?.id === action.payload) {
          state.selectedLocation = null
        }
      })
  },
})

export const {
  setFilters,
  setPagination,
  setSelectedWarehouse,
  setSelectedLocation,
  clearFilters,
  clearError,
} = warehousesSlice.actions

export default warehousesSlice.reducer


