import React, { useState, useEffect } from 'react'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import { 
  Package, 
  CheckCircle, 
  AlertTriangle, 
  Truck, 
  MapPin,
  Clock,
  User,
  Scan,
  Search,
  Filter,
  RefreshCw,
  Eye
} from 'lucide-react'
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'

interface PickingItem {
  id: string
  productId: string
  productName: string
  productCode: string
  quantity: number
  pickedQuantity: number
  location: string
  status: 'PENDING' | 'IN_PROGRESS' | 'PICKED' | 'PACKED' | 'SHIPPED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  assignedTo?: string
  startedAt?: string
  completedAt?: string
}

interface PickingOrder {
  id: string
  orderNumber: string
  customerName: string
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  status: 'PENDING' | 'IN_PROGRESS' | 'PICKING' | 'PACKING' | 'READY_TO_SHIP' | 'SHIPPED'
  totalItems: number
  pickedItems: number
  packedItems: number
  estimatedCompletion: string
  assignedTo?: string
  startedAt?: string
  items: PickingItem[]
}

interface PickingWorkflowProps {
  pickingOrders?: PickingOrder[]
  isLoading?: boolean
  onStartPicking?: (orderId: string) => void
  onCompletePicking?: (orderId: string) => void
  onStartPacking?: (orderId: string) => void
  onCompletePacking?: (orderId: string) => void
  onShipOrder?: (orderId: string) => void
  onAssignOrder?: (orderId: string, userId: string) => void
}

