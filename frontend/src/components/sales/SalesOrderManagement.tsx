import React, { useState } from 'react'
import { Plus, Search, ShoppingCart, Package, Truck, CheckCircle, Clock, AlertTriangle } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { Progress } from '@/components/ui/progress'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { salesApi, SalesOrder, CreateSalesOrderRequest, UpdateSalesOrderRequest } from '@/services/salesApi'
import { warehouseApi } from '@/services/warehouseApi'
import { customerApi } from '@/services/customerApi'
import { productApi } from '@/services/productApi'
import { useToast } from '@/hooks/use-toast'
import SalesOrderForm from './SalesOrderForm'
import PickingWorkflow from './PickingWorkflow'

// Interfaces are now imported from salesApi

interface SalesOrderManagementProps {
  isNew?: boolean
}

const SalesOrderManagement: React.FC<SalesOrderManagementProps> = ({ isNew = false }) => {
  const queryClient = useQueryClient()
  const { toast } = useToast()
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter] = useState('all')
  const [customerFilter] = useState('all')
  const [isFormOpen, setIsFormOpen] = useState(isNew)
  const [editingSO, setEditingSO] = useState<SalesOrder | null>(null)
  const [selectedSO, setSelectedSO] = useState<SalesOrder | null>(null)
  const [isPickingOpen, setIsPickingOpen] = useState(false)

  // Fetch sales orders from API
  const {
    data: salesOrders = [],
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['sales-orders'],
    queryFn: () => {
      // Debug: Log authentication details
      const token = localStorage.getItem('accessToken')
      const tenantId = localStorage.getItem('tenantId')
      console.log('Sales API Debug:', {
        hasToken: !!token,
        tokenLength: token?.length,
        tenantId,
        tokenPreview: token?.substring(0, 20) + '...'
      })
      return salesApi.getSalesOrders()
    },
    staleTime: 2 * 60 * 1000,
    gcTime: 5 * 60 * 1000,
  })

  // Fetch warehouses for dropdown
  const {
    data: warehouses = [],
    isLoading: warehousesLoading,
    error: warehousesError
  } = useQuery({
    queryKey: ['warehouses', 'active'],
    queryFn: () => {
      console.log('Fetching warehouses...')
      return warehouseApi.getActiveWarehouses()
    },
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Debug warehouses
  console.log('Warehouses Debug:', {
    warehouses: warehouses.length,
    warehousesLoading,
    warehousesError,
    warehousesData: warehouses
  })

  // Fetch customers for dropdown
  const {
    data: customers = [],
    isLoading: customersLoading,
    error: customersError
  } = useQuery({
    queryKey: ['customers', 'active'],
    queryFn: () => {
      console.log('Fetching customers...')
      return customerApi.getActiveCustomers()
    },
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Fetch products for dropdown
  const {
    data: products = [],
    isLoading: productsLoading,
    error: productsError
  } = useQuery({
    queryKey: ['products', 'active'],
    queryFn: () => {
      console.log('Fetching products...')
      return productApi.getActiveProducts()
    },
    staleTime: 5 * 60 * 1000, // 5 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  })

  // Debug all data
  console.log('All Data Debug:', {
    customers: customers.length,
    customersLoading,
    customersError,
    products: products.length,
    productsLoading,
    productsError
  })

  // Filter sales orders based on search and filters
  const filteredSalesOrders = React.useMemo(() => {
    let filtered = salesOrders

    if (searchTerm) {
      filtered = filtered.filter(so =>
        so.orderNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        so.customerName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        so.salespersonName.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (statusFilter && statusFilter !== 'all') {
      filtered = filtered.filter(so => so.status === statusFilter)
    }

    if (customerFilter && customerFilter !== 'all') {
      filtered = filtered.filter(so => so.customerName === customerFilter)
    }

    return filtered
  }, [salesOrders, searchTerm, statusFilter, customerFilter])

  // Mutations for CRUD operations
  const createSalesOrderMutation = useMutation({
    mutationFn: (request: CreateSalesOrderRequest) => salesApi.createSalesOrder(request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
      toast({ title: 'Success', description: 'Sales order created successfully' })
      setIsFormOpen(false)
    },
    onError: (error: any) => {
      toast({
        title: 'Error',
        description: error.response?.data?.message || 'Failed to create sales order',
        variant: 'destructive',
      })
    },
  })

  const updateSalesOrderMutation = useMutation({
    mutationFn: ({ id, request }: { id: string; request: UpdateSalesOrderRequest }) =>
      salesApi.updateSalesOrder(id, request),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
      toast({ title: 'Success', description: 'Sales order updated successfully' })
      setIsFormOpen(false)
      setEditingSO(null)
    },
    onError: (error: any) => {
      toast({
        title: 'Error',
        description: error.response?.data?.message || 'Failed to update sales order',
        variant: 'destructive',
      })
    },
  })

  const deleteSalesOrderMutation = useMutation({
    mutationFn: (id: string) => salesApi.deleteSalesOrder(id),
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
      toast({ title: 'Success', description: 'Sales order deleted successfully' })
      if (selectedSO?.id === id) {
        setSelectedSO(null)
      }
    },
    onError: (error: any) => {
      toast({
        title: 'Error',
        description: error.response?.data?.message || 'Failed to delete sales order',
        variant: 'destructive',
      })
    },
  })

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: string }) =>
      salesApi.updateSalesOrderStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
      toast({ title: 'Success', description: 'Status updated successfully' })
    },
    onError: (error: any) => {
      toast({
        title: 'Error',
        description: error.response?.data?.message || 'Failed to update status',
        variant: 'destructive',
      })
    },
  })

  const handleAddSO = () => {
    setEditingSO(null)
    setIsFormOpen(true)
  }

  const handleEditSO = (so: SalesOrder) => {
    setEditingSO(so)
    setIsFormOpen(true)
  }

  const handleDeleteSO = (soId: string) => {
    deleteSalesOrderMutation.mutate(soId)
  }

  const handleFormSubmit = (soData: any) => {
    if (editingSO) {
      // Update existing SO
      const updateRequest: UpdateSalesOrderRequest = {
        expectedShipDate: soData.requestedDeliveryDate,
        notes: soData.notes,
        lines: soData.items?.map((item: any) => ({
          productId: item.productId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          notes: item.notes
        })) || []
      }
      updateSalesOrderMutation.mutate({ id: editingSO.id, request: updateRequest })
    } else {
      // Create new SO
      const createRequest: CreateSalesOrderRequest = {
        soNumber: soData.orderNumber || `SO-${new Date().getFullYear()}-${String(Date.now()).slice(-3)}`,
        customerId: soData.customerId,
        warehouseId: soData.warehouseId,
        orderDate: soData.orderDate,
        expectedShipDate: soData.requestedDeliveryDate,
        notes: soData.notes,
        lines: soData.items?.map((item: any) => ({
          productId: item.productId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          notes: item.notes
        })) || []
      }
      createSalesOrderMutation.mutate(createRequest)
    }
  }

  const handleStartPicking = (soId: string) => {
    updateStatusMutation.mutate({ id: soId, status: 'APPROVED' })
  }

  const handleCompletePicking = (soId: string) => {
    updateStatusMutation.mutate({ id: soId, status: 'PARTIALLY_SHIPPED' })
  }

  const handleShipOrder = (soId: string) => {
    const salesOrder = salesOrders.find(so => so.id === soId)
    if (salesOrder) {
      const shipRequest = {
        lines: salesOrder.items.map(item => ({
          lineId: item.id,
          quantityShipped: item.quantity,
          notes: `Shipped on ${new Date().toISOString().split('T')[0]}`
        }))
      }
      salesApi.shipSalesOrder(soId, shipRequest).then(() => {
        queryClient.invalidateQueries({ queryKey: ['sales-orders'] })
        toast({ title: 'Success', description: 'Order shipped successfully' })
      }).catch((error: any) => {
        toast({
          title: 'Error',
          description: error.response?.data?.message || 'Failed to ship order',
          variant: 'destructive',
        })
      })
    }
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


  const confirmedCount = salesOrders.filter(so => so.status === 'CONFIRMED').length
  const pickingCount = salesOrders.filter(so => so.status === 'PICKING').length
  const totalValue = salesOrders.reduce((sum, so) => sum + so.totalAmount, 0)

  // Show loading state
  if (isLoading) {
    return (
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold tracking-tight">Sales Order Management</h1>
            <p className="text-muted-foreground">Loading sales orders...</p>
          </div>
        </div>
        <div className="flex items-center justify-center h-64">
          <div className="text-center">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary mx-auto mb-4"></div>
            <p className="text-muted-foreground">Loading sales orders...</p>
          </div>
        </div>
      </div>
    )
  }

  // Show error state
  if (error) {
    const errorMessage = (error as any)?.response?.data?.message || (error as any)?.message || 'Failed to load sales orders'
    const statusCode = (error as any)?.response?.status
    
    return (
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold tracking-tight">Sales Order Management</h1>
            <p className="text-muted-foreground">Error loading sales orders</p>
          </div>
        </div>
        <div className="flex items-center justify-center h-64">
          <div className="text-center">
            <AlertTriangle className="h-12 w-12 text-destructive mx-auto mb-4" />
            <p className="text-destructive mb-2">Failed to load sales orders</p>
            <p className="text-sm text-muted-foreground mb-4">
              {statusCode === 401 ? 'Authentication failed. Please log in again.' : errorMessage}
            </p>
            {statusCode === 401 ? (
              <Button onClick={() => window.location.href = '/login'}>Go to Login</Button>
            ) : (
              <Button onClick={() => refetch()}>Retry</Button>
            )}
          </div>
        </div>
      </div>
    )
  }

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
                            disabled={updateSalesOrderMutation.isPending}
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
                            disabled={deleteSalesOrderMutation.isPending}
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
                                disabled={updateStatusMutation.isPending}
                              >
                                Start Picking
                              </Button>
                            )}
                            {so.status === 'PICKING' && (
                              <Button
                                size="sm"
                                onClick={() => handleCompletePicking(so.id)}
                                disabled={updateStatusMutation.isPending}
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
                            disabled={updateStatusMutation.isPending}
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
            salesOrder={editingSO ? {
              orderNumber: editingSO.orderNumber,
              customerId: editingSO.customerId,
              customerName: editingSO.customerName,
              orderDate: new Date(editingSO.orderDate),
              requestedDeliveryDate: editingSO.requestedDeliveryDate ? new Date(editingSO.requestedDeliveryDate) : undefined,
              warehouseId: editingSO.warehouseName, // This might need adjustment
              warehouseName: editingSO.warehouseName,
              currency: editingSO.currency,
              status: editingSO.status as any,
              priority: 'MEDIUM' as any,
              orderLines: editingSO.items?.map(item => ({
                productId: item.id,
                productName: item.productName,
                productCode: item.productCode,
                quantity: item.quantity,
                unitPrice: item.unitPrice,
                discountPercent: 0,
                lineTotal: item.lineTotal
              })) || [],
              shippingAddress: editingSO.shippingAddress,
              notes: editingSO.notes,
              internalNotes: '',
              subtotal: editingSO.totalAmount,
              totalDiscount: 0,
              taxAmount: 0,
              shippingAmount: 0,
              totalAmount: editingSO.totalAmount
            } : undefined}
            warehouses={warehouses}
            customers={customers}
            products={products}
            isLoading={warehousesLoading || customersLoading || productsLoading}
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
