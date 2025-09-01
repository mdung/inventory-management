import { useState, useCallback, useMemo } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'

// Types
export interface Customer {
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
  creditLimit: number
  paymentTerms: string
  taxExempt: boolean
  createdAt: string
  updatedAt: string
}

export interface SalesOrderLine {
  id: string
  productId: string
  productName: string
  productCode: string
  description?: string
  quantity: number
  shippedQuantity: number
  unitPrice: number
  discountPercent: number
  lineTotal: number
  notes?: string
}

export interface SalesOrder {
  id: string
  orderNumber: string
  customerId: string
  customerName: string
  customerCode: string
  warehouseId: string
  warehouseName: string
  orderDate: string
  requiredDate: string
  status: 'DRAFT' | 'CONFIRMED' | 'PICKING' | 'PACKING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'CLOSED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  currency: string
  subtotal: number
  discountAmount: number
  taxAmount: number
  shippingAmount: number
  totalAmount: number
  notes?: string
  shippingAddress: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  orderLines: SalesOrderLine[]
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
  status: 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  assignedTo?: string
  startedAt?: string
  completedAt?: string
  pickingItems: PickingItem[]
  createdAt: string
  updatedAt: string
}

export interface PickingItem {
  id: string
  productId: string
  productName: string
  productCode: string
  locationId: string
  locationName: string
  quantity: number
  pickedQuantity: number
  status: 'PENDING' | 'PICKED' | 'PARTIALLY_PICKED'
  notes?: string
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
  trackingNumber?: string
  shippingDate: string
  estimatedDeliveryDate?: string
  status: 'PENDING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
  shippingAddress: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  packages: ShippingPackage[]
  createdAt: string
  updatedAt: string
}

export interface ShippingPackage {
  id: string
  packageNumber: string
  weight: number
  dimensions: {
    length: number
    width: number
    height: number
  }
  contents: ShippingPackageItem[]
}

export interface ShippingPackageItem {
  id: string
  productId: string
  productName: string
  productCode: string
  quantity: number
}

export interface SalesOrderFilters {
  search?: string
  customerId?: string
  warehouseId?: string
  status?: string
  priority?: string
  dateFrom?: string
  dateTo?: string
  requiredDateFrom?: string
  requiredDateTo?: string
}

export interface CreateSalesOrderRequest {
  customerId: string
  warehouseId: string
  requiredDate: string
  priority: string
  currency: string
  notes?: string
  shippingAddress: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  orderLines: {
    productId: string
    quantity: number
    unitPrice: number
    discountPercent: number
    description?: string
    notes?: string
  }[]
}

export interface UpdateSalesOrderRequest extends Partial<CreateSalesOrderRequest> {
  id: string
}

export interface CreatePickingOrderRequest {
  salesOrderId: string
  warehouseId: string
  priority: string
  assignedTo?: string
}

export interface UpdatePickingOrderRequest extends Partial<CreatePickingOrderRequest> {
  id: string
}

export interface UpdatePickingItemRequest {
  pickingItemId: string
  pickedQuantity: number
  notes?: string
}

export interface CreateShippingOrderRequest {
  salesOrderId: string
  warehouseId: string
  carrier: string
  trackingNumber?: string
  shippingDate: string
  estimatedDeliveryDate?: string
  shippingAddress: {
    street: string
    city: string
    state: string
    postalCode: string
    country: string
  }
}

export interface UpdateShippingOrderRequest extends Partial<CreateShippingOrderRequest> {
  id: string
}

