import React from 'react'
import { 
  TrendingUp, 
  TrendingDown, 
  Package, 
  DollarSign, 
  ShoppingCart, 
  Truck, 
  AlertTriangle,
  CheckCircle,
  Clock,
  BarChart3
} from 'lucide-react'

interface DashboardMetrics {
  totalProducts: number
  totalInventoryValue: number
  lowStockItems: number
  outOfStockItems: number
  pendingPurchaseOrders: number
  pendingSalesOrders: number
  monthlyRevenue: number
  monthlyExpenses: number
  inventoryTurnover: number
  orderFulfillmentRate: number
}

interface DashboardSummaryProps {
  metrics: DashboardMetrics
  isLoading?: boolean
  currency?: string
}

const DashboardSummary: React.FC<DashboardSummaryProps> = ({ 
  metrics, 
  isLoading = false,
  currency = 'USD'
}) => {
  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: currency
    }).format(amount)
  }

  const formatPercentage = (value: number) => {
    return `${value.toFixed(1)}%`
  }

  const getMetricIcon = (metricName: string) => {
    switch (metricName) {
      case 'totalProducts':
        return <Package className="h-6 w-6 text-blue-600" />
      case 'totalInventoryValue':
        return <DollarSign className="h-6 w-6 text-green-600" />
      case 'lowStockItems':
        return <AlertTriangle className="h-6 w-6 text-yellow-600" />
      case 'outOfStockItems':
        return <AlertTriangle className="h-6 w-6 text-red-600" />
      case 'pendingPurchaseOrders':
        return <ShoppingCart className="h-6 w-6 text-purple-600" />
      case 'pendingSalesOrders':
        return <Truck className="h-6 w-6 text-indigo-600" />
      case 'monthlyRevenue':
        return <TrendingUp className="h-6 w-6 text-green-600" />
      case 'monthlyExpenses':
        return <TrendingDown className="h-6 w-6 text-red-600" />
      case 'inventoryTurnover':
        return <BarChart3 className="h-6 w-6 text-blue-600" />
      case 'orderFulfillmentRate':
        return <CheckCircle className="h-6 w-6 text-green-600" />
      default:
        return <BarChart3 className="h-6 w-6 text-gray-600" />
    }
  }

  const getMetricColor = (metricName: string, value: number) => {
    switch (metricName) {
      case 'lowStockItems':
      case 'outOfStockItems':
        return value > 0 ? 'text-red-600' : 'text-green-600'
      case 'monthlyRevenue':
        return 'text-green-600'
      case 'monthlyExpenses':
        return 'text-red-600'
      case 'orderFulfillmentRate':
        return value >= 95 ? 'text-green-600' : value >= 80 ? 'text-yellow-600' : 'text-red-600'
      default:
        return 'text-gray-600'
    }
  }

  const getMetricTrend = (metricName: string, value: number) => {
    switch (metricName) {
      case 'lowStockItems':
      case 'outOfStockItems':
        return value > 0 ? <TrendingUp className="h-4 w-4 text-red-500" /> : <TrendingDown className="h-4 w-4 text-green-500" />
      case 'monthlyRevenue':
        return <TrendingUp className="h-4 w-4 text-green-500" />
      case 'monthlyExpenses':
        return <TrendingDown className="h-4 w-4 text-red-500" />
      case 'orderFulfillmentRate':
        return value >= 95 ? <TrendingUp className="h-4 w-4 text-green-500" /> : <TrendingDown className="h-4 w-4 text-red-500" />
      default:
        return null
    }
  }

  if (isLoading) {
    return (
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {[...Array(8)].map((_, i) => (
          <div key={i} className="bg-white dark:bg-gray-800 rounded-lg shadow border border-gray-200 dark:border-gray-700 p-6">
            <div className="animate-pulse space-y-3">
              <div className="h-6 bg-gray-200 dark:bg-gray-700 rounded w-1/3"></div>
              <div className="h-8 bg-gray-200 dark:bg-gray-700 rounded w-1/2"></div>
              <div className="h-4 bg-gray-200 dark:bg-gray-700 rounded w-2/3"></div>
            </div>
          </div>
        ))}
      </div>
    )
  }

  const metricCards = [
    {
      name: 'totalProducts',
      label: 'Total Products',
      value: metrics.totalProducts,
      format: (value: number) => value.toLocaleString(),
      description: 'Active products in catalog'
    },
    {
      name: 'totalInventoryValue',
      label: 'Inventory Value',
      value: metrics.totalInventoryValue,
      format: formatCurrency,
      description: 'Total value of current stock'
    },
    {
      name: 'lowStockItems',
      label: 'Low Stock Items',
      value: metrics.lowStockItems,
      format: (value: number) => value.toLocaleString(),
      description: 'Items below reorder point'
    },
    {
      name: 'outOfStockItems',
      label: 'Out of Stock',
      value: metrics.outOfStockItems,
      format: (value: number) => value.toLocaleString(),
      description: 'Items with zero quantity'
    },
    {
      name: 'pendingPurchaseOrders',
      label: 'Pending POs',
      value: metrics.pendingPurchaseOrders,
      format: (value: number) => value.toLocaleString(),
      description: 'Open purchase orders'
    },
    {
      name: 'pendingSalesOrders',
      label: 'Pending SOs',
      value: metrics.pendingSalesOrders,
      format: (value: number) => value.toLocaleString(),
      description: 'Open sales orders'
    },
    {
      name: 'monthlyRevenue',
      label: 'Monthly Revenue',
      value: metrics.monthlyRevenue,
      format: formatCurrency,
      description: 'Revenue this month'
    },
    {
      name: 'monthlyExpenses',
      label: 'Monthly Expenses',
      value: metrics.monthlyExpenses,
      format: formatCurrency,
      description: 'Expenses this month'
    },
    {
      name: 'inventoryTurnover',
      label: 'Inventory Turnover',
      value: metrics.inventoryTurnover,
      format: (value: number) => value.toFixed(2),
      description: 'Annual inventory turns'
    },
    {
      name: 'orderFulfillmentRate',
      label: 'Fulfillment Rate',
      value: metrics.orderFulfillmentRate,
      format: formatPercentage,
      description: 'Orders fulfilled on time'
    }
  ]

  return (
    <div className="space-y-6">
      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {metricCards.slice(0, 8).map((metric) => (
          <div
            key={metric.name}
            className="bg-white dark:bg-gray-800 rounded-lg shadow border border-gray-200 dark:border-gray-700 p-6 hover:shadow-lg transition-shadow"
          >
            <div className="flex items-center justify-between mb-4">
              <div className="p-2 bg-gray-100 dark:bg-gray-700 rounded-lg">
                {getMetricIcon(metric.name)}
              </div>
              {getMetricTrend(metric.name, metric.value)}
            </div>
            
            <div className="mb-2">
              <p className="text-2xl font-bold text-gray-900 dark:text-white">
                {metric.format(metric.value)}
              </p>
              <p className={`text-sm font-medium ${getMetricColor(metric.name, metric.value)}`}>
                {metric.label}
              </p>
            </div>
            
            <p className="text-xs text-gray-500 dark:text-gray-400">
              {metric.description}
            </p>
          </div>
        ))}
      </div>

      {/* Additional Metrics */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        {metricCards.slice(8).map((metric) => (
          <div
            key={metric.name}
            className="bg-white dark:bg-gray-800 rounded-lg shadow border border-gray-200 dark:border-gray-700 p-6 hover:shadow-lg transition-shadow"
          >
            <div className="flex items-center justify-between mb-4">
              <div className="p-2 bg-gray-100 dark:bg-gray-700 rounded-lg">
                {getMetricIcon(metric.name)}
              </div>
              {getMetricTrend(metric.name, metric.value)}
            </div>
            
            <div className="mb-2">
              <p className="text-2xl font-bold text-gray-900 dark:text-white">
                {metric.format(metric.value)}
              </p>
              <p className={`text-sm font-medium ${getMetricColor(metric.name, metric.value)}`}>
                {metric.label}
              </p>
            </div>
            
            <p className="text-xs text-gray-500 dark:text-gray-400">
              {metric.description}
            </p>
          </div>
        ))}
      </div>

      {/* Quick Actions */}
      <div className="bg-white dark:bg-gray-800 rounded-lg shadow border border-gray-200 dark:border-gray-700 p-6">
        <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">
          Quick Actions
        </h3>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <button className="flex items-center justify-center space-x-2 p-4 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg hover:bg-blue-100 dark:hover:bg-blue-900/30 transition-colors">
            <ShoppingCart className="h-5 w-5 text-blue-600" />
            <span className="text-sm font-medium text-blue-900 dark:text-blue-100">Create PO</span>
          </button>
          
          <button className="flex items-center justify-center space-x-2 p-4 bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 rounded-lg hover:bg-green-100 dark:hover:bg-green-900/30 transition-colors">
            <Truck className="h-5 w-5 text-green-600" />
            <span className="text-sm font-medium text-green-900 dark:text-green-100">Receive Goods</span>
          </button>
          
          <button className="flex items-center justify-center space-x-2 p-4 bg-purple-50 dark:bg-purple-900/20 border border-purple-200 dark:border-purple-800 rounded-lg hover:bg-purple-100 dark:hover:bg-purple-900/30 transition-colors">
            <BarChart3 className="h-5 w-5 text-purple-600" />
            <span className="text-sm font-medium text-purple-900 dark:text-purple-100">View Reports</span>
          </button>
        </div>
      </div>

      {/* Alerts Summary */}
      <div className="bg-white dark:bg-gray-800 rounded-lg shadow border border-gray-200 dark:border-gray-700 p-6">
        <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">
          Alerts & Notifications
        </h3>
        <div className="space-y-3">
          {metrics.lowStockItems > 0 && (
            <div className="flex items-center space-x-3 p-3 bg-yellow-50 dark:bg-yellow-900/20 border border-yellow-200 dark:border-yellow-800 rounded-lg">
              <AlertTriangle className="h-5 w-5 text-yellow-600" />
              <div>
                <p className="text-sm font-medium text-yellow-900 dark:text-yellow-100">
                  Low Stock Alert
                </p>
                <p className="text-xs text-yellow-700 dark:text-yellow-200">
                  {metrics.lowStockItems} items are below reorder point
                </p>
              </div>
            </div>
          )}
          
          {metrics.outOfStockItems > 0 && (
            <div className="flex items-center space-x-3 p-3 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg">
              <AlertTriangle className="h-5 w-5 text-red-600" />
              <div>
                <p className="text-sm font-medium text-red-900 dark:text-red-100">
                  Out of Stock Alert
                </p>
                <p className="text-xs text-red-700 dark:text-red-200">
                  {metrics.outOfStockItems} items are completely out of stock
                </p>
              </div>
            </div>
          )}
          
          {metrics.pendingPurchaseOrders > 0 && (
            <div className="flex items-center space-x-3 p-3 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg">
              <Clock className="h-5 w-5 text-blue-600" />
              <div>
                <p className="text-sm font-medium text-blue-900 dark:text-blue-100">
                  Pending Purchase Orders
                </p>
                <p className="text-xs text-blue-700 dark:text-blue-200">
                  {metrics.pendingPurchaseOrders} orders awaiting processing
                </p>
              </div>
            </div>
          )}
          
          {metrics.pendingSalesOrders > 0 && (
            <div className="flex items-center space-x-3 p-3 bg-indigo-50 dark:bg-indigo-900/20 border border-indigo-200 dark:border-indigo-800 rounded-lg">
              <Clock className="h-5 w-5 text-indigo-600" />
              <div>
                <p className="text-sm font-medium text-indigo-900 dark:text-indigo-100">
                  Pending Sales Orders
                </p>
                <p className="text-xs text-indigo-700 dark:text-indigo-200">
                  {metrics.pendingSalesOrders} orders awaiting fulfillment
                </p>
              </div>
            </div>
          )}
          
          {metrics.lowStockItems === 0 && metrics.outOfStockItems === 0 && (
            <div className="flex items-center space-x-3 p-3 bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 rounded-lg">
              <CheckCircle className="h-5 w-5 text-green-600" />
              <div>
                <p className="text-sm font-medium text-green-900 dark:text-green-100">
                  All Systems Operational
                </p>
                <p className="text-xs text-green-700 dark:text-green-200">
                  No critical alerts at this time
                </p>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

export default DashboardSummary
