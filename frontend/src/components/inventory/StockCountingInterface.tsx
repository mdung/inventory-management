import React, { useState, useEffect } from 'react'
import { Plus, Search, Calculator, ClipboardList, CheckCircle, Clock, AlertTriangle, Download, Upload } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { Progress } from '@/components/ui/progress'
import { Textarea } from '@/components/ui/textarea'
import { Label } from '@/components/ui/label'

interface StockCount {
  id: string
  countNumber: string
  type: 'CYCLE_COUNT' | 'STOCKTAKE' | 'SPOT_CHECK'
  status: 'PLANNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'
  warehouseName: string
  locationName: string
  assignedTo: string
  plannedDate: string
  startDate?: string
  completedDate?: string
  totalItems: number
  countedItems: number
  varianceItems: number
  notes: string
  lastUpdated: string
}

interface CountItem {
  id: string
  productName: string
  productCode: string
  expectedQuantity: number
  countedQuantity: number
  variance: number
  variancePercent: number
  unitCost: number
  varianceValue: number
  notes: string
  status: 'PENDING' | 'COUNTED' | 'VERIFIED' | 'ADJUSTED'
}

interface StockCountingInterfaceProps {
  isNew?: boolean
}

const StockCountingInterface: React.FC<StockCountingInterfaceProps> = ({ isNew = false }) => {
  const [stockCounts, setStockCounts] = useState<StockCount[]>([])
  const [filteredStockCounts, setFilteredStockCounts] = useState<StockCount[]>([])
  const [countItems, setCountItems] = useState<CountItem[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [typeFilter, setTypeFilter] = useState('all')
  const [statusFilter, setStatusFilter] = useState('all')
  const [isFormOpen, setIsFormOpen] = useState(isNew)
  const [selectedCount, setSelectedCount] = useState<StockCount | null>(null)
  const [isCountingOpen, setIsCountingOpen] = useState(false)
  const [editingCount, setEditingCount] = useState<StockCount | null>(null)

  // Mock data - replace with actual API calls
  useEffect(() => {
    const mockStockCounts: StockCount[] = [
      {
        id: '1',
        countNumber: 'CC-2024-001',
        type: 'CYCLE_COUNT',
        status: 'IN_PROGRESS',
        warehouseName: 'Main Distribution Center',
        locationName: 'Storage Area A-01',
        assignedTo: 'John Smith',
        plannedDate: '2024-01-15',
        startDate: '2024-01-15',
        totalItems: 50,
        countedItems: 35,
        varianceItems: 3,
        notes: 'Monthly cycle count for high-value items',
        lastUpdated: '2024-01-15'
      },
      {
        id: '2',
        countNumber: 'ST-2024-001',
        type: 'STOCKTAKE',
        status: 'PLANNED',
        warehouseName: 'Main Distribution Center',
        locationName: 'All Locations',
        assignedTo: 'Sarah Johnson',
        plannedDate: '2024-01-20',
        totalItems: 200,
        countedItems: 0,
        varianceItems: 0,
        notes: 'Annual full warehouse stocktake',
        lastUpdated: '2024-01-14'
      }
    ]

    const mockCountItems: CountItem[] = [
      {
        id: '1',
        productName: 'Laptop Dell XPS 13',
        productCode: 'LAP-DELL-XPS13-001',
        expectedQuantity: 25,
        countedQuantity: 23,
        variance: -2,
        variancePercent: -8,
        unitCost: 899.99,
        varianceValue: -1799.98,
        notes: 'Found 2 units damaged during count',
        status: 'COUNTED'
      },
      {
        id: '2',
        productName: 'Wireless Mouse Logitech MX Master',
        productCode: 'ACC-LOG-MXMASTER-001',
        expectedQuantity: 150,
        countedQuantity: 150,
        variance: 0,
        variancePercent: 0,
        unitCost: 45.99,
        varianceValue: 0,
        notes: 'Count matches expected',
        status: 'VERIFIED'
      }
    ]

    setStockCounts(mockStockCounts)
    setFilteredStockCounts(mockStockCounts)
    setCountItems(mockCountItems)
  }, [])

  // Filter stock counts based on search and filters
  useEffect(() => {
    let filtered = stockCounts

    if (searchTerm) {
      filtered = filtered.filter(count =>
        count.countNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        count.warehouseName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        count.locationName.toLowerCase().includes(searchTerm.toLowerCase()) ||
        count.assignedTo.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (typeFilter && typeFilter !== 'all') {
      filtered = filtered.filter(count => count.type === typeFilter)
    }

    if (statusFilter && statusFilter !== 'all') {
      filtered = filtered.filter(count => count.status === statusFilter)
    }

    setFilteredStockCounts(filtered)
  }, [stockCounts, searchTerm, typeFilter, statusFilter])

  const handleAddCount = () => {
    setEditingCount(null)
    setIsFormOpen(true)
  }

  const handleEditCount = (count: StockCount) => {
    setEditingCount(count)
    setIsFormOpen(true)
  }

  const handleDeleteCount = (countId: string) => {
    setStockCounts(stockCounts.filter(count => count.id !== countId))
    if (selectedCount?.id === countId) {
      setSelectedCount(null)
    }
  }

  const handleFormSubmit = (countData: any) => {
    if (editingCount) {
      // Update existing count
      setStockCounts(stockCounts.map(count => count.id === editingCount.id ? { ...count, ...countData } : count))
    } else {
      // Add new count
      const newCount: StockCount = {
        ...countData,
        id: Date.now().toString(),
        countNumber: `${countData.type === 'CYCLE_COUNT' ? 'CC' : countData.type === 'STOCKTAKE' ? 'ST' : 'SC'}-${new Date().getFullYear()}-${String(stockCounts.length + 1).padStart(3, '0')}`,
        status: 'PLANNED',
        totalItems: 0,
        countedItems: 0,
        varianceItems: 0,
        lastUpdated: new Date().toISOString().split('T')[0]
      }
      setStockCounts([...stockCounts, newCount])
    }
    setIsFormOpen(false)
    setEditingCount(null)
  }

  const handleStartCount = (countId: string) => {
    setStockCounts(stockCounts.map(count => {
      if (count.id === countId) {
        return {
          ...count,
          status: 'IN_PROGRESS',
          startDate: new Date().toISOString().split('T')[0],
          lastUpdated: new Date().toISOString().split('T')[0]
        }
      }
      return count
    }))
  }

  const handleCompleteCount = (countId: string) => {
    setStockCounts(stockCounts.map(count => {
      if (count.id === countId) {
        return {
          ...count,
          status: 'COMPLETED',
          completedDate: new Date().toISOString().split('T')[0],
          lastUpdated: new Date().toISOString().split('T')[0]
        }
      }
      return count
    }))
  }

  const handleCountItem = (itemId: string, countedQty: number, notes: string) => {
    setCountItems(countItems.map(item => {
      if (item.id === itemId) {
        const variance = countedQty - item.expectedQuantity
        const variancePercent = item.expectedQuantity > 0 ? (variance / item.expectedQuantity) * 100 : 0
        const varianceValue = variance * item.unitCost

        return {
          ...item,
          countedQuantity: countedQty,
          variance,
          variancePercent,
          varianceValue,
          notes,
          status: 'COUNTED'
        }
      }
      return item
    }))
  }

  const getTypeColor = (type: string) => {
    switch (type) {
      case 'CYCLE_COUNT':
        return 'bg-blue-100 text-blue-800'
      case 'STOCKTAKE':
        return 'bg-purple-100 text-purple-800'
      case 'SPOT_CHECK':
        return 'bg-green-100 text-green-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'PLANNED':
        return 'bg-gray-100 text-gray-800'
      case 'IN_PROGRESS':
        return 'bg-yellow-100 text-yellow-800'
      case 'COMPLETED':
        return 'bg-green-100 text-green-800'
      case 'CANCELLED':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getVarianceColor = (variance: number) => {
    if (variance === 0) return 'text-green-600'
    if (Math.abs(variance) <= 2) return 'text-yellow-600'
    return 'text-red-600'
  }

  const getProgressPercentage = (count: StockCount) => {
    if (count.totalItems === 0) return 0
    return (count.countedItems / count.totalItems) * 100
  }

  const countTypes = ['CYCLE_COUNT', 'STOCKTAKE', 'SPOT_CHECK']
  const countStatuses = ['PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED']

  const inProgressCount = stockCounts.filter(count => count.status === 'IN_PROGRESS').length
  const completedCount = stockCounts.filter(count => count.status === 'COMPLETED').length
  const totalVarianceValue = countItems.reduce((sum, item) => sum + item.varianceValue, 0)

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Stock Counting Interface</h1>
          <p className="text-muted-foreground">
            Manage cycle counts, stocktakes, and inventory reconciliation
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline">
            <Upload className="h-4 w-4 mr-2" />
            Import Count
          </Button>
          <Button variant="outline">
            <Download className="h-4 w-4 mr-2" />
            Export Results
          </Button>
          <Button onClick={handleAddCount}>
            <Plus className="h-4 w-4 mr-2" />
            Create Count
          </Button>
        </div>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Counts</CardTitle>
            <Calculator className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{stockCounts.length}</div>
            <p className="text-xs text-muted-foreground">
              All time
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">In Progress</CardTitle>
            <Clock className="h-4 w-4 text-yellow-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-yellow-600">{inProgressCount}</div>
            <p className="text-xs text-muted-foreground">
              Currently counting
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Completed</CardTitle>
            <CheckCircle className="h-4 w-4 text-green-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-green-600">{completedCount}</div>
            <p className="text-xs text-muted-foreground">
              Counts finished
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Total Variance</CardTitle>
            <AlertTriangle className="h-4 w-4 text-red-600" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-red-600">
              ${Math.abs(totalVarianceValue).toLocaleString()}
            </div>
            <p className="text-xs text-muted-foreground">
              Value difference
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
                  placeholder="Search counts by number, warehouse, location, or assignee..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <Select value={typeFilter} onValueChange={setTypeFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Types" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Types</SelectItem>
                {countTypes.map(type => (
                  <SelectItem key={type} value={type}>{type.replace('_', ' ')}</SelectItem>
                ))}
              </SelectContent>
            </Select>
            <Select value={statusFilter} onValueChange={setStatusFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Statuses" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Statuses</SelectItem>
                {countStatuses.map(status => (
                  <SelectItem key={status} value={status}>{status.replace('_', ' ')}</SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Main Content */}
      <Tabs defaultValue="overview" className="space-y-4">
        <TabsList>
          <TabsTrigger value="overview">Count Overview</TabsTrigger>
          <TabsTrigger value="counting">Active Counting</TabsTrigger>
          <TabsTrigger value="results">Count Results</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Stock Counts</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Count Number</TableHead>
                    <TableHead>Type</TableHead>
                    <TableHead>Warehouse</TableHead>
                    <TableHead>Location</TableHead>
                    <TableHead>Assigned To</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Progress</TableHead>
                    <TableHead>Variance Items</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredStockCounts.map(count => (
                    <TableRow key={count.id} className="cursor-pointer hover:bg-muted/50"
                             onClick={() => setSelectedCount(count)}>
                      <TableCell className="font-medium">{count.countNumber}</TableCell>
                      <TableCell>
                        <Badge className={getTypeColor(count.type)}>
                          {count.type.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell>{count.warehouseName}</TableCell>
                      <TableCell>{count.locationName}</TableCell>
                      <TableCell>{count.assignedTo}</TableCell>
                      <TableCell>
                        <Badge className={getStatusColor(count.status)}>
                          {count.status.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          <Progress value={getProgressPercentage(count)} className="w-16" />
                          <span className="text-sm">{getProgressPercentage(count).toFixed(0)}%</span>
                        </div>
                      </TableCell>
                      <TableCell className={getVarianceColor(count.varianceItems)}>
                        {count.varianceItems}
                      </TableCell>
                      <TableCell>
                        <div className="flex gap-2">
                          {count.status === 'PLANNED' && (
                            <Button
                              size="sm"
                              onClick={(e) => {
                                e.stopPropagation()
                                handleStartCount(count.id)
                              }}
                            >
                              Start
                            </Button>
                          )}
                          {count.status === 'IN_PROGRESS' && (
                            <Button
                              size="sm"
                              onClick={(e) => {
                                e.stopPropagation()
                                setIsCountingOpen(true)
                                setSelectedCount(count)
                              }}
                            >
                              Count
                            </Button>
                          )}
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation()
                              handleEditCount(count)
                            }}
                          >
                            Edit
                          </Button>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation()
                              handleDeleteCount(count.id)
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

        <TabsContent value="counting" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Active Counting Sessions</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Count Number</TableHead>
                    <TableHead>Type</TableHead>
                    <TableHead>Location</TableHead>
                    <TableHead>Progress</TableHead>
                    <TableHead>Started</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {stockCounts
                    .filter(count => count.status === 'IN_PROGRESS')
                    .map(count => (
                      <TableRow key={count.id}>
                        <TableCell className="font-medium">{count.countNumber}</TableCell>
                        <TableCell>
                          <Badge className={getTypeColor(count.type)}>
                            {count.type.replace('_', ' ')}
                          </Badge>
                        </TableCell>
                        <TableCell>{count.locationName}</TableCell>
                        <TableCell>
                          <div className="flex items-center gap-2">
                            <Progress value={getProgressPercentage(count)} className="w-16" />
                            <span className="text-sm">{count.countedItems}/{count.totalItems}</span>
                          </div>
                        </TableCell>
                        <TableCell>{count.startDate}</TableCell>
                        <TableCell>
                          <Button
                            size="sm"
                            onClick={() => {
                              setIsCountingOpen(true)
                              setSelectedCount(count)
                            }}
                          >
                            Continue Counting
                          </Button>
                        </TableCell>
                      </TableRow>
                    ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="results" className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle>Count Results & Variances</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Product</TableHead>
                    <TableHead>Expected Qty</TableHead>
                    <TableHead>Counted Qty</TableHead>
                    <TableHead>Variance</TableHead>
                    <TableHead>Variance %</TableHead>
                    <TableHead>Unit Cost</TableHead>
                    <TableHead>Variance Value</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Notes</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {countItems.map(item => (
                    <TableRow key={item.id}>
                      <TableCell>
                        <div>
                          <div className="font-medium">{item.productName}</div>
                          <div className="text-sm text-muted-foreground">{item.productCode}</div>
                        </div>
                      </TableCell>
                      <TableCell>{item.expectedQuantity}</TableCell>
                      <TableCell>{item.countedQuantity}</TableCell>
                      <TableCell className={getVarianceColor(item.variance)}>
                        {item.variance > 0 ? `+${item.variance}` : item.variance}
                      </TableCell>
                      <TableCell className={getVarianceColor(item.variance)}>
                        {item.variancePercent > 0 ? `+${item.variancePercent.toFixed(1)}%` : `${item.variancePercent.toFixed(1)}%`}
                      </TableCell>
                      <TableCell>${item.unitCost.toFixed(2)}</TableCell>
                      <TableCell className={getVarianceColor(item.varianceValue)}>
                        ${item.varianceValue.toFixed(2)}
                      </TableCell>
                      <TableCell>
                        <Badge className={getStatusColor(item.status)}>
                          {item.status.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell className="max-w-xs truncate" title={item.notes}>
                        {item.notes}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Count Form Dialog */}
      <Dialog open={isFormOpen} onOpenChange={setIsFormOpen}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>
              {editingCount ? 'Edit Stock Count' : 'Create New Stock Count'}
            </DialogTitle>
          </DialogHeader>
          <div className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <Label htmlFor="type">Count Type</Label>
                <Select value={editingCount?.type || ''} onValueChange={() => {}}>
                  <SelectTrigger>
                    <SelectValue placeholder="Select count type" />
                  </SelectTrigger>
                  <SelectContent>
                    {countTypes.map(type => (
                      <SelectItem key={type} value={type}>{type.replace('_', ' ')}</SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <div>
                <Label htmlFor="warehouse">Warehouse</Label>
                <Input placeholder="Warehouse name" />
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <Label htmlFor="location">Location</Label>
                <Input placeholder="Location name" />
              </div>
              <div>
                <Label htmlFor="assignedTo">Assigned To</Label>
                <Input placeholder="Assignee name" />
              </div>
            </div>
            <div>
              <Label htmlFor="plannedDate">Planned Date</Label>
              <Input type="date" />
            </div>
            <div>
              <Label htmlFor="notes">Notes</Label>
              <Textarea placeholder="Count notes and instructions" />
            </div>
            <div className="flex justify-end gap-2">
              <Button variant="outline" onClick={() => setIsFormOpen(false)}>
                Cancel
              </Button>
              <Button onClick={() => handleFormSubmit({})}>
                {editingCount ? 'Update' : 'Create'} Count
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>

      {/* Counting Interface Dialog */}
      <Dialog open={isCountingOpen} onOpenChange={setIsCountingOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Counting Interface - {selectedCount?.countNumber}</DialogTitle>
          </DialogHeader>
          {selectedCount && (
            <div className="space-y-4">
              <div className="grid grid-cols-3 gap-4">
                <Card>
                  <CardHeader className="pb-2">
                    <CardTitle className="text-sm">Progress</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="text-2xl font-bold">{selectedCount.countedItems}/{selectedCount.totalItems}</div>
                    <Progress value={getProgressPercentage(selectedCount)} className="mt-2" />
                  </CardContent>
                </Card>
                <Card>
                  <CardHeader className="pb-2">
                    <CardTitle className="text-sm">Variance Items</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="text-2xl font-bold text-red-600">{selectedCount.varianceItems}</div>
                    <p className="text-xs text-muted-foreground">Items with differences</p>
                  </CardContent>
                </Card>
                <Card>
                  <CardHeader className="pb-2">
                    <CardTitle className="text-sm">Status</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <Badge className={getStatusColor(selectedCount.status)}>
                      {selectedCount.status.replace('_', ' ')}
                    </Badge>
                  </CardContent>
                </Card>
              </div>

              <div className="space-y-2">
                <h4 className="font-medium">Count Items</h4>
                <div className="space-y-2">
                  {countItems.map(item => (
                    <div key={item.id} className="p-3 border rounded-lg">
                      <div className="flex items-center justify-between mb-2">
                        <div>
                          <div className="font-medium">{item.productName}</div>
                          <div className="text-sm text-muted-foreground">{item.productCode}</div>
                        </div>
                        <div className="text-right">
                          <div className="text-sm">Expected: {item.expectedQuantity}</div>
                          <div className="text-sm">Unit Cost: ${item.unitCost}</div>
                        </div>
                      </div>
                      <div className="flex items-center gap-4">
                        <div className="flex-1">
                          <Label htmlFor={`count-${item.id}`}>Counted Quantity</Label>
                          <Input
                            id={`count-${item.id}`}
                            type="number"
                            value={item.countedQuantity}
                            onChange={(e) => {
                              const newQty = parseInt(e.target.value) || 0
                              handleCountItem(item.id, newQty, item.notes)
                            }}
                            min="0"
                          />
                        </div>
                        <div className="flex-1">
                          <Label htmlFor={`notes-${item.id}`}>Notes</Label>
                          <Input
                            id={`notes-${item.id}`}
                            value={item.notes}
                            onChange={(e) => {
                              handleCountItem(item.id, item.countedQuantity, e.target.value)
                            }}
                            placeholder="Count notes"
                          />
                        </div>
                        <div className="text-right">
                          <div className={`font-medium ${getVarianceColor(item.variance)}`}>
                            Variance: {item.variance > 0 ? `+${item.variance}` : item.variance}
                          </div>
                          <div className={`text-sm ${getVarianceColor(item.varianceValue)}`}>
                            ${item.varianceValue.toFixed(2)}
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div className="flex justify-between items-center pt-4 border-t">
                <div className="text-sm text-muted-foreground">
                  Total Variance Value: ${Math.abs(totalVarianceValue).toFixed(2)}
                </div>
                <div className="flex gap-2">
                  <Button variant="outline" onClick={() => setIsCountingOpen(false)}>
                    Save Progress
                  </Button>
                  <Button onClick={() => {
                    handleCompleteCount(selectedCount.id)
                    setIsCountingOpen(false)
                  }}>
                    Complete Count
                  </Button>
                </div>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>

      {/* Count Details Dialog */}
      {selectedCount && !isCountingOpen && (
        <Dialog open={!!selectedCount} onOpenChange={() => setSelectedCount(null)}>
          <DialogContent className="max-w-4xl">
            <DialogHeader>
              <DialogTitle>Count Details - {selectedCount.countNumber}</DialogTitle>
            </DialogHeader>
            <div className="space-y-6">
              {/* Count Header */}
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <h4 className="font-medium mb-2">Count Information</h4>
                  <div className="space-y-1 text-sm">
                    <p><span className="font-medium">Type:</span> 
                      <Badge className={`ml-2 ${getTypeColor(selectedCount.type)}`}>
                        {selectedCount.type.replace('_', ' ')}
                      </Badge>
                    </p>
                    <p><span className="font-medium">Status:</span> 
                      <Badge className={`ml-2 ${getStatusColor(selectedCount.status)}`}>
                        {selectedCount.status.replace('_', ' ')}
                      </Badge>
                    </p>
                    <p><span className="font-medium">Warehouse:</span> {selectedCount.warehouseName}</p>
                    <p><span className="font-medium">Location:</span> {selectedCount.locationName}</p>
                  </div>
                </div>
                <div>
                  <h4 className="font-medium mb-2">Assignment & Dates</h4>
                  <div className="space-y-1 text-sm">
                    <p><span className="font-medium">Assigned To:</span> {selectedCount.assignedTo}</p>
                    <p><span className="font-medium">Planned Date:</span> {selectedCount.plannedDate}</p>
                    {selectedCount.startDate && (
                      <p><span className="font-medium">Started:</span> {selectedCount.startDate}</p>
                    )}
                    {selectedCount.completedDate && (
                      <p><span className="font-medium">Completed:</span> {selectedCount.completedDate}</p>
                    )}
                  </div>
                </div>
              </div>

              {/* Count Summary */}
              <div className="grid grid-cols-3 gap-4">
                <Card>
                  <CardHeader className="pb-2">
                    <CardTitle className="text-sm">Total Items</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="text-2xl font-bold">{selectedCount.totalItems}</div>
                  </CardContent>
                </Card>
                <Card>
                  <CardHeader className="pb-2">
                    <CardTitle className="text-sm">Counted Items</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="text-2xl font-bold text-blue-600">{selectedCount.countedItems}</div>
                  </CardContent>
                </Card>
                <Card>
                  <CardHeader className="pb-2">
                    <CardTitle className="text-sm">Variance Items</CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="text-2xl font-bold text-red-600">{selectedCount.varianceItems}</div>
                  </CardContent>
                </Card>
              </div>

              {/* Count Notes */}
              <div>
                <h4 className="font-medium mb-2">Notes</h4>
                <p className="text-sm text-muted-foreground">{selectedCount.notes}</p>
              </div>
            </div>
          </DialogContent>
        </Dialog>
      )}
    </div>
  )
}

export default StockCountingInterface