// Mock API functions - replace with actual API calls
const salesApi = {
  getSalesOrders: async (filters?: SalesOrderFilters): Promise<SalesOrder[]> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const mockSalesOrders: SalesOrder[] = [
      {
        id: '1',
        orderNumber: 'SO-2024-001',
        customerId: '1',
        customerName: 'Acme Corp',
        customerCode: 'ACME-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        orderDate: '2024-01-15',
        requiredDate: '2024-01-22',
        status: 'CONFIRMED',
        priority: 'HIGH',
        currency: 'USD',
        subtotal: 1299.99,
        discountAmount: 0,
        taxAmount: 110.50,
        shippingAmount: 25.00,
        totalAmount: 1435.49,
        notes: 'Premium laptop order for executive team',
        shippingAddress: {
          street: '123 Business Ave',
          city: 'New York',
          state: 'NY',
          postalCode: '10001',
          country: 'USA'
        },
        orderLines: [
          {
            id: '1',
            productId: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            description: '13-inch premium laptop with Intel i7 processor',
            quantity: 1,
            shippedQuantity: 0,
            unitPrice: 1299.99,
            discountPercent: 0,
            lineTotal: 1299.99,
            notes: 'Standard configuration'
          }
        ],
        createdAt: '2024-01-15T09:00:00Z',
        updatedAt: '2024-01-15T09:00:00Z'
      },
      {
        id: '2',
        orderNumber: 'SO-2024-002',
        customerId: '2',
        customerName: 'Tech Solutions Inc',
        customerCode: 'TECH-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        orderDate: '2024-01-16',
        requiredDate: '2024-01-25',
        status: 'PICKING',
        priority: 'MEDIUM',
        currency: 'USD',
        subtotal: 399.95,
        discountAmount: 20.00,
        taxAmount: 32.30,
        shippingAmount: 15.00,
        totalAmount: 447.25,
        notes: 'Accessories order for office setup',
        shippingAddress: {
          street: '456 Tech Blvd',
          city: 'San Francisco',
          state: 'CA',
          postalCode: '94102',
          country: 'USA'
        },
        orderLines: [
          {
            id: '2',
            productId: '2',
            productName: 'Wireless Mouse Logitech MX Master',
            productCode: 'ACC-LOG-MXMASTER-001',
            description: 'Ergonomic wireless mouse with precision tracking',
            quantity: 5,
            shippedQuantity: 0,
            unitPrice: 79.99,
            discountPercent: 5,
            lineTotal: 379.95,
            notes: 'Black color preferred'
          }
        ],
        createdAt: '2024-01-16T11:00:00Z',
        updatedAt: '2024-01-16T11:00:00Z'
      }
    ]
    
    let filtered = mockSalesOrders
    
    if (filters?.search) {
      const searchLower = filters.search.toLowerCase()
      filtered = filtered.filter(so => 
        so.orderNumber.toLowerCase().includes(searchLower) ||
        so.customerName.toLowerCase().includes(searchLower) ||
        so.warehouseName.toLowerCase().includes(searchLower)
      )
    }
    
    if (filters?.customerId) {
      filtered = filtered.filter(so => so.customerId === filters.customerId)
    }
    
    if (filters?.warehouseId) {
      filtered = filtered.filter(so => so.warehouseId === filters.warehouseId)
    }
    
    if (filters?.status) {
      filtered = filtered.filter(so => so.status === filters.status)
    }
    
    if (filters?.priority) {
      filtered = filtered.filter(so => so.priority === filters.priority)
    }
    
    return filtered
  },
  
  getSalesOrderById: async (id: string): Promise<SalesOrder> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const mockSalesOrders: SalesOrder[] = [
      {
        id: '1',
        orderNumber: 'SO-2024-001',
        customerId: '1',
        customerName: 'Acme Corp',
        customerCode: 'ACME-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        orderDate: '2024-01-15',
        requiredDate: '2024-01-22',
        status: 'CONFIRMED',
        priority: 'HIGH',
        currency: 'USD',
        subtotal: 1299.99,
        discountAmount: 0,
        taxAmount: 110.50,
        shippingAmount: 25.00,
        totalAmount: 1435.49,
        notes: 'Premium laptop order for executive team',
        shippingAddress: {
          street: '123 Business Ave',
          city: 'New York',
          state: 'NY',
          postalCode: '10001',
          country: 'USA'
        },
        orderLines: [
          {
            id: '1',
            productId: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            description: '13-inch premium laptop with Intel i7 processor',
            quantity: 1,
            shippedQuantity: 0,
            unitPrice: 1299.99,
            discountPercent: 0,
            lineTotal: 1299.99,
            notes: 'Standard configuration'
          }
        ],
        createdAt: '2024-01-15T09:00:00Z',
        updatedAt: '2024-01-15T09:00:00Z'
      }
    ]
    
    const salesOrder = mockSalesOrders.find(so => so.id === id)
    if (!salesOrder) {
      throw new Error('Sales order not found')
    }
    
    return salesOrder
  },
  
  getCustomers: async (): Promise<Customer[]> => {
    await new Promise(resolve => setTimeout(resolve, 200))
    
    return [
      {
        id: '1',
        code: 'ACME-001',
        name: 'Acme Corp',
        contactPerson: 'John Customer',
        email: 'john.customer@acme.com',
        phone: '+1-212-555-0100',
        address: {
          street: '123 Business Ave',
          city: 'New York',
          state: 'NY',
          postalCode: '10001',
          country: 'USA'
        },
        status: 'ACTIVE',
        creditLimit: 10000,
        paymentTerms: 'Net 30',
        taxExempt: false,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z'
      },
      {
        id: '2',
        code: 'TECH-001',
        name: 'Tech Solutions Inc',
        contactPerson: 'Sarah Client',
        email: 'sarah.client@techsolutions.com',
        phone: '+1-415-555-0200',
        address: {
          street: '456 Tech Blvd',
          city: 'San Francisco',
          state: 'CA',
          postalCode: '94102',
          country: 'USA'
        },
        status: 'ACTIVE',
        creditLimit: 5000,
        paymentTerms: 'Net 30',
        taxExempt: false,
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z'
      }
    ]
  },
  
  getPickingOrders: async (): Promise<PickingOrder[]> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return [
      {
        id: '1',
        pickingNumber: 'PICK-2024-001',
        salesOrderId: '2',
        salesOrderNumber: 'SO-2024-002',
        customerId: '2',
        customerName: 'Tech Solutions Inc',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        status: 'IN_PROGRESS',
        priority: 'MEDIUM',
        assignedTo: 'Warehouse Staff',
        startedAt: '2024-01-16T14:00:00Z',
        pickingItems: [
          {
            id: '1',
            productId: '2',
            productName: 'Wireless Mouse Logitech MX Master',
            productCode: 'ACC-LOG-MXMASTER-001',
            locationId: '2',
            locationName: 'Picking Zone P-01',
            quantity: 5,
            pickedQuantity: 3,
            status: 'PARTIALLY_PICKED',
            notes: 'Black color preferred'
          }
        ],
        createdAt: '2024-01-16T14:00:00Z',
        updatedAt: '2024-01-16T14:00:00Z'
      }
    ]
  },
  
  getShippingOrders: async (): Promise<ShippingOrder[]> => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    return [
      {
        id: '1',
        shippingNumber: 'SHIP-2024-001',
        salesOrderId: '1',
        salesOrderNumber: 'SO-2024-001',
        customerId: '1',
        customerName: 'Acme Corp',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        carrier: 'FedEx',
        trackingNumber: 'FX123456789',
        shippingDate: '2024-01-17',
        estimatedDeliveryDate: '2024-01-19',
        status: 'SHIPPED',
        shippingAddress: {
          street: '123 Business Ave',
          city: 'New York',
          state: 'NY',
          postalCode: '10001',
          country: 'USA'
        },
        packages: [
          {
            id: '1',
            packageNumber: 'PKG-001',
            weight: 3.5,
            dimensions: {
              length: 35,
              width: 25,
              height: 15
            },
            contents: [
              {
                id: '1',
                productId: '1',
                productName: 'Laptop Dell XPS 13',
                productCode: 'LAP-DELL-XPS13-001',
                quantity: 1
              }
            ]
          }
        ],
        createdAt: '2024-01-17T10:00:00Z',
        updatedAt: '2024-01-17T10:00:00Z'
      }
    ]
  },
  
  createSalesOrder: async (data: CreateSalesOrderRequest): Promise<SalesOrder> => {
    await new Promise(resolve => setTimeout(resolve, 800))
    
    const newSalesOrder: SalesOrder = {
      id: Math.random().toString(36).substr(2, 9),
      orderNumber: `SO-${new Date().getFullYear()}-${Math.random().toString().substr(2, 3)}`,
      customerId: data.customerId,
      customerName: 'Customer Name',
      customerCode: 'CUST-001',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      orderDate: new Date().toISOString().split('T')[0],
      requiredDate: data.requiredDate,
      status: 'DRAFT',
      priority: data.priority as any,
      currency: data.currency,
      subtotal: data.orderLines.reduce((sum, line) => {
        const lineTotal = line.quantity * line.unitPrice * (1 - line.discountPercent / 100)
        return sum + lineTotal
      }, 0),
      discountAmount: data.orderLines.reduce((sum, line) => {
        const discount = line.quantity * line.unitPrice * (line.discountPercent / 100)
        return sum + discount
      }, 0),
      taxAmount: 0,
      shippingAmount: 0,
      totalAmount: data.orderLines.reduce((sum, line) => {
        const lineTotal = line.quantity * line.unitPrice * (1 - line.discountPercent / 100)
        return sum + lineTotal
      }, 0),
      notes: data.notes,
      shippingAddress: data.shippingAddress,
      orderLines: data.orderLines.map((line, index) => ({
        id: (index + 1).toString(),
        productId: line.productId,
        productName: 'Product Name',
        productCode: 'PROD-001',
        description: line.description,
        quantity: line.quantity,
        shippedQuantity: 0,
        unitPrice: line.unitPrice,
        discountPercent: line.discountPercent,
        lineTotal: line.quantity * line.unitPrice * (1 - line.discountPercent / 100),
        notes: line.notes
      })),
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newSalesOrder
  },
  
  updateSalesOrder: async (data: UpdateSalesOrderRequest): Promise<SalesOrder> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    // In real implementation, this would update the existing sales order
    const updatedSalesOrder: SalesOrder = {
      id: data.id,
      orderNumber: 'SO-2024-001',
      customerId: data.customerId || '1',
      customerName: 'Customer Name',
      customerCode: 'CUST-001',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      orderDate: new Date().toISOString().split('T')[0],
      requiredDate: data.requiredDate || '2024-01-22',
      status: 'DRAFT',
      priority: data.priority as any || 'MEDIUM',
      currency: data.currency || 'USD',
      subtotal: data.orderLines ? data.orderLines.reduce((sum, line) => {
        const lineTotal = line.quantity * line.unitPrice * (1 - line.discountPercent / 100)
        return sum + lineTotal
      }, 0) : 0,
      discountAmount: data.orderLines ? data.orderLines.reduce((sum, line) => {
        const discount = line.quantity * line.unitPrice * (line.discountPercent / 100)
        return sum + discount
      }, 0) : 0,
      taxAmount: 0,
      shippingAmount: 0,
      totalAmount: data.orderLines ? data.orderLines.reduce((sum, line) => {
        const lineTotal = line.quantity * line.unitPrice * (1 - line.discountPercent / 100)
        return sum + lineTotal
      }, 0) : 0,
      notes: data.notes,
      shippingAddress: data.shippingAddress || {
        street: 'Street',
        city: 'City',
        state: 'State',
        postalCode: '00000',
        country: 'Country'
      },
      orderLines: data.orderLines ? data.orderLines.map((line, index) => ({
        id: (index + 1).toString(),
        productId: line.productId,
        productName: 'Product Name',
        productCode: 'PROD-001',
        description: line.description,
        quantity: line.quantity,
        shippedQuantity: 0,
        unitPrice: line.unitPrice,
        discountPercent: line.discountPercent || 0,
        lineTotal: line.quantity * line.unitPrice * (1 - (line.discountPercent || 0) / 100),
        notes: line.notes
      })) : [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedSalesOrder
  },
  
  deleteSalesOrder: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    console.log(`Deleting sales order with ID: ${id}`)
  },
  
  createPickingOrder: async (data: CreatePickingOrderRequest): Promise<PickingOrder> => {
    await new Promise(resolve => setTimeout(resolve, 600))
    
    const newPickingOrder: PickingOrder = {
      id: Math.random().toString(36).substr(2, 9),
      pickingNumber: `PICK-${new Date().getFullYear()}-${Math.random().toString().substr(2, 3)}`,
      salesOrderId: data.salesOrderId,
      salesOrderNumber: 'SO-2024-001',
      customerId: '1',
      customerName: 'Customer Name',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      status: 'PENDING',
      priority: data.priority as any,
      assignedTo: data.assignedTo,
      pickingItems: [],
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newPickingOrder
  },
  
  updatePickingOrder: async (data: UpdatePickingOrderRequest): Promise<PickingOrder> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const updatedPickingOrder: PickingOrder = {
      id: data.id,
      pickingNumber: 'PICK-2024-001',
      salesOrderId: data.salesOrderId || '1',
      salesOrderNumber: 'SO-2024-001',
      customerId: '1',
      customerName: 'Customer Name',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      status: 'PENDING',
      priority: data.priority as any || 'MEDIUM',
      assignedTo: data.assignedTo,
      pickingItems: [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedPickingOrder
  },
  
  updatePickingItem: async (data: UpdatePickingItemRequest): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    console.log(`Updating picking item ${data.pickingItemId}: picked ${data.pickedQuantity}`)
  },
  
  createShippingOrder: async (data: CreateShippingOrderRequest): Promise<ShippingOrder> => {
    await new Promise(resolve => setTimeout(resolve, 700))
    
    const newShippingOrder: ShippingOrder = {
      id: Math.random().toString(36).substr(2, 9),
      shippingNumber: `SHIP-${new Date().getFullYear()}-${Math.random().toString().substr(2, 3)}`,
      salesOrderId: data.salesOrderId,
      salesOrderNumber: 'SO-2024-001',
      customerId: '1',
      customerName: 'Customer Name',
      warehouseId: data.warehouseId,
      warehouseName: 'Warehouse Name',
      carrier: data.carrier,
      trackingNumber: data.trackingNumber,
      shippingDate: data.shippingDate,
      estimatedDeliveryDate: data.estimatedDeliveryDate,
      status: 'PENDING',
      shippingAddress: data.shippingAddress,
      packages: [],
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    
    return newShippingOrder
  },
  
  updateShippingOrder: async (data: UpdateShippingOrderRequest): Promise<ShippingOrder> => {
    await new Promise(resolve => setTimeout(resolve, 500))
    
    const updatedShippingOrder: ShippingOrder = {
      id: data.id,
      shippingNumber: 'SHIP-2024-001',
      salesOrderId: data.salesOrderId || '1',
      salesOrderNumber: 'SO-2024-001',
      customerId: '1',
      customerName: 'Customer Name',
      warehouseId: data.warehouseId || '1',
      warehouseName: 'Warehouse Name',
      carrier: data.carrier || 'Carrier',
      trackingNumber: data.trackingNumber,
      shippingDate: data.shippingDate || '2024-01-17',
      estimatedDeliveryDate: data.estimatedDeliveryDate,
      status: 'PENDING',
      shippingAddress: data.shippingAddress || {
        street: 'Street',
        city: 'City',
        state: 'State',
        postalCode: '00000',
        country: 'Country'
      },
      packages: [],
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: new Date().toISOString()
    }
    
    return updatedShippingOrder
  },
  
  deleteShippingOrder: async (id: string): Promise<void> => {
    await new Promise(resolve => setTimeout(resolve, 400))
    console.log(`Deleting shipping order with ID: ${id}`)
  },
  
  getSalesOrderStatuses: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['DRAFT', 'CONFIRMED', 'PICKING', 'PACKING', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'CLOSED']
  },
  
  getPriorities: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['LOW', 'MEDIUM', 'HIGH', 'URGENT']
  },
  
  getCurrencies: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['USD', 'EUR', 'GBP', 'JPY', 'CAD', 'AUD']
  },
  
  getCarriers: async (): Promise<string[]> => {
    await new Promise(resolve => setTimeout(resolve, 100))
    return ['FedEx', 'UPS', 'DHL', 'USPS', 'Amazon Logistics']
  }
}

