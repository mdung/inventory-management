import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { productApi as realProductApi } from '@/services/productApi'

// Types
export interface Product {
  id: string
  sku: string
  name: string
  description?: string
  category: string
  status: 'ACTIVE' | 'INACTIVE' | 'DISCONTINUED'
  costPrice: number
  sellingPrice: number
  taxRate: number
  unitOfMeasure: string
  weight?: number
  dimensions?: {
    length: number
    width: number
    height: number
  }
  trackLots: boolean
  trackSerialNumbers: boolean
  trackExpiryDates: boolean
  reorderPoint: number
  maxStock: number
  leadTime: number
  supplierId?: string
  supplierName?: string
  imageUrl?: string
  notes?: string
  createdAt: string
  updatedAt: string
}

export interface ProductFilters {
  search?: string
  category?: string
  status?: string
  supplierId?: string
  minPrice?: number
  maxPrice?: number
  inStock?: boolean
  lowStock?: boolean
}

export interface CreateProductRequest {
  sku: string
  name: string
  description?: string
  category: string
  costPrice: number
  sellingPrice: number
  taxRate: number
  unitOfMeasure: string
  weight?: number
  dimensions?: {
    length: number
    width: number
    height: number
  }
  trackLots: boolean
  trackSerialNumbers: boolean
  trackExpiryDates: boolean
  reorderPoint: number
  maxStock: number
  leadTime: number
  supplierId?: string
  notes?: string
}

export interface UpdateProductRequest extends Partial<CreateProductRequest> {
  id: string
}

