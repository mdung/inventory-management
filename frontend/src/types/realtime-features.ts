// Real-time Features Type Definitions

// ==================== Server-Sent Events (SSE) Types ====================

export interface SSEEvent {
  type: string
  data: any
  timestamp: number
  tenantId?: string
  userId?: string
}

export interface SSEConnectionStats {
  tenantConnections: number
  userConnections: number
  dashboardConnections: number
  totalConnections: number
}

export interface SSEConfig {
  tenantId: string
  userId?: string
  dashboardType?: string
  autoReconnect?: boolean
  reconnectDelay?: number
}

// ==================== Collaborative Features Types ====================

export interface UserPresence {
  userId: string
  username: string
  status: 'ONLINE' | 'AWAY' | 'BUSY' | 'OFFLINE'
  lastSeen: string
  currentPage?: string
  currentOperation?: string
  isTyping: boolean
}

export interface EditingSession {
  sessionId: string
  userId: string
  username: string
  entityType: 'PRODUCT' | 'INVENTORY' | 'ORDER' | 'CUSTOMER' | 'SUPPLIER'
  entityId: string
  startedAt: string
  lastActivity: string
  operation: 'CREATE' | 'UPDATE' | 'DELETE'
}

export interface CollaborativeComment {
  commentId: string
  userId: string
  username: string
  entityType: string
  entityId: string
  comment: string
  createdAt: string
  updatedAt: string
  mentions?: string[]
  status: 'ACTIVE' | 'RESOLVED' | 'ARCHIVED'
}

export interface UserActivity {
  userId: string
  username: string
  action: string
  entityType: string
  entityId: string
  timestamp: string
  metadata?: Record<string, any>
}

export interface CollaborationUpdate {
  type: 'USER_PRESENCE_UPDATE' | 'EDITING_SESSION_STARTED' | 'EDITING_SESSION_ENDED' | 'NEW_COMMENT' | 'COMMENT_STATUS_UPDATED'
  userId: string
  username: string
  timestamp: number
  [key: string]: any
}

// ==================== Real-time Dashboard Types ====================

export interface DashboardMetrics {
  tenantId: string
  lastUpdated: string
  inventoryMetrics: InventoryMetrics
  orderMetrics: OrderMetrics
  financialMetrics: FinancialMetrics
  performanceMetrics: PerformanceMetrics
  recentActivities: DashboardActivity[]
  alerts: DashboardAlert[]
}

export interface InventoryMetrics {
  totalProducts: number
  lowStockItems: number
  outOfStockItems: number
  totalValue: number
  warehouseUtilization: number
  lastInventoryCount: string
  pendingReceipts: number
  pendingShipments: number
}

export interface OrderMetrics {
  totalOrders: number
  pendingOrders: number
  processingOrders: number
  shippedOrders: number
  deliveredOrders: number
  cancelledOrders: number
  averageOrderValue: number
  orderFulfillmentRate: number
  lastOrderReceived: string
}

export interface FinancialMetrics {
  totalRevenue: number
  monthlyRevenue: number
  totalCosts: number
  monthlyCosts: number
  profitMargin: number
  cashFlow: number
  accountsReceivable: number
  accountsPayable: number
  lastFinancialUpdate: string
}

export interface PerformanceMetrics {
  systemUptime: number
  responseTime: number
  throughput: number
  errorRate: number
  activeUsers: number
  databaseConnections: number
  cacheHitRate: number
  lastPerformanceCheck: string
}

export interface DashboardActivity {
  id: string
  type: string
  description: string
  userId: string
  username: string
  timestamp: string
  entityType: string
  entityId: string
}

export interface DashboardAlert {
  id: string
  type: string
  severity: 'INFO' | 'WARNING' | 'ERROR' | 'CRITICAL'
  message: string
  timestamp: string
  acknowledged: boolean
  entityType: string
  entityId: string
}

export interface DashboardData {
  tenantId: string
  dashboardType: string
  lastUpdated: string
  inventoryMetrics: InventoryMetrics
  orderMetrics: OrderMetrics
  financialMetrics: FinancialMetrics
  performanceMetrics: PerformanceMetrics
  recentActivities: DashboardActivity[]
  alerts: DashboardAlert[]
  timestamp: number
}

