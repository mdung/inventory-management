import { io, Socket } from 'socket.io-client'
import { toast } from '@/hooks/use-toast'

export interface RealtimeEvent {
  type: 'STOCK_UPDATE' | 'ORDER_UPDATE' | 'INVENTORY_ALERT' | 'SYSTEM_NOTIFICATION'
  data: any
  timestamp: string
  tenantId: string
}

export interface RealtimeConfig {
  url: string
  tenantId: string
  userId: string
  autoReconnect?: boolean
  reconnectDelay?: number
}

class RealtimeService {
  private socket: Socket | null = null
  private config: RealtimeConfig | null = null
  private eventHandlers: Map<string, Set<(event: RealtimeEvent) => void>> = new Map()
  private isConnected = false
  private reconnectAttempts = 0
  private maxReconnectAttempts = 5

  // Initialize the real-time connection
  connect(config: RealtimeConfig): Promise<void> {
    return new Promise((resolve, reject) => {
      try {
        this.config = config
        
        // Create socket connection
        this.socket = io(config.url, {
          auth: {
            tenantId: config.tenantId,
            userId: config.userId
          },
          autoConnect: true,
          reconnection: config.autoReconnect ?? true,
          reconnectionDelay: config.reconnectDelay ?? 1000,
          timeout: 20000
        })

        // Connection events
        this.socket.on('connect', () => {
          this.isConnected = true
          this.reconnectAttempts = 0
          console.log('Real-time connection established')
          
          // Join tenant room
          this.socket?.emit('join-tenant', { tenantId: config.tenantId })
          
          toast({
            title: "Connected",
            description: "Real-time updates are now active",
            variant: "success"
          })
          
          resolve()
        })

        this.socket.on('disconnect', (reason) => {
          this.isConnected = false
          console.log('Real-time connection disconnected:', reason)
          
          if (reason === 'io server disconnect') {
            // Server disconnected, try to reconnect
            this.socket?.connect()
          }
        })

        this.socket.on('connect_error', (error) => {
          console.error('Real-time connection error:', error)
          this.reconnectAttempts++
          
          if (this.reconnectAttempts >= this.maxReconnectAttempts) {
            toast({
              title: "Connection Failed",
              description: "Unable to establish real-time connection",
              variant: "destructive"
            })
            reject(error)
          }
        })

        this.socket.on('reconnect', (attemptNumber) => {
          console.log('Real-time connection reconnected after', attemptNumber, 'attempts')
          this.isConnected = true
          this.reconnectAttempts = 0
          
          // Rejoin tenant room
          this.socket?.emit('join-tenant', { tenantId: config.tenantId })
          
          toast({
            title: "Reconnected",
            description: "Real-time updates restored",
            variant: "success"
          })
        })

        // Handle real-time events
        this.socket.on('realtime-event', (event: RealtimeEvent) => {
          this.handleRealtimeEvent(event)
        })

        // Handle specific event types
        this.socket.on('stock-update', (data) => {
          this.handleRealtimeEvent({
            type: 'STOCK_UPDATE',
            data,
            timestamp: new Date().toISOString(),
            tenantId: config.tenantId
          })
        })

        this.socket.on('order-update', (data) => {
          this.handleRealtimeEvent({
            type: 'ORDER_UPDATE',
            data,
            timestamp: new Date().toISOString(),
            timestamp: new Date().toISOString(),
            tenantId: config.tenantId
          })
        })

        this.socket.on('inventory-alert', (data) => {
          this.handleRealtimeEvent({
            type: 'INVENTORY_ALERT',
            data,
            timestamp: new Date().toISOString(),
            tenantId: config.tenantId
          })
        })

        this.socket.on('system-notification', (data) => {
          this.handleRealtimeEvent({
            type: 'SYSTEM_NOTIFICATION',
            data,
            timestamp: new Date().toISOString(),
            tenantId: config.tenantId
          })
        })

      } catch (error) {
        console.error('Failed to initialize real-time service:', error)
        reject(error)
      }
    })
  }

  // Disconnect from real-time service
  disconnect(): void {
    if (this.socket) {
      this.socket.disconnect()
      this.socket = null
      this.isConnected = false
      this.eventHandlers.clear()
      console.log('Real-time connection closed')
    }
  }

  // Subscribe to specific event types
  subscribe(eventType: string, handler: (event: RealtimeEvent) => void): () => void {
    if (!this.eventHandlers.has(eventType)) {
      this.eventHandlers.set(eventType, new Set())
    }
    
    this.eventHandlers.get(eventType)!.add(handler)
    
    // Return unsubscribe function
    return () => {
      const handlers = this.eventHandlers.get(eventType)
      if (handlers) {
        handlers.delete(handler)
        if (handlers.size === 0) {
          this.eventHandlers.delete(eventType)
        }
      }
    }
  }

  // Handle incoming real-time events
  private handleRealtimeEvent(event: RealtimeEvent): void {
    console.log('Received real-time event:', event)
    
    // Notify all handlers for this event type
    const handlers = this.eventHandlers.get(event.type)
    if (handlers) {
      handlers.forEach(handler => {
        try {
          handler(event)
        } catch (error) {
          console.error('Error in real-time event handler:', error)
        }
      })
    }

    // Handle specific event types
    switch (event.type) {
      case 'INVENTORY_ALERT':
        this.handleInventoryAlert(event.data)
        break
      case 'SYSTEM_NOTIFICATION':
        this.handleSystemNotification(event.data)
        break
    }
  }

  // Handle inventory alerts
  private handleInventoryAlert(data: any): void {
    const { level, message, productName, warehouseName } = data
    
    let variant: 'default' | 'destructive' | 'success' | 'warning' | 'info' = 'info'
    
    switch (level) {
      case 'CRITICAL':
        variant = 'destructive'
        break
      case 'WARNING':
        variant = 'warning'
        break
      case 'INFO':
        variant = 'info'
        break
      default:
        variant = 'default'
    }
    
    toast({
      title: `Inventory Alert: ${level}`,
      description: `${message} - ${productName} at ${warehouseName}`,
      variant
    })
  }

  // Handle system notifications
  private handleSystemNotification(data: any): void {
    const { title, message, type } = data
    
    let variant: 'default' | 'destructive' | 'success' | 'warning' | 'info' = 'info'
    
    switch (type) {
      case 'SUCCESS':
        variant = 'success'
        break
      case 'ERROR':
        variant = 'destructive'
        break
      case 'WARNING':
        variant = 'warning'
        break
      default:
        variant = 'info'
    }
    
    toast({
      title,
      description: message,
      variant
    })
  }

  // Send custom events to server
  emit(event: string, data: any): void {
    if (this.socket && this.isConnected) {
      this.socket.emit(event, {
        ...data,
        tenantId: this.config?.tenantId,
        userId: this.config?.userId,
        timestamp: new Date().toISOString()
      })
    }
  }

  // Check connection status
  getConnectionStatus(): boolean {
    return this.isConnected
  }

  // Get connection info
  getConnectionInfo(): { isConnected: boolean; reconnectAttempts: number } {
    return {
      isConnected: this.isConnected,
      reconnectAttempts: this.reconnectAttempts
    }
  }
}

// Export singleton instance
export const realtimeService = new RealtimeService()
export default realtimeService


