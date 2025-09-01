import React, { useState, useEffect, useCallback, useRef } from 'react'
import {
  Wifi, WifiOff, Users, MessageSquare, Activity, BarChart3,
  Bell, Settings, RefreshCw, Eye, EyeOff, UserPlus, UserMinus,
  Edit3, Save, X, AlertTriangle, CheckCircle, Info, Clock
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Separator } from '@/components/ui/separator'
import { Progress } from '@/components/ui/progress'
import { toast } from '@/hooks/use-toast'
import realtimeFeaturesService from '@/services/realtimeFeaturesService'
import {
  SSEEvent,
  UserPresence,
  EditingSession,
  CollaborativeComment,
  DashboardData,
  DashboardType,
  EntityType,
  OperationType,
  UserStatus,
  RealTimeEventHandlers
} from '@/types/realtime-features'

interface RealTimeFeaturesProps {
  tenantId: string
  userId: string
  username: string
}

const RealTimeFeatures: React.FC<RealTimeFeaturesProps> = ({
  tenantId,
  userId,
  username
}) => {
  // State management
  const [isConnected, setIsConnected] = useState(false)
  const [connectionStats, setConnectionStats] = useState({ sse: 0, websocket: 0 })
  const [activeUsers, setActiveUsers] = useState<UserPresence[]>([])
  const [editingSessions, setEditingSessions] = useState<EditingSession[]>([])
  const [comments, setComments] = useState<CollaborativeComment[]>([])
  const [dashboardData, setDashboardData] = useState<DashboardData | null>(null)
  const [selectedDashboard, setSelectedDashboard] = useState<DashboardType>('inventory')
  const [isLive, setIsLive] = useState(true)
  const [showCollaboration, setShowCollaboration] = useState(true)
  const [showPresence, setShowPresence] = useState(true)
  
  // Form states
  const [newComment, setNewComment] = useState('')
  const [commentEntityType, setCommentEntityType] = useState<EntityType>('PRODUCT')
  const [commentEntityId, setCommentEntityId] = useState('')
  const [userStatus, setUserStatus] = useState<UserStatus>('ONLINE')
  const [currentPage, setCurrentPage] = useState('Dashboard')
  const [currentOperation, setCurrentOperation] = useState('Viewing')

  // Refs
  const presenceUpdateRef = useRef<NodeJS.Timeout | null>(null)
  const dashboardUpdateRef = useRef<NodeJS.Timeout | null>(null)

  // Initialize real-time features
  useEffect(() => {
    initializeRealTimeFeatures()
    return () => cleanup()
  }, [tenantId, userId])

  // Initialize real-time features
  const initializeRealTimeFeatures = useCallback(async () => {
    try {
      // Set up event handlers
      const handlers: RealTimeEventHandlers = {
        sse: handleSSEEvent,
        collaboration: handleCollaborationUpdate,
        dashboard: handleDashboardUpdate,
        notification: handleNotification
      }
      realtimeFeaturesService.setEventHandlers(handlers)

      // Subscribe to tenant events
      realtimeFeaturesService.subscribeToTenantEvents(tenantId, { tenantId })
      
      // Subscribe to user events
      realtimeFeaturesService.subscribeToUserEvents(tenantId, userId, { tenantId, userId })
      
      // Subscribe to dashboard events
      realtimeFeaturesService.subscribeToDashboardEvents(tenantId, selectedDashboard, { tenantId, dashboardType: selectedDashboard })

      // Start presence updates
      realtimeFeaturesService.startPresenceUpdates(tenantId, userId, username)
      
      // Start dashboard updates
      realtimeFeaturesService.startDashboardUpdates(tenantId, selectedDashboard)

      // Load initial data
      await loadInitialData()
      
      setIsConnected(true)
      toast({
        title: "Connected",
        description: "Real-time features are now active",
        variant: "success"
      })

    } catch (error) {
      console.error('Failed to initialize real-time features:', error)
      toast({
        title: "Connection Failed",
        description: "Unable to establish real-time connection",
        variant: "destructive"
      })
    }
  }, [tenantId, userId, username, selectedDashboard])

  // Load initial data
  const loadInitialData = async () => {
    try {
      const [users, sessions, dashboard] = await Promise.all([
        realtimeFeaturesService.getActiveUsers(tenantId),
        realtimeFeaturesService.getActiveEditingSessions(tenantId),
        realtimeFeaturesService.getDashboardData(tenantId, selectedDashboard)
      ])
      
      setActiveUsers(users)
      setEditingSessions(sessions)
      setDashboardData(dashboard)
    } catch (error) {
      console.error('Error loading initial data:', error)
    }
  }

  // Cleanup on unmount
  const cleanup = useCallback(() => {
    realtimeFeaturesService.cleanup()
    if (presenceUpdateRef.current) clearInterval(presenceUpdateRef.current)
    if (dashboardUpdateRef.current) clearInterval(dashboardUpdateRef.current)
  }, [])

  // Event handlers
  const handleSSEEvent = useCallback((event: SSEEvent) => {
    console.log('SSE Event received:', event)
  }, [])

  const handleCollaborationUpdate = useCallback((update: any) => {
    console.log('Collaboration update received:', update)
    
    // Update local state based on update type
    switch (update.type) {
      case 'USER_PRESENCE_UPDATE':
        setActiveUsers(prev => {
          const index = prev.findIndex(user => user.userId === update.userId)
          if (index >= 0) {
            const newUsers = [...prev]
            newUsers[index] = { ...newUsers[index], ...update }
            return newUsers
          }
          return prev
        })
        break
      case 'EDITING_SESSION_STARTED':
        setEditingSessions(prev => [...prev, update])
        break
      case 'EDITING_SESSION_ENDED':
        setEditingSessions(prev => prev.filter(session => session.sessionId !== update.sessionId))
        break
      case 'NEW_COMMENT':
        setComments(prev => [...prev, update])
        break
    }
  }, [])

  const handleDashboardUpdate = useCallback((data: DashboardData) => {
    setDashboardData(data)
  }, [])

  const handleNotification = useCallback((notification: any) => {
    toast({
      title: notification.type,
      description: notification.message,
      variant: notification.severity === 'ERROR' || notification.severity === 'CRITICAL' ? 'destructive' : 'default'
    })
  }, [])

  // User presence management
  const updateUserPresence = useCallback(async () => {
    try {
      await realtimeFeaturesService.updateUserPresence(
        tenantId,
        userId,
        username,
        userStatus,
        currentPage,
        currentOperation
      )
    } catch (error) {
      console.error('Error updating user presence:', error)
    }
  }, [tenantId, userId, username, userStatus, currentPage, currentOperation])

  useEffect(() => {
    updateUserPresence()
  }, [userStatus, currentPage, currentOperation, updateUserPresence])

  // Collaboration features
  const startEditingSession = useCallback(async (entityType: EntityType, entityId: string, operation: OperationType) => {
    try {
      const sessionId = await realtimeFeaturesService.startEditingSession(
        tenantId,
        userId,
        username,
        entityType,
        entityId,
        operation
      )
      
      toast({
        title: "Editing Session Started",
        description: `You are now editing ${entityType} ${entityId}`,
        variant: "default"
      })
      
      return sessionId
    } catch (error) {
      console.error('Error starting editing session:', error)
      toast({
        title: "Error",
        description: "Failed to start editing session",
        variant: "destructive"
      })
    }
  }, [tenantId, userId, username])

  const endEditingSession = useCallback(async (sessionId: string) => {
    try {
      await realtimeFeaturesService.endEditingSession(tenantId, sessionId)
      
      toast({
        title: "Editing Session Ended",
        description: "Editing session has been ended",
        variant: "default"
      })
    } catch (error) {
      console.error('Error ending editing session:', error)
    }
  }, [tenantId])

  const addComment = useCallback(async () => {
    if (!newComment.trim() || !commentEntityId.trim()) {
      toast({
        title: "Validation Error",
        description: "Please provide both comment and entity ID",
        variant: "destructive"
      })
      return
    }

    try {
      const commentId = await realtimeFeaturesService.addComment(
        tenantId,
        userId,
        username,
        commentEntityType,
        commentEntityId,
        newComment
      )
      
      setNewComment('')
      setCommentEntityId('')
      
      toast({
        title: "Comment Added",
        description: "Your comment has been added successfully",
        variant: "default"
      })
    } catch (error) {
      console.error('Error adding comment:', error)
      toast({
        title: "Error",
        description: "Failed to add comment",
        variant: "destructive"
      })
    }
  }, [tenantId, userId, username, commentEntityType, commentEntityId, newComment])

  // Dashboard management
  const handleDashboardChange = useCallback(async (dashboardType: DashboardType) => {
    setSelectedDashboard(dashboardType)
    
    try {
      // Close previous dashboard subscription
      realtimeFeaturesService.closeSSEConnection(`${tenantId}:${selectedDashboard}`)
      
      // Subscribe to new dashboard
      realtimeFeaturesService.subscribeToDashboardEvents(tenantId, dashboardType, { tenantId, dashboardType })
      
      // Load dashboard data
      const data = await realtimeFeaturesService.getDashboardData(tenantId, dashboardType)
      setDashboardData(data)
      
      // Start dashboard updates
      realtimeFeaturesService.startDashboardUpdates(tenantId, dashboardType)
      
    } catch (error) {
      console.error('Error changing dashboard:', error)
    }
  }, [tenantId, selectedDashboard])

  const refreshDashboard = useCallback(async () => {
    try {
      await realtimeFeaturesService.refreshDashboard(tenantId)
      toast({
        title: "Dashboard Refreshed",
        description: "Dashboard data has been refreshed",
        variant: "default"
      })
    } catch (error) {
      console.error('Error refreshing dashboard:', error)
    }
  }, [tenantId])

  // Connection management
  const toggleConnection = useCallback(() => {
    if (isConnected) {
      realtimeFeaturesService.cleanup()
      setIsConnected(false)
      toast({
        title: "Disconnected",
        description: "Real-time features have been disabled",
        variant: "default"
      })
    } else {
      initializeRealTimeFeatures()
    }
  }, [isConnected, initializeRealTimeFeatures])

  const getConnectionStatus = useCallback(() => {
    const status = realtimeFeaturesService.getConnectionStatus()
    setConnectionStats(status)
  }, [])

  useEffect(() => {
    const interval = setInterval(getConnectionStatus, 5000)
    return () => clearInterval(interval)
  }, [getConnectionStatus])

  // Render functions
  const renderConnectionStatus = () => (
    <Card>
      <CardHeader className="pb-3">
        <CardTitle className="flex items-center gap-2">
          {isConnected ? <Wifi className="h-5 w-5 text-green-500" /> : <WifiOff className="h-5 w-5 text-red-500" />}
          Connection Status
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-3">
        <div className="flex items-center justify-between">
          <span>Status:</span>
          <Badge variant={isConnected ? "default" : "destructive"}>
            {isConnected ? "Connected" : "Disconnected"}
          </Badge>
        </div>
        <div className="flex items-center justify-between">
          <span>SSE Connections:</span>
          <Badge variant="outline">{connectionStats.sse}</Badge>
        </div>
        <div className="flex items-center justify-between">
          <span>WebSocket Connections:</span>
          <Badge variant="outline">{connectionStats.websocket}</Badge>
        </div>
        <Button onClick={toggleConnection} variant="outline" className="w-full">
          {isConnected ? "Disconnect" : "Connect"}
        </Button>
      </CardContent>
    </Card>
  )

  const renderUserPresence = () => (
    <Card>
      <CardHeader className="pb-3">
        <CardTitle className="flex items-center gap-2">
          <Users className="h-5 w-5" />
          User Presence
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-3">
        <div className="space-y-2">
          <Label htmlFor="status">Status</Label>
          <Select value={userStatus} onValueChange={(value: UserStatus) => setUserStatus(value)}>
            <SelectTrigger>
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ONLINE">Online</SelectItem>
              <SelectItem value="AWAY">Away</SelectItem>
              <SelectItem value="BUSY">Busy</SelectItem>
              <SelectItem value="OFFLINE">Offline</SelectItem>
            </SelectContent>
          </Select>
        </div>
        <div className="space-y-2">
          <Label htmlFor="page">Current Page</Label>
          <Input
            id="page"
            value={currentPage}
            onChange={(e) => setCurrentPage(e.target.value)}
            placeholder="What page are you on?"
          />
        </div>
        <div className="space-y-2">
          <Label htmlFor="operation">Current Operation</Label>
          <Input
            id="operation"
            value={currentOperation}
            onChange={(e) => setCurrentOperation(e.target.value)}
            placeholder="What are you doing?"
          />
        </div>
      </CardContent>
    </Card>
  )

  const renderActiveUsers = () => (
    <Card>
      <CardHeader className="pb-3">
        <CardTitle className="flex items-center gap-2">
          <Users className="h-5 w-5" />
          Active Users ({activeUsers.length})
        </CardTitle>
      </CardHeader>
      <CardContent>
        <div className="space-y-2">
          {activeUsers.map((user) => (
            <div key={user.userId} className="flex items-center justify-between p-2 border rounded">
              <div className="flex items-center gap-2">
                <div className={`w-2 h-2 rounded-full ${
                  user.status === 'ONLINE' ? 'bg-green-500' :
                  user.status === 'AWAY' ? 'bg-yellow-500' :
                  user.status === 'BUSY' ? 'bg-red-500' : 'bg-gray-500'
                }`} />
                <span className="font-medium">{user.username}</span>
              </div>
              <Badge variant="outline" className="text-xs">
                {user.status}
              </Badge>
            </div>
          ))}
          {activeUsers.length === 0 && (
            <p className="text-muted-foreground text-center py-4">No active users</p>
          )}
        </div>
      </CardContent>
    </Card>
  )

  const renderEditingSessions = () => (
    <Card>
      <CardHeader className="pb-3">
        <CardTitle className="flex items-center gap-2">
          <Edit3 className="h-5 w-5" />
          Active Editing Sessions ({editingSessions.length})
        </CardTitle>
      </CardHeader>
      <CardContent>
        <div className="space-y-2">
          {editingSessions.map((session) => (
            <div key={session.sessionId} className="p-3 border rounded">
              <div className="flex items-center justify-between mb-2">
                <span className="font-medium">{session.username}</span>
                <Badge variant="outline">{session.operation}</Badge>
              </div>
              <div className="text-sm text-muted-foreground">
                <p>Entity: {session.entityType} - {session.entityId}</p>
                <p>Started: {new Date(session.startedAt).toLocaleTimeString()}</p>
              </div>
            </div>
          ))}
          {editingSessions.length === 0 && (
            <p className="text-muted-foreground text-center py-4">No active editing sessions</p>
          )}
        </div>
      </CardContent>
    </Card>
  )

  const renderCollaboration = () => (
    <Card>
      <CardHeader className="pb-3">
        <CardTitle className="flex items-center gap-2">
          <MessageSquare className="h-5 w-5" />
          Collaboration
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="space-y-2">
          <Label htmlFor="entityType">Entity Type</Label>
          <Select value={commentEntityType} onValueChange={(value: EntityType) => setCommentEntityType(value)}>
            <SelectTrigger>
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="PRODUCT">Product</SelectItem>
              <SelectItem value="INVENTORY">Inventory</SelectItem>
              <SelectItem value="ORDER">Order</SelectItem>
              <SelectItem value="CUSTOMER">Customer</SelectItem>
              <SelectItem value="SUPPLIER">Supplier</SelectItem>
            </SelectContent>
          </Select>
        </div>
        <div className="space-y-2">
          <Label htmlFor="entityId">Entity ID</Label>
          <Input
            id="entityId"
            value={commentEntityId}
            onChange={(e) => setCommentEntityId(e.target.value)}
            placeholder="Enter entity ID"
          />
        </div>
        <div className="space-y-2">
          <Label htmlFor="comment">Comment</Label>
          <Textarea
            id="comment"
            value={newComment}
            onChange={(e) => setNewComment(e.target.value)}
            placeholder="Add a collaborative comment..."
            rows={3}
          />
        </div>
        <Button onClick={addComment} className="w-full">
          Add Comment
        </Button>
        
        <Separator />
        
        <div className="space-y-2">
          <h4 className="font-medium">Recent Comments</h4>
          <div className="space-y-2 max-h-40 overflow-y-auto">
            {comments.slice(-5).map((comment) => (
              <div key={comment.commentId} className="p-2 border rounded text-sm">
                <div className="flex items-center justify-between mb-1">
                  <span className="font-medium">{comment.username}</span>
                  <span className="text-muted-foreground text-xs">
                    {new Date(comment.createdAt).toLocaleTimeString()}
                  </span>
                </div>
                <p className="text-muted-foreground">{comment.comment}</p>
                <p className="text-xs text-muted-foreground mt-1">
                  {comment.entityType} - {comment.entityId}
                </p>
              </div>
            ))}
            {comments.length === 0 && (
              <p className="text-muted-foreground text-center py-2">No comments yet</p>
            )}
          </div>
        </div>
      </CardContent>
    </Card>
  )

  const renderDashboard = () => (
    <Card>
      <CardHeader className="pb-3">
        <div className="flex items-center justify-between">
          <CardTitle className="flex items-center gap-2">
            <BarChart3 className="h-5 w-5" />
            Real-time Dashboard
          </CardTitle>
          <div className="flex items-center gap-2">
            <Select value={selectedDashboard} onValueChange={(value: DashboardType) => handleDashboardChange(value)}>
              <SelectTrigger className="w-32">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="inventory">Inventory</SelectItem>
                <SelectItem value="orders">Orders</SelectItem>
                <SelectItem value="financial">Financial</SelectItem>
                <SelectItem value="performance">Performance</SelectItem>
                <SelectItem value="activities">Activities</SelectItem>
                <SelectItem value="alerts">Alerts</SelectItem>
              </SelectContent>
            </Select>
            <Button onClick={refreshDashboard} variant="outline" size="sm">
              <RefreshCw className="h-4 w-4" />
            </Button>
            <Button
              onClick={() => setIsLive(!isLive)}
              variant={isLive ? "default" : "outline"}
              size="sm"
            >
              {isLive ? <Eye className="h-4 w-4" /> : <EyeOff className="h-4 w-4" />}
            </Button>
          </div>
        </div>
      </CardHeader>
      <CardContent>
        {dashboardData ? (
          <div className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div className="p-3 border rounded">
                <h4 className="font-medium text-sm">Total Products</h4>
                <p className="text-2xl font-bold">{dashboardData.inventoryMetrics.totalProducts}</p>
              </div>
              <div className="p-3 border rounded">
                <h4 className="font-medium text-sm">Low Stock Items</h4>
                <p className="text-2xl font-bold text-orange-600">{dashboardData.inventoryMetrics.lowStockItems}</p>
              </div>
              <div className="p-3 border rounded">
                <h4 className="font-medium text-sm">Pending Orders</h4>
                <p className="text-2xl font-bold text-blue-600">{dashboardData.orderMetrics.pendingOrders}</p>
              </div>
              <div className="p-3 border rounded">
                <h4 className="font-medium text-sm">System Uptime</h4>
                <p className="text-2xl font-bold text-green-600">{dashboardData.performanceMetrics.systemUptime.toFixed(1)}%</p>
              </div>
            </div>
            
            <div className="space-y-2">
              <h4 className="font-medium">Recent Activities</h4>
              <div className="space-y-1 max-h-32 overflow-y-auto">
                {dashboardData.recentActivities.slice(0, 5).map((activity) => (
                  <div key={activity.id} className="flex items-center gap-2 text-sm">
                    <Clock className="h-3 w-3 text-muted-foreground" />
                    <span>{activity.username}</span>
                    <span className="text-muted-foreground">{activity.description}</span>
                  </div>
                ))}
              </div>
            </div>
            
            <div className="space-y-2">
              <h4 className="font-medium">Active Alerts</h4>
              <div className="space-y-1 max-h-32 overflow-y-auto">
                {dashboardData.alerts.slice(0, 3).map((alert) => (
                  <div key={alert.id} className="flex items-center gap-2 text-sm">
                    <AlertTriangle className="h-3 w-3 text-orange-500" />
                    <span className={alert.severity === 'CRITICAL' ? 'text-red-600 font-medium' : ''}>
                      {alert.message}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        ) : (
          <div className="text-center py-8">
            <BarChart3 className="h-12 w-12 text-muted-foreground mx-auto mb-4" />
            <p className="text-muted-foreground">No dashboard data available</p>
          </div>
        )}
      </CardContent>
    </Card>
  )

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-3xl font-bold tracking-tight">Real-time Features</h2>
        <div className="flex items-center gap-2">
          <Badge variant={isConnected ? "default" : "destructive"}>
            {isConnected ? "Live" : "Offline"}
          </Badge>
          <Button variant="outline" size="sm" onClick={() => setShowCollaboration(!showCollaboration)}>
            {showCollaboration ? <UserMinus className="h-4 w-4" /> : <UserPlus className="h-4 w-4" />}
            Collaboration
          </Button>
          <Button variant="outline" size="sm" onClick={() => setShowPresence(!showPresence)}>
            {showPresence ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
            Presence
          </Button>
        </div>
      </div>

      <Tabs defaultValue="overview" className="space-y-4">
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="collaboration">Collaboration</TabsTrigger>
          <TabsTrigger value="dashboard">Dashboard</TabsTrigger>
          <TabsTrigger value="settings">Settings</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {renderConnectionStatus()}
            {showPresence && renderUserPresence()}
            {showCollaboration && renderActiveUsers()}
          </div>
        </TabsContent>

        <TabsContent value="collaboration" className="space-y-4">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
            {renderCollaboration()}
            {renderEditingSessions()}
          </div>
        </TabsContent>

        <TabsContent value="dashboard" className="space-y-4">
          {renderDashboard()}
        </TabsContent>

        <TabsContent value="settings" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Real-time Settings</CardTitle>
              <CardDescription>Configure real-time feature preferences</CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center justify-between">
                <span>Auto-reconnect</span>
                <Badge variant="outline">Enabled</Badge>
              </div>
              <div className="flex items-center justify-between">
                <span>Presence Updates</span>
                <Badge variant="outline">Every 30s</Badge>
              </div>
              <div className="flex items-center justify-between">
                <span>Dashboard Updates</span>
                <Badge variant="outline">Every 60s</Badge>
              </div>
              <div className="flex items-center justify-between">
                <span>Max Reconnect Attempts</span>
                <Badge variant="outline">5</Badge>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  )
}

export default RealTimeFeatures


