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
import { 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  Legend, 
  ResponsiveContainer,
  AreaChart,
  Area
} from 'recharts'

import { api } from '../../services/api'
import { useToast } from '@/hooks/use-toast'

// Time range options for metrics
type TimeRange = '7days' | '30days' | '3months' | 'year';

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
  const [timeRange, setTimeRange] = React.useState<TimeRange>('30days')
  const [inventoryData, setInventoryData] = useState<Array<{ name: string; inventory: number; sales: number }>>([])

  const [stats, setStats] = useState<StatsState | null>(null)
  const [activities, setActivities] = useState<any[]>([])
  const [loading, setLoading] = useState<boolean>(false)
  const [error, setError] = useState<string>('')
  const [chartLoading, setChartLoading] = useState<boolean>(false)
  const [chartError, setChartError] = useState<string>('')

  // Fetch chart metrics (reusable for initial load, range changes, and retry)
  const fetchChartMetrics = async () => {
    const tenantId = localStorage.getItem('tenantId') || ''
    if (!tenantId) {
      setInventoryData([])
      setChartError('')
      return
    }
    setChartLoading(true)
    setChartError('')
    try {
      const { startDate, endDate } = (() => {
        const end = new Date()
        const start = new Date()
        switch (timeRange) {
          case '7days':
            start.setDate(end.getDate() - 6)
            break
          case '30days':
            start.setDate(end.getDate() - 29)
            break
          case '3months':
            start.setMonth(end.getMonth() - 3)
            break
          case 'year':
            start.setFullYear(end.getFullYear() - 1)
            break
        }
        return { startDate: start.toISOString(), endDate: end.toISOString() }
      })()

      const metricsRes = await api.get(`/v1/dashboard/metrics/${tenantId}`, {
        params: { startDate, endDate }
      })
      const md = metricsRes?.data?.data || {}
      const points = md.inventoryTrends || md.points || md.chart?.points || []
      if (Array.isArray(points) && points.length > 0) {
        const mapped = points.map((p: any, idx: number) => ({
          name: p.name || p.label || `P${idx + 1}`,
          inventory: Number(p.inventory ?? p.inventoryLevel ?? p.value ?? 0) || 0,
          sales: Number(p.sales ?? p.salesVolume ?? p.secondValue ?? 0) || 0,
        }))
        setInventoryData(mapped)
      } else {
        setInventoryData([])
      }
    } catch (merr: any) {
      const msg = merr?.message || 'Failed to load metrics'
      setChartError(msg)
      setInventoryData([])
      toast({ title: 'Metrics Error', description: msg, variant: 'destructive' })
    } finally {
      setChartLoading(false)
    }
  }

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

        // 2) Time-series metrics for chart
        if (tenantId) {
          await fetchChartMetrics()

          // 3) Recent activities
          const activityRes = await api.get(`/v1/dashboard/activity/${tenantId}`)
          const acts = activityRes?.data?.data
          if (Array.isArray(acts)) {
            setActivities(acts)
          } else {
            setActivities([])
          }
        } else {
          // No tenant context; do not use demo data
          setInventoryData([])
          setActivities([])
        }
      } catch (err: any) {
        setError(err?.message || 'Failed to load dashboard data')
        // On error, do not show demo data
        setInventoryData([])
        setChartLoading(false)
      } finally {
        setLoading(false)
      }
    }

    fetchDashboardData()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [timeRange])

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

      {/* Charts and Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Inventory Trends Chart */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow p-6 border border-gray-200 dark:border-gray-700">
          <div className="flex justify-between items-center mb-4">
            <h3 className="text-lg font-medium text-gray-900 dark:text-white">Inventory Trends</h3>
            <div className="flex space-x-2">
              <select 
                value={timeRange}
                onChange={(e) => setTimeRange(e.target.value as TimeRange)}
                className="text-sm bg-gray-50 border border-gray-300 text-gray-900 rounded-lg focus:ring-blue-500 focus:border-blue-500 p-1.5 dark:bg-gray-700 dark:border-gray-600 dark:placeholder-gray-400 dark:text-white"
              >
                <option value="7days">Last 7 days</option>
                <option value="30days">Last 30 days</option>
                <option value="3months">Last 3 months</option>
                <option value="year">This year</option>
              </select>
              <button
                onClick={fetchChartMetrics}
                disabled={chartLoading}
                className="text-sm px-3 py-1.5 rounded border border-gray-300 dark:border-gray-600 text-blue-600 hover:bg-gray-50 dark:hover:bg-gray-700 disabled:opacity-50"
                aria-label="Retry loading metrics"
                title="Retry"
              >
                {chartLoading ? 'Loading...' : 'Retry'}
              </button>
            </div>
          </div>
          {chartError && (
            <div className="-mt-2 mb-2 text-xs text-red-600 dark:text-red-400">Failed to load metrics: {chartError}</div>
          )}
          <div className="h-80 relative">
            {chartLoading && inventoryData.length === 0 ? (
              <div className="h-full w-full flex items-center justify-center">
                <div className="h-6 w-32 rounded bg-gray-200 dark:bg-gray-700 animate-pulse" />
              </div>
            ) : inventoryData.length === 0 ? (
              <div className="h-full w-full flex items-center justify-center text-sm text-gray-500 dark:text-gray-400">
                No data to display for the selected range
              </div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart
                  data={inventoryData}
                  margin={{ top: 10, right: 10, left: 0, bottom: 0 }}
                >
                  <defs>
                    <linearGradient id="colorInventory" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.8}/>
                      <stop offset="95%" stopColor="#3b82f6" stopOpacity={0.1}/>
                    </linearGradient>
                    <linearGradient id="colorSales" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#10b981" stopOpacity={0.8}/>
                      <stop offset="95%" stopColor="#10b981" stopOpacity={0.1}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" vertical={false} />
                  <XAxis 
                    dataKey="name" 
                    tick={{ fill: '#6b7280' }}
                    axisLine={{ stroke: '#e5e7eb' }}
                    tickLine={{ stroke: '#e5e7eb' }}
                  />
                  <YAxis 
                    tick={{ fill: '#6b7280' }}
                    axisLine={{ stroke: '#e5e7eb' }}
                    tickLine={{ stroke: '#e5e7eb' }}
                    tickFormatter={(value) => {
                      if (value >= 1000) return `${value / 1000}k`;
                      return value;
                    }}
                  />
                  <Tooltip 
                    contentStyle={{
                      backgroundColor: 'white',
                      borderRadius: '0.5rem',
                      borderColor: '#e5e7eb',
                      boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)'
                    }}
                    formatter={(value, name) => [value as number, name === 'inventory' ? 'Inventory Level' : 'Sales Volume']}
                    labelFormatter={(label) => {
                      if (timeRange === '7days' || timeRange === '30days') {
                        return `Date: ${label}`;
                      } else if (timeRange === '3months') {
                        return `Week: ${label}`;
                      } else {
                        return `Month: ${label}`;
                      }
                    }}
                  />
                  <Legend />
                  <Area 
                    type="monotone" 
                    dataKey="inventory" 
                    name="Inventory Level" 
                    stroke="#3b82f6" 
                    fillOpacity={1} 
                    fill="url(#colorInventory)" 
                  />
                  <Area 
                    type="monotone" 
                    dataKey="sales" 
                    name="Sales Volume" 
                    stroke="#10b981" 
                    fillOpacity={1} 
                    fill="url(#colorSales)"
                  />
                </AreaChart>
              </ResponsiveContainer>
            )}
            {chartLoading && inventoryData.length > 0 && (
              <div className="absolute top-2 right-2 text-xs text-gray-500 dark:text-gray-400">Updating…</div>
            )}
          </div>
        </div>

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