// Mock API functions - replace with actual API calls
const productApi = {
  getProducts: async (filters?: ProductFilters): Promise<Product[]> => {
    // Simulate API delay
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // Mock data
    const mockProducts: Product[] = [
      {
        id: '1',
        sku: 'LAP-DELL-XPS13-001',
        name: 'Laptop Dell XPS 13',
        description: '13-inch premium laptop with Intel i7 processor',
        category: 'Electronics',
        status: 'ACTIVE',
        costPrice: 899.99,
        sellingPrice: 1299.99,
        taxRate: 8.5,
        unitOfMeasure: 'EA',
        weight: 1.2,
        dimensions: { length: 30.2, width: 20.4, height: 1.5 },
        trackLots: false,
        trackSerialNumbers: true,
        trackExpiryDates: false,
        reorderPoint: 10,
        maxStock: 50,
        leadTime: 14,
        supplierId: '1',
        supplierName: 'Dell Inc.',
        imageUrl: '/images/laptop-dell-xps13.jpg',
        notes: 'Premium laptop for business users',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-15T00:00:00Z'
      },
      {
        id: '2',
        sku: 'ACC-LOG-MXMASTER-001',
        name: 'Wireless Mouse Logitech MX Master',
        description: 'Ergonomic wireless mouse with precision tracking',
        category: 'Accessories',
        status: 'ACTIVE',
        costPrice: 45.99,
        sellingPrice: 79.99,
        taxRate: 8.5,
        unitOfMeasure: 'EA',
        weight: 0.141,
        dimensions: { length: 12.6, width: 8.4, height: 5.1 },
        trackLots: false,
        trackSerialNumbers: false,
        trackExpiryDates: false,
        reorderPoint: 30,
        maxStock: 150,
        leadTime: 7,
        supplierId: '2',
        supplierName: 'Logitech',
        imageUrl: '/images/mouse-logitech-mxmaster.jpg',
        notes: 'Best seller in accessories category',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-14T00:00:00Z'
      },
      {
        id: '3',
        sku: 'CAB-USB-C-31-001',
        name: 'USB-C Cable 3.1',
        description: 'High-speed USB-C cable for data transfer and charging',
        category: 'Cables',
        status: 'ACTIVE',
        costPrice: 8.99,
        sellingPrice: 19.99,
        taxRate: 8.5,
        unitOfMeasure: 'EA',
        weight: 0.05,
        dimensions: { length: 100, width: 0.8, height: 0.8 },
        trackLots: true,
        trackSerialNumbers: false,
        trackExpiryDates: false,
        reorderPoint: 20,
        maxStock: 500,
        leadTime: 3,
        supplierId: '3',
        supplierName: 'CableCo',
        imageUrl: '/images/usb-c-cable.jpg',
        notes: 'Fast charging compatible',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-13T00:00:00Z'
      }
    ]
    
    // Apply filters
    let filtered = mockProducts
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(p => 
        p.name.toLowerCase().includes(searchLower) ||
        p.sku.toLowerCase().includes(searchLower) ||
        p.description?.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.category) {
      filtered = filtered.filter(p => p.category === filters.category)
    }
    
    if (filters?.status) {
      filtered = filtered.filter(p => p.status === filters.status)
    }
    
    if (filters?.supplierId) {
      filtered = filtered.filter(p => p.supplierId === filters.supplierId)
    }
    
    if (filters?.minPrice !== undefined) {
      filtered = filtered.filter(p => p.sellingPrice >= filters.minPrice!)
    }
    
    if (filters?.maxPrice !== undefined) {
      filtered = filtered.filter(p => p.sellingPrice <= filters.maxPrice!)
    }
    
    return filtered
  },
  
  getProductById: async (id: string): Promise<Product> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const mockProducts: Product[] = [
      {
        id: '1',
        sku: 'LAP-DELL-XPS13-001',
        name: 'Laptop Dell XPS 13',
        description: '13-inch premium laptop with Intel i7 processor',
        category: 'Electronics',
        status: 'ACTIVE',
        costPrice: 899.99,
        sellingPrice: 1299.99,
        taxRate: 8.5,
        unitOfMeasure: 'EA',
        weight: 1.2,
        dimensions: { length: 30.2, width: 20.4, height: 1.5 },
        trackLots: false,
        trackSerialNumbers: true,
        trackExpiryDates: false,
        reorderPoint: 10,
        maxStock: 50,
        leadTime: 14,
        supplierId: '1',
        supplierName: 'Dell Inc.',
        imageUrl: '/images/laptop-dell-xps13.jpg',
        notes: 'Premium laptop for business users',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-15T00:00:00Z'
      }
    ]
    
    const product = mockProducts.find(p => p.id === id)
    if (!product) {
      throw new Error('Product not found')
    }
    
    return product
  },
  
  createProduct: async (data: CreateProductRequest): Promise<Product> => {
    await new Promise(resolve => setTimeout(resolve, 800))
    
    const newProduct: Product = {
      ...data,
      id: Math.random().toString(36).substr(2, 9),
      status: 'ACTIVE',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newProduct
  },
  
  updateProduct: async (data: UpdateProductRequest): Promise<Product> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    // In real implementation, this would update the existing product
    const updatedProduct: Product = {
      id: data.id,
      sku: data.sku || 'SKU-001',
      name: data.name || 'Product Name',
      description: data.description,
      category: data.category || 'General',
      status: 'ACTIVE',
      costPrice: data.costPrice || 0,
      sellingPrice: data.sellingPrice || 0,
      taxRate: data.taxRate || 0,
      unitOfMeasure: data.unitOfMeasure || 'EA',
      weight: data.weight,
      dimensions: data.dimensions,
      trackLots: data.trackLots || false,
      trackSerialNumbers: data.trackSerialNumbers || false,
      trackExpiryDates: data.trackExpiryDates || false,
      reorderPoint: data.reorderPoint || 0,
      maxStock: data.maxStock || 0,
      leadTime: data.leadTime || 0,
      supplierId: data.supplierId,
      supplierName: 'Supplier Name',
      imageUrl: '/images/product-placeholder.jpg',
      notes: data.notes,
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedProduct
  },
  
  deleteProduct: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    // In real implementation, this would delete the product
    console.log(`Deleting product with ID: ${id}`)
  },
  
  getCategories: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 200))
    return ['Electronics', 'Accessories', 'Cables', 'Software', 'Hardware', 'Office Supplies']
  }
}

