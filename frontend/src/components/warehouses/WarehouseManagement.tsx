import React, { useState, useEffect } from 'react'
import { Plus, Search, MapPin, Building2, Package, Users, Truck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '@/components/ui/dialog'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { warehouseApi, Warehouse as ApiWarehouse } from '@/services/warehouseApi'
import { useToast } from '@/hooks/use-toast'
import WarehouseForm from './WarehouseForm'

interface Warehouse extends ApiWarehouse {
  type?: 'DISTRIBUTION' | 'PRODUCTION' | 'COLD_STORAGE' | 'HAZARDOUS' | 'BONDED' | 'RETAIL'
  status?: 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE' | 'CLOSED'
  city?: string
  state?: string
  country?: string
  totalArea?: number
  totalAreaUnit?: string
  storageCapacity?: number
  storageCapacityUnit?: string
  managerName?: string
  phone?: string
  email?: string
  locations?: Location[]
  lastUpdated?: string
}

interface Location {
  id: string
  code: string
  name: string
  type: 'STORAGE' | 'PICKING' | 'RECEIVING' | 'SHIPPING' | 'COLD_STORAGE' | 'HAZARDOUS'
  status: 'ACTIVE' | 'INACTIVE' | 'MAINTENANCE'
  area: number
  areaUnit: string
  capacity: number
  capacityUnit: string
  currentUtilization: number
}

const WarehouseManagement: React.FC = () => {
  const queryClient = useQueryClient()
  const { toast } = useToast()
  const [filteredWarehouses, setFilteredWarehouses] = useState<Warehouse[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [typeFilter, setTypeFilter] = useState('all')
  const [statusFilter, setStatusFilter] = useState('all')
  const [isFormOpen, setIsFormOpen] = useState(false)
  const [editingWarehouse, setEditingWarehouse] = useState<Warehouse | null>(null)
  const [selectedWarehouse, setSelectedWarehouse] = useState<Warehouse | null>(null)

  // Fetch warehouses from API
  const {
    data: warehouses = [],
    isLoading,
    error,
    refetch
  } = useQuery({
    queryKey: ['warehouses'],
    queryFn: () => {
      console.log('Fetching warehouses...')
      return warehouseApi.getWarehouses()
    },
    staleTime: 2 * 60 * 1000,
    gcTime: 5 * 60 * 1000,
  })

  // Debug warehouses
  console.log('Warehouses Debug:', {
    warehouses: warehouses.length,
    isLoading,
    error,
    warehousesData: warehouses
  })

  // Filter warehouses based on search and filters
  useEffect(() => {
    let filtered = warehouses

    if (searchTerm) {
      filtered = filtered.filter(warehouse =>
        warehouse.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        warehouse.code.toLowerCase().includes(searchTerm.toLowerCase()) ||
        (warehouse.city && warehouse.city.toLowerCase().includes(searchTerm.toLowerCase())) ||
        (warehouse.contactPerson && warehouse.contactPerson.toLowerCase().includes(searchTerm.toLowerCase()))
      )
    }

    if (typeFilter && typeFilter !== 'all') {
      filtered = filtered.filter(warehouse => warehouse.type === typeFilter)
    }

    if (statusFilter && statusFilter !== 'all') {
      const isActive = statusFilter === 'ACTIVE'
      filtered = filtered.filter(warehouse => warehouse.isActive === isActive)
    }

    setFilteredWarehouses(filtered)
  }, [warehouses, searchTerm, typeFilter, statusFilter])

  const handleAddWarehouse = () => {
    setEditingWarehouse(null)
    setIsFormOpen(true)
  }

  const handleEditWarehouse = (warehouse: Warehouse) => {
    setEditingWarehouse(warehouse)
    setIsFormOpen(true)
  }

  // Delete warehouse mutation
  const deleteWarehouseMutation = useMutation({
    mutationFn: (warehouseId: string) => warehouseApi.deleteWarehouse(warehouseId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
      toast({
        title: "Success",
        description: "Warehouse deleted successfully",
      })
    },
    onError: (error: any) => {
      toast({
        title: "Error",
        description: error.message || "Failed to delete warehouse",
        variant: "destructive",
      })
    }
  })

  const handleDeleteWarehouse = (warehouseId: string) => {
    deleteWarehouseMutation.mutate(warehouseId)
    if (selectedWarehouse?.id === warehouseId) {
      setSelectedWarehouse(null)
    }
  }

  // Create/Update warehouse mutation
  const saveWarehouseMutation = useMutation({
    mutationFn: (warehouseData: any) => {
    if (editingWarehouse) {
        return warehouseApi.updateWarehouse(editingWarehouse.id, warehouseData)
    } else {
        return warehouseApi.createWarehouse(warehouseData)
      }
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['warehouses'] })
      toast({
        title: "Success",
        description: editingWarehouse ? "Warehouse updated successfully" : "Warehouse created successfully",
      })
    },
    onError: (error: any) => {
      toast({
        title: "Error",
        description: error.message || "Failed to save warehouse",
        variant: "destructive",
      })
    }
  })

  const handleFormSubmit = (warehouseData: any) => {
    saveWarehouseMutation.mutate(warehouseData)
    setIsFormOpen(false)
    setEditingWarehouse(null)
  }

  const getTypeIcon = (type: string) => {
    switch (type) {
      case 'DISTRIBUTION':
        return <Truck className="h-4 w-4" />
      case 'PRODUCTION':
        return <Package className="h-4 w-4" />
      case 'COLD_STORAGE':
        return <Building2 className="h-4 w-4" />
      case 'HAZARDOUS':
        return <Building2 className="h-4 w-4" />
      case 'BONDED':
        return <Building2 className="h-4 w-4" />
      case 'RETAIL':
        return <Building2 className="h-4 w-4" />
      default:
        return <Building2 className="h-4 w-4" />
    }
  }

  const getStatusColor = (isActive: boolean) => {
    return isActive ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
  }

  const getUtilizationColor = (utilization: number) => {
    if (utilization >= 90) return 'text-red-600'
    if (utilization >= 75) return 'text-orange-600'
    if (utilization >= 50) return 'text-yellow-600'
    return 'text-green-600'
  }

  const warehouseTypes = ['DISTRIBUTION', 'PRODUCTION', 'COLD_STORAGE', 'HAZARDOUS', 'BONDED', 'RETAIL']
  const warehouseStatuses = ['ACTIVE', 'INACTIVE']

  if (isLoading) {
    return (
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold tracking-tight">Warehouse Management</h1>
            <p className="text-muted-foreground">
              Manage warehouse locations, capacity, and operations
            </p>
          </div>
        </div>
        <Card>
          <CardContent className="flex items-center justify-center h-64">
            <div className="text-center text-muted-foreground">
              <Building2 className="h-12 w-12 mx-auto mb-4 opacity-50" />
              <p>Loading warehouses...</p>
            </div>
          </CardContent>
        </Card>
      </div>
    )
  }

  if (error) {
    return (
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold tracking-tight">Warehouse Management</h1>
            <p className="text-muted-foreground">
              Manage warehouse locations, capacity, and operations
            </p>
          </div>
        </div>
        <Card>
          <CardContent className="flex items-center justify-center h-64">
            <div className="text-center text-muted-foreground">
              <Building2 className="h-12 w-12 mx-auto mb-4 opacity-50" />
              <p>Error loading warehouses. Please try again.</p>
              <Button onClick={() => refetch()} className="mt-4">
                Retry
              </Button>
            </div>
          </CardContent>
        </Card>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Warehouse Management</h1>
          <p className="text-muted-foreground">
            Manage warehouse locations, capacity, and operations
          </p>
        </div>
        <Button onClick={handleAddWarehouse}>
          <Plus className="h-4 w-4 mr-2" />
          Add Warehouse
        </Button>
      </div>

      {/* Filters and Search */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4 items-center">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
                <Input
                  placeholder="Search warehouses by name, code, city, or manager..."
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
                {warehouseTypes.map(type => (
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
                {warehouseStatuses.map(status => (
                  <SelectItem key={status} value={status}>{status}</SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Main Content */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Warehouse List */}
        <div className="lg:col-span-1">
          <Card>
            <CardHeader>
              <CardTitle>Warehouses</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                {filteredWarehouses.map(warehouse => (
                  <div
                    key={warehouse.id}
                    className={`p-3 rounded-lg border cursor-pointer transition-colors ${
                      selectedWarehouse?.id === warehouse.id
                        ? 'border-primary bg-primary/5'
                        : 'border-border hover:border-primary/50'
                    }`}
                    onClick={() => setSelectedWarehouse(warehouse)}
                  >
                    <div className="flex items-start justify-between">
                      <div className="flex items-center gap-2">
                        {getTypeIcon(warehouse.type)}
                        <div>
                          <h4 className="font-medium text-sm">{warehouse.name}</h4>
                          <p className="text-xs text-muted-foreground">{warehouse.code}</p>
                        </div>
                      </div>
                      <Badge className={getStatusColor(warehouse.isActive)}>
                        {warehouse.isActive ? 'ACTIVE' : 'INACTIVE'}
                      </Badge>
                    </div>
                    <div className="mt-2 text-xs text-muted-foreground">
                      <p>{warehouse.city}, {warehouse.state}</p>
                      <p>Manager: {warehouse.contactPerson}</p>
                    </div>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Warehouse Details */}
        <div className="lg:col-span-2">
          {selectedWarehouse ? (
            <div className="space-y-6">
              {/* Warehouse Overview */}
              <Card>
                <CardHeader>
                  <div className="flex justify-between items-start">
                    <div>
                      <CardTitle className="flex items-center gap-2">
                        {getTypeIcon(selectedWarehouse.type)}
                        {selectedWarehouse.name}
                      </CardTitle>
                      <p className="text-muted-foreground">{selectedWarehouse.code}</p>
                    </div>
                    <div className="flex gap-2">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => handleEditWarehouse(selectedWarehouse)}
                      >
                        Edit
                      </Button>
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => handleDeleteWarehouse(selectedWarehouse.id)}
                      >
                        Delete
                      </Button>
                    </div>
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    <div className="text-center">
                      <div className="text-2xl font-bold">{selectedWarehouse.totalArea || 'N/A'}</div>
                      <div className="text-xs text-muted-foreground">
                        {selectedWarehouse.totalAreaUnit || 'SQ_FT'} Total Area
                      </div>
                    </div>
                    <div className="text-center">
                      <div className="text-2xl font-bold">{selectedWarehouse.storageCapacity || 'N/A'}</div>
                      <div className="text-xs text-muted-foreground">
                        {selectedWarehouse.storageCapacityUnit || 'PALLETS'} Capacity
                      </div>
                    </div>
                    <div className="text-center">
                      <div className="text-2xl font-bold">{selectedWarehouse.locations?.length || 0}</div>
                      <div className="text-xs text-muted-foreground">Locations</div>
                    </div>
                    <div className="text-center">
                      <div className="text-2xl font-bold">{selectedWarehouse.locations?.filter(l => l.status === 'ACTIVE').length || 0}</div>
                      <div className="text-xs text-muted-foreground">Active Locations</div>
                    </div>
                  </div>
                </CardContent>
              </Card>

              {/* Locations */}
              <Card>
                <CardHeader>
                  <div className="flex justify-between items-center">
                    <CardTitle>Locations</CardTitle>
                    <Button size="sm">
                      <Plus className="h-4 w-4 mr-2" />
                      Add Location
                    </Button>
                  </div>
                </CardHeader>
                <CardContent>
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Code</TableHead>
                        <TableHead>Name</TableHead>
                        <TableHead>Type</TableHead>
                        <TableHead>Status</TableHead>
                        <TableHead>Area</TableHead>
                        <TableHead>Capacity</TableHead>
                        <TableHead>Utilization</TableHead>
                        <TableHead>Actions</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {selectedWarehouse.locations?.map(location => (
                        <TableRow key={location.id}>
                          <TableCell className="font-medium">{location.code}</TableCell>
                          <TableCell>{location.name}</TableCell>
                          <TableCell>
                            <Badge variant="outline">
                              {location.type.replace('_', ' ')}
                            </Badge>
                          </TableCell>
                          <TableCell>
                            <Badge className={getStatusColor(location.status)}>
                              {location.status}
                            </Badge>
                          </TableCell>
                          <TableCell>
                            {location.area} {location.areaUnit}
                          </TableCell>
                          <TableCell>
                            {location.capacity} {location.capacityUnit}
                          </TableCell>
                          <TableCell>
                            <span className={getUtilizationColor(location.currentUtilization)}>
                              {location.currentUtilization}%
                            </span>
                          </TableCell>
                          <TableCell>
                            <Button variant="outline" size="sm">
                              Edit
                            </Button>
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </CardContent>
              </Card>

              {/* Warehouse Information */}
              <Card>
                <CardHeader>
                  <CardTitle>Warehouse Information</CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                      <h4 className="font-medium mb-2">Contact Information</h4>
                      <div className="space-y-1 text-sm">
                        <p><span className="font-medium">Manager:</span> {selectedWarehouse.contactPerson}</p>
                        <p><span className="font-medium">Phone:</span> {selectedWarehouse.phone}</p>
                        <p><span className="font-medium">Email:</span> {selectedWarehouse.email}</p>
                      </div>
                    </div>
                    <div>
                      <h4 className="font-medium mb-2">Address</h4>
                      <div className="space-y-1 text-sm">
                        <p>{selectedWarehouse.city}, {selectedWarehouse.state}</p>
                        <p>{selectedWarehouse.country}</p>
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </div>
          ) : (
            <Card>
              <CardContent className="flex items-center justify-center h-64">
                <div className="text-center text-muted-foreground">
                  <Building2 className="h-12 w-12 mx-auto mb-4 opacity-50" />
                  <p>Select a warehouse to view details</p>
                </div>
              </CardContent>
            </Card>
          )}
        </div>
      </div>

      {/* Warehouse Form Dialog */}
      <Dialog open={isFormOpen} onOpenChange={setIsFormOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>
              {editingWarehouse ? 'Edit Warehouse' : 'Add New Warehouse'}
            </DialogTitle>
          </DialogHeader>
          <WarehouseForm
            warehouse={editingWarehouse}
            onSubmit={handleFormSubmit}
            onCancel={() => setIsFormOpen(false)}
          />
        </DialogContent>
      </Dialog>
    </div>
  )
}

export default WarehouseManagement
