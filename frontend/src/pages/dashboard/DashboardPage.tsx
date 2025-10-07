import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { 
  Package, 
  Warehouse, 
  AlertTriangle,
  DollarSign,
  Users,
  ShoppingCart,
  Truck
} from 'lucide-react'

import { api } from '../../services/api'
import { useToast } from '@/hooks/use-toast'
import InventoryTrends from '@/components/reporting/InventoryTrends'

type StatsState = {
  totalProducts: number
  activeWarehouses: number
  stockValue: number
  lowStockItems: number
  activeUsers: number
  pendingOrders: number
}

const DashboardPage: React.FC = () => {
  const navigate = useNavigate()
  const { toast } = useToast()

  const [stats, setStats] = useState<StatsState | null>(null)
  const [activities, setActivities] = useState<any[]>([])
  const [loading, setLoading] = useState<boolean>(false)
  const [error, setError] = useState<string>('')

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        setLoading(true)
        setError('')

        const tenantId = localStorage.getItem('tenantId') || ''

        // 1) Aggregate stats
        const statsRes = await api.get('/v1/dashboard/stats')
        const s = statsRes?.data?.data || {}

        // Defensive extraction with fallbacks to support current BE map keys
        const extractNumber = (...keys: string[]) => {
          for (const key of keys) {
            const value = key.split('.').reduce<any>((acc, part) => (acc ? acc[part] : undefined), s)
            const num = typeof value === 'number' ? value : Number(value)
            if (!Number.isNaN(num) && num !== undefined) return num
          }
          return 0
        }

        // Map to UI KPIs with broad compatibility across possible BE payloads
        const newStats: StatsState = {
          // Some BE versions return only summary counters like totalMetrics; map them sensibly
          totalProducts: extractNumber('totalProducts', 'productsCount', 'productCount', 'totalMetrics'),
          activeWarehouses: extractNumber('activeWarehouses', 'warehousesActive', 'warehouseCount', 'activeDashboards'),
          stockValue: extractNumber('stockValue', 'inventoryValue', 'financialMetrics.totalStockValue'),
          lowStockItems: extractNumber('lowStockItems', 'inventoryMetrics.lowStockCount'),
          activeUsers: extractNumber('activeUsers', 'usersActive', 'userCount'),
          pendingOrders: extractNumber('pendingOrders', 'ordersPending', 'salesOrdersPending'),
        }

        setStats(newStats)

        // 2) Recent activities
        if (tenantId) {
          const activityRes = await api.get(`/v1/dashboard/activity/${tenantId}`)
          const acts = activityRes?.data?.data
          if (Array.isArray(acts)) {
            setActivities(acts)
          } else {
            setActivities([])
          }
        } else {
          setActivities([])
        }
      } catch (err: any) {
        setError(err?.message || 'Failed to load dashboard data')
      } finally {
        setLoading(false)
      }
    }

    fetchDashboardData()
  }, [])

  const recentActivities = activities

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Dashboard</h1>
        <p className="text-gray-600 dark:text-gray-400">Welcome to your inventory management dashboard</p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {([
          {
            name: 'Total Products',
            value: stats ? Intl.NumberFormat().format(stats.totalProducts) : (loading ? '...' : '0'),
            icon: Package,
            change: '',
            changeType: 'positive' as const,
          },
          {
            name: 'Active Warehouses',
            value: stats ? Intl.NumberFormat().format(stats.activeWarehouses) : (loading ? '...' : '0'),
            icon: Warehouse,
            change: '',
            changeType: 'positive' as const,
          },
          {
            name: 'Stock Value',
            value: stats ? `$${Intl.NumberFormat().format(stats.stockValue)}` : (loading ? '...' : '$0'),
            icon: DollarSign,
            change: '',
            changeType: 'positive' as const,
          },
          {
            name: 'Low Stock Items',
            value: stats ? Intl.NumberFormat().format(stats.lowStockItems) : (loading ? '...' : '0'),
            icon: AlertTriangle,
            change: '',
            changeType: 'negative' as const,
          },
          {
            name: 'Active Users',
            value: stats ? Intl.NumberFormat().format(stats.activeUsers) : (loading ? '...' : '0'),
            icon: Users,
            change: '',
            changeType: 'positive' as const,
          },
          {
            name: 'Pending Orders',
            value: stats ? Intl.NumberFormat().format(stats.pendingOrders) : (loading ? '...' : '0'),
            icon: ShoppingCart,
            change: '',
            changeType: 'positive' as const,
          },
        ]).map((stat) => {
          const Icon = stat.icon
          return (
            <div key={stat.name} className="bg-white dark:bg-gray-800 rounded-lg shadow p-6 border border-gray-200 dark:border-gray-700">
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <Icon className="h-8 w-8 text-blue-600" />
                </div>
                <div className="ml-4 flex-1">
                  <p className="text-sm font-medium text-gray-600 dark:text-gray-400">{stat.name}</p>
                  <p className="text-2xl font-semibold text-gray-900 dark:text-white">{stat.value}</p>
                </div>
                <div className={`text-sm font-medium ${
                  stat.changeType === 'positive' ? 'text-green-600' : 'text-red-600'
                }`}>
                  {stat.change}
                </div>
              </div>
            </div>
          )
        })}
      </div>

      {/* Inventory Trends */}
      <InventoryTrends />

      {/* Recent Activity */}
      <div className="bg-white dark:bg-gray-800 rounded-lg shadow p-6 border border-gray-200 dark:border-gray-700">
        <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">Recent Activity</h3>
        <div className="space-y-4">
          {recentActivities.map((activity) => (
            <div key={activity.id} className="flex items-start space-x-3">
              <div className="flex-shrink-0 w-2 h-2 bg-blue-500 rounded-full mt-2"></div>
              <div className="flex-1 min-w-0">
                <p className="text-sm text-gray-900 dark:text-white">
                  <span className="font-medium">{activity.action}</span>
                  {activity.product && `: ${activity.product}`}
                  {activity.order && `: ${activity.order}`}
                  {activity.po && `: ${activity.po}`}
                </p>
                <p className="text-xs text-gray-500 dark:text-gray-400">
                  {activity.warehouse && `${activity.warehouse} • `}
                  {activity.customer && `${activity.customer} • `}
                  {activity.supplier && `${activity.supplier} • `}
                  {activity.quantity && `Qty: ${activity.quantity} • `}
                  {activity.sku && `SKU: ${activity.sku} • `}
                  {activity.time}
                </p>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Quick Actions */}
      <div className="bg-white dark:bg-gray-800 rounded-lg shadow p-6 border border-gray-200 dark:border-gray-700">
        <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">Quick Actions</h3>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <button 
            onClick={() => navigate('/products/new')}
            className="flex flex-col items-center p-4 border border-gray-200 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
          >
            <Package className="h-8 w-8 text-blue-600 mb-2" />
            <span className="text-sm font-medium text-gray-900 dark:text-white">Add Product</span>
          </button>
          <button 
            onClick={() => navigate('/purchasing/new')}
            className="flex flex-col items-center p-4 border border-gray-200 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
          >
            <ShoppingCart className="h-8 w-8 text-green-600 mb-2" />
            <span className="text-sm font-medium text-gray-900 dark:text-white">Create PO</span>
          </button>
          <button 
            onClick={() => navigate('/sales/new')}
            className="flex flex-col items-center p-4 border border-gray-200 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
          >
            <Truck className="h-8 w-8 text-purple-600 mb-2" />
            <span className="text-sm font-medium text-gray-900 dark:text-white">New Order</span>
          </button>
          <button 
            onClick={() => navigate('/counting/new')}
            className="flex flex-col items-center p-4 border border-gray-200 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
          >
            <Warehouse className="h-8 w-8 text-orange-600 mb-2" />
            <span className="text-sm font-medium text-gray-900 dark:text-white">Stock Count</span>
          </button>
        </div>
      </div>
    </div>
  )
}

export default DashboardPage
