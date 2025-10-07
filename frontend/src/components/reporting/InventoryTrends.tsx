import React, { useState, useEffect } from 'react'
import { 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  Legend, 
  ResponsiveContainer,
  AreaChart,
  Area,
  LineChart,
  Line,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell
} from 'recharts'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Button } from '@/components/ui/button'
import { Badge } from '@/components/ui/badge'
import { Calendar, TrendingUp, TrendingDown, Minus, RefreshCw, BarChart3, PieChart as PieChartIcon } from 'lucide-react'
import { reportingApi, InventoryTrendsResponse, TrendDataPoint } from '@/services/reportingApi'
import { useToast } from '@/hooks/use-toast'

interface InventoryTrendsProps {
  className?: string
}

type TimeRange = '7days' | '30days' | '3months' | 'year'
type Period = 'DAILY' | 'WEEKLY' | 'MONTHLY'
type ChartType = 'area' | 'line' | 'bar'

const InventoryTrends: React.FC<InventoryTrendsProps> = ({ className }) => {
  const { toast } = useToast()
  const [timeRange, setTimeRange] = useState<TimeRange>('30days')
  const [period, setPeriod] = useState<Period>('DAILY')
  const [chartType, setChartType] = useState<ChartType>('area')
  const [trendsData, setTrendsData] = useState<InventoryTrendsResponse | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string>('')

  // Color palette for charts
  const colors = {
    inventory: '#3b82f6',
    stock: '#10b981', 
    movement: '#f59e0b',
    lowStock: '#ef4444',
    sales: '#8b5cf6'
  }

  const pieColors = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4', '#84cc16', '#f97316']

  // Get date range based on time range selection
  const getDateRange = (range: TimeRange) => {
    const end = new Date()
    const start = new Date()
    
    switch (range) {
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
    
    return {
      startDate: start.toISOString(),
      endDate: end.toISOString()
    }
  }

  // Fetch trends data
  const fetchTrendsData = async () => {
    try {
      setLoading(true)
      setError('')
      
      const { startDate, endDate } = getDateRange(timeRange)
      
      const data = await reportingApi.getInventoryTrends({
        startDate,
        endDate,
        period
      })
      
      setTrendsData(data)
    } catch (err: any) {
      const errorMessage = err?.response?.data?.message || err?.message || 'Failed to load trends data'
      setError(errorMessage)
      toast({
        title: 'Error',
        description: errorMessage,
        variant: 'destructive'
      })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchTrendsData()
  }, [timeRange, period])

  // Format data for charts
  const formatChartData = (trendData: TrendDataPoint[]) => {
    return trendData.map(point => ({
      name: new Date(point.timestamp).toLocaleDateString(),
      value: Number(point.value),
      timestamp: point.timestamp,
      label: point.label
    }))
  }

  // Render trend direction indicator
  const renderTrendIndicator = (direction: string, percentage: number) => {
    const isPositive = direction === 'INCREASING'
    const isNegative = direction === 'DECREASING'
    
    return (
      <div className="flex items-center space-x-1">
        {isPositive && <TrendingUp className="h-4 w-4 text-green-600" />}
        {isNegative && <TrendingDown className="h-4 w-4 text-red-600" />}
        {direction === 'STABLE' && <Minus className="h-4 w-4 text-gray-600" />}
        <span className={`text-sm font-medium ${
          isPositive ? 'text-green-600' : isNegative ? 'text-red-600' : 'text-gray-600'
        }`}>
          {Math.abs(percentage).toFixed(1)}%
        </span>
      </div>
    )
  }

  // Render chart based on type
  const renderChart = (data: any[], dataKey: string, color: string, name: string) => {
    const commonProps = {
      data,
      margin: { top: 10, right: 10, left: 0, bottom: 0 }
    }

    switch (chartType) {
      case 'line':
        return (
          <LineChart {...commonProps}>
            <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" vertical={false} />
            <XAxis dataKey="name" tick={{ fill: '#6b7280' }} axisLine={{ stroke: '#e5e7eb' }} tickLine={{ stroke: '#e5e7eb' }} />
            <YAxis tick={{ fill: '#6b7280' }} axisLine={{ stroke: '#e5e7eb' }} tickLine={{ stroke: '#e5e7eb' }} />
            <Tooltip contentStyle={{ backgroundColor: 'white', borderRadius: '0.5rem', borderColor: '#e5e7eb' }} />
            <Legend />
            <Line type="monotone" dataKey={dataKey} stroke={color} strokeWidth={2} name={name} />
          </LineChart>
        )
      case 'bar':
        return (
          <BarChart {...commonProps}>
            <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" vertical={false} />
            <XAxis dataKey="name" tick={{ fill: '#6b7280' }} axisLine={{ stroke: '#e5e7eb' }} tickLine={{ stroke: '#e5e7eb' }} />
            <YAxis tick={{ fill: '#6b7280' }} axisLine={{ stroke: '#e5e7eb' }} tickLine={{ stroke: '#e5e7eb' }} />
            <Tooltip contentStyle={{ backgroundColor: 'white', borderRadius: '0.5rem', borderColor: '#e5e7eb' }} />
            <Legend />
            <Bar dataKey={dataKey} fill={color} name={name} />
          </BarChart>
        )
      case 'area':
      default:
        return (
          <AreaChart {...commonProps}>
            <defs>
              <linearGradient id={`color${dataKey}`} x1="0" y1="0" x2="0" y2="1">
                <stop offset="5%" stopColor={color} stopOpacity={0.8}/>
                <stop offset="95%" stopColor={color} stopOpacity={0.1}/>
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" vertical={false} />
            <XAxis dataKey="name" tick={{ fill: '#6b7280' }} axisLine={{ stroke: '#e5e7eb' }} tickLine={{ stroke: '#e5e7eb' }} />
            <YAxis tick={{ fill: '#6b7280' }} axisLine={{ stroke: '#e5e7eb' }} tickLine={{ stroke: '#e5e7eb' }} />
            <Tooltip contentStyle={{ backgroundColor: 'white', borderRadius: '0.5rem', borderColor: '#e5e7eb' }} />
            <Legend />
            <Area type="monotone" dataKey={dataKey} stroke={color} fillOpacity={1} fill={`url(#color${dataKey})`} name={name} />
          </AreaChart>
        )
    }
  }

  if (loading && !trendsData) {
    return (
      <Card className={className}>
        <CardHeader>
          <CardTitle className="flex items-center space-x-2">
            <BarChart3 className="h-5 w-5" />
            <span>Inventory Trends</span>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="h-80 flex items-center justify-center">
            <div className="text-center">
              <RefreshCw className="h-8 w-8 animate-spin mx-auto mb-2 text-blue-600" />
              <p className="text-sm text-gray-500">Loading trends data...</p>
            </div>
          </div>
        </CardContent>
      </Card>
    )
  }

  if (error) {
    return (
      <Card className={className}>
        <CardHeader>
          <CardTitle className="flex items-center space-x-2">
            <BarChart3 className="h-5 w-5" />
            <span>Inventory Trends</span>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="h-80 flex items-center justify-center">
            <div className="text-center">
              <p className="text-sm text-red-600 mb-4">{error}</p>
              <Button onClick={fetchTrendsData} variant="outline" size="sm">
                <RefreshCw className="h-4 w-4 mr-2" />
                Retry
              </Button>
            </div>
          </div>
        </CardContent>
      </Card>
    )
  }

  if (!trendsData) {
    return (
      <Card className={className}>
        <CardHeader>
          <CardTitle className="flex items-center space-x-2">
            <BarChart3 className="h-5 w-5" />
            <span>Inventory Trends</span>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="h-80 flex items-center justify-center">
            <p className="text-sm text-gray-500">No data available</p>
          </div>
        </CardContent>
      </Card>
    )
  }

  const inventoryData = formatChartData(trendsData.inventoryValueTrend)
  const stockData = formatChartData(trendsData.stockLevelTrend)
  const movementData = formatChartData(trendsData.movementTrend)
  const lowStockData = formatChartData(trendsData.lowStockTrend)

  // Prepare pie chart data
  const categoryData = Object.entries(trendsData.categoryBreakdown).map(([name, value], index) => ({
    name,
    value: Number(value),
    color: pieColors[index % pieColors.length]
  }))

  const warehouseData = Object.entries(trendsData.warehouseBreakdown).map(([name, value], index) => ({
    name,
    value: Number(value),
    color: pieColors[index % pieColors.length]
  }))

  return (
    <div className={`space-y-6 ${className}`}>
      {/* Controls */}
      <Card>
        <CardHeader>
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between space-y-4 sm:space-y-0">
            <CardTitle className="flex items-center space-x-2">
              <BarChart3 className="h-5 w-5" />
              <span>Inventory Trends</span>
            </CardTitle>
            <div className="flex flex-wrap items-center space-x-4">
              <Select value={timeRange} onValueChange={(value: TimeRange) => setTimeRange(value)}>
                <SelectTrigger className="w-32">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="7days">Last 7 days</SelectItem>
                  <SelectItem value="30days">Last 30 days</SelectItem>
                  <SelectItem value="3months">Last 3 months</SelectItem>
                  <SelectItem value="year">This year</SelectItem>
                </SelectContent>
              </Select>
              
              <Select value={period} onValueChange={(value: Period) => setPeriod(value)}>
                <SelectTrigger className="w-32">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="DAILY">Daily</SelectItem>
                  <SelectItem value="WEEKLY">Weekly</SelectItem>
                  <SelectItem value="MONTHLY">Monthly</SelectItem>
                </SelectContent>
              </Select>

              <div className="flex space-x-1">
                <Button
                  variant={chartType === 'area' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => setChartType('area')}
                >
                  Area
                </Button>
                <Button
                  variant={chartType === 'line' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => setChartType('line')}
                >
                  Line
                </Button>
                <Button
                  variant={chartType === 'bar' ? 'default' : 'outline'}
                  size="sm"
                  onClick={() => setChartType('bar')}
                >
                  Bar
                </Button>
              </div>

              <Button onClick={fetchTrendsData} variant="outline" size="sm" disabled={loading}>
                <RefreshCw className={`h-4 w-4 mr-2 ${loading ? 'animate-spin' : ''}`} />
                Refresh
              </Button>
            </div>
          </div>
        </CardHeader>
      </Card>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Total Value</p>
                <p className="text-2xl font-bold">${trendsData.summary.totalInventoryValue.toLocaleString()}</p>
              </div>
              <div className="text-right">
                {renderTrendIndicator(trendsData.summary.trendDirection, trendsData.summary.trendPercentage)}
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Peak Value</p>
                <p className="text-2xl font-bold">${trendsData.summary.peakInventoryValue.toLocaleString()}</p>
              </div>
              <TrendingUp className="h-8 w-8 text-green-600" />
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Total Movements</p>
                <p className="text-2xl font-bold">{trendsData.summary.totalMovements.toLocaleString()}</p>
              </div>
              <BarChart3 className="h-8 w-8 text-blue-600" />
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600">Low Stock Events</p>
                <p className="text-2xl font-bold">{trendsData.summary.totalLowStockEvents.toLocaleString()}</p>
              </div>
              <Badge variant={trendsData.summary.totalLowStockEvents > 0 ? 'destructive' : 'secondary'}>
                {trendsData.summary.totalLowStockEvents > 0 ? 'Alert' : 'Good'}
              </Badge>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Main Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Inventory Value Trend */}
        <Card>
          <CardHeader>
            <CardTitle>Inventory Value Trend</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                {renderChart(inventoryData, 'value', colors.inventory, 'Inventory Value')}
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* Stock Level Trend */}
        <Card>
          <CardHeader>
            <CardTitle>Stock Level Trend</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                {renderChart(stockData, 'value', colors.stock, 'Stock Level')}
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* Movement Trend */}
        <Card>
          <CardHeader>
            <CardTitle>Movement Activity</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                {renderChart(movementData, 'value', colors.movement, 'Movements')}
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* Low Stock Trend */}
        <Card>
          <CardHeader>
            <CardTitle>Low Stock Events</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                {renderChart(lowStockData, 'value', colors.lowStock, 'Low Stock Events')}
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Breakdown Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Category Breakdown */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center space-x-2">
              <PieChartIcon className="h-5 w-5" />
              <span>Category Breakdown</span>
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={categoryData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {categoryData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(value) => [`$${Number(value).toLocaleString()}`, 'Value']} />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        {/* Warehouse Breakdown */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center space-x-2">
              <PieChartIcon className="h-5 w-5" />
              <span>Warehouse Breakdown</span>
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-80">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={warehouseData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {warehouseData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(value) => [`$${Number(value).toLocaleString()}`, 'Value']} />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}

export default InventoryTrends
