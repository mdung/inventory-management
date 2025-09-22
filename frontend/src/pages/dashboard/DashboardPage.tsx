import React from 'react'
import { useNavigate } from 'react-router-dom'
import { 
  Package, 
  Warehouse, 
  TrendingUp, 
  AlertTriangle,
  DollarSign,
  Users,
  ShoppingCart,
  Truck
} from 'lucide-react'

const DashboardPage: React.FC = () => {
  const navigate = useNavigate()
  const stats = [
    { name: 'Total Products', value: '1,234', icon: Package, change: '+12%', changeType: 'positive' },
    { name: 'Active Warehouses', value: '8', icon: Warehouse, change: '+2', changeType: 'positive' },
    { name: 'Stock Value', value: '$45,678', icon: DollarSign, change: '+8.2%', changeType: 'positive' },
    { name: 'Low Stock Items', value: '23', icon: AlertTriangle, change: '-5', changeType: 'negative' },
    { name: 'Active Users', value: '156', icon: Users, change: '+3', changeType: 'positive' },
    { name: 'Pending Orders', value: '89', icon: ShoppingCart, change: '+15', changeType: 'positive' },
  ]

  const recentActivities = [
    { id: 1, action: 'Product received', product: 'Laptop Pro X1', warehouse: 'Main Warehouse', time: '2 minutes ago' },
    { id: 2, action: 'Order shipped', order: 'SO-2024-001', customer: 'Tech Corp', time: '15 minutes ago' },
    { id: 3, action: 'Stock adjustment', product: 'Wireless Mouse', quantity: '-5', time: '1 hour ago' },
    { id: 4, action: 'New product added', product: 'USB-C Cable', sku: 'USB-C-001', time: '2 hours ago' },
    { id: 5, action: 'Purchase order created', po: 'PO-2024-015', supplier: 'Electronics Inc', time: '3 hours ago' },
  ]

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Dashboard</h1>
        <p className="text-gray-600 dark:text-gray-400">Welcome to your inventory management dashboard</p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {stats.map((stat) => {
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
        {/* Chart Placeholder */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow p-6 border border-gray-200 dark:border-gray-700">
          <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">Inventory Trends</h3>
          <div className="h-64 bg-gray-100 dark:bg-gray-700 rounded-lg flex items-center justify-center">
            <div className="text-center text-gray-500 dark:text-gray-400">
              <TrendingUp className="h-12 w-12 mx-auto mb-2" />
              <p>Chart will be displayed here</p>
            </div>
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
