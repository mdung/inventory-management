import { describe, it, expect } from 'vitest'
import type {
  User,
  ApiResponse,
  PageRequest,
  PageResponse,
  BaseEntity,
  TenantAware,
  Product,
  Warehouse,
  StockItem,
  FormField,
  Notification,
  ModalState,
} from '../types'

describe('Type Definitions', () => {
  describe('User', () => {
    it('should have correct structure', () => {
      const user: User = {
        id: 'user-123',
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        status: 'ACTIVE',
        lastLoginAt: '2024-01-15T10:00:00Z',
        mustChangePassword: false,
        twoFactorEnabled: false,
        roleIds: ['admin', 'user'],
      }

      expect(user.id).toBe('user-123')
      expect(user.username).toBe('testuser')
      expect(user.email).toBe('test@example.com')
      expect(user.firstName).toBe('Test')
      expect(user.lastName).toBe('User')
      expect(user.status).toBe('ACTIVE')
      expect(user.lastLoginAt).toBe('2024-01-15T10:00:00Z')
      expect(user.mustChangePassword).toBe(false)
      expect(user.twoFactorEnabled).toBe(false)
      expect(user.roleIds).toEqual(['admin', 'user'])
    })
  })

  describe('ApiResponse', () => {
    it('should have correct structure', () => {
      const response: ApiResponse<string> = {
        success: true,
        message: 'Operation successful',
        data: 'result data',
        timestamp: '2024-01-15T10:00:00Z',
        path: '/api/test',
      }

      expect(response.success).toBe(true)
      expect(response.message).toBe('Operation successful')
      expect(response.data).toBe('result data')
      expect(response.timestamp).toBe('2024-01-15T10:00:00Z')
      expect(response.path).toBe('/api/test')
    })

    it('should handle errors', () => {
      const errorResponse: ApiResponse<null> = {
        success: false,
        message: 'Operation failed',
        data: null,
        errors: ['Error 1', 'Error 2'],
        timestamp: '2024-01-15T10:00:00Z',
        path: '/api/test',
      }

      expect(errorResponse.success).toBe(false)
      expect(errorResponse.errors).toEqual(['Error 1', 'Error 2'])
    })
  })

  describe('PageRequest', () => {
    it('should have correct structure', () => {
      const pageRequest: PageRequest = {
        page: 0,
        size: 20,
        sort: ['name', 'asc'],
      }

      expect(pageRequest.page).toBe(0)
      expect(pageRequest.size).toBe(20)
      expect(pageRequest.sort).toEqual(['name', 'asc'])
    })
  })

  describe('PageResponse', () => {
    it('should have correct structure', () => {
      const pageResponse: PageResponse<string> = {
        content: ['item1', 'item2', 'item3'],
        totalElements: 100,
        totalPages: 5,
        size: 20,
        number: 0,
        first: true,
        last: false,
        numberOfElements: 3,
      }

      expect(pageResponse.content).toEqual(['item1', 'item2', 'item3'])
      expect(pageResponse.totalElements).toBe(100)
      expect(pageResponse.totalPages).toBe(5)
      expect(pageResponse.size).toBe(20)
      expect(pageResponse.number).toBe(0)
      expect(pageResponse.first).toBe(true)
      expect(pageResponse.last).toBe(false)
      expect(pageResponse.numberOfElements).toBe(3)
    })
  })

  describe('BaseEntity', () => {
    it('should have correct structure', () => {
      const baseEntity: BaseEntity = {
        id: 'entity-123',
        createdAt: '2024-01-15T10:00:00Z',
        updatedAt: '2024-01-15T11:00:00Z',
        createdBy: 'user-123',
        updatedBy: 'user-456',
      }

      expect(baseEntity.id).toBe('entity-123')
      expect(baseEntity.createdAt).toBe('2024-01-15T10:00:00Z')
      expect(baseEntity.updatedAt).toBe('2024-01-15T11:00:00Z')
      expect(baseEntity.createdBy).toBe('user-123')
      expect(baseEntity.updatedBy).toBe('user-456')
    })
  })

  describe('TenantAware', () => {
    it('should have correct structure', () => {
      const tenantAware: TenantAware = {
        tenantId: 'tenant-123',
      }

      expect(tenantAware.tenantId).toBe('tenant-123')
    })
  })

  describe('Product', () => {
    it('should have correct structure', () => {
      const product: Product = {
        id: 'product-123',
        tenantId: 'tenant-123',
        sku: 'PROD-001',
        name: 'Test Product',
        description: 'A test product',
        categoryId: 'cat-123',
        brandId: 'brand-123',
        unitOfMeasure: 'PCS',
        barcode: '1234567890123',
        costingMethod: 'FIFO',
        trackLots: true,
        trackSerials: false,
        trackExpiry: true,
        minStockLevel: 10,
        maxStockLevel: 1000,
        reorderPoint: 50,
        reorderQuantity: 100,
        isActive: true,
        createdAt: '2024-01-15T10:00:00Z',
        updatedAt: '2024-01-15T11:00:00Z',
      }

      expect(product.id).toBe('product-123')
      expect(product.tenantId).toBe('tenant-123')
      expect(product.sku).toBe('PROD-001')
      expect(product.name).toBe('Test Product')
      expect(product.costingMethod).toBe('FIFO')
      expect(product.trackLots).toBe(true)
      expect(product.trackSerials).toBe(false)
      expect(product.trackExpiry).toBe(true)
      expect(product.minStockLevel).toBe(10)
      expect(product.maxStockLevel).toBe(1000)
      expect(product.reorderPoint).toBe(50)
      expect(product.reorderQuantity).toBe(100)
      expect(product.isActive).toBe(true)
    })
  })

  describe('Warehouse', () => {
    it('should have correct structure', () => {
      const warehouse: Warehouse = {
        id: 'warehouse-123',
        tenantId: 'tenant-123',
        code: 'WH-001',
        name: 'Main Warehouse',
        description: 'Primary storage location',
        address: '123 Main St',
        city: 'Anytown',
        state: 'CA',
        country: 'USA',
        postalCode: '12345',
        contactPerson: 'John Doe',
        contactPhone: '555-1234',
        contactEmail: 'warehouse@example.com',
        isActive: true,
        createdAt: '2024-01-15T10:00:00Z',
        updatedAt: '2024-01-15T11:00:00Z',
      }

      expect(warehouse.id).toBe('warehouse-123')
      expect(warehouse.tenantId).toBe('tenant-123')
      expect(warehouse.code).toBe('WH-001')
      expect(warehouse.name).toBe('Main Warehouse')
      expect(warehouse.address).toBe('123 Main St')
      expect(warehouse.city).toBe('Anytown')
      expect(warehouse.state).toBe('CA')
      expect(warehouse.country).toBe('USA')
      expect(warehouse.postalCode).toBe('12345')
      expect(warehouse.contactPerson).toBe('John Doe')
      expect(warehouse.contactPhone).toBe('555-1234')
      expect(warehouse.contactEmail).toBe('warehouse@example.com')
      expect(warehouse.isActive).toBe(true)
    })
  })

  describe('StockItem', () => {
    it('should have correct structure', () => {
      const stockItem: StockItem = {
        id: 'stock-123',
        tenantId: 'tenant-123',
        productId: 'product-123',
        warehouseId: 'warehouse-123',
        locationId: 'location-123',
        lotNumber: 'LOT-001',
        serialNumber: 'SER-001',
        expiryDate: '2025-12-31',
        quantity: 100,
        reservedQuantity: 20,
        availableQuantity: 80,
        unitCost: 25.50,
        totalValue: 2550.00,
        createdAt: '2024-01-15T10:00:00Z',
        updatedAt: '2024-01-15T11:00:00Z',
      }

      expect(stockItem.id).toBe('stock-123')
      expect(stockItem.tenantId).toBe('tenant-123')
      expect(stockItem.productId).toBe('product-123')
      expect(stockItem.warehouseId).toBe('warehouse-123')
      expect(stockItem.locationId).toBe('location-123')
      expect(stockItem.lotNumber).toBe('LOT-001')
      expect(stockItem.serialNumber).toBe('SER-001')
      expect(stockItem.expiryDate).toBe('2025-12-31')
      expect(stockItem.quantity).toBe(100)
      expect(stockItem.reservedQuantity).toBe(20)
      expect(stockItem.availableQuantity).toBe(80)
      expect(stockItem.unitCost).toBe(25.50)
      expect(stockItem.totalValue).toBe(2550.00)
    })
  })

  describe('FormField', () => {
    it('should have correct structure', () => {
      const formField: FormField = {
        name: 'email',
        label: 'Email Address',
        type: 'email',
        required: true,
        placeholder: 'Enter your email',
        validation: { required: true, email: true },
      }

      expect(formField.name).toBe('email')
      expect(formField.label).toBe('Email Address')
      expect(formField.type).toBe('email')
      expect(formField.required).toBe(true)
      expect(formField.placeholder).toBe('Enter your email')
      expect(formField.validation).toEqual({ required: true, email: true })
    })
  })

  describe('Notification', () => {
    it('should have correct structure', () => {
      const notification: Notification = {
        id: 'notif-123',
        type: 'success',
        title: 'Success',
        message: 'Operation completed successfully',
        timestamp: new Date('2024-01-15T10:00:00Z'),
        read: false,
      }

      expect(notification.id).toBe('notif-123')
      expect(notification.type).toBe('success')
      expect(notification.title).toBe('Success')
      expect(notification.message).toBe('Operation completed successfully')
      expect(notification.timestamp).toBeInstanceOf(Date)
      expect(notification.read).toBe(false)
    })
  })

  describe('ModalState', () => {
    it('should have correct structure', () => {
      const modalState: ModalState = {
        isOpen: true,
        type: 'confirm',
        data: { id: '123', name: 'Test' },
      }

      expect(modalState.isOpen).toBe(true)
      expect(modalState.type).toBe('confirm')
      expect(modalState.data).toEqual({ id: '123', name: 'Test' })
    })
  })
})
