import React, { useState, useEffect } from 'react'
import { Plus, Search, FileText, CheckCircle, Clock, AlertTriangle, Truck, Download } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { Progress } from '@/components/ui/progress'
import PurchaseOrderForm from './PurchaseOrderForm'

interface PurchaseOrder {
  id: string
  poNumber: string
  supplierName: string
  supplierId: string
  orderDate: string
  expectedDeliveryDate: string
  status: 'DRAFT' | 'PENDING_APPROVAL' | 'APPROVED' | 'ORDERED' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED' | 'CANCELLED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  totalAmount: number
  currency: string
  warehouseName: string
  buyerName: string
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED'
  approvedBy?: string
  approvedAt?: string
  items: PurchaseOrderItem[]
  notes: string
  lastUpdated: string
}

interface PurchaseOrderItem {
  id: string
  productName: string
  productCode: string
  quantity: number
  receivedQuantity: number
  unitPrice: number
  lineTotal: number
  expectedDeliveryDate: string
  status: 'PENDING' | 'PARTIALLY_RECEIVED' | 'FULLY_RECEIVED'
}

interface PurchaseOrderManagementProps {
  isNew?: boolean
}

const PurchaseOrderManagement: React.FC<PurchaseOrderManagementProps> = ({ isNew = false }) => {
  const [purchaseOrders, setPurchaseOrders] = useState<PurchaseOrder[]>([])
  const [filteredPurchaseOrders, setFilteredPurchaseOrders] = useState<PurchaseOrder[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('all')
  const [supplierFilter, setSupplierFilter] = useState('all')
  const [isFormOpen, setIsFormOpen] = useState(isNew)
  const [editingPO, setEditingPO] = useState<PurchaseOrder | null>(null)
  const [selectedPO, setSelectedPO] = useState<PurchaseOrder | null>(null)
  
    // Mock data for form
  const formProducts = [
    { 
      id: '1', 
      name: 'Laptop Dell XPS 13', 
      sku: 'LAP-DELL-XPS13-001',
      description: '13.4" FHD+ Touch Laptop',
      unitOfMeasure: 'EA',
      unitPrice: 1299.99
    },
    { 
      id: '2', 
      name: 'Wireless Mouse Logitech MX Master', 
      sku: 'ACC-LOG-MXMASTER-001',
      description: '3S Wireless Mouse, 8K DPI',
      unitOfMeasure: 'EA',
      unitPrice: 79.99
    },
    { 
      id: '3', 
      name: 'Mechanical Keyboard', 
      sku: 'ACC-KEY-MECH-001',
      description: 'Mechanical Gaming Keyboard',
      unitOfMeasure: 'EA',
      unitPrice: 89.99
    },
    { 
      id: '4', 
      name: '4K Monitor 27\"', 
      sku: 'MON-4K-27-001',
      description: '27" 4K UHD IPS Monitor',
      unitOfMeasure: 'EA',
      unitPrice: 349.99
    },
  ]

  const formSuppliers = [
    { 
      id: '1', 
      name: 'Dell Inc.', 
      code: 'SUP-001',
      email: 'purchase@dell.com',
      phone: '1-800-123-4567',
      address: '1 Dell Way, Round Rock, TX 78664',
      contactPerson: 'John Smith',
      paymentTerms: 'Net 30',
      taxId: '74-1219578'
    },
    { 
      id: '2', 
      name: 'Logitech', 
      code: 'SUP-002',
      email: 'purchasing@logitech.com',
      phone: '1-800-765-4321',
      address: '7700 Gateway Blvd, Newark, CA 94560',
      contactPerson: 'Sarah Johnson',
      paymentTerms: 'Net 45',
      taxId: '77-0056821'
    },
  ]

  const formWarehouses = [
    { 
      id: '1', 
      name: 'Main Distribution Center', 
      code: 'WH-001',
      address: '123 Main St, Anytown, USA 12345',
      contactName: 'Warehouse Manager',
      contactEmail: 'warehouse@example.com',
      contactPhone: '1-800-123-4567'
    },
    { 
      id: '2', 
      name: 'East Coast Warehouse', 
      code: 'WH-002',
      address: '456 East Ave, Easttown, USA 23456',
      contactName: 'East Coast Manager',
      contactEmail: 'east@example.com',
      contactPhone: '1-800-234-5678'
    },
  ]

  // Mock data - replace with actual API calls
  useEffect(() => {
    const mockPurchaseOrders: PurchaseOrder[] = [
      {
        id: '1',
        poNumber: 'PO-2024-001',
        supplierName: 'Dell Inc.',
        supplierId: 'SUP-001',
        orderDate: '2024-01-10',
        expectedDeliveryDate: '2024-01-25',
        status: 'ORDERED',
        priority: 'HIGH',
        totalAmount: 12999.90,
        currency: 'USD',
        warehouseName: 'Main Distribution Center',
        buyerName: 'John Smith',
        approvalStatus: 'APPROVED',
        approvedBy: 'Sarah Johnson',
        approvedAt: '2024-01-11',
        items: [
          {
            id: '1',
            productName: 'Laptop Dell XPS 13',
            productCode: 'LAP-DELL-XPS13-001',
            quantity: 10,
            receivedQuantity: 0,
            unitPrice: 1299.99,
            lineTotal: 12999.90,
            expectedDeliveryDate: '2024-01-25',
            status: 'PENDING'
          }
        ],
        notes: 'High priority order for Q1 inventory',
        lastUpdated: '2024-01-15'
      },
      {
        id: '2',
        poNumber: 'PO-2024-002',
        supplierName: 'Logitech',
        supplierId: 'SUP-002',
        orderDate: '2024-01-12',
        expectedDeliveryDate: '2024-01-30',
        status: 'PENDING_APPROVAL',
        priority: 'MEDIUM',
        totalAmount: 3999.50,
        currency: 'USD',
        warehouseName: 'Main Distribution Center',
        buyerName: 'John Smith',
        approvalStatus: 'PENDING',
        items: [
          {
            id: '2',
            productName: 'Wireless Mouse Logitech MX Master',
            productCode: 'ACC-LOG-MXMASTER-001',
            quantity: 50,
            receivedQuantity: 0,
            unitPrice: 79.99,
            lineTotal: 3999.50,
            expectedDeliveryDate: '2024-01-30',
            status: 'PENDING'
          }
        ],
        notes: 'Standard reorder for accessories',
        lastUpdated: '2024-01-12'
      }
    ]
    setPurchaseOrders(mockPurchaseOrders)
    setFilteredPurchaseOrders(mockPurchaseOrders)
  }, [])

  // Filter purchase orders based on search and filters
  useEffect(() => {
    let filtered = purchaseOrders

    if (searchTerm) {
      filtered = filtered.filter(po =>
        po.poNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        po.supplierName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        po.buyerName.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (statusFilter && statusFilter !== 'all') {
      filtered = filtered.filter(po => po.status === statusFilter)
    }

    if (supplierFilter && supplierFilter !== 'all') {
      filtered = filtered.filter(po => po.supplierName === supplierFilter)
    }

    setFilteredPurchaseOrders(filtered)
  }, [purchaseOrders, searchTerm, statusFilter, supplierFilter])

  const handleAddPO = () => {
    setEditingPO(null)
    setIsFormOpen(true)
  }

  const handleEditPO = (po: PurchaseOrder) => {
    setEditingPO(po)
    setIsFormOpen(true)
  }

  const handleDeletePO = (poId: string) => {
    setPurchaseOrders(purchaseOrders.filter(po => po.id !== poId))
    if (selectedPO?.id === poId) {
      setSelectedPO(null)
    }
  }

  const handleFormSubmit = (poData: any) => {
    if (editingPO) {
      // Update existing PO
      setPurchaseOrders(purchaseOrders.map(po => po.id === editingPO.id ? { ...po, ...poData } : po))
    } else {
      // Add new PO
      const newPO: PurchaseOrder = {
        ...poData,
        id: Date.now().toString(),
        poNumber: `PO-${new Date().getFullYear()}-${String(purchaseOrders.length + 1).padStart(3, '0')}`,
        status: 'DRAFT',
        approvalStatus: 'PENDING',
        lastUpdated: new Date().toISOString().split('T')[0]
      }
      setPurchaseOrders([...purchaseOrders, newPO])
    }
    setIsFormOpen(false)
    setEditingPO(null)
  }

  const handleApprovePO = (poId: string) => {
    setPurchaseOrders(purchaseOrders.map(po => {
      if (po.id === poId) {
        return {
          ...po,
          approvalStatus: 'APPROVED',
          approvedBy: 'Current User',
          approvedAt: new Date().toISOString().split('T')[0],
          status: 'APPROVED'
        }
      }
      return po
    }))
  }

  const handleRejectPO = (poId: string) => {
    setPurchaseOrders(purchaseOrders.map(po => {
      if (po.id === poId) {
        return {
          ...po,
          approvalStatus: 'REJECTED',
          status: 'CANCELLED'
        }
      }
      return po
    }))
  }

  const handleReceiveItems = (poId: string, itemId: string, receivedQty: number) => {
    setPurchaseOrders(purchaseOrders.map(po => {
      if (po.id === poId) {
        const updatedItems = po.items.map(item => {
          if (item.id === itemId) {
            const newReceivedQty = item.receivedQuantity + receivedQty
            let newStatus: PurchaseOrderItem['status'] = 'PENDING'
            if (newReceivedQty >= item.quantity) newStatus = 'FULLY_RECEIVED'
            else if (newReceivedQty > 0) newStatus = 'PARTIALLY_RECEIVED'

            return {
              ...item,
              receivedQuantity: newReceivedQty,
              status: newStatus
            }
          }
          return item
        })

        // Update PO status based on items
        const allItemsReceived = updatedItems.every(item => item.status === 'FULLY_RECEIVED')
        const someItemsReceived = updatedItems.some(item => item.status !== 'PENDING')
        
        let newPOStatus = po.status
        if (allItemsReceived) newPOStatus = 'FULLY_RECEIVED'
        else if (someItemsReceived) newPOStatus = 'PARTIALLY_RECEIVED'

        return {
          ...po,
          items: updatedItems,
          status: newPOStatus,
          lastUpdated: new Date().toISOString().split('T')[0]
        }
      }
      return po
    }))
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'DRAFT':
        return 'bg-gray-100 text-gray-800'
      case 'PENDING_APPROVAL':
        return 'bg-yellow-100 text-yellow-800'
      case 'APPROVED':
        return 'bg-blue-100 text-blue-800'
      case 'ORDERED':
        return 'bg-purple-100 text-purple-800'
      case 'PARTIALLY_RECEIVED':
        return 'bg-orange-100 text-orange-800'
      case 'FULLY_RECEIVED':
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

  const getApprovalStatusIcon = (status: string) => {
    switch (status) {
      case 'APPROVED':
        return <CheckCircle className="h-4 w-4 text-green-600" />
      case 'REJECTED':
        return <AlertTriangle className="h-4 w-4 text-red-600" />
      case 'PENDING':
        return <Clock className="h-4 w-4 text-yellow-600" />
      default:
        return <Clock className="h-4 w-4 text-gray-600" />
    }
  }

  const getProgressPercentage = (po: PurchaseOrder) => {
    if (po.items.length === 0) return 0
    const totalItems = po.items.reduce((sum, item) => sum + item.quantity, 0)
    const receivedItems = po.items.reduce((sum, item) => sum + item.receivedQuantity, 0)
    return (receivedItems / totalItems) * 100
  }

  const statuses = ['DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'ORDERED', 'PARTIALLY_RECEIVED', 'FULLY_RECEIVED', 'CANCELLED']
  const suppliers = [...new Set(purchaseOrders.map(po => po.supplierName))]

  const pendingApprovalCount = purchaseOrders.filter(po => po.approvalStatus === 'PENDING').length
  const orderedCount = purchaseOrders.filter(po => po.status === 'ORDERED').length
  const totalValue = purchaseOrders.reduce((sum, po) => sum + po.totalAmount, 0)

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Purchase Order Management</h1>
          <p className="text-muted-foreground">
            Create, approve, and track purchase orders and goods receipts
          </p>
        </div>
        <Button onClick={handleAddPO}>
          <Plus className="h-4 w-4 mr-2" />
          Create PO
        </Button>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total POs</CardTitle>
            <FileText className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{purchaseOrders.length}</div>
            <p className="text-xs text-muted-foreground">
              All time
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Pending Approval</CardTitle>
            <Clock className="h-4 w-4 text-yellow-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-yellow-600">{pendingApprovalCount}</div>
            <p className="text-xs text-muted-foreground">
              Need approval
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Ordered</CardTitle>
            <Truck className="h-4 w-4 text-purple-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-purple-600">{orderedCount}</div>
            <p className="text-xs text-muted-foreground">
              In transit
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Value</CardTitle>
            <FileText className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">${totalValue.toLocaleString()}</div>
            <p className="text-xs text-muted-foreground">
              All POs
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
                  placeholder="Search POs by number, supplier, or buyer..."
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
                <SelectItem value="all">All Statuses</SelectItem>
                {statuses.map(status => (
                  <SelectItem key={status} value={status}>{status.replace('_', ' ')}</SelectItem>
                ))}
              </SelectContent>
            </Select>
            <Select value={supplierFilter} onValueChange={setSupplierFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Suppliers" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Suppliers</SelectItem>
                {suppliers.map(supplier => (
                  <SelectItem key={supplier} value={supplier}>{supplier}</SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Main Content */}
      <Tabs defaultValue="overview" className="space-y-4">
        <TabsList>
          <TabsTrigger value="overview">PO Overview</TabsTrigger>
          <TabsTrigger value="approvals">Approvals</TabsTrigger>
          <TabsTrigger value="receiving">Goods Receiving</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Purchase Orders</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>PO Number</TableHead>
                    <TableHead>Supplier</TableHead>
                    <TableHead>Order Date</TableHead>
                    <TableHead>Expected Delivery</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Priority</TableHead>
                    <TableHead>Total Amount</TableHead>
                    <TableHead>Progress</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredPurchaseOrders.map(po => (
                    <TableRow key={po.id} className="cursor-pointer hover:bg-muted/50"
                             onClick={() => setSelectedPO(po)}>
                      <TableCell className="font-medium">{po.poNumber}</TableCell>
                      <TableCell>{po.supplierName}</TableCell>
                      <TableCell>{po.orderDate}</TableCell>
                      <TableCell>{po.expectedDeliveryDate}</TableCell>
                      <TableCell>
                        <Badge className={getStatusColor(po.status)}>
                          {po.status.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        <Badge className={getPriorityColor(po.priority)}>
                          {po.priority}
                        </Badge>
                      </TableCell>
                      <TableCell className="font-medium">
                        ${po.totalAmount.toLocaleString()}
                      </TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          <Progress value={getProgressPercentage(po)} className="w-16" />
                          <span className="text-sm">{getProgressPercentage(po).toFixed(0)}%</span>
                        </div>
                      </TableCell>
                      <TableCell>
                        <div className="flex gap-2">
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation()
                              handleEditPO(po)
                            }}
                          >
                            Edit
                          </Button>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation()
                              handleDeletePO(po.id)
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

        <TabsContent value="approvals" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Pending Approvals</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>PO Number</TableHead>
                    <TableHead>Supplier</TableHead>
                    <TableHead>Buyer</TableHead>
                    <TableHead>Total Amount</TableHead>
                    <TableHead>Priority</TableHead>
                    <TableHead>Created Date</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {purchaseOrders
                    .filter(po => po.approvalStatus === 'PENDING')
                    .map(po => (
                      <TableRow key={po.id}>
                        <TableCell className="font-medium">{po.poNumber}</TableCell>
                        <TableCell>{po.supplierName}</TableCell>
                        <TableCell>{po.buyerName}</TableCell>
                        <TableCell className="font-medium">
                          ${po.totalAmount.toLocaleString()}
                        </TableCell>
                        <TableCell>
                          <Badge className={getPriorityColor(po.priority)}>
                            {po.priority}
                          </Badge>
                        </TableCell>
                        <TableCell>{po.orderDate}</TableCell>
                        <TableCell>
                          <div className="flex gap-2">
                            <Button
                              size="sm"
                              onClick={() => handleApprovePO(po.id)}
                            >
                              Approve
                            </Button>
                            <Button
                              variant="outline"
                              size="sm"
                              onClick={() => handleRejectPO(po.id)}
                            >
                              Reject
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

        <TabsContent value="receiving" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Goods Receiving</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>PO Number</TableHead>
                    <TableHead>Product</TableHead>
                    <TableHead>Ordered Qty</TableHead>
                    <TableHead>Received Qty</TableHead>
                    <TableHead>Remaining</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {purchaseOrders
                    .filter(po => po.status === 'ORDERED' || po.status === 'PARTIALLY_RECEIVED')
                    .flatMap(po => po.items.map(item => ({
                      ...item,
                      poNumber: po.poNumber,
                      poId: po.id
                    })))
                    .filter(item => item.status !== 'FULLY_RECEIVED')
                    .map(item => (
                      <TableRow key={`${item.poId}-${item.id}`}>
                        <TableCell className="font-medium">{item.poNumber}</TableCell>
                        <TableCell>
                          <div>
                            <div className="font-medium">{item.productName}</div>
                            <div className="text-sm text-muted-foreground">{item.productCode}</div>
                          </div>
                        </TableCell>
                        <TableCell>{item.quantity}</TableCell>
                        <TableCell>{item.receivedQuantity}</TableCell>
                        <TableCell>{item.quantity - item.receivedQuantity}</TableCell>
                        <TableCell>
                          <Badge className={getStatusColor(item.status)}>
                            {item.status.replace('_', ' ')}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <Button
                            size="sm"
                            onClick={() => {
                              const remainingQty = item.quantity - item.receivedQuantity
                              const receiveQty = Math.min(remainingQty, 5) // Default receive 5 or remaining
                              handleReceiveItems(item.poId, item.id, receiveQty)
                            }}
                          >
                            Receive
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

      {/* Purchase Order Form Dialog */}
      <Dialog open={isFormOpen} onOpenChange={setIsFormOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>
              {editingPO ? 'Edit Purchase Order' : 'Create New Purchase Order'}
            </DialogTitle>
          </DialogHeader>
          <PurchaseOrderForm
            products={formProducts}
            suppliers={formSuppliers}
            warehouses={formWarehouses}
            purchaseOrder={editingPO}
            onSubmit={handleFormSubmit}
            onCancel={() => setIsFormOpen(false)}
          />
        </DialogContent>
      </Dialog>

      {/* PO Details Dialog */}
      {selectedPO && (
        <Dialog open={!!selectedPO} onOpenChange={() => setSelectedPO(null)}>
          <DialogContent className="max-w-4xl">
            <DialogHeader>
              <DialogTitle>Purchase Order Details - {selectedPO.poNumber}</DialogTitle>
            </DialogHeader>
            <div className="space-y-6">
              {/* PO Header */}
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <h4 className="font-medium mb-2">Order Information</h4>
                  <div className="space-y-1 text-sm">
                    <p><span className="font-medium">Supplier:</span> {selectedPO.supplierName}</p>
                    <p><span className="font-medium">Order Date:</span> {selectedPO.orderDate}</p>
                    <p><span className="font-medium">Expected Delivery:</span> {selectedPO.expectedDeliveryDate}</p>
                    <p><span className="font-medium">Buyer:</span> {selectedPO.buyerName}</p>
                  </div>
                </div>
                <div>
                  <h4 className="font-medium mb-2">Status & Approval</h4>
                  <div className="space-y-1 text-sm">
                    <p><span className="font-medium">Status:</span> 
                      <Badge className={`ml-2 ${getStatusColor(selectedPO.status)}`}>
                        {selectedPO.status.replace('_', ' ')}
                      </Badge>
                    </p>
                    <p><span className="font-medium">Priority:</span> 
                      <Badge className={`ml-2 ${getPriorityColor(selectedPO.priority)}`}>
                        {selectedPO.priority}
                      </Badge>
                    </p>
                    <p><span className="font-medium">Approval:</span> 
                      <span className="ml-2 flex items-center gap-1">
                        {getApprovalStatusIcon(selectedPO.approvalStatus)}
                        {selectedPO.approvalStatus}
                      </span>
                    </p>
                    {selectedPO.approvedBy && (
                      <p><span className="font-medium">Approved By:</span> {selectedPO.approvedBy}</p>
                    )}
                  </div>
                </div>
              </div>

              {/* PO Items */}
              <div>
                <h4 className="font-medium mb-2">Order Items</h4>
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Product</TableHead>
                      <TableHead>Quantity</TableHead>
                      <TableHead>Received</TableHead>
                      <TableHead>Unit Price</TableHead>
                      <TableHead>Line Total</TableHead>
                      <TableHead>Status</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {selectedPO.items.map(item => (
                      <TableRow key={item.id}>
                        <TableCell>
                          <div>
                            <div className="font-medium">{item.productName}</div>
                            <div className="text-sm text-muted-foreground">{item.productCode}</div>
                          </div>
                        </TableCell>
                        <TableCell>{item.quantity}</TableCell>
                        <TableCell>{item.receivedQuantity}</TableCell>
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

              {/* PO Summary */}
              <div className="flex justify-between items-center pt-4 border-t">
                <div>
                  <p className="text-sm text-muted-foreground">Notes: {selectedPO.notes}</p>
                </div>
                <div className="text-right">
                  <p className="text-lg font-bold">Total: ${selectedPO.totalAmount.toLocaleString()}</p>
                  <p className="text-sm text-muted-foreground">{selectedPO.currency}</p>
                </div>
              </div>
            </div>
          </DialogContent>
        </Dialog>
      )}
    </div>
  )
}

export default PurchaseOrderManagement
