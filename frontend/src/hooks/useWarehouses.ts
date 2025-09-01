import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'

// Types
export interface Location {
  id: string
  code: string
  name: string
  type: 'STORAGE' | 'PICKING' | 'RECEIVING' | 'SHIPPING' | 'COLD_STORAGE' | 'HAZARDOUS'
  status: 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE'
  area: number
  capacity: number
  currentUtilization: number
  temperature?: number
  humidity?: number
  securityLevel: 'LOW' | 'MEDIUM' | 'HIGH'
  notes?: string
  createdAt: string
  updatedAt: string
}

export interface Warehouse {
  id: string
  code: string
  name: string
  description?: string
  type: 'DISTRIBUTION_CENTER' | 'FULFILLMENT_CENTER' | 'COLD_STORAGE' | 'HAZARDOUS' | 'BONDED'
  status: 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE'
  address: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  contact: {
    phone: string
    email: string
    website?: string
  }
  manager: {
    name: string
    phone: string
    email: string
  }
  properties: {
    totalArea: number
    totalCapacity: number
    currentUtilization: number
    securityLevel: 'LOW' | 'MEDIUM' | 'HIGH'
    climateControlled: boolean
    refrigeration: boolean
    hazardousStorage: boolean
    bondedStorage: boolean
  }
  operatingHours: {
    monday: { open: string; close: string; closed: boolean }
    tuesday: { open: string; close: string; closed: boolean }
    wednesday: { open: string; close: string; closed: boolean }
    thursday: { open: string; close: string; closed: boolean }
    friday: { open: string; close: string; closed: boolean }
    saturday: { open: string; close: string; closed: boolean }
    sunday: { open: string; close: string; closed: boolean }
  }
  timezone: string
  currency: string
  notes?: string
  locations: Location[]
  createdAt: string
  updatedAt: string
}

export interface WarehouseFilters {
  search?: string
  type?: string
  status?: string
  country?: string
  climateControlled?: boolean
  hazardousStorage?: boolean
}

export interface CreateWarehouseRequest {
  code: string
  name: string
  description?: string
  type: string
  address: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  contact: {
    phone: string
    email: string
    website?: string
  }
  manager: {
    name: string
    phone: string
    email: string
  }
  properties: {
    totalArea: number
    totalCapacity: number
    securityLevel: string
    climateControlled: boolean
    refrigeration: boolean
    hazardousStorage: boolean
    bondedStorage: boolean
  }
  operatingHours: {
    monday: { open: string; close: string; closed: boolean }
    tuesday: { open: string; close: string; closed: boolean }
    wednesday: { open: string; close: string; closed: boolean }
    thursday: { open: string; close: string; closed: boolean }
    friday: { open: string; close: string; closed: boolean }
    saturday: { open: string; close: string; closed: boolean }
    sunday: { open: string; close: string; closed: boolean }
  }
  timezone: string
  currency: string
  notes?: string
}

export interface UpdateWarehouseRequest extends Partial<CreateWarehouseRequest> {
  id: string
}

export interface CreateLocationRequest {
  warehouseId: string
  code: string
  name: string
  type: string
  area: number
  capacity: number
  temperature?: number
  humidity?: number
  securityLevel: string
  notes?: string
}

export interface UpdateLocationRequest extends Partial<CreateLocationRequest> {
  id: string
}