// Hook
export const useSales = (filters?: SalesOrderFilters) => {
  const queryClient = useQueryClient()
  const [searchTerm, setSearchTerm] = useState('')
  const [customerFilter, setCustomerFilter] = useState('')
  const [warehouseFilter, setWarehouseFilter] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [priorityFilter, setPriorityFilter] = useState('')

  // Query for sales orders
  const {
    data: salesOrders = [],
    isLoading: salesOrdersLoading,
    error: salesOrdersError,
    refetch: refetchSalesOrders
  } = useQuery({
    queryKey: ['sales-orders', filters],
    queryFn: () => salesApi.getSalesOrders(filters),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for customers
  const {
    data: customers = [],
    isLoading: customersLoading,
    error: customersError,
    refetch: refetchCustomers
  } = useQuery({
    queryKey: ['customers'],
    queryFn: () => salesApi.getCustomers(),
    staleTime: 10 * 60 * 1000, // 10 minutes
    gcTime: 20 * 60 * 1000, // 20 minutes
  })

  // Query for picking orders
  const {
    data: pickingOrders = [],
    isLoading: pickingOrdersLoading,
    error: pickingOrdersError,
    refetch: refetchPickingOrders
  } = useQuery({
    queryKey: ['picking-orders'],
    queryFn: () => salesApi.getPickingOrders(),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for shipping orders
  const {
    data: shippingOrders = [],
    isLoading: shippingOrdersLoading,
    error: shippingOrdersError,
    refetch: refetchShippingOrders
  } = useQuery({
    queryKey: ['shipping-orders'],
    queryFn: () => salesApi.getShippingOrders(),
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 5 * 60 * 1000, // 5 minutes
  })

  // Query for reference data
  const { data: salesOrderStatuses = [] } = useQuery({
    queryKey: ['sales-order-statuses'],
    queryFn: () => salesApi.getSalesOrderStatuses(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: priorities = [] } = useQuery({
    queryKey: ['priorities'],
    queryFn: () => salesApi.getPriorities(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: currencies = [] } = useQuery({
    queryKey: ['currencies'],
    queryFn: () => salesApi.getCurrencies(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  const { data: carriers = [] } = useQuery({
    queryKey: ['carriers'],
    queryFn: () => salesApi.getCarriers(),
    staleTime: 60 * 60 * 1000, // 1 hour
  })

  // Create sales order mutation
  const createSalesOrderMutation = useMutation({
    mutationFn: salesApi.createSalesOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
    },
  })

  // Update sales order mutation
  const updateSalesOrderMutation = useMutation({
    mutationFn: salesApi.updateSalesOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
    },
  })

  // Delete sales order mutation
  const deleteSalesOrderMutation = useMutation({
    mutationFn: salesApi.deleteSalesOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
    },
  })

  // Create picking order mutation
  const createPickingOrderMutation = useMutation({
    mutationFn: salesApi.createPickingOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['picking-orders'] })
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
    },
  })

  // Update picking order mutation
  const updatePickingOrderMutation = useMutation({
    mutationFn: salesApi.updatePickingOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['picking-orders'] })
    },
  })

  // Update picking item mutation
  const updatePickingItemMutation = useMutation({
    mutationFn: salesApi.updatePickingItem,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['picking-orders'] })
    },
  })

  // Create shipping order mutation
  const createShippingOrderMutation = useMutation({
    mutationFn: salesApi.createShippingOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['shipping-orders'] })
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
    },
  })

  // Update shipping order mutation
  const updateShippingOrderMutation = useMutation({
    mutationFn: salesApi.updateShippingOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['shipping-orders'] })
    },
  })

  // Delete shipping order mutation
  const deleteShippingOrderMutation = useMutation({
    mutationFn: salesApi.deleteShippingOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['shipping-orders'] })
    },
  })

  // Filtered sales orders
  const filteredSalesOrders = useMemo(() => {
    let filtered = salesOrders

    if (searchTerm) {
      const searchLower = searchTerm.toLowerCase()
      filtered = filtered.filter(so => 
        so.orderNumber.toLowerCase().includes(searchLower) ||
        so.customerName.toLowerCase().includes(searchLower) ||
        so.warehouseName.toLowerCase().includes(searchLower)
      )
    }

    if (customerFilter) {
      filtered = filtered.filter(so => so.customerId === customerFilter)
    }

    if (warehouseFilter) {
      filtered = filtered.filter(so => so.warehouseId === warehouseFilter)
    }

    if (statusFilter) {
      filtered = filtered.filter(so => so.status === statusFilter)
    }

    if (priorityFilter) {
      filtered = filtered.filter(so => so.priority === priorityFilter)
    }

    return filtered
  }, [salesOrders, searchTerm, customerFilter, warehouseFilter, statusFilter, priorityFilter])

  // Actions
  const createSalesOrder = useCallback(async (data: CreateSalesOrderRequest) => {
    try {
      const result = await createSalesOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createSalesOrderMutation])

  const updateSalesOrder = useCallback(async (data: UpdateSalesOrderRequest) => {
    try {
      const result = await updateSalesOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateSalesOrderMutation])

  const deleteSalesOrder = useCallback(async (id: string) => {
    try {
      await deleteSalesOrderMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteSalesOrderMutation])

  const createPickingOrder = useCallback(async (data: CreatePickingOrderRequest) => {
    try {
      const result = await createPickingOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createPickingOrderMutation])

  const updatePickingOrder = useCallback(async (data: UpdatePickingOrderRequest) => {
    try {
      const result = await updatePickingOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updatePickingOrderMutation])

  const updatePickingItem = useCallback(async (data: UpdatePickingItemRequest) => {
    try {
      await updatePickingItemMutation.mutateAsync(data)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updatePickingItemMutation])

  const createShippingOrder = useCallback(async (data: CreateShippingOrderRequest) => {
    try {
      const result = await createShippingOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [createShippingOrderMutation])

  const updateShippingOrder = useCallback(async (data: UpdateShippingOrderRequest) => {
    try {
      const result = await updateShippingOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateShippingOrderMutation])

  const deleteShippingOrder = useCallback(async (id: string) => {
    try {
      await deleteShippingOrderMutation.mutateAsync(id)
      return { success: true }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [deleteShippingOrderMutation])

  const clearFilters = useCallback(() => {
    setSearchTerm('')
    setCustomerFilter('')
    setWarehouseFilter('')
    setStatusFilter('')
    setPriorityFilter('')
  }, [])

  const refetchAll = useCallback(() => {
    refetchSalesOrders()
    refetchCustomers()
    refetchPickingOrders()
    refetchShippingOrders()
  }, [refetchSalesOrders, refetchCustomers, refetchPickingOrders, refetchShippingOrders])

  return {
    // Data
    salesOrders: filteredSalesOrders,
    customers,
    pickingOrders,
    shippingOrders,
    salesOrderStatuses,
    priorities,
    currencies,
    carriers,
    
    // Loading states
    isLoading: salesOrdersLoading || customersLoading || pickingOrdersLoading || shippingOrdersLoading,
    salesOrdersLoading,
    customersLoading,
    pickingOrdersLoading,
    shippingOrdersLoading,
    
    // Errors
    error: salesOrdersError || customersError || pickingOrdersError || shippingOrdersError,
    salesOrdersError,
    customersError,
    pickingOrdersError,
    shippingOrdersError,
    
    // Filters
    searchTerm,
    setSearchTerm,
    customerFilter,
    setCustomerFilter,
    warehouseFilter,
    setWarehouseFilter,
    statusFilter,
    setStatusFilter,
    priorityFilter,
    setPriorityFilter,
    clearFilters,
    
    // Actions
    createSalesOrder,
    updateSalesOrder,
    deleteSalesOrder,
    createPickingOrder,
    updatePickingOrder,
    updatePickingItem,
    createShippingOrder,
    updateShippingOrder,
    deleteShippingOrder,
    refetchAll,
    
    // Mutation states
    isCreatingSO: createSalesOrderMutation.isPending,
    isUpdatingSO: updateSalesOrderMutation.isPending,
    isDeletingSO: deleteSalesOrderMutation.isPending,
    isCreatingPicking: createPickingOrderMutation.isPending,
    isUpdatingPicking: updatePickingOrderMutation.isPending,
    isUpdatingPickingItem: updatePickingItemMutation.isPending,
    isCreatingShipping: createShippingOrderMutation.isPending,
    isUpdatingShipping: updateShippingOrderMutation.isPending,
    isDeletingShipping: deleteShippingOrderMutation.isPending,
    
    // Mutation errors
    createSOError: createSalesOrderMutation.error,
    updateSOError: updateSalesOrderMutation.error,
    deleteSOError: deleteSalesOrderMutation.error,
    createPickingError: createPickingOrderMutation.error,
    updatePickingError: updatePickingOrderMutation.error,
    updatePickingItemError: updatePickingItemMutation.error,
    createShippingError: createShippingOrderMutation.error,
    updateShippingError: updateShippingOrderMutation.error,
    deleteShippingError: deleteShippingOrderMutation.error,
  }
}

// Individual sales order hook
export const useSalesOrder = (id: string) => {
  const queryClient = useQueryClient()

  const {
    data: salesOrder,
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['sales-order', id],
    queryFn: () => salesApi.getSalesOrderById(id),
    enabled: !!id,
    staleTime: 2 * 60 * 1000, // 2 minutes
  })

  const updateSalesOrderMutation = useMutation({
    mutationFn: salesApi.updateSalesOrder,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-order', id] })
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
    },
  })

  const updateSalesOrder = useCallback(async (data: UpdateSalesOrderRequest) => {
    try {
      const result = await updateSalesOrderMutation.mutateAsync(data)
      return { success: true, data: result }
    } catch (error) {
      return { success: false, error: error as Error }
    }
  }, [updateSalesOrderMutation])

  return {
    salesOrder,
    isLoading,
    error,
    updateSalesOrder,
    refetch,
    isUpdating: updateSalesOrderMutation.isPending,
    updateError: updateSalesOrderMutation.error,
  }
}


