import React, { useState, useEffect } from 'react'
import { Plus, Search, ShoppingCart, Package, Truck, CheckCircle, Clock, AlertTriangle, User } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { Progress } from '@/components/ui/progress'
import SalesOrderForm from './SalesOrderForm'
import PickingWorkflow from './PickingWorkflow'

interface SalesOrder {
  id: string
  orderNumber: string
  customerName: string
  customerId: string
  orderDate: string
  requestedDeliveryDate: string
  status: 'DRAFT' | 'CONFIRMED' | 'PROCESSING' | 'PICKING' | 'PACKED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  totalAmount: number
  currency: string
  warehouseName: string
  salespersonName: string
  items: SalesOrderItem[]
  shippingAddress: {
    addressLine1: string
    city: string
    state: string
    postalCode: string
    country: string
  }
  notes: string
  lastUpdated: string
}

interface SalesOrderItem {
  id: string
  productName: string
  productCode: string
  quantity: number
  pickedQuantity: number
  packedQuantity: number
  shippedQuantity: number
  unitPrice: number
  lineTotal: number
  status: 'PENDING' | 'PICKING' | 'PICKED' | 'PACKED' | 'SHIPPED'
}

const SalesOrderManagement: React.FC = () => {
  const [salesOrders, setSalesOrders] = useState<SalesOrder[]>([])
  const [filteredSalesOrders, setFilteredSalesOrders] = useState<SalesOrder[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [customerFilter, setCustomerFilter] = useState('')
  const [isFormOpen, setIsFormOpen] = useState(false)
  const [editingSO, setEditingSO] = useState<SalesOrder | null>(null)
  const [selectedSO, setSelectedSO] = useState<SalesOrder | null>(null)
  const [isPickingOpen, setIsPickingOpen] = useState(false)

  // Mock data - replace with actual API calls
  useEffect(() => {
    const mockSalesOrders: SalesOrder[] = [
      {
        id: '1',
        orderNumber: 'SO-2024-001',
        customerName: 'ABC Corporation',
        customerId: 'CUST-001',
        orderDate: '2024-01-15',
        requestedDeliveryDate: '2024-01-22',
        status: 'PICKING',
        priority: 'HIGH',
        totalAmount: 2599.98,
        currency: 'USD',
        warehouseName: 'Main Distribution Center',
        salespersonName: 'Sarah Johnson',
        items: [
          {
            id: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            quantity: 2,
            pickedQuantity: 1,
            packedQuantity: 0,
            shippedQuantity: 0,
            unitPrice: 1299.99,
            lineTotal: 2599.98,
            status: 'PICKING'
          }
        ],
        shippingAddress: {
          addressLine1: '123 Business Ave',
          city: 'New York',
          state: 'NY',
          postalCode: '10001',
          country: 'USA'
        },
        notes: 'High priority customer order',
        lastUpdated: '2024-01-15'
      },
      {
        id: '2',
        orderNumber: 'SO-2024-002',
        customerName: 'XYZ Company',
        customerId: 'CUST-002',
        orderDate: '2024-01-14',
        requestedDeliveryDate: '2024-01-28',
        status: 'CONFIRMED',
        priority: 'MEDIUM',
        totalAmount: 399.95,
        currency: 'USD',
        warehouseName: 'Main Distribution Center',
        salespersonName: 'Mike Wilson',
        items: [
          {
            id: '2',
            productName: 'Wireless Mouse Logitech MX Master',
            productCode: 'ACC-LOG-MXMASTER-001',
            quantity: 5,
            pickedQuantity: 0,
            packedQuantity: 0,
            shippedQuantity: 0,
            unitPrice: 79.99,
            lineTotal: 399.95,
            status: 'PENDING'
          }
        ],
        shippingAddress: {
          addressLine1: '456 Corporate Blvd',
          city: 'Chicago',
          state: 'IL',
          postalCode: '60601',
          country: 'USA'
        },
        notes: 'Standard order',
        lastUpdated: '2024-01-14'
      }
    ]
    setSalesOrders(mockSalesOrders)
    setFilteredSalesOrders(mockSalesOrders)
  }, [])

  // Filter sales orders based on search and filters
  useEffect(() => {
    let filtered = salesOrders

    if (searchTerm) {
      filtered = filtered.filter(so =>
        so.orderNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        so.customerName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        so.salespersonName.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (statusFilter) {
      filtered = filtered.filter(so => so.status === statusFilter)
    }

    if (customerFilter) {
      filtered = filtered.filter(so => so.customerName === customerFilter)
    }

    setFilteredSalesOrders(filtered)
  }, [salesOrders, searchTerm, statusFilter, customerFilter])

  const handleAddSO = () => {
    setEditingSO(null)
    setIsFormOpen(true)
  }

  const handleEditSO = (so: SalesOrder) => {
    setEditingSO(so)
    setIsFormOpen(true)
  }

  const handleDeleteSO = (soId: string) => {
    setSalesOrders(salesOrders.filter(so => so.id !== soId))
    if (selectedSO?.id === soId) {
      setSelectedSO(null)
    }
  }

  const handleFormSubmit = (soData: any) => {
    if (editingSO) {
      // Update existing SO
      setSalesOrders(salesOrders.map(so => so.id === editingSO.id ? { ...so, ...soData } : so))
    } else {
      // Add new SO
      const newSO: SalesOrder = {
        ...soData,
        id: Date.now().toString(),
        orderNumber: `SO-${new Date().getFullYear()}-${String(salesOrders.length + 1).padStart(3, '0')}`,
        status: 'DRAFT',
        lastUpdated: new Date().toISOString().split('T')[0]
      }
      setSalesOrders([...salesOrders, newSO])
    }
    setIsFormOpen(false)
    setEditingSO(null)
  }

  const handleStartPicking = (soId: string) => {
    setSalesOrders(salesOrders.map(so => {
      if (so.id === soId) {
        return {
          ...so,
          status: 'PICKING',
          lastUpdated: new Date().toISOString().split('T')[0]
        }
      }
      return so
    }))
  }

  const handleCompletePicking = (soId: string) => {
    setSalesOrders(salesOrders.map(so => {
      if (so.id === soId) {
        const updatedItems = so.items.map(item => ({
          ...item,
          pickedQuantity: item.quantity,
          status: 'PICKED' as const
        }))

        return {
          ...so,
          status: 'PACKED',
          items: updatedItems,
          lastUpdated: new Date().toISOString().split('T')[0]
        }
      }
      return so
    }))
  }

  const handleShipOrder = (soId: string) => {
    setSalesOrders(salesOrders.map(so => {
      if (so.id === soId) {
        const updatedItems = so.items.map(item => ({
          ...item,
          shippedQuantity: item.quantity,
          status: 'SHIPPED' as const
        }))

        return {
          ...so,
          status: 'SHIPPED',
          items: updatedItems,
          lastUpdated: new Date().toISOString().split('T')[0]
        }
      }
      return so
    }))
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'DRAFT':
        return 'bg-gray-100 text-gray-800'
      case 'CONFIRMED':
        return 'bg-blue-100 text-blue-800'
      case 'PROCESSING':
        return 'bg-yellow-100 text-yellow-800'
      case 'PICKING':
        return 'bg-orange-100 text-orange-800'
      case 'PACKED':
        return 'bg-purple-100 text-purple-800'
      case 'SHIPPED':
        return 'bg-indigo-100 text-indigo-800'
      case 'DELIVERED':
        return 'bg-green-100 text-green-800'
      case 'CANCELLED':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getPriorityColor = (priority: string) => {
    switch (priority) {
      case 'LOW':
        return 'bg-gray-100 text-gray-800'
      case 'MEDIUM':
        return 'bg-blue-100 text-blue-800'
      case 'HIGH':
        return 'bg-orange-100 text-orange-800'
      case 'URGENT':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getProgressPercentage = (so: SalesOrder) => {
    if (so.items.length === 0) return 0
    const totalItems = so.items.reduce((sum, item) => sum + item.quantity, 0)
    const pickedItems = so.items.reduce((sum, item) => sum + item.pickedQuantity, 0)
    return (pickedItems / totalItems) * 100
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'DRAFT':
        return <Clock className="h-4 w-4 text-gray-600" />
      case 'CONFIRMED':
        return <CheckCircle className="h-4 w-4 text-blue-600" />
      case 'PROCESSING':
        return <Clock className="h-4 w-4 text-yellow-600" />
      case 'PICKING':
        return <Package className="h-4 w-4 text-orange-600" />
      case 'PACKED':
        return <Package className="h-4 w-4 text-purple-600" />
      case 'SHIPPED':
        return <Truck className="h-4 w-4 text-indigo-600" />
      case 'DELIVERED':
        return <CheckCircle className="h-4 w-4 text-green-600" />
      case 'CANCELLED':
        return <AlertTriangle className="h-4 w-4 text-red-600" />
      default:
        return <Clock className="h-4 w-4 text-gray-600" />
    }
  }

  const statuses = ['DRAFT', 'CONFIRMED', 'PROCESSING', 'PICKING', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED']
  const customers = [...new Set(salesOrders.map(so => so.customerName))]

  const confirmedCount = salesOrders.filter(so => so.status === 'CONFIRMED').length
  const pickingCount = salesOrders.filter(so => so.status === 'PICKING').length
  const totalValue = salesOrders.reduce((sum, so) => sum + so.totalAmount, 0)

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Sales Order Management</h1>
          <p className="text-muted-foreground">
            Manage sales orders, picking, and fulfillment workflows
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => setIsPickingOpen(true)}>
            <Package className="h-4 w-4 mr-2" />
            Picking Workflow
          </Button>
          <Button onClick={handleAddSO}>
            <Plus className="h-4 w-4 mr-2" />
            Create Order
          </Button>
        </div>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Orders</CardTitle>
            <ShoppingCart className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{salesOrders.length}</div>
            <p className="text-xs text-muted-foreground">
              All time
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Confirmed</CardTitle>
            <CheckCircle className="h-4 w-4 text-blue-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-blue-600">{confirmedCount}</div>
            <p className="text-xs text-muted-foreground">
              Ready to process
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">In Picking</CardTitle>
            <Package className="h-4 w-4 text-orange-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-orange-600">{pickingCount}</div>
            <p className="text-xs text-muted-foreground">
              Currently picking
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Value</CardTitle>
            <ShoppingCart className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">${totalValue.toLocaleString()}</div>
            <p className="text-xs text-muted-foreground">
              All orders
            </p>
          </CardContent>
        </Card>
      </div>

      {/* Filters and Search */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4 items-center">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
                <Input
                  placeholder="Search orders by number, customer, or salesperson..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <Select value={statusFilter} onValueChange={setStatusFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Statuses" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="">All Statuses</SelectItem>
                {statuses.map(status => (
                  <SelectItem key={status} value={status}>{status.replace('_', ' ')}</SelectItem>
                ))}
              </SelectContent>
            </Select>
            <Select value={customerFilter} onValueChange={setCustomerFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Customers" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="">All Customers</SelectItem>
                {customers.map(customer => (
                  <SelectItem key={customer} value={customer}>{customer}</SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Main Content */}
      <Tabs defaultValue="overview" className="space-y-4">
        <TabsList>
          <TabsTrigger value="overview">Order Overview</TabsTrigger>
          <TabsTrigger value="picking">Picking Queue</TabsTrigger>
          <TabsTrigger value="fulfillment">Fulfillment</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Sales Orders</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Order Number</TableHead>
                    <TableHead>Customer</TableHead>
                    <TableHead>Order Date</TableHead>
                    <TableHead>Requested Delivery</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Priority</TableHead>
                    <TableHead>Total Amount</TableHead>
                    <TableHead>Progress</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredSalesOrders.map(so => (
                    <TableRow key={so.id} className="cursor-pointer hover:bg-muted/50"
                             onClick={() => setSelectedSO(so)}>
                      <TableCell className="font-medium">{so.orderNumber}</TableCell>
                      <TableCell>{so.customerName}</TableCell>
                      <TableCell>{so.orderDate}</TableCell>
                      <TableCell>{so.requestedDeliveryDate}</TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          {getStatusIcon(so.status)}
                          <Badge className={getStatusColor(so.status)}>
                            {so.status.replace('_', ' ')}
                          </Badge>
                        </div>
                      </TableCell>
                      <TableCell>
                        <Badge className={getPriorityColor(so.priority)}>
                          {so.priority}
                        </Badge>
                      </TableCell>
                      <TableCell className="font-medium">
                        ${so.totalAmount.toLocaleString()}
                      </TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          <Progress value={getProgressPercentage(so)} className="w-16" />
                          <span className="text-sm">{getProgressPercentage(so).toFixed(0)}%</span>
                        </div>
                      </TableCell>
                      <TableCell>
                        <div className="flex gap-2">
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation()
                              handleEditSO(so)
                            }}
                          >
                            Edit
                          </Button>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation()
                              handleDeleteSO(so.id)
                            }}
                          >
                            Delete
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="picking" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Picking Queue</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Order Number</TableHead>
                    <TableHead>Customer</TableHead>
                    <TableHead>Priority</TableHead>
                    <TableHead>Items</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {salesOrders
                    .filter(so => so.status === 'CONFIRMED' || so.status === 'PICKING')
                    .map(so => (
                      <TableRow key={so.id}>
                        <TableCell className="font-medium">{so.orderNumber}</TableCell>
                        <TableCell>{so.customerName}</TableCell>
                        <TableCell>
                          <Badge className={getPriorityColor(so.priority)}>
                            {so.priority}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          {so.items.length} item{so.items.length !== 1 ? 's' : ''}
                        </TableCell>
                        <TableCell>
                          <Badge className={getStatusColor(so.status)}>
                            {so.status.replace('_', ' ')}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <div className="flex gap-2">
                            {so.status === 'CONFIRMED' && (
                              <Button
                                size="sm"
                                onClick={() => handleStartPicking(so.id)}
                              >
                                Start Picking
                              </Button>
                            )}
                            {so.status === 'PICKING' && (
                              <Button
                                size="sm"
                                onClick={() => handleCompletePicking(so.id)}
                              >
                                Complete Picking
                              </Button>
                            )}
                          </div>
                        </TableCell>
                      </TableRow>
                    ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="fulfillment" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Ready to Ship</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Order Number</TableHead>
                    <TableHead>Customer</TableHead>
                    <TableHead>Items</TableHead>
                    <TableHead>Picking Progress</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {salesOrders
                    .filter(so => so.status === 'PACKED')
                    .map(so => (
                      <TableRow key={so.id}>
                        <TableCell className="font-medium">{so.orderNumber}</TableCell>
                        <TableCell>{so.customerName}</TableCell>
                        <TableCell>
                          {so.items.length} item{so.items.length !== 1 ? 's' : ''}
                        </TableCell>
                        <TableCell>
                          <div className="flex items-center gap-2">
                            <Progress value={getProgressPercentage(so)} className="w-16" />
                            <span className="text-sm">{getProgressPercentage(so).toFixed(0)}%</span>
                          </div>
                        </TableCell>
                        <TableCell>
                          <Badge className={getStatusColor(so.status)}>
                            {so.status.replace('_', ' ')}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <Button
                            size="sm"
                            onClick={() => handleShipOrder(so.id)}
                          >
                            Ship Order
                          </Button>
                        </TableCell>
                      </TableRow>
                    ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Sales Order Form Dialog */}
      <Dialog open={isFormOpen} onOpenChange={setIsFormOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>
              {editingSO ? 'Edit Sales Order' : 'Create New Sales Order'}
            </DialogTitle>
          </DialogHeader>
          <SalesOrderForm
            onSubmit={handleFormSubmit}
            onCancel={() => setIsFormOpen(false)}
          />
        </DialogContent>
      </Dialog>

      {/* Picking Workflow Dialog */}
      <Dialog open={isPickingOpen} onOpenChange={setIsPickingOpen}>
        <DialogContent className="max-w-6xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Picking Workflow</DialogTitle>
          </DialogHeader>
          <PickingWorkflow />
        </DialogContent>
      </Dialog>

      {/* SO Details Dialog */}
      {selectedSO && (
        <Dialog open={!!selectedSO} onOpenChange={() => setSelectedSO(null)}>
          <DialogContent className="max-w-4xl">
            <DialogHeader>
              <DialogTitle>Sales Order Details - {selectedSO.orderNumber}</DialogTitle>
            </DialogHeader>
            <div className="space-y-6">
              {/* SO Header */}
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <h4 className="font-medium mb-2">Order Information</h4>
                  <div className="space-y-1 text-sm">
                    <p><span className="font-medium">Customer:</span> {selectedSO.customerName}</p>
                    <p><span className="font-medium">Order Date:</span> {selectedSO.orderDate}</p>
                    <p><span className="font-medium">Requested Delivery:</span> {selectedSO.requestedDeliveryDate}</p>
                    <p><span className="font-medium">Salesperson:</span> {selectedSO.salespersonName}</p>
                  </div>
                </div>
                <div>
                  <h4 className="font-medium mb-2">Status & Priority</h4>
                  <div className="space-y-1 text-sm">
                    <p><span className="font-medium">Status:</span> 
                      <Badge className={`ml-2 ${getStatusColor(selectedSO.status)}`}>
                        {selectedSO.status.replace('_', ' ')}
                      </Badge>
                    </p>
                    <p><span className="font-medium">Priority:</span> 
                      <Badge className={`ml-2 ${getPriorityColor(selectedSO.priority)}`}>
                        {selectedSO.priority}
                      </Badge>
                    </p>
                    <p><span className="font-medium">Warehouse:</span> {selectedSO.warehouseName}</p>
                  </div>
                </div>
              </div>

              {/* SO Items */}
              <div>
                <h4 className="font-medium mb-2">Order Items</h4>
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Product</TableHead>
                      <TableHead>Quantity</TableHead>
                      <TableHead>Picked</TableHead>
                      <TableHead>Packed</TableHead>
                      <TableHead>Shipped</TableHead>
                      <TableHead>Unit Price</TableHead>
                      <TableHead>Line Total</TableHead>
                      <TableHead>Status</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {selectedSO.items.map(item => (
                      <TableRow key={item.id}>
                        <TableCell>
                          <div>
                            <div className="font-medium">{item.productName}</div>
                            <div className="text-sm text-muted-foreground">{item.productCode}</div>
                          </div>
                        </TableCell>
                        <TableCell>{item.quantity}</TableCell>
                        <TableCell>{item.pickedQuantity}</TableCell>
                        <TableCell>{item.packedQuantity}</TableCell>
                        <TableCell>{item.shippedQuantity}</TableCell>
                        <TableCell>${item.unitPrice.toFixed(2)}</TableCell>
                        <TableCell>${item.lineTotal.toFixed(2)}</TableCell>
                        <TableCell>
                          <Badge className={getStatusColor(item.status)}>
                            {item.status.replace('_', ' ')}
                          </Badge>
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </div>

              {/* Shipping Address */}
              <div>
                <h4 className="font-medium mb-2">Shipping Address</h4>
                <div className="text-sm text-muted-foreground">
                  <p>{selectedSO.shippingAddress.addressLine1}</p>
                  <p>{selectedSO.shippingAddress.city}, {selectedSO.shippingAddress.state} {selectedSO.shippingAddress.postalCode}</p>
                  <p>{selectedSO.shippingAddress.country}</p>
                </div>
              </div>

              {/* SO Summary */}
              <div className="flex justify-between items-center pt-4 border-t">
                <div>
                  <p className="text-sm text-muted-foreground">Notes: {selectedSO.notes}</p>
                </div>
                <div className="text-right">
                  <p className="text-lg font-bold">Total: ${selectedSO.totalAmount.toLocaleString()}</p>
                  <p className="text-sm text-muted-foreground">{selectedSO.currency}</p>
                </div>
              </div>
            </div>
          </DialogContent>
        </Dialog>
      )}
    </div>
  )
}

export default SalesOrderManagement
