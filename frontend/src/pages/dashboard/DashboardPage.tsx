import React, { useMemo } from 'react'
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

// Generate sample data for the chart based on time range
type TimeRange = '7days' | '30days' | '3months' | 'year';

const generateInventoryData = (range: TimeRange = '30days') => {
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
  const now = new Date();
  const currentMonth = now.getMonth();
  const data = [];
  
  let dataPoints = 7; // Default to 7 days
  let isDaily = true;
  
  switch (range) {
    case '7days':
      dataPoints = 7;
      isDaily = true;
      break;
    case '30days':
      dataPoints = 30;
      isDaily = true;
      break;
    case '3months':
      dataPoints = 12; // 12 weeks in 3 months
      isDaily = false;
      break;
    case 'year':
      dataPoints = 12; // 12 months
      isDaily = false;
      break;
  }
  
  // Generate data points
  for (let i = dataPoints - 1; i >= 0; i--) {
    let label: string;
    if (isDaily) {
      const date = new Date();
      date.setDate(date.getDate() - i);
      label = `${date.getDate()} ${months[date.getMonth()].substring(0, 3)}`;
    } else if (range === '3months') {
      // For 3 months view, show weekly data
      const weekDate = new Date();
      weekDate.setDate(weekDate.getDate() - (i * 7));
      label = `Week ${i + 1}`;
    } else {
      // For yearly view, show monthly data
      const monthIndex = (currentMonth - (11 - i) + 12) % 12;
      label = months[monthIndex];
    }
    
    // More realistic data generation with some correlation between sales and inventory
    const baseInventory = Math.floor(Math.random() * 1000) + 500;
    const sales = Math.floor(Math.random() * 300) + 100;
    const inventory = Math.max(0, baseInventory - (sales * (0.7 + Math.random() * 0.6)));
    
    data.push({
      name: label,
      inventory: Math.round(inventory),
      sales: sales,
    });
  }
  
  return data;
}

const DashboardPage: React.FC = () => {
  const navigate = useNavigate()
  const [timeRange, setTimeRange] = React.useState<TimeRange>('30days')
  const inventoryData = useMemo(() => generateInventoryData(timeRange), [timeRange])
  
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
            </div>
          </div>
          <div className="h-80">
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
                  formatter={(value, name) => [value, name === 'inventory' ? 'Inventory Level' : 'Sales Volume']}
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