// Mock API functions - replace with actual API calls
const warehouseApi = {
  getWarehouses: async (filters?: WarehouseFilters): Promise<Warehouse[]> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockWarehouses: Warehouse[] = [
      {
        id: '1',
        code: 'MDC-001',
        name: 'Main Distribution Center',
        description: 'Primary warehouse for electronics and accessories',
        type: 'DISTRIBUTION_CENTER',
        status: 'ACTIVE',
        address: {
          street: '123 Industrial Blvd',
          city: 'Austin',
          state: 'TX',
          postalCode: '78701',
          country: 'USA'
        },
        contact: {
          phone: '+1-512-555-0100',
          email: 'mdc@company.com',
          website: 'https://company.com/warehouses/mdc'
        },
        manager: {
          name: 'John Smith',
          phone: '+1-512-555-0101',
          email: 'john.smith@company.com'
        },
        properties: {
          totalArea: 50000,
          totalCapacity: 100000,
          currentUtilization: 75,
          securityLevel: 'HIGH',
          climateControlled: true,
          refrigeration: false,
          hazardousStorage: false,
          bondedStorage: false
        },
        operatingHours: {
          monday: { open: '06:00', close: '22:00', closed: false },
          tuesday: { open: '06:00', close: '22:00', closed: false },
          wednesday: { open: '06:00', close: '22:00', closed: false },
          thursday: { open: '06:00', close: '22:00', closed: false },
          friday: { open: '06:00', close: '22:00', closed: false },
          saturday: { open: '08:00', close: '18:00', closed: false },
          sunday: { open: '08:00', close: '18:00', closed: false }
        },
        timezone: 'America/Chicago',
        currency: 'USD',
        notes: 'Main warehouse with 24/7 security',
        locations: [
          {
            id: '1',
            code: 'A-01',
            name: 'Storage Area A-01',
            type: 'STORAGE',
            status: 'ACTIVE',
            area: 1000,
            capacity: 2000,
            currentUtilization: 80,
            securityLevel: 'HIGH',
            notes: 'General storage area'
          },
          {
            id: '2',
            code: 'P-01',
            name: 'Picking Zone P-01',
            type: 'PICKING',
            status: 'ACTIVE',
            area: 500,
            capacity: 1000,
            currentUtilization: 60,
            securityLevel: 'MEDIUM',
            notes: 'Fast-moving items'
          }
        ],
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-15T00:00:00Z'
      },
      {
        id: '2',
        code: 'FDC-001',
        name: 'Fulfillment Center East',
        description: 'Regional fulfillment center for fast delivery',
        type: 'FULFILLMENT_CENTER',
        status: 'ACTIVE',
        address: {
          street: '456 Commerce Way',
          city: 'Atlanta',
          state: 'GA',
          postalCode: '30301',
          country: 'USA'
        },
        contact: {
          phone: '+1-404-555-0200',
          email: 'fdc-east@company.com',
          website: 'https://company.com/warehouses/fdc-east'
        },
        manager: {
          name: 'Sarah Johnson',
          phone: '+1-404-555-0201',
          email: 'sarah.johnson@company.com'
        },
        properties: {
          totalArea: 30000,
          totalCapacity: 60000,
          currentUtilization: 85,
          securityLevel: 'MEDIUM',
          climateControlled: true,
          refrigeration: false,
          hazardousStorage: false,
          bondedStorage: false
        },
        operatingHours: {
          monday: { open: '07:00', close: '21:00', closed: false },
          tuesday: { open: '07:00', close: '21:00', closed: false },
          wednesday: { open: '07:00', close: '21:00', closed: false },
          thursday: { open: '07:00', close: '21:00', closed: false },
          friday: { open: '07:00', close: '21:00', closed: false },
          saturday: { open: '09:00', close: '17:00', closed: false },
          sunday: { open: '09:00', close: '17:00', closed: false }
        },
        timezone: 'America/New_York',
        currency: 'USD',
        notes: 'Regional fulfillment center',
        locations: [
          {
            id: '3',
            code: 'B-01',
            name: 'Storage Area B-01',
            type: 'STORAGE',
            status: 'ACTIVE',
            area: 800,
            capacity: 1600,
            currentUtilization: 90,
            securityLevel: 'MEDIUM',
            notes: 'Regional storage'
          }
        ],
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-14T00:00:00Z'
      }
    ]
    
    let filtered = mockWarehouses
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(w => 
        w.name.toLowerCase().includes(searchLower) ||
        w.code.toLowerCase().includes(searchLower) ||
        w.description?.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.type) {
      filtered = filtered.filter(w => w.type === filters.type)
    }
    
    if (filters?.status) {
      filtered = filtered.filter(w => w.status === filters.status)
    }
    
    if (filters?.country) {
      filtered = filtered.filter(w => w.address.country === filters.country)
    }
    
    if (filters?.climateControlled !== undefined) {
      filtered = filtered.filter(w => w.properties.climateControlled === filters.climateControlled)
    }
    
    if (filters?.hazardousStorage !== undefined) {
      filtered = filtered.filter(w => w.properties.hazardousStorage === filters.hazardousStorage)
    }
    
    return filtered
  },
  
  getWarehouseById: async (id: string): Promise<Warehouse> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const mockWarehouses: Warehouse[] = [
      {
        id: '1',
        code: 'MDC-001',
        name: 'Main Distribution Center',
        description: 'Primary warehouse for electronics and accessories',
        type: 'DISTRIBUTION_CENTER',
        status: 'ACTIVE',
        address: {
          street: '123 Industrial Blvd',
          city: 'Austin',
          state: 'TX',
          postalCode: '78701',
          country: 'USA'
        },
        contact: {
          phone: '+1-512-555-0100',
          email: 'mdc@company.com',
          website: 'https://company.com/warehouses/mdc'
        },
        manager: {
          name: 'John Smith',
          phone: '+1-512-555-0101',
          email: 'john.smith@company.com'
        },
        properties: {
          totalArea: 50000,
          totalCapacity: 100000,
          currentUtilization: 75,
          securityLevel: 'HIGH',
          climateControlled: true,
          refrigeration: false,
          hazardousStorage: false,
          bondedStorage: false
        },
        operatingHours: {
          monday: { open: '06:00', close: '22:00', closed: false },
          tuesday: { open: '06:00', close: '22:00', closed: false },
          wednesday: { open: '06:00', close: '22:00', closed: false },
          thursday: { open: '06:00', close: '22:00', closed: false },
          friday: { open: '06:00', close: '22:00', closed: false },
          saturday: { open: '08:00', close: '18:00', closed: false },
          sunday: { open: '08:00', close: '18:00', closed: false }
        },
        timezone: 'America/Chicago',
        currency: 'USD',
        notes: 'Main warehouse with 24/7 security',
        locations: [],
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-15T00:00:00Z'
      }
    ]
    
    const warehouse = mockWarehouses.find(w => w.id === id)
    if (!warehouse) {
      throw new Error('Warehouse not found')
    }
    
    return warehouse
  },
  
  createWarehouse: async (data: CreateWarehouseRequest): Promise<Warehouse> => {
    await new Promise(resolve => setTimeout(resolve, 800))
    
    const newWarehouse: Warehouse = {
      ...data,
      id: Math.random().toString(36).substr(2, 9),
      status: 'ACTIVE',
      properties: {
        ...data.properties,
        currentUtilization: 0
      },
      locations: [],
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newWarehouse
  },
  
  updateWarehouse: async (data: UpdateWarehouseRequest): Promise<Warehouse> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    // In real implementation, this would update the existing warehouse
    const updatedWarehouse: Warehouse = {
      id: data.id,
      code: data.code || 'WH-001',
      name: data.name || 'Warehouse Name',
      description: data.description,
      type: data.type as any || 'DISTRIBUTION_CENTER',
      status: 'ACTIVE',
      address: data.address || {
        street: 'Street',
        city: 'City',
        state: 'State',
        postalCode: '00000',
        country: 'Country'
      },
      contact: data.contact || {
        phone: '+1-000-000-0000',
        email: 'email@company.com'
      },
      manager: data.manager || {
        name: 'Manager Name',
        phone: '+1-000-000-0000',
        email: 'manager@company.com'
      },
      properties: {
        totalArea: data.properties?.totalArea || 0,
        totalCapacity: data.properties?.totalCapacity || 0,
        currentUtilization: 0,
        securityLevel: data.properties?.securityLevel as any || 'MEDIUM',
        climateControlled: data.properties?.climateControlled || false,
        refrigeration: data.properties?.refrigeration || false,
        hazardousStorage: data.properties?.hazardousStorage || false,
        bondedStorage: data.properties?.bondedStorage || false
      },
      operatingHours: data.operatingHours || {
        monday: { open: '08:00', close: '18:00', closed: false },
        tuesday: { open: '08:00', close: '18:00', closed: false },
        wednesday: { open: '08:00', close: '18:00', closed: false },
        thursday: { open: '08:00', close: '18:00', closed: false },
        friday: { open: '08:00', close: '18:00', closed: false },
        saturday: { open: '09:00', close: '17:00', closed: false },
        sunday: { open: '09:00', close: '17:00', closed: false }
      },
      timezone: data.timezone || 'UTC',
      currency: data.currency || 'USD',
      notes: data.notes,
      locations: [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedWarehouse
  },
  
  deleteWarehouse: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    console.log(`Deleting warehouse with ID: ${id}`)
  },
  
  getWarehouseTypes: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 200))
    return ['DISTRIBUTION_CENTER', 'FULFILLMENT_CENTER', 'COLD_STORAGE', 'HAZARDOUS', 'BONDED']
  },
  
  getCountries: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 200))
    return ['USA', 'Canada', 'Mexico', 'UK', 'Germany', 'France', 'Japan', 'China', 'India', 'Australia']
  },
  
  createLocation: async (data: CreateLocationRequest): Promise<Location> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    const newLocation: Location = {
      ...data,
      id: Math.random().toString(36).substr(2, 9),
      status: 'ACTIVE',
      currentUtilization: 0,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newLocation
  },
  
  updateLocation: async (data: UpdateLocationRequest): Promise<Location> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const updatedLocation: Location = {
      id: data.id,
      code: data.code || 'LOC-001',
      name: data.name || 'Location Name',
      type: data.type as any || 'STORAGE',
      status: 'ACTIVE',
      area: data.area || 0,
      capacity: data.capacity || 0,
      currentUtilization: 0,
      temperature: data.temperature,
      humidity: data.humidity,
      securityLevel: data.securityLevel as any || 'MEDIUM',
      notes: data.notes,
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedLocation
  },
  
  deleteLocation: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    console.log(`Deleting location with ID: ${id}`)
  }
}

