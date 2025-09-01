import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'

// Types
export interface Supplier {
  id: string
  code: string
  name: string
  contactPerson: string
  email: string
  phone: string
  address: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  status: 'ACTIVE' | 'INACTIVE' | 'BLACKLISTED'
  rating: number
  paymentTerms: string
  leadTime: number
  createdAt: string
  updatedAt: string
}

export interface PurchaseOrderLine {
  id: string
  productId: string
  productName: string
  productCode: string
  description?: string
  quantity: number
  receivedQuantity: number
  unitPrice: number
  lineTotal: number
  expectedDeliveryDate: string
  notes?: string
}

export interface PurchaseOrder {
  id: string
  orderNumber: string
  supplierId: string
  supplierName: string
  supplierCode: string
  warehouseId: string
  warehouseName: string
  orderDate: string
  expectedDeliveryDate: string
  status: 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'ORDERED' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED' | 'CANCELLED' | 'CLOSED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  currency: string
  subtotal: number
  taxAmount: number
  totalAmount: number
  notes?: string
  terms?: string
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  approvedBy?: string
  approvedAt?: string
  orderLines: PurchaseOrderLine[]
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
  warehouseId: string
  warehouseName: string
  receiptDate: string
  status: 'DRAFT' | 'RECEIVED' | 'VERIFIED' | 'POSTED'
  receivedBy: string
  notes?: string
  receiptLines: GoodsReceiptLine[]
  createdAt: string
  updatedAt: string
}

export interface GoodsReceiptLine {
  id: string
  productId: string
  productName: string
  productCode: string
  orderedQuantity: number
  receivedQuantity: number
  unitPrice: number
  lineTotal: number
  lotNumber?: string
  serialNumber?: string
  expiryDate?: string
  notes?: string
}

export interface PurchaseOrderFilters {
  search?: string
  supplierId?: string
  warehouseId?: string
  status?: string
  priority?: string
  dateFrom?: string
  dateTo?: string
  approvalStatus?: string
}

export interface CreatePurchaseOrderRequest {
  supplierId: string
  warehouseId: string
  expectedDeliveryDate: string
  priority: string
  currency: string
  notes?: string
  terms?: string
  orderLines: {
    productId: string
    quantity: number
    unitPrice: number
    expectedDeliveryDate: string
    description?: string
    notes?: string
  }[]
}

export interface UpdatePurchaseOrderRequest extends Partial<CreatePurchaseOrderRequest> {
  id: string
}

export interface CreateGoodsReceiptRequest {
  purchaseOrderId: string
  warehouseId: string
  receiptDate: string
  notes?: string
  receiptLines: {
    productId: string
    receivedQuantity: number
    lotNumber?: string
    serialNumber?: string
    expiryDate?: string
    notes?: string
  }[]
}

export interface UpdateGoodsReceiptRequest extends Partial<CreateGoodsReceiptRequest> {
  id: string
}

export interface ApprovePurchaseOrderRequest {
  purchaseOrderId: string
  approved: boolean
  notes?: string
}

