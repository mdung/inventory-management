import React, { useState, useEffect } from 'react'
import { Plus, Search, TrendingUp, TrendingDown, Package, AlertTriangle, BarChart3 } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { Progress } from '@/components/ui/progress'
import StockLevelDisplay from './StockLevelDisplay'
import StockMovementForm from './StockMovementForm'

interface StockItem {
  id: string
  productId: string
  productName: string
  productCode: string
  warehouseId: string
  warehouseName: string
  locationId: string
  locationName: string
  quantity: number
  availableQuantity: number
  reservedQuantity: number
  unitCost: number
  lastMovementDate: string
  status: 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK' | 'OVERSTOCK'
  reorderPoint: number
  maxStock: number
}

interface StockMovement {
  id: string
  productName: string
  movementType: string
  quantity: number
  fromLocation: string
  toLocation: string
  reference: string
  date: string
  user: string
}

const InventoryManagement: React.FC = () => {
  const [stockItems, setStockItems] = useState<StockItem[]>([])
  const [filteredStockItems, setFilteredStockItems] = useState<StockItem[]>([])
  const [stockMovements, setStockMovements] = useState<StockMovement[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [warehouseFilter, setWarehouseFilter] = useState('all')
  const [statusFilter, setStatusFilter] = useState('all')
  const [isMovementFormOpen, setIsMovementFormOpen] = useState(false)
  const [selectedStockItem, setSelectedStockItem] = useState<StockItem | null>(null)
  const [isLoading, setIsLoading] = useState(false)

  // Mock data - replace with actual API calls
  useEffect(() => {
    const mockStockItems: StockItem[] = [
      {
        id: '1',
        productId: '1',
        productName: 'Laptop Dell XPS 13',
        productCode: 'LAP-DELL-XPS13-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        locationId: '1',
        locationName: 'Storage Area A-01',
        quantity: 25,
        availableQuantity: 20,
        reservedQuantity: 5,
        unitCost: 899.99,
        lastMovementDate: '2024-01-15',
        status: 'IN_STOCK',
        reorderPoint: 10,
        maxStock: 50
      },
      {
        id: '2',
        productId: '2',
        productName: 'Wireless Mouse Logitech MX Master',
        productCode: 'ACC-LOG-MXMASTER-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        locationId: '2',
        locationName: 'Picking Zone P-01',
        quantity: 8,
        availableQuantity: 8,
        reservedQuantity: 0,
        unitCost: 45.99,
        lastMovementDate: '2024-01-14',
        status: 'LOW_STOCK',
        reorderPoint: 20,
        maxStock: 150
      },
      {
        id: '3',
        productId: '3',
        productName: 'USB-C Cable 3.1',
        productCode: 'CAB-USB-C-31-001',
        warehouseId: '1',
        warehouseName: 'Main Distribution Center',
        locationId: '1',
        locationName: 'Storage Area A-01',
        quantity: 0,
        availableQuantity: 0,
        reservedQuantity: 0,
        unitCost: 8.99,
        lastMovementDate: '2024-01-13',
        status: 'OUT_OF_STOCK',
        reorderPoint: 20,
        maxStock: 200
      }
    ]

    const mockMovements: StockMovement[] = [
      {
        id: '1',
        productName: 'Laptop Dell XPS 13',
        movementType: 'RECEIPT',
        quantity: 10,
        fromLocation: 'Supplier',
        toLocation: 'Storage Area A-01',
        reference: 'PO-2024-001',
        date: '2024-01-15',
        user: 'John Smith'
      },
      {
        id: '2',
        productName: 'Wireless Mouse Logitech MX Master',
        movementType: 'ISSUE',
        quantity: -5,
        fromLocation: 'Picking Zone P-01',
        toLocation: 'Customer',
        reference: 'SO-2024-001',
        date: '2024-01-14',
        user: 'Sarah Johnson'
      }
    ]

    setStockItems(mockStockItems)
    setFilteredStockItems(mockStockItems)
    setStockMovements(mockMovements)
  }, [])

  // Filter stock items based on search and filters
  useEffect(() => {
    let filtered = stockItems

    if (searchTerm) {
      filtered = filtered.filter(item =>
        item.productName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.productCode.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.warehouseName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.locationName.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (warehouseFilter && warehouseFilter !== 'all') {
      filtered = filtered.filter(item => item.warehouseName === warehouseFilter)
    }

    if (statusFilter && statusFilter !== 'all') {
      filtered = filtered.filter(item => item.status === statusFilter)
    }

    setFilteredStockItems(filtered)
  }, [stockItems, searchTerm, warehouseFilter, statusFilter])

  const handleAddMovement = () => {
    setIsMovementFormOpen(true)
  }

  const handleMovementSubmit = (movementData: any) => {
    // Create new movement
    const newMovement: StockMovement = {
      id: Date.now().toString(),
      productName: movementData.productName || 'Unknown Product',
      movementType: movementData.movementType,
      quantity: movementData.quantity,
      fromLocation: movementData.fromLocation || 'Unknown',
      toLocation: movementData.toLocation || 'Unknown',
      reference: movementData.reference || 'Manual',
      date: new Date().toISOString().split('T')[0],
      user: 'Current User' // Replace with actual user
    }

    setStockMovements([newMovement, ...stockMovements])

    // Update stock levels (simplified - in real app, this would be more complex)
    const stockItem = stockItems.find(item => item.productId === movementData.productId)
    if (stockItem) {
      const updatedStockItems = stockItems.map(item => {
        if (item.id === stockItem.id) {
          const newQuantity = item.quantity + movementData.quantity
          const newAvailableQuantity = Math.max(0, newQuantity - item.reservedQuantity)
          
          let newStatus: StockItem['status'] = 'IN_STOCK'
          if (newQuantity === 0) newStatus = 'OUT_OF_STOCK'
          else if (newQuantity <= item.reorderPoint) newStatus = 'LOW_STOCK'
          else if (newQuantity >= item.maxStock * 0.9) newStatus = 'OVERSTOCK'

          return {
            ...item,
            quantity: newQuantity,
            availableQuantity: newAvailableQuantity,
            status: newStatus,
            lastMovementDate: new Date().toISOString().split('T')[0]
          }
        }
        return item
      })
      setStockItems(updatedStockItems)
    }

    setIsMovementFormOpen(false)
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'IN_STOCK':
        return 'bg-green-100 text-green-800'
      case 'LOW_STOCK':
        return 'bg-orange-100 text-orange-800'
      case 'OUT_OF_STOCK':
        return 'bg-red-100 text-red-800'
      case 'OVERSTOCK':
        return 'bg-yellow-100 text-yellow-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getMovementTypeIcon = (type: string) => {
    switch (type) {
      case 'RECEIPT':
        return <TrendingUp className="h-4 w-4 text-green-600" />
      case 'ISSUE':
        return <TrendingDown className="h-4 w-4 text-red-600" />
      case 'TRANSFER':
        return <Package className="h-4 w-4 text-blue-600" />
      case 'ADJUSTMENT':
        return <BarChart3 className="h-4 w-4 text-purple-600" />
      default:
        return <Package className="h-4 w-4 text-gray-600" />
    }
  }

  const getUtilizationPercentage = (item: StockItem) => {
    return (item.quantity / item.maxStock) * 100
  }

  const warehouses = [...new Set(stockItems.map(item => item.warehouseName))]
  const statuses = ['IN_STOCK', 'LOW_STOCK', 'OUT_OF_STOCK', 'OVERSTOCK']

  const totalValue = stockItems.reduce((sum, item) => sum + (item.quantity * item.unitCost), 0)
  const lowStockCount = stockItems.filter(item => item.status === 'LOW_STOCK').length
  const outOfStockCount = stockItems.filter(item => item.status === 'OUT_OF_STOCK').length
  const totalItems = stockItems.reduce((sum, item) => sum + item.quantity, 0)

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Inventory Management</h1>
          <p className="text-muted-foreground">
            Track stock levels, movements, and manage inventory operations
          </p>
        </div>
        <Button onClick={handleAddMovement}>
          <Plus className="h-4 w-4 mr-2" />
          Record Movement
        </Button>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Stock Value</CardTitle>
            <Package className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">${totalValue.toLocaleString()}</div>
            <p className="text-xs text-muted-foreground">
              Across {stockItems.length} products
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Items</CardTitle>
            <Package className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{totalItems.toLocaleString()}</div>
            <p className="text-xs text-muted-foreground">
              In stock
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Low Stock Items</CardTitle>
            <AlertTriangle className="h-4 w-4 text-orange-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-orange-600">{lowStockCount}</div>
            <p className="text-xs text-muted-foreground">
              Need reordering
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Out of Stock</CardTitle>
            <AlertTriangle className="h-4 w-4 text-red-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-red-600">{outOfStockCount}</div>
            <p className="text-xs text-muted-foreground">
              Zero inventory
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
                  placeholder="Search inventory by product name, code, warehouse, or location..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <Select value={warehouseFilter} onValueChange={setWarehouseFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Warehouses" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Warehouses</SelectItem>
                {warehouses.map(warehouse => (
                  <SelectItem key={warehouse} value={warehouse}>{warehouse}</SelectItem>
                ))}
              </SelectContent>
            </Select>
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
          </div>
        </CardContent>
      </Card>

      {/* Main Content */}
      <Tabs defaultValue="inventory" className="space-y-4">
        <TabsList>
          <TabsTrigger value="inventory">Current Inventory</TabsTrigger>
          <TabsTrigger value="movements">Stock Movements</TabsTrigger>
          <TabsTrigger value="analytics">Analytics</TabsTrigger>
        </TabsList>

        <TabsContent value="inventory" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Stock Levels</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Product</TableHead>
                    <TableHead>Location</TableHead>
                    <TableHead>Quantity</TableHead>
                    <TableHead>Available</TableHead>
                    <TableHead>Reserved</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Utilization</TableHead>
                    <TableHead>Value</TableHead>
                    <TableHead>Last Movement</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredStockItems.map(item => (
                    <TableRow key={item.id} className="cursor-pointer hover:bg-muted/50"
                             onClick={() => setSelectedStockItem(item)}>
                      <TableCell>
                        <div>
                          <div className="font-medium">{item.productName}</div>
                          <div className="text-sm text-muted-foreground">{item.productCode}</div>
                        </div>
                      </TableCell>
                      <TableCell>
                        <div>
                          <div className="font-medium">{item.warehouseName}</div>
                          <div className="text-sm text-muted-foreground">{item.locationName}</div>
                        </div>
                      </TableCell>
                      <TableCell className="font-medium">{item.quantity}</TableCell>
                      <TableCell className="text-green-600 font-medium">{item.availableQuantity}</TableCell>
                      <TableCell className="text-orange-600">{item.reservedQuantity}</TableCell>
                      <TableCell>
                        <Badge className={getStatusColor(item.status)}>
                          {item.status.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          <Progress value={getUtilizationPercentage(item)} className="w-16" />
                          <span className="text-sm">{getUtilizationPercentage(item).toFixed(0)}%</span>
                        </div>
                      </TableCell>
                      <TableCell className="font-medium">
                        ${(item.quantity * item.unitCost).toFixed(2)}
                      </TableCell>
                      <TableCell className="text-sm text-muted-foreground">
                        {item.lastMovementDate}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="movements" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Recent Stock Movements</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Date</TableHead>
                    <TableHead>Product</TableHead>
                    <TableHead>Type</TableHead>
                    <TableHead>Quantity</TableHead>
                    <TableHead>From</TableHead>
                    <TableHead>To</TableHead>
                    <TableHead>Reference</TableHead>
                    <TableHead>User</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {stockMovements.map(movement => (
                    <TableRow key={movement.id}>
                      <TableCell className="text-sm">{movement.date}</TableCell>
                      <TableCell className="font-medium">{movement.productName}</TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          {getMovementTypeIcon(movement.movementType)}
                          <span>{movement.movementType}</span>
                        </div>
                      </TableCell>
                      <TableCell className={movement.quantity > 0 ? 'text-green-600' : 'text-red-600'}>
                        {movement.quantity > 0 ? `+${movement.quantity}` : movement.quantity}
                      </TableCell>
                      <TableCell className="text-sm text-muted-foreground">{movement.fromLocation}</TableCell>
                      <TableCell className="text-sm text-muted-foreground">{movement.toLocation}</TableCell>
                      <TableCell className="text-sm text-muted-foreground">{movement.reference}</TableCell>
                      <TableCell className="text-sm text-muted-foreground">{movement.user}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="analytics" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Stock Status Distribution</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {statuses.map(status => {
                    const count = stockItems.filter(item => item.status === status).length
                    const percentage = stockItems.length > 0 ? (count / stockItems.length) * 100 : 0
                    return (
                      <div key={status} className="flex items-center justify-between">
                        <span className="text-sm capitalize">{status.replace('_', ' ')}</span>
                        <div className="flex items-center gap-2">
                          <Progress value={percentage} className="w-24" />
                          <span className="text-sm font-medium">{count}</span>
                        </div>
                      </div>
                    )
                  })}
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Top Products by Value</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {stockItems
                    .sort((a, b) => (b.quantity * b.unitCost) - (a.quantity * a.unitCost))
                    .slice(0, 5)
                    .map(item => (
                      <div key={item.id} className="flex items-center justify-between">
                        <span className="text-sm font-medium truncate">{item.productName}</span>
                        <span className="text-sm font-bold">
                          ${(item.quantity * item.unitCost).toFixed(2)}
                        </span>
                      </div>
                    ))}
                </div>
              </CardContent>
            </Card>
          </div>
        </TabsContent>
      </Tabs>

      {/* Stock Movement Form Dialog */}
      <Dialog open={isMovementFormOpen} onOpenChange={setIsMovementFormOpen}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>Record Stock Movement</DialogTitle>
          </DialogHeader>
          <StockMovementForm
            onSubmit={handleMovementSubmit}
            onCancel={() => setIsMovementFormOpen(false)}
          />
        </DialogContent>
      </Dialog>

      {/* Stock Item Details Dialog */}
      {selectedStockItem && (
        <Dialog open={!!selectedStockItem} onOpenChange={() => setSelectedStockItem(null)}>
          <DialogContent className="max-w-4xl">
            <DialogHeader>
              <DialogTitle>Stock Item Details</DialogTitle>
            </DialogHeader>
            <StockLevelDisplay
              stockItems={[selectedStockItem]}
              onRefresh={() => {}}
            />
          </DialogContent>
        </Dialog>
      )}
    </div>
  )
}

export default InventoryManagement