// Hook
export const useWarehouses = (filters?: WarehouseFilters) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState('')
  const [typeFilter, setTypeFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [countryFilter, setCountryFilter] = useState('')

  // Query for warehouses
  const {
    data: warehouses = [],
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['warehouses', filters],
    queryFn: () => warehouseApi.getWarehouses(filters),
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Query for warehouse types
  const { data: warehouseTypes = [] } = useQuery({
    queryKey: ['warehouse-types'],
    queryFn: () => warehouseApi.getWarehouseTypes(),
    staleTime: 30 * 60 * 1000, // 30 minutes
  })

  // Query for countries
  const { data: countries = [] } = useQuery({
    queryKey: ['countries'],
    queryFn: () => warehouseApi.getCountries(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  // Create warehouse mutation
  const createWarehouseMutation = useMutation({
    mutationFn: warehouseApi.createWarehouse,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  // Update warehouse mutation
  const updateWarehouseMutation = useMutation({
    mutationFn: warehouseApi.updateWarehouse,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  // Delete warehouse mutation
  const deleteWarehouseMutation = useMutation({
    mutationFn: warehouseApi.deleteWarehouse,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  // Create location mutation
  const createLocationMutation = useMutation({
    mutationFn: warehouseApi.createLocation,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  // Update location mutation
  const updateLocationMutation = useMutation({
    mutationFn: warehouseApi.updateLocation,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  // Delete location mutation
  const deleteLocationMutation = useMutation({
    mutationFn: warehouseApi.deleteLocation,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  // Filtered warehouses
  const filteredWarehouses = useMemo(() => {
    let filtered = warehouses

    if (searchTerm) {
      const searchLower = searchTerm.toLowerCase()
      filtered = filtered.filter(w => 
        w.name.toLowerCase().includes(searchLower) ||
        w.code.toLowerCase().includes(searchLower) ||
        w.description?.toLowerCase().includes(searchLower)
      )
    }

    if (typeFilter) {
      filtered = filtered.filter(w => w.type === typeFilter)
    }

    if (statusFilter) {
      filtered = filtered.filter(w => w.status === statusFilter)
    }

    if (countryFilter) {
      filtered = filtered.filter(w => w.address.country === countryFilter)
    }

    return filtered
  }, [warehouses, searchTerm, typeFilter, statusFilter, countryFilter])

  // Actions
  const createWarehouse = useCallback(async (data: CreateWarehouseRequest) => {
    try {
      const result = await createWarehouseMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createWarehouseMutation])

  const updateWarehouse = useCallback(async (data: UpdateWarehouseRequest) => {
    try {
      const result = await updateWarehouseMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateWarehouseMutation])

  const deleteWarehouse = useCallback(async (id: string) => {
    try {
      await deleteWarehouseMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteWarehouseMutation])

  const createLocation = useCallback(async (data: CreateLocationRequest) => {
    try {
      const result = await createLocationMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createLocationMutation])

  const updateLocation = useCallback(async (data: UpdateLocationRequest) => {
    try {
      const result = await updateLocationMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateLocationMutation])

  const deleteLocation = useCallback(async (id: string) => {
    try {
      await deleteLocationMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteLocationMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setTypeFilter('')
    setStatusFilter('')
    setCountryFilter('')
  }, [])

  return {
    // Data
    warehouses: filteredWarehouses,
    warehouseTypes,
    countries,
    isLoading,
    error,
    
    // Filters
    searchTerm,
    setSearchTerm,
    typeFilter,
    setTypeFilter,
    statusFilter,
    setStatusFilter,
    countryFilter,
    setCountryFilter,
    clearFilters,
    
    // Actions
    createWarehouse,
    updateWarehouse,
    deleteWarehouse,
    createLocation,
    updateLocation,
    deleteLocation,
    refetch,
    
    // Mutation states
    isCreating: createWarehouseMutation.isPending,
    isUpdating: updateWarehouseMutation.isPending,
    isDeleting: deleteWarehouseMutation.isPending,
    isCreatingLocation: createLocationMutation.isPending,
    isUpdatingLocation: updateLocationMutation.isPending,
    isDeletingLocation: deleteLocationMutation.isPending,
    
    // Mutation errors
    createError: createWarehouseMutation.error,
    updateError: updateWarehouseMutation.error,
    deleteError: deleteWarehouseMutation.error,
    createLocationError: createLocationMutation.error,
    updateLocationError: updateLocationMutation.error,
    deleteLocationError: deleteLocationMutation.error,
  }
}

// Individual warehouse hook
export const useWarehouse = (id: string) => {
  const queryClient = useQueryClient()

  const {
    data: warehouse,
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['warehouse', id],
    queryFn: () => warehouseApi.getWarehouseById(id),
    enabled: !!id,
    staleTime: 5 * 60 * 1000, // 5 minutes
  })

  const updateWarehouseMutation = useMutation({
    mutationFn: warehouseApi.updateWarehouse,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouse', id] })
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
    },
  })

  const updateWarehouse = useCallback(async (data: UpdateWarehouseRequest) => {
    try {
      const result = await updateWarehouseMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateWarehouseMutation])

  return {
    warehouse,
    isLoading,
    error,
    updateWarehouse,
    refetch,
    isUpdating: updateWarehouseMutation.isPending,
    updateError: updateWarehouseMutation.error,
  }
}