const PickingWorkflow: React.FC<PickingWorkflowProps> = ({
  pickingOrders = [],
  isLoading = false,
  onStartPicking,
  onCompletePicking,
  onStartPacking,
  onCompletePacking,
  onShipOrder,
  onAssignOrder
}) => {
  const [filterStatus, setFilterStatus] = useState<string>('ALL')
  const [filterPriority, setFilterPriority] = useState<string>('ALL')
  const [searchTerm, setSearchTerm] = useState('')
  const [selectedOrder, setSelectedOrder] = useState<PickingOrder | null>(null)

  const filteredOrders = pickingOrders.filter(order => {
    const matchesStatus = filterStatus === 'ALL' || order.status === filterStatus
    const matchesPriority = filterPriority === 'ALL' || order.priority === filterPriority
    const matchesSearch = searchTerm === '' || 
      order.orderNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
      order.customerName.toLowerCase().includes(searchTerm.toLowerCase())
    
    return matchesStatus && matchesPriority && matchesSearch
  })

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'PENDING': return 'bg-gray-100 text-gray-800'
      case 'IN_PROGRESS': return 'bg-blue-100 text-blue-800'
      case 'PICKING': return 'bg-yellow-100 text-yellow-800'
      case 'PACKING': return 'bg-orange-100 text-orange-800'
      case 'READY_TO_SHIP': return 'bg-purple-100 text-purple-800'
      case 'SHIPPED': return 'bg-green-100 text-green-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  const getPriorityColor = (priority: string) => {
    switch (priority) {
      case 'LOW': return 'bg-gray-100 text-gray-800'
      case 'MEDIUM': return 'bg-blue-100 text-blue-800'
      case 'HIGH': return 'bg-orange-100 text-orange-800'
      case 'URGENT': return 'bg-red-100 text-red-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'PICKING': return <Package className="h-4 w-4" />
      case 'PACKING': return <Package className="h-4 w-4" />
      case 'READY_TO_SHIP': return <Truck className="h-4 w-4" />
      case 'SHIPPED': return <CheckCircle className="h-4 w-4" />
      default: return <Clock className="h-4 w-4" />
    }
  }

  const calculateProgress = (order: PickingOrder) => {
    const totalSteps = 3 // Picking -> Packing -> Shipping
    let completedSteps = 0
    
    if (order.status === 'PICKING' || order.status === 'PACKING' || order.status === 'READY_TO_SHIP' || order.status === 'SHIPPED') {
      completedSteps = 1
    }
    if (order.status === 'PACKING' || order.status === 'READY_TO_SHIP' || order.status === 'SHIPPED') {
      completedSteps = 2
    }
    if (order.status === 'SHIPPED') {
      completedSteps = 3
    }
    
    return (completedSteps / totalSteps) * 100
  }

  const getNextAction = (order: PickingOrder) => {
    switch (order.status) {
      case 'PENDING':
        return { action: 'Start Picking', handler: () => onStartPicking?.(order.id), variant: 'default' as const }
      case 'PICKING':
        return { action: 'Complete Picking', handler: () => onCompletePicking?.(order.id), variant: 'default' as const }
      case 'PACKING':
        return { action: 'Complete Packing', handler: () => onCompletePacking?.(order.id), variant: 'default' as const }
      case 'READY_TO_SHIP':
        return { action: 'Ship Order', handler: () => onShipOrder?.(order.id), variant: 'default' as const }
      default:
        return { action: 'View Details', handler: () => setSelectedOrder(order), variant: 'outline' as const }
    }
  }

  const getItemStatusColor = (status: string) => {
    switch (status) {
      case 'PENDING': return 'bg-gray-100 text-gray-800'
      case 'IN_PROGRESS': return 'bg-blue-100 text-blue-800'
      case 'PICKED': return 'bg-green-100 text-green-800'
      case 'PACKED': return 'bg-purple-100 text-purple-800'
      case 'SHIPPED': return 'bg-green-100 text-green-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  if (isLoading) {
    return (
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h2 className="text-2xl font-bold">Picking Workflow</h2>
          <div className="animate-spin rounded-full h-6 w-6 border-b-2 border-gray-900"></div>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {[...Array(6)].map((_, i) => (
            <Card key={i} className="animate-pulse">
              <CardContent className="p-6">
                <div className="h-4 bg-gray-200 rounded w-3/4 mb-2"></div>
                <div className="h-8 bg-gray-200 rounded w-1/2"></div>
              </CardContent>
            </Card>
          ))}
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold">Picking Workflow</h2>
          <p className="text-gray-600">Manage picking, packing, and shipping processes</p>
        </div>
        <div className="flex gap-2">
          <Button
            variant="outline"
            size="sm"
            onClick={() => window.location.reload()}
          >
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
        </div>
      </div>

      {/* Filters and Search */}
      <Card>
        <CardContent className="p-4">
          <div className="flex flex-col md:flex-row gap-4">
            <div className="flex-1">
              <Label htmlFor="search" className="sr-only">Search Orders</Label>
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-gray-400" />
                <Input
                  id="search"
                  placeholder="Search by order number or customer..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            
            <div className="flex gap-2">
              <Select value={filterStatus} onValueChange={setFilterStatus}>
                <SelectTrigger className="w-40">
                  <SelectValue placeholder="Filter by status" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">All Statuses</SelectItem>
                  <SelectItem value="PENDING">Pending</SelectItem>
                  <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                  <SelectItem value="PICKING">Picking</SelectItem>
                  <SelectItem value="PACKING">Packing</SelectItem>
                  <SelectItem value="READY_TO_SHIP">Ready to Ship</SelectItem>
                  <SelectItem value="SHIPPED">Shipped</SelectItem>
                </SelectContent>
              </Select>

              <Select value={filterPriority} onValueChange={setFilterPriority}>
                <SelectTrigger className="w-40">
                  <SelectValue placeholder="Filter by priority" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">All Priorities</SelectItem>
                  <SelectItem value="LOW">Low</SelectItem>
                  <SelectItem value="MEDIUM">Medium</SelectItem>
                  <SelectItem value="HIGH">High</SelectItem>
                  <SelectItem value="URGENT">Urgent</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Picking Orders Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {filteredOrders.map((order) => {
          const nextAction = getNextAction(order)
          const progress = calculateProgress(order)
          
          return (
            <Card key={order.id} className="hover:shadow-md transition-shadow">
              <CardHeader className="pb-3">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <CardTitle className="text-lg">{order.orderNumber}</CardTitle>
                    <p className="text-sm text-gray-600">{order.customerName}</p>
                  </div>
                  <div className="flex flex-col items-end gap-2">
                    <Badge className={getPriorityColor(order.priority)}>
                      {order.priority}
                    </Badge>
                    <Badge className={getStatusColor(order.status)}>
                      <div className="flex items-center gap-1">
                        {getStatusIcon(order.status)}
                        <span className="text-xs">
                          {order.status.replace('_', ' ')}
                        </span>
                      </div>
                    </Badge>
                  </div>
                </div>
              </CardHeader>
              
              <CardContent className="space-y-4">
                {/* Progress Bar */}
                <div className="space-y-2">
                  <div className="flex justify-between text-sm">
                    <span>Progress</span>
                    <span>{Math.round(progress)}%</span>
                  </div>
                  <Progress value={progress} className="h-2" />
                </div>

                {/* Order Summary */}
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="text-gray-600">Total Items:</span>
                    <div className="font-medium">{order.totalItems}</div>
                  </div>
                  <div>
                    <span className="text-gray-600">Picked:</span>
                    <div className="font-medium">{order.pickedItems}</div>
                  </div>
                  <div>
                    <span className="text-gray-600">Packed:</span>
                    <div className="font-medium">{order.packedItems}</div>
                  </div>
                  <div>
                    <span className="text-gray-600">Assigned:</span>
                    <div className="font-medium">{order.assignedTo || 'Unassigned'}</div>
                  </div>
                </div>

                {/* Action Button */}
                <Button
                  variant={nextAction.variant}
                  className="w-full"
                  onClick={nextAction.handler}
                >
                  {nextAction.action}
                </Button>

                {/* View Details Button */}
                <Button
                  variant="outline"
                  size="sm"
                  className="w-full"
                  onClick={() => setSelectedOrder(order)}
                >
                  <Eye className="h-4 w-4 mr-2" />
                  View Details
                </Button>
              </CardContent>
            </Card>
          )
        })}
      </div>

      {/* Empty State */}
      {filteredOrders.length === 0 && (
        <Card>
          <CardContent className="text-center py-12">
            <Package className="h-12 w-12 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-500">No picking orders found</p>
            {searchTerm || filterStatus !== 'ALL' || filterPriority !== 'ALL' ? (
              <p className="text-sm text-gray-400 mt-2">Try adjusting your filters</p>
            ) : (
              <p className="text-sm text-gray-400 mt-2">All orders have been processed</p>
            )}
          </CardContent>
        </Card>
      )}

      {/* Order Details Modal */}
      {selectedOrder && (
        <Card className="fixed inset-4 z-50 overflow-y-auto bg-white">
          <CardHeader className="border-b">
            <div className="flex items-center justify-between">
              <CardTitle>Order Details - {selectedOrder.orderNumber}</CardTitle>
              <Button
                variant="outline"
                size="sm"
                onClick={() => setSelectedOrder(null)}
              >
                Close
              </Button>
            </div>
          </CardHeader>
          
          <CardContent className="p-6 space-y-6">
            {/* Order Header Info */}
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <Label className="text-sm text-gray-600">Customer</Label>
                <p className="font-medium">{selectedOrder.customerName}</p>
              </div>
              <div>
                <Label className="text-sm text-gray-600">Status</Label>
                <Badge className={getStatusColor(selectedOrder.status)}>
                  {selectedOrder.status.replace('_', ' ')}
                </Badge>
              </div>
              <div>
                <Label className="text-sm text-gray-600">Priority</Label>
                <Badge className={getPriorityColor(selectedOrder.priority)}>
                  {selectedOrder.priority}
                </Badge>
              </div>
            </div>

            {/* Progress Summary */}
            <div className="space-y-2">
              <Label className="text-sm text-gray-600">Overall Progress</Label>
              <div className="flex justify-between text-sm">
                <span>Picking: {selectedOrder.pickedItems}/{selectedOrder.totalItems}</span>
                <span>Packing: {selectedOrder.packedItems}/{selectedOrder.totalItems}</span>
                <span>Shipping: {selectedOrder.status === 'SHIPPED' ? 'Complete' : 'Pending'}</span>
              </div>
              <Progress value={calculateProgress(selectedOrder)} className="h-3" />
            </div>

            {/* Order Items */}
            <div className="space-y-4">
              <Label className="text-sm text-gray-600">Order Items</Label>
              <div className="space-y-2">
                {selectedOrder.items.map((item) => (
                  <div key={item.id} className="flex items-center justify-between p-3 border rounded-lg">
                    <div className="flex-1">
                      <div className="font-medium">{item.productName}</div>
                      <div className="text-sm text-gray-600">
                        {item.productCode} • Location: {item.location}
                      </div>
                    </div>
                    <div className="flex items-center gap-4">
                      <div className="text-right">
                        <div className="text-sm text-gray-600">
                          {item.pickedQuantity}/{item.quantity}
                        </div>
                        <Badge className={getItemStatusColor(item.status)}>
                          {item.status.replace('_', ' ')}
                        </Badge>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Actions */}
            <div className="flex justify-end gap-3 pt-4 border-t">
              {getNextAction(selectedOrder).action !== 'View Details' && (
                <Button
                  variant="default"
                  onClick={getNextAction(selectedOrder).handler}
                >
                  {getNextAction(selectedOrder).action}
                </Button>
              )}
              <Button
                variant="outline"
                onClick={() => setSelectedOrder(null)}
              >
                Close
              </Button>
            </div>
          </CardContent>
        </Card>
      )}
    </div>
  )
}

export default PickingWorkflow