// Mock API functions - replace with actual API calls
const purchasingApi = {
  getPurchaseOrders: async (filters?: PurchaseOrderFilters): Promise<PurchaseOrder[]> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockPurchaseOrders: PurchaseOrder[] = [
      {
        id: '1',
        orderNumber: 'PO-2024-001',
        supplierId: '1',
        supplierName: 'Dell Inc.',
        supplierCode: 'DELL-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        orderDate: '2024-01-10',
        expectedDeliveryDate: '2024-01-25',
        status: 'APPROVED',
        priority: 'HIGH',
        currency: 'USD',
        subtotal: 8999.90,
        taxAmount: 764.99,
        totalAmount: 9764.89,
        notes: 'Premium laptops for Q1 inventory',
        terms: 'Net 30',
        approvalStatus: 'APPROVED',
        approvedBy: 'John Manager',
        approvedAt: '2024-01-11T10:00:00Z',
        orderLines: [
          {
            id: '1',
            productId: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            description: '13-inch premium laptop with Intel i7 processor',
            quantity: 10,
            receivedQuantity: 0,
            unitPrice: 899.99,
            lineTotal: 8999.90,
            expectedDeliveryDate: '2024-01-25',
            notes: 'Standard configuration'
          }
        ],
        createdAt: '2024-01-10T09:00:00Z',
        updatedAt: '2024-01-11T10:00:00Z'
      },
      {
        id: '2',
        orderNumber: 'PO-2024-002',
        supplierId: '2',
        supplierName: 'Logitech',
        supplierCode: 'LOG-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        orderDate: '2024-01-12',
        expectedDeliveryDate: '2024-01-19',
        status: 'ORDERED',
        priority: 'MEDIUM',
        currency: 'USD',
        subtotal: 2299.50,
        taxAmount: 195.46,
        totalAmount: 2494.96,
        notes: 'Accessories restock',
        terms: 'Net 30',
        approvalStatus: 'APPROVED',
        approvedBy: 'Sarah Manager',
        approvedAt: '2024-01-12T14:00:00Z',
        orderLines: [
          {
            id: '2',
            productId: '2',
            productName: 'Wireless Mouse Logitech MX Master',
            productCode: 'ACC-LOG-MXMASTER-001',
            description: 'Ergonomic wireless mouse with precision tracking',
            quantity: 50,
            receivedQuantity: 0,
            unitPrice: 45.99,
            lineTotal: 2299.50,
            expectedDeliveryDate: '2024-01-19',
            notes: 'Black color preferred'
          }
        ],
        createdAt: '2024-01-12T11:00:00Z',
        updatedAt: '2024-01-12T14:00:00Z'
      }
    ]
    
    let filtered = mockPurchaseOrders
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(po => 
        po.orderNumber.toLowerCase().includes(searchLower) ||
        po.supplierName.toLowerCase().includes(searchLower) ||
        po.warehouseName.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.supplierId) {
      filtered = filtered.filter(po => po.supplierId === filters.supplierId)
    }
    
    if (filters?.warehouseId) {
      filtered = filtered.filter(po => po.warehouseId === filters.warehouseId)
    }
    
    if (filters?.status) {
      filtered = filtered.filter(po => po.status === filters.status)
    }
    
    if (filters?.priority) {
      filtered = filtered.filter(po => po.priority === filters.priority)
    }
    
    if (filters?.approvalStatus) {
      filtered = filtered.filter(po => po.approvalStatus === filters.approvalStatus)
    }
    
    return filtered
  },
  
  getPurchaseOrderById: async (id: string): Promise<PurchaseOrder> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const mockPurchaseOrders: PurchaseOrder[] = [
      {
        id: '1',
        orderNumber: 'PO-2024-001',
        supplierId: '1',
        supplierName: 'Dell Inc.',
        supplierCode: 'DELL-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        orderDate: '2024-01-10',
        expectedDeliveryDate: '2024-01-25',
        status: 'APPROVED',
        priority: 'HIGH',
        currency: 'USD',
        subtotal: 8999.90,
        taxAmount: 764.99,
        totalAmount: 9764.89,
        notes: 'Premium laptops for Q1 inventory',
        terms: 'Net 30',
        approvalStatus: 'APPROVED',
        approvedBy: 'John Manager',
        approvedAt: '2024-01-11T10:00:00Z',
        orderLines: [
          {
            id: '1',
            productId: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            description: '13-inch premium laptop with Intel i7 processor',
            quantity: 10,
            receivedQuantity: 0,
            unitPrice: 899.99,
            lineTotal: 8999.90,
            expectedDeliveryDate: '2024-01-25',
            notes: 'Standard configuration'
          }
        ],
        createdAt: '2024-01-10T09:00:00Z',
        updatedAt: '2024-01-11T10:00:00Z'
      }
    ]
    
    const purchaseOrder = mockPurchaseOrders.find(po => po.id === id)
    if (!purchaseOrder) {
      throw new Error('Purchase order not found')
    }
    
    return purchaseOrder
  },
  
  getSuppliers: async (): Promise<Supplier[]> => {
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return [
      {
        id: '1',
        code: 'DELL-001',
        name: 'Dell Inc.',
        contactPerson: 'John Supplier',
        email: 'john.supplier@dell.com',
        phone: '+1-800-123-4567',
        address: {
          street: '123 Dell Way',
          city: 'Round Rock',
          state: 'TX',
          postalCode: '78664',
          country: 'USA'
        },
        status: 'ACTIVE',
        rating: 4.8,
        paymentTerms: 'Net 30',
        leadTime: 14,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z'
      },
      {
        id: '2',
        code: 'LOG-001',
        name: 'Logitech',
        contactPerson: 'Sarah Vendor',
        email: 'sarah.vendor@logitech.com',
        phone: '+1-800-231-7711',
        address: {
          street: '456 Logitech Blvd',
          city: 'Lausanne',
          state: 'VD',
          postalCode: '1000',
          country: 'Switzerland'
        },
        status: 'ACTIVE',
        rating: 4.6,
        paymentTerms: 'Net 30',
        leadTime: 7,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z'
      }
    ]
  },
  
  getGoodsReceiptNotes: async (): Promise<GoodsReceiptNote[]> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return [
      {
        id: '1',
        grnNumber: 'GRN-2024-001',
        purchaseOrderId: '1',
        purchaseOrderNumber: 'PO-2024-001',
        supplierId: '1',
        supplierName: 'Dell Inc.',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        receiptDate: '2024-01-15',
        status: 'RECEIVED',
        receivedBy: 'Warehouse Staff',
        notes: 'All items received in good condition',
        receiptLines: [
          {
            id: '1',
            productId: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            orderedQuantity: 10,
            receivedQuantity: 10,
            unitPrice: 899.99,
            lineTotal: 8999.90,
            notes: 'All laptops received'
          }
        ],
        createdAt: '2024-01-15T10:00:00Z',
        updatedAt: '2024-01-15T10:00:00Z'
      }
    ]
  },
  
  createPurchaseOrder: async (data: CreatePurchaseOrderRequest): Promise<PurchaseOrder> => {
    await new Promise(resolve => setTimeout(resolve, 800))
    
    const newPurchaseOrder: PurchaseOrder = {
      id: Math.random().toString(36).substr(2, 9),
      orderNumber: `PO-${new Date().getFullYear()}-${Math.random().toString().substr(2, 3)}`,
      supplierId: data.supplierId,
      supplierName: 'Supplier Name',
      supplierCode: 'SUP-001',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      orderDate: new Date().toISOString().split('T')[0],
      expectedDeliveryDate: data.expectedDeliveryDate,
      status: 'DRAFT',
      priority: data.priority as any,
      currency: data.currency,
      subtotal: data.orderLines.reduce((sum, line) => sum + (line.quantity * line.unitPrice), 0),
      taxAmount: 0,
      totalAmount: data.orderLines.reduce((sum, line) => sum + (line.quantity * line.unitPrice), 0),
      notes: data.notes,
      terms: data.terms,
      approvalStatus: 'PENDING',
      orderLines: data.orderLines.map((line, index) => ({
        id: (index + 1).toString(),
        productId: line.productId,
        productName: 'Product Name',
        productCode: 'PROD-001',
        description: line.description,
        quantity: line.quantity,
        receivedQuantity: 0,
        unitPrice: line.unitPrice,
        lineTotal: line.quantity * line.unitPrice,
        expectedDeliveryDate: line.expectedDeliveryDate,
        notes: line.notes
      })),
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newPurchaseOrder
  },
  
  updatePurchaseOrder: async (data: UpdatePurchaseOrderRequest): Promise<PurchaseOrder> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    // In real implementation, this would update the existing purchase order
    const updatedPurchaseOrder: PurchaseOrder = {
      id: data.id,
      orderNumber: 'PO-2024-001',
      supplierId: data.supplierId || '1',
      supplierName: 'Supplier Name',
      supplierCode: 'SUP-001',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      orderDate: new Date().toISOString().split('T')[0],
      expectedDeliveryDate: data.expectedDeliveryDate || '2024-01-25',
      status: 'DRAFT',
      priority: data.priority as any || 'MEDIUM',
      currency: data.currency || 'USD',
      subtotal: data.orderLines ? data.orderLines.reduce((sum, line) => sum + (line.quantity * line.unitPrice), 0) : 0,
      taxAmount: 0,
      totalAmount: data.orderLines ? data.orderLines.reduce((sum, line) => sum + (line.quantity * line.unitPrice), 0) : 0,
      notes: data.notes,
      terms: data.terms,
      approvalStatus: 'PENDING',
      orderLines: data.orderLines ? data.orderLines.map((line, index) => ({
        id: (index + 1).toString(),
        productId: line.productId,
        productName: 'Product Name',
        productCode: 'PROD-001',
        description: line.description,
        quantity: line.quantity,
        receivedQuantity: 0,
        unitPrice: line.unitPrice,
        lineTotal: line.quantity * line.unitPrice,
        expectedDeliveryDate: line.expectedDeliveryDate,
        notes: line.notes
      })) : [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedPurchaseOrder
  },
  
  deletePurchaseOrder: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    console.log(`Deleting purchase order with ID: ${id}`)
  },
  
  approvePurchaseOrder: async (data: ApprovePurchaseOrderRequest): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    console.log(`Purchase order ${data.purchaseOrderId} ${data.approved ? 'approved' : 'rejected'}`)
  },
  
  createGoodsReceipt: async (data: CreateGoodsReceiptRequest): Promise<GoodsReceiptNote> => {
    await new Promise(resolve => setTimeout(resolve, 700))
    
    const newGoodsReceipt: GoodsReceiptNote = {
      id: Math.random().toString(36).substr(2, 9),
      grnNumber: `GRN-${new Date().getFullYear()}-${Math.random().toString().substr(2, 3)}`,
      purchaseOrderId: data.purchaseOrderId,
      purchaseOrderNumber: 'PO-2024-001',
      supplierId: '1',
      supplierName: 'Supplier Name',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      receiptDate: data.receiptDate,
      status: 'DRAFT',
      receivedBy: 'Current User',
      notes: data.notes,
      receiptLines: data.receiptLines.map((line, index) => ({
        id: (index + 1).toString(),
        productId: line.productId,
        productName: 'Product Name',
        productCode: 'PROD-001',
        orderedQuantity: 0,
        receivedQuantity: line.receivedQuantity,
        unitPrice: 0,
        lineTotal: 0,
        lotNumber: line.lotNumber,
        serialNumber: line.serialNumber,
        expiryDate: line.expiryDate,
        notes: line.notes
      })),
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newGoodsReceipt
  },
  
  updateGoodsReceipt: async (data: UpdateGoodsReceiptRequest): Promise<GoodsReceiptNote> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const updatedGoodsReceipt: GoodsReceiptNote = {
      id: data.id,
      grnNumber: 'GRN-2024-001',
      purchaseOrderId: data.purchaseOrderId || '1',
      purchaseOrderNumber: 'PO-2024-001',
      supplierId: '1',
      supplierName: 'Supplier Name',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      receiptDate: data.receiptDate || '2024-01-15',
      status: 'DRAFT',
      receivedBy: 'Current User',
      notes: data.notes,
      receiptLines: data.receiptLines ? data.receiptLines.map((line, index) => ({
        id: (index + 1).toString(),
        productId: line.productId,
        productName: 'Product Name',
        productCode: 'PROD-001',
        orderedQuantity: 0,
        receivedQuantity: line.receivedQuantity || 0,
        unitPrice: 0,
        lineTotal: 0,
        lotNumber: line.lotNumber,
        serialNumber: line.serialNumber,
        expiryDate: line.expiryDate,
        notes: line.notes
      })) : [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedGoodsReceipt
  },
  
  deleteGoodsReceipt: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    console.log(`Deleting goods receipt with ID: ${id}`)
  },
  
  getPurchaseOrderStatuses: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['DRAFT', 'SUBMITTED', 'APPROVED', 'ORDERED', 'PARTIALLY_RECEIVED', 'FULLY_RECEIVED', 'CANCELLED', 'CLOSED']
  },
  
  getPriorities: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['LOW', 'MEDIUM', 'HIGH', 'URGENT']
  },
  
  getCurrencies: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['USD', 'EUR', 'GBP', 'JPY', 'CAD', 'AUD']
  }
}