export interface DashboardStats {
  activeDashboards: number
  totalMetrics: number
  lastUpdate: string
  timestamp: number
}

// ==================== Real-time Notification Types ====================

export interface RealTimeNotification {
  type: 'INVENTORY_UPDATE' | 'ORDER_UPDATE' | 'STOCK_ALERT' | 'SYSTEM_NOTIFICATION' | 'DASHBOARD_UPDATE' | 'COLLABORATIVE_UPDATE'
  message: string
  severity: 'INFO' | 'WARNING' | 'ERROR' | 'CRITICAL'
  timestamp: number
  data?: any
  tenantId?: string
  userId?: string
}

export interface NotificationPreferences {
  userId: string
  tenantId: string
  emailNotifications: boolean
  pushNotifications: boolean
  inAppNotifications: boolean
  notificationTypes: string[]
  quietHours: {
    enabled: boolean
    startTime: string
    endTime: string
  }
}

// ==================== WebSocket Message Types ====================

export interface WebSocketMessage {
  type: string
  payload: any
  timestamp: number
  tenantId?: string
  userId?: string
}

export interface WebSocketConnection {
  isConnected: boolean
  connectionId?: string
  lastHeartbeat?: number
  reconnectAttempts: number
  maxReconnectAttempts: number
}

// ==================== Real-time Service Configuration ====================

export interface RealTimeServiceConfig {
  sse: {
    enabled: boolean
    baseUrl: string
    reconnectDelay: number
    maxReconnectAttempts: number
  }
  websocket: {
    enabled: boolean
    baseUrl: string
    reconnectDelay: number
    maxReconnectAttempts: number
  }
  collaboration: {
    enabled: boolean
    presenceUpdateInterval: number
    activityTracking: boolean
  }
  dashboard: {
    enabled: boolean
    updateInterval: number
    maxDataPoints: number
  }
}

// ==================== API Response Types ====================

export interface RealTimeApiResponse<T> {
  success: boolean
  data: T
  message: string
  timestamp: number
}

export interface CollaborationApiResponse {
  sessionId?: string
  commentId?: string
  status: string
  message: string
}

export interface DashboardApiResponse {
  dashboardData: DashboardData
  lastUpdate: string
  isLive: boolean
}

// ==================== Event Handler Types ====================

export type SSEEventHandler = (event: SSEEvent) => void
export type CollaborationEventHandler = (update: CollaborationUpdate) => void
export type DashboardUpdateHandler = (data: DashboardData) => void
export type NotificationHandler = (notification: RealTimeNotification) => void

export interface RealTimeEventHandlers {
  sse?: SSEEventHandler
  collaboration?: CollaborationEventHandler
  dashboard?: DashboardUpdateHandler
  notification?: NotificationHandler
}

// ==================== Utility Types ====================

export type EntityType = 'PRODUCT' | 'INVENTORY' | 'ORDER' | 'CUSTOMER' | 'SUPPLIER' | 'WAREHOUSE'
export type OperationType = 'CREATE' | 'UPDATE' | 'DELETE' | 'VIEW' | 'EXPORT' | 'IMPORT'
export type UserStatus = 'ONLINE' | 'AWAY' | 'BUSY' | 'OFFLINE'
export type AlertSeverity = 'INFO' | 'WARNING' | 'ERROR' | 'CRITICAL'
export type DashboardType = 'inventory' | 'orders' | 'financial' | 'performance' | 'activities' | 'alerts'

// ==================== Real-time State Management ====================

export interface RealTimeState {
  connections: {
    sse: SSEConnectionStats
    websocket: WebSocketConnection
  }
  collaboration: {
    activeUsers: UserPresence[]
    editingSessions: EditingSession[]
    comments: CollaborativeComment[]
    userActivity: UserActivity[]
  }
  dashboard: {
    currentData: DashboardData | null
    isLive: boolean
    lastUpdate: string
    stats: DashboardStats
  }
  notifications: {
    unread: RealTimeNotification[]
    preferences: NotificationPreferences | null
  }
}


