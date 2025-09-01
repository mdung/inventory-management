import { toast } from '@/hooks/use-toast'
import {
  SSEEvent,
  SSEConfig,
  SSEConnectionStats,
  UserPresence,
  EditingSession,
  CollaborativeComment,
  UserActivity,
  DashboardData,
  DashboardStats,
  RealTimeNotification,
  CollaborationUpdate,
  RealTimeEventHandlers,
  EntityType,
  OperationType,
  UserStatus,
  DashboardType
} from '@/types/realtime-features'

/**
 * Comprehensive service for real-time features including SSE, collaboration, and real-time dashboards.
 */
class RealTimeFeaturesService {
  private sseConnections: Map<string, EventSource> = new Map()
  private websocketConnections: Map<string, WebSocket> = new Map()
  private eventHandlers: RealTimeEventHandlers = {}
  private reconnectAttempts: Map<string, number> = new Map()
  private maxReconnectAttempts = 5
  private reconnectDelay = 1000
  private presenceUpdateInterval: NodeJS.Timeout | null = null
  private dashboardUpdateInterval: NodeJS.Timeout | null = null

  // ==================== Server-Sent Events (SSE) ====================

  /**
   * Subscribe to tenant-wide SSE events.
   */
  subscribeToTenantEvents(tenantId: string, config: SSEConfig): EventSource {
    const url = `${import.meta.env.VITE_API_URL}/api/v1/realtime/sse/tenant/${tenantId}`
    
    if (this.sseConnections.has(tenantId)) {
      this.sseConnections.get(tenantId)?.close()
    }

    const eventSource = new EventSource(url)
    
    eventSource.onopen = () => {
      console.log(`SSE connection opened for tenant: ${tenantId}`)
      this.reconnectAttempts.set(tenantId, 0)
    }

    eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        this.handleSSEEvent(data)
      } catch (error) {
        console.error('Error parsing SSE event:', error)
      }
    }

    eventSource.onerror = (error) => {
      console.error(`SSE connection error for tenant: ${tenantId}`, error)
      this.handleSSEError(tenantId, eventSource)
    }

    this.sseConnections.set(tenantId, eventSource)
    return eventSource
  }

  /**
   * Subscribe to user-specific SSE events.
   */
  subscribeToUserEvents(tenantId: string, userId: string, config: SSEConfig): EventSource {
    const key = `${tenantId}:${userId}`
    const url = `${import.meta.env.VITE_API_URL}/api/v1/realtime/sse/user/${tenantId}/${userId}`
    
    if (this.sseConnections.has(key)) {
      this.sseConnections.get(key)?.close()
    }

    const eventSource = new EventSource(url)
    
    eventSource.onopen = () => {
      console.log(`SSE connection opened for user: ${key}`)
      this.reconnectAttempts.set(key, 0)
    }

    eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        this.handleSSEEvent(data)
      } catch (error) {
        console.error('Error parsing SSE event:', error)
      }
    }

    eventSource.onerror = (error) => {
      console.error(`SSE connection error for user: ${key}`, error)
      this.handleSSEError(key, eventSource)
    }

    this.sseConnections.set(key, eventSource)
    return eventSource
  }

  /**
   * Subscribe to dashboard-specific SSE events.
   */
  subscribeToDashboardEvents(tenantId: string, dashboardType: DashboardType, config: SSEConfig): EventSource {
    const key = `${tenantId}:${dashboardType}`
    const url = `${import.meta.env.VITE_API_URL}/api/v1/realtime/sse/dashboard/${tenantId}/${dashboardType}`
    
    if (this.sseConnections.has(key)) {
      this.sseConnections.get(key)?.close()
    }

    const eventSource = new EventSource(url)
    
    eventSource.onopen = () => {
      console.log(`SSE connection opened for dashboard: ${key}`)
      this.reconnectAttempts.set(key, 0)
    }

    eventSource.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        this.handleSSEEvent(data)
      } catch (error) {
        console.error('Error parsing SSE event:', error)
      }
    }

    eventSource.onerror = (error) => {
      console.error(`SSE connection error for dashboard: ${key}`, error)
      this.handleSSEError(key, eventSource)
    }

    this.sseConnections.set(key, eventSource)
    return eventSource
  }

  /**
   * Handle SSE connection errors and attempt reconnection.
   */
  private handleSSEError(key: string, eventSource: EventSource): void {
    const attempts = this.reconnectAttempts.get(key) || 0
    
    if (attempts < this.maxReconnectAttempts) {
      this.reconnectAttempts.set(key, attempts + 1)
      
      setTimeout(() => {
        console.log(`Attempting to reconnect SSE for: ${key}`)
        eventSource.close()
        // Reconnection logic would go here
      }, this.reconnectDelay * Math.pow(2, attempts))
    } else {
      console.error(`Max reconnection attempts reached for: ${key}`)
      toast({
        title: "Connection Failed",
        description: "Unable to establish real-time connection",
        variant: "destructive"
      })
    }
  }

  /**
   * Close SSE connection.
   */
  closeSSEConnection(key: string): void {
    const eventSource = this.sseConnections.get(key)
    if (eventSource) {
      eventSource.close()
      this.sseConnections.delete(key)
      this.reconnectAttempts.delete(key)
      console.log(`SSE connection closed for: ${key}`)
    }
  }

  /**
   * Get SSE connection statistics.
   */
  async getSSEStats(): Promise<SSEConnectionStats> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/sse/stats`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': localStorage.getItem('tenantId') || ''
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to fetch SSE stats')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error fetching SSE stats:', error)
      throw error
    }
  }

  // ==================== Collaborative Features ====================

  /**
   * Update user presence.
   */
  async updateUserPresence(
    tenantId: string,
    userId: string,
    username: string,
    status: UserStatus,
    currentPage?: string,
    currentOperation?: string
  ): Promise<void> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/presence`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        },
        body: JSON.stringify({
          tenantId,
          userId,
          username,
          status,
          currentPage,
          currentOperation
        })
      })
      
      if (!response.ok) {
        throw new Error('Failed to update user presence')
      }
      
      console.log('User presence updated successfully')
    } catch (error) {
      console.error('Error updating user presence:', error)
      throw error
    }
  }

  /**
   * Start an editing session.
   */
  async startEditingSession(
    tenantId: string,
    userId: string,
    username: string,
    entityType: EntityType,
    entityId: string,
    operation: OperationType
  ): Promise<string> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/editing-session/start`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        },
        body: JSON.stringify({
          tenantId,
          userId,
          username,
          entityType,
          entityId,
          operation
        })
      })
      
      if (!response.ok) {
        throw new Error('Failed to start editing session')
      }
      
      const result = await response.json()
      console.log('Editing session started successfully')
      return result.data.sessionId
    } catch (error) {
      console.error('Error starting editing session:', error)
      throw error
    }
  }

  /**
   * End an editing session.
   */
  async endEditingSession(tenantId: string, sessionId: string): Promise<void> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/editing-session/end`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        },
        body: JSON.stringify({
          tenantId,
          sessionId
        })
      })
      
      if (!response.ok) {
        throw new Error('Failed to end editing session')
      }
      
      console.log('Editing session ended successfully')
    } catch (error) {
      console.error('Error ending editing session:', error)
      throw error
    }
  }

  /**
   * Add a collaborative comment.
   */
  async addComment(
    tenantId: string,
    userId: string,
    username: string,
    entityType: string,
    entityId: string,
    comment: string
  ): Promise<string> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/comments`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        },
        body: JSON.stringify({
          tenantId,
          userId,
          username,
          entityType,
          entityId,
          comment
        })
      })
      
      if (!response.ok) {
        throw new Error('Failed to add comment')
      }
      
      const result = await response.json()
      console.log('Comment added successfully')
      return result.data.commentId
    } catch (error) {
      console.error('Error adding comment:', error)
      throw error
    }
  }

  /**
   * Track user activity.
   */
  async trackUserActivity(
    tenantId: string,
    userId: string,
    username: string,
    action: string,
    entityType: string,
    entityId: string
  ): Promise<void> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/activity`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        },
        body: JSON.stringify({
          tenantId,
          userId,
          username,
          action,
          entityType,
          entityId
        })
      })
      
      if (!response.ok) {
        throw new Error('Failed to track user activity')
      }
      
      console.log('User activity tracked successfully')
    } catch (error) {
      console.error('Error tracking user activity:', error)
      throw error
    }
  }

  /**
   * Get active users in a tenant.
   */
  async getActiveUsers(tenantId: string): Promise<UserPresence[]> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/users/${tenantId}`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to fetch active users')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error fetching active users:', error)
      throw error
    }
  }

  /**
   * Get active editing sessions in a tenant.
   */
  async getActiveEditingSessions(tenantId: string): Promise<EditingSession[]> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/editing-sessions/${tenantId}`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to fetch editing sessions')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error fetching editing sessions:', error)
      throw error
    }
  }

  /**
   * Get comments for an entity.
   */
  async getEntityComments(tenantId: string, entityType: string, entityId: string): Promise<CollaborativeComment[]> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/comments/${tenantId}/${entityType}/${entityId}`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to fetch entity comments')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error fetching entity comments:', error)
      throw error
    }
  }

  /**
   * Check if entity is being edited.
   */
  async checkEditingStatus(tenantId: string, entityType: string, entityId: string): Promise<{ isBeingEdited: boolean; editingSession: EditingSession | null }> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/collaboration/editing-check/${tenantId}/${entityType}/${entityId}`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to check editing status')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error checking editing status:', error)
      throw error
    }
  }

  // ==================== Real-time Dashboard ====================

  /**
   * Get real-time dashboard data.
   */
  async getDashboardData(tenantId: string, dashboardType: DashboardType): Promise<DashboardData> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/dashboard/${tenantId}/${dashboardType}`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to fetch dashboard data')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error fetching dashboard data:', error)
      throw error
    }
  }

  /**
   * Get dashboard statistics.
   */
  async getDashboardStats(): Promise<DashboardStats> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/dashboard/stats`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to fetch dashboard stats')
      }
      
      const result = await response.json()
      return result.data
    } catch (error) {
      console.error('Error fetching dashboard stats:', error)
      throw error
    }
  }

  /**
   * Force refresh dashboard data.
   */
  async refreshDashboard(tenantId: string): Promise<void> {
    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/api/v1/realtime/dashboard/refresh/${tenantId}`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('accessToken')}`,
          'X-Tenant-ID': tenantId
        }
      })
      
      if (!response.ok) {
        throw new Error('Failed to refresh dashboard')
      }
      
      console.log('Dashboard refreshed successfully')
    } catch (error) {
      console.error('Error refreshing dashboard:', error)
      throw error
    }
  }

  // ==================== Event Handling ====================

  /**
   * Set event handlers for real-time features.
   */
  setEventHandlers(handlers: RealTimeEventHandlers): void {
    this.eventHandlers = { ...this.eventHandlers, ...handlers }
  }

  /**
   * Handle SSE events.
   */
  private handleSSEEvent(event: SSEEvent): void {
    if (this.eventHandlers.sse) {
      this.eventHandlers.sse(event)
    }

    // Handle specific event types
    switch (event.type) {
      case 'inventory-update':
        this.handleInventoryUpdate(event)
        break
      case 'order-update':
        this.handleOrderUpdate(event)
        break
      case 'stock-alert':
        this.handleStockAlert(event)
        break
      case 'collaborative-update':
        this.handleCollaborativeUpdate(event)
        break
      case 'dashboard-update':
        this.handleDashboardUpdate(event)
        break
      default:
        console.log('Unhandled SSE event type:', event.type)
    }
  }

  /**
   * Handle inventory updates.
   */
  private handleInventoryUpdate(event: SSEEvent): void {
    if (this.eventHandlers.notification) {
      this.eventHandlers.notification({
        type: 'INVENTORY_UPDATE',
        message: 'Inventory updated',
        severity: 'INFO',
        timestamp: event.timestamp,
        data: event.data
      })
    }
  }

  /**
   * Handle order updates.
   */
  private handleOrderUpdate(event: SSEEvent): void {
    if (this.eventHandlers.notification) {
      this.eventHandlers.notification({
        type: 'ORDER_UPDATE',
        message: 'Order updated',
        severity: 'INFO',
        timestamp: event.timestamp,
        data: event.data
      })
    }
  }

  /**
   * Handle stock alerts.
   */
  private handleStockAlert(event: SSEEvent): void {
    if (this.eventHandlers.notification) {
      this.eventHandlers.notification({
        type: 'STOCK_ALERT',
        message: 'Stock alert',
        severity: 'WARNING',
        timestamp: event.timestamp,
        data: event.data
      })
    }
  }

  /**
   * Handle collaborative updates.
   */
  private handleCollaborativeUpdate(event: SSEEvent): void {
    if (this.eventHandlers.collaboration) {
      this.eventHandlers.collaboration(event.data)
    }
  }

  /**
   * Handle dashboard updates.
   */
  private handleDashboardUpdate(event: SSEEvent): void {
    if (this.eventHandlers.dashboard) {
      this.eventHandlers.dashboard(event.data)
    }
  }

  // ==================== Utility Methods ====================

  /**
   * Start presence updates.
   */
  startPresenceUpdates(tenantId: string, userId: string, username: string): void {
    if (this.presenceUpdateInterval) {
      clearInterval(this.presenceUpdateInterval)
    }

    this.presenceUpdateInterval = setInterval(() => {
      this.updateUserPresence(tenantId, userId, username, 'ONLINE')
        .catch(error => console.error('Error updating presence:', error))
    }, 30000) // Update every 30 seconds
  }

  /**
   * Stop presence updates.
   */
  stopPresenceUpdates(): void {
    if (this.presenceUpdateInterval) {
      clearInterval(this.presenceUpdateInterval)
      this.presenceUpdateInterval = null
    }
  }

  /**
   * Start dashboard updates.
   */
  startDashboardUpdates(tenantId: string, dashboardType: DashboardType): void {
    if (this.dashboardUpdateInterval) {
      clearInterval(this.dashboardUpdateInterval)
    }

    this.dashboardUpdateInterval = setInterval(() => {
      this.getDashboardData(tenantId, dashboardType)
        .catch(error => console.error('Error updating dashboard:', error))
    }, 60000) // Update every minute
  }

  /**
   * Stop dashboard updates.
   */
  stopDashboardUpdates(): void {
    if (this.dashboardUpdateInterval) {
      clearInterval(this.dashboardUpdateInterval)
      this.dashboardUpdateInterval = null
    }
  }

  /**
   * Cleanup all connections and intervals.
   */
  cleanup(): void {
    // Close all SSE connections
    this.sseConnections.forEach((eventSource, key) => {
      eventSource.close()
    })
    this.sseConnections.clear()

    // Close all WebSocket connections
    this.websocketConnections.forEach((websocket, key) => {
      websocket.close()
    })
    this.websocketConnections.clear()

    // Clear intervals
    this.stopPresenceUpdates()
    this.stopDashboardUpdates()

    // Clear reconnect attempts
    this.reconnectAttempts.clear()

    console.log('Real-time features service cleaned up')
  }

  /**
   * Get connection status.
   */
  getConnectionStatus(): { sse: number; websocket: number } {
    return {
      sse: this.sseConnections.size,
      websocket: this.websocketConnections.size
    }
  }
}

// Export singleton instance
const realtimeFeaturesService = new RealTimeFeaturesService()
export default realtimeFeaturesService