// Hook
export const usePurchasing = (filters?: PurchaseOrderFilters) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState('')
  const [supplierFilter, setSupplierFilter] = useState('')
  const [warehouseFilter, setWarehouseFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [priorityFilter, setPriorityFilter] = useState('')
  const [approvalStatusFilter, setApprovalStatusFilter] = useState('')

  // Query for purchase orders
  const {
    data: purchaseOrders = [],
    isLoading: purchaseOrdersLoading,
    error: purchaseOrdersError,
    refetch: refetchPurchaseOrders
  } = useQuery({
    queryKey: ['purchase-orders', filters],
    queryFn: () => purchasingApi.getPurchaseOrders(filters),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for suppliers
  const {
    data: suppliers = [],
    isLoading: suppliersLoading,
    error: suppliersError,
    refetch: refetchSuppliers
  } = useQuery({
    queryKey: ['suppliers'],
    queryFn: () => purchasingApi.getSuppliers(),
    staleTime: 10 * 60 * 1000, // 10 minutes
    gcTime: 20 * 60 * 1000, // 20 minutes
  })

  // Query for goods receipt notes
  const {
    data: goodsReceiptNotes = [],
    isLoading: grnLoading,
    error: grnError,
    refetch: refetchGRN
  } = useQuery({
    queryKey: ['goods-receipt-notes'],
    queryFn: () => purchasingApi.getGoodsReceiptNotes(),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for reference data
  const { data: purchaseOrderStatuses = [] } = useQuery({
    queryKey: ['purchase-order-statuses'],
    queryFn: () => purchasingApi.getPurchaseOrderStatuses(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: priorities = [] } = useQuery({
    queryKey: ['priorities'],
    queryFn: () => purchasingApi.getPriorities(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: currencies = [] } = useQuery({
    queryKey: ['currencies'],
    queryFn: () => purchasingApi.getCurrencies(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  // Create purchase order mutation
  const createPurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.createPurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  // Update purchase order mutation
  const updatePurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.updatePurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  // Delete purchase order mutation
  const deletePurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.deletePurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  // Approve purchase order mutation
  const approvePurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.approvePurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  // Create goods receipt mutation
  const createGoodsReceiptMutation = useMutation({
    mutationFn: purchasingApi.createGoodsReceipt,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['goods-receipt-notes'] })
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  // Update goods receipt mutation
  const updateGoodsReceiptMutation = useMutation({
    mutationFn: purchasingApi.updateGoodsReceipt,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['goods-receipt-notes'] })
    },
  })

  // Delete goods receipt mutation
  const deleteGoodsReceiptMutation = useMutation({
    mutationFn: purchasingApi.deleteGoodsReceipt,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['goods-receipt-notes'] })
    },
  })

  // Filtered purchase orders
  const filteredPurchaseOrders = useMemo(() => {
    let filtered = purchaseOrders

    if (searchTerm) {
      const searchLower = searchTerm.toLowerCase()
      filtered = filtered.filter(po => 
        po.orderNumber.toLowerCase().includes(searchLower) ||
        po.supplierName.toLowerCase().includes(searchLower) ||
        po.warehouseName.toLowerCase().includes(searchLower)
      )
    }

    if (supplierFilter) {
      filtered = filtered.filter(po => po.supplierId === supplierFilter)
    }

    if (warehouseFilter) {
      filtered = filtered.filter(po => po.warehouseId === warehouseFilter)
    }

    if (statusFilter) {
      filtered = filtered.filter(po => po.status === statusFilter)
    }

    if (priorityFilter) {
      filtered = filtered.filter(po => po.priority === priorityFilter)
    }

    if (approvalStatusFilter) {
      filtered = filtered.filter(po => po.approvalStatus === approvalStatusFilter)
    }

    return filtered
  }, [purchaseOrders, searchTerm, supplierFilter, warehouseFilter, statusFilter, priorityFilter, approvalStatusFilter])

  // Actions
  const createPurchaseOrder = useCallback(async (data: CreatePurchaseOrderRequest) => {
    try {
      const result = await createPurchaseOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createPurchaseOrderMutation])

  const updatePurchaseOrder = useCallback(async (data: UpdatePurchaseOrderRequest) => {
    try {
      const result = await updatePurchaseOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updatePurchaseOrderMutation])

  const deletePurchaseOrder = useCallback(async (id: string) => {
    try {
      await deletePurchaseOrderMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deletePurchaseOrderMutation])

  const approvePurchaseOrder = useCallback(async (data: ApprovePurchaseOrderRequest) => {
    try {
      await approvePurchaseOrderMutation.mutateAsync(data)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [approvePurchaseOrderMutation])

  const createGoodsReceipt = useCallback(async (data: CreateGoodsReceiptRequest) => {
    try {
      const result = await createGoodsReceiptMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createGoodsReceiptMutation])

  const updateGoodsReceipt = useCallback(async (data: UpdateGoodsReceiptRequest) => {
    try {
      const result = await updateGoodsReceiptMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateGoodsReceiptMutation])

  const deleteGoodsReceipt = useCallback(async (id: string) => {
    try {
      await deleteGoodsReceiptMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteGoodsReceiptMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setSupplierFilter('')
    setWarehouseFilter('')
    setStatusFilter('')
    setPriorityFilter('')
    setApprovalStatusFilter('')
  }, [])

  const refetchAll = useCallback(() => {
    refetchPurchaseOrders()
    refetchSuppliers()
    refetchGRN()
  }, [refetchPurchaseOrders, refetchSuppliers, refetchGRN])

  return {
    // Data
    purchaseOrders: filteredPurchaseOrders,
    suppliers,
    goodsReceiptNotes,
    purchaseOrderStatuses,
    priorities,
    currencies,
    
    // Loading states
    isLoading: purchaseOrdersLoading || suppliersLoading || grnLoading,
    purchaseOrdersLoading,
    suppliersLoading,
    grnLoading,
    
    // Errors
    error: purchaseOrdersError || suppliersError || grnError,
    purchaseOrdersError,
    suppliersError,
    grnError,
    
    // Filters
    searchTerm,
    setSearchTerm,
    supplierFilter,
    setSupplierFilter,
    warehouseFilter,
    setWarehouseFilter,
    statusFilter,
    setStatusFilter,
    priorityFilter,
    setPriorityFilter,
    approvalStatusFilter,
    setApprovalStatusFilter,
    clearFilters,
    
    // Actions
    createPurchaseOrder,
    updatePurchaseOrder,
    deletePurchaseOrder,
    approvePurchaseOrder,
    createGoodsReceipt,
    updateGoodsReceipt,
    deleteGoodsReceipt,
    refetchAll,
    
    // Mutation states
    isCreatingPO: createPurchaseOrderMutation.isPending,
    isUpdatingPO: updatePurchaseOrderMutation.isPending,
    isDeletingPO: deletePurchaseOrderMutation.isPending,
    isApprovingPO: approvePurchaseOrderMutation.isPending,
    isCreatingGRN: createGoodsReceiptMutation.isPending,
    isUpdatingGRN: updateGoodsReceiptMutation.isPending,
    isDeletingGRN: deleteGoodsReceiptMutation.isPending,
    
    // Mutation errors
    createPOError: createPurchaseOrderMutation.error,
    updatePOError: updatePurchaseOrderMutation.error,
    deletePOError: deletePurchaseOrderMutation.error,
    approvePOError: approvePurchaseOrderMutation.error,
    createGRNError: createGoodsReceiptMutation.error,
    updateGRNError: updateGoodsReceiptMutation.error,
    deleteGRNError: deleteGoodsReceiptMutation.error,
  }
}

// Individual purchase order hook
export const usePurchaseOrder = (id: string) => {
  const queryClient = useQueryClient()

  const {
    data: purchaseOrder,
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['purchase-order', id],
    queryFn: () => purchasingApi.getPurchaseOrderById(id),
    enabled: !!id,
    staleTime: 2 * 60 * 1000, // 2 minutes
  })

  const updatePurchaseOrderMutation = useMutation({
    mutationFn: purchasingApi.updatePurchaseOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['purchase-order', id] })
      queryClient.invalidateQueries({ queryKey: ['purchase-orders'] })
    },
  })

  const updatePurchaseOrder = useCallback(async (data: UpdatePurchaseOrderRequest) => {
    try {
      const result = await updatePurchaseOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updatePurchaseOrderMutation])

  return {
    purchaseOrder,
    isLoading,
    error,
    updatePurchaseOrder,
    refetch,
    isUpdating: updatePurchaseOrderMutation.isPending,
    updateError: updatePurchaseOrderMutation.error,
  }
}


