// Common API response types
export interface ApiResponse<T = any> {
  success: boolean
  message?: string
  data?: T
  errors?: string[]
  timestamp?: string
  path?: string
}

// User types
export interface User {
  id: string
  username: string
  email: string
  firstName: string
  lastName: string
  tenantId: string
  roles: string[]
}

// Auth types
export interface AuthState {
  user: User | null
  token: string | null
  refreshToken: string | null
  loading: boolean
  error: string | null
}

// UI types
export interface Notification {
  id: string
  type: 'success' | 'error' | 'warning' | 'info'
  title: string
  message: string
  timestamp: Date
  read: boolean
}

export interface UIState {
  sidebarCollapsed: boolean
  theme: 'light' | 'dark' | 'system'
  notifications: Notification[]
  loading: boolean
  error: string | null
  modal: {
    isOpen: boolean
    type: string | null
    data: any
  }
}

// Pagination types
export interface PaginatedResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

// Common entity types
export interface BaseEntity {
  id: string
  createdAt: string
  updatedAt: string
  createdBy?: string
  updatedBy?: string
}

export interface TenantAware {
  tenantId: string
}

// Product types
export interface Product extends BaseEntity, TenantAware {
  sku: string
  name: string
  description?: string
  categoryId?: string
  brandId?: string
  unitOfMeasure: string
  barcode?: string
  costingMethod: 'FIFO' | 'MOVING_AVERAGE' | 'STANDARD'
  trackLots: boolean
  trackSerials: boolean
  trackExpiry: boolean
  minStockLevel: number
  maxStockLevel?: number
  reorderPoint: number
  reorderQuantity: number
  isActive: boolean
}

// Warehouse types
export interface Warehouse extends BaseEntity, TenantAware {
  code: string
  name: string
  description?: string
  address?: string
  city?: string
  state?: string
  country?: string
  postalCode?: string
  contactPerson?: string
  contactPhone?: string
  contactEmail?: string
  isActive: boolean
}

// Stock types
export interface StockItem extends BaseEntity, TenantAware {
  productId: string
  warehouseId: string
  locationId?: string
  lotNumber?: string
  serialNumber?: string
  expiryDate?: string
  quantity: number
  reservedQuantity: number
  availableQuantity: number
  unitCost: number
  totalValue: number
}

// Form types
export interface FormField {
  name: string
  label: string
  type: 'text' | 'email' | 'password' | 'number' | 'select' | 'textarea' | 'checkbox'
  required?: boolean
  placeholder?: string
  options?: { value: string; label: string }[]
  validation?: any
}
