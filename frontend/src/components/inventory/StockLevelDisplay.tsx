import React from 'react'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { 
  Package, 
  AlertTriangle, 
  CheckCircle, 
  TrendingUp, 
  TrendingDown,
  RefreshCw,
  Eye
} from 'lucide-react'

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
}

interface StockLevelDisplayProps {
  stockItems?: StockItem[]
  isLoading?: boolean
  onRefresh?: () => void
  onViewDetails?: (stockItem: StockItem) => void
  onAdjustStock?: (stockItem: StockItem) => void
}

const StockLevelDisplay: React.FC<StockLevelDisplayProps> = ({
  stockItems = [],
  isLoading = false,
  onRefresh,
  onViewDetails,
  onAdjustStock
}) => {
  const getStockStatus = (stockItem: StockItem) => {
    if (stockItem.quantity === 0) return 'OUT_OF_STOCK'
    if (stockItem.quantity <= stockItem.reservedQuantity) return 'LOW_STOCK'
    if (stockItem.quantity > stockItem.availableQuantity * 1.5) return 'OVERSTOCK'
    return 'IN_STOCK'
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'IN_STOCK': return 'bg-green-100 text-green-800'
      case 'LOW_STOCK': return 'bg-yellow-100 text-yellow-800'
      case 'OUT_OF_STOCK': return 'bg-red-100 text-red-800'
      case 'OVERSTOCK': return 'bg-blue-100 text-blue-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'IN_STOCK': return <CheckCircle className="h-4 w-4" />
      case 'LOW_STOCK': return <AlertTriangle className="h-4 w-4" />
      case 'OUT_OF_STOCK': return <AlertTriangle className="h-4 w-4" />
      case 'OVERSTOCK': return <TrendingUp className="h-4 w-4" />
      default: return <Package className="h-4 w-4" />
    }
  }

  const calculateTotalValue = () => {
    return stockItems.reduce((total, item) => total + (item.quantity * item.unitCost), 0)
  }

  const getStockSummary = () => {
    const totalItems = stockItems.length
    const inStock = stockItems.filter(item => getStockStatus(item) === 'IN_STOCK').length
    const lowStock = stockItems.filter(item => getStockStatus(item) === 'LOW_STOCK').length
    const outOfStock = stockItems.filter(item => getStockStatus(item) === 'OUT_OF_STOCK').length
    const overstock = stockItems.filter(item => getStockStatus(item) === 'OVERSTOCK').length

    return { totalItems, inStock, lowStock, outOfStock, overstock }
  }

  const summary = getStockSummary()
  const totalValue = calculateTotalValue()

  if (isLoading) {
    return (
      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h2 className="text-2xl font-bold">Stock Levels</h2>
          <div className="animate-spin rounded-full h-6 w-6 border-b-2 border-gray-900"></div>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {[...Array(4)].map((_, i) => (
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
          <h2 className="text-2xl font-bold">Stock Levels</h2>
          <p className="text-gray-600">Real-time inventory monitoring and status</p>
        </div>
        <div className="flex gap-2">
          <Button
            variant="outline"
            size="sm"
            onClick={onRefresh}
            disabled={isLoading}
          >
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
        </div>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <Package className="h-5 w-5 text-gray-600" />
              <span className="text-sm font-medium text-gray-600">Total Items</span>
            </div>
            <p className="text-2xl font-bold">{summary.totalItems}</p>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <CheckCircle className="h-5 w-5 text-green-600" />
              <span className="text-sm font-medium text-gray-600">In Stock</span>
            </div>
            <p className="text-2xl font-bold text-green-600">{summary.inStock}</p>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <AlertTriangle className="h-5 w-5 text-yellow-600" />
              <span className="text-sm font-medium text-gray-600">Low Stock</span>
            </div>
            <p className="text-2xl font-bold text-yellow-600">{summary.lowStock}</p>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <AlertTriangle className="h-5 w-5 text-red-600" />
              <span className="text-sm font-medium text-gray-600">Out of Stock</span>
            </div>
            <p className="text-2xl font-bold text-red-600">{summary.outOfStock}</p>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-6">
            <div className="flex items-center space-x-2">
              <TrendingUp className="h-5 w-5 text-blue-600" />
              <span className="text-sm font-medium text-gray-600">Total Value</span>
            </div>
            <p className="text-2xl font-bold text-blue-600">
              ${totalValue.toLocaleString()}
            </p>
          </CardContent>
        </Card>
      </div>

      {/* Stock Items Grid */}
      <Card>
        <CardHeader>
          <CardTitle>Stock Items</CardTitle>
        </CardHeader>
        <CardContent>
          {stockItems.length === 0 ? (
            <div className="text-center py-8">
              <Package className="h-12 w-12 text-gray-400 mx-auto mb-4" />
              <p className="text-gray-500">No stock items found</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {stockItems.map((stockItem) => {
                const status = getStockStatus(stockItem)
                return (
                  <Card key={stockItem.id} className="hover:shadow-md transition-shadow">
                    <CardContent className="p-4">
                      <div className="flex items-start justify-between mb-3">
                        <div className="flex-1">
                          <h4 className="font-semibold text-sm truncate">
                            {stockItem.productName}
                          </h4>
                          <p className="text-xs text-gray-500">{stockItem.productCode}</p>
                        </div>
                        <Badge className={getStatusColor(status)}>
                          <div className="flex items-center gap-1">
                            {getStatusIcon(status)}
                            <span className="text-xs">
                              {status.replace('_', ' ')}
                            </span>
                          </div>
                        </Badge>
                      </div>

                      <div className="space-y-2 text-sm">
                        <div className="flex justify-between">
                          <span className="text-gray-600">Warehouse:</span>
                          <span className="font-medium">{stockItem.warehouseName}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-gray-600">Location:</span>
                          <span className="font-medium">{stockItem.locationName}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-gray-600">Quantity:</span>
                          <span className="font-medium">{stockItem.quantity}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-gray-600">Available:</span>
                          <span className="font-medium">{stockItem.availableQuantity}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-gray-600">Reserved:</span>
                          <span className="font-medium">{stockItem.reservedQuantity}</span>
                        </div>
                        <div className="flex justify-between">
                          <span className="text-gray-600">Unit Cost:</span>
                          <span className="font-medium">${stockItem.unitCost}</span>
                        </div>
                      </div>

                      <div className="flex gap-2 mt-4">
                        <Button
                          variant="outline"
                          size="sm"
                          className="flex-1"
                          onClick={() => onViewDetails?.(stockItem)}
                        >
                          <Eye className="h-4 w-4 mr-2" />
                          View
                        </Button>
                        <Button
                          variant="outline"
                          size="sm"
                          className="flex-1"
                          onClick={() => onAdjustStock?.(stockItem)}
                        >
                          Adjust
                        </Button>
                      </div>
                    </CardContent>
                  </Card>
                )
              })}
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  )
}

export default StockLevelDisplay