// Hook
export const useProducts = (filters?: ProductFilters) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [supplierFilter, setSupplierFilter] = useState('')

  // Query for products
  const {
    data: products = [],
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['products', filters],
    queryFn: () => productApi.getProducts(filters),
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Query for categories
  const { data: categories = [] } = useQuery({
    queryKey: ['product-categories'],
    queryFn: () => productApi.getCategories(),
    staleTime: 30 * 60 * 1000, // 30 minutes
  })

  // Create product mutation
  const createProductMutation = useMutation({
    mutationFn: productApi.createProduct,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] })
    },
  })

  // Update product mutation
  const updateProductMutation = useMutation({
    mutationFn: productApi.updateProduct,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] })
    },
  })

  // Delete product mutation
  const deleteProductMutation = useMutation({
    mutationFn: productApi.deleteProduct,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] })
    },
  })

  // Filtered products
  const filteredProducts = useMemo(() => {
    let filtered = products

    if (searchTerm) {
      const searchLower = searchTerm.toLowerCase()
      filtered = filtered.filter(p => 
        p.name.toLowerCase().includes(searchLower) ||
        p.sku.toLowerCase().includes(searchLower) ||
        p.description?.toLowerCase().includes(searchLower)
      )
    }

    if (categoryFilter) {
      filtered = filtered.filter(p => p.category === categoryFilter)
    }

    if (statusFilter) {
      filtered = filtered.filter(p => p.status === statusFilter)
    }

    if (supplierFilter) {
      filtered = filtered.filter(p => p.supplierId === supplierFilter)
    }

    return filtered
  }, [products, searchTerm, categoryFilter, statusFilter, supplierFilter])

  // Actions
  const createProduct = useCallback(async (data: CreateProductRequest) => {
    try {
      const result = await createProductMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createProductMutation])

  const updateProduct = useCallback(async (data: UpdateProductRequest) => {
    try {
      const result = await updateProductMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateProductMutation])

  const deleteProduct = useCallback(async (id: string) => {
    try {
      await deleteProductMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteProductMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setCategoryFilter('')
    setStatusFilter('')
    setSupplierFilter('')
  }, [])

  return {
    // Data
    products: filteredProducts,
    categories,
    isLoading,
    error,
    
    // Filters
    searchTerm,
    setSearchTerm,
    categoryFilter,
    setCategoryFilter,
    statusFilter,
    setStatusFilter,
    supplierFilter,
    setSupplierFilter,
    clearFilters,
    
    // Actions
    createProduct,
    updateProduct,
    deleteProduct,
    refetch,
    
    // Mutation states
    isCreating: createProductMutation.isPending,
    isUpdating: updateProductMutation.isPending,
    isDeleting: deleteProductMutation.isPending,
    
    // Mutation errors
    createError: createProductMutation.error,
    updateError: updateProductMutation.error,
    deleteError: deleteProductMutation.error,
  }
}

// Individual product hook
export const useProduct = (id: string) => {
  const queryClient = useQueryClient()

  const {
    data: product,
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['product', id],
    queryFn: async () => {
      const response = await realProductApi.getProductById(id)
      return response.data.data
    },
    enabled: !!id,
    staleTime: 5 * 60 * 1000, // 5 minutes
  })

  const updateProductMutation = useMutation({
    mutationFn: productApi.updateProduct,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['product', id] })
      queryClient.invalidateQueries({ queryKey: ['products'] })
    },
  })

  const updateProduct = useCallback(async (data: UpdateProductRequest) => {
    try {
      const result = await updateProductMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateProductMutation])

  return {
    product,
    isLoading,
    error,
    updateProduct,
    refetch,
    isUpdating: updateProductMutation.isPending,
    updateError: updateProductMutation.error,
  }
}


