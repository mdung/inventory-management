import React, { useState, useEffect } from 'react'
import { BarChart3, TrendingUp, TrendingDown, Download, Calendar, Filter, RefreshCw, Eye, FileText, PieChart, Activity } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { Progress } from '@/components/ui/progress'

// Mock chart data - replace with actual chart library like Recharts
const MockChart = ({ data, type }: { data: any[], type: string }) => (
  <div className="h-64 bg-muted/20 rounded-lg flex items-center justify-center">
    <div className="text-center text-muted-foreground">
      <BarChart3 className="h-12 w-12 mx-auto mb-2 opacity-50" />
      <p className="text-sm">{type} Chart</p>
      <p className="text-xs">Data points: {data.length}</p>
    </div>
  </div>
)

interface ReportData {
  id: string
  name: string
  type: 'INVENTORY' | 'SALES' | 'PURCHASING' | 'FINANCIAL' | 'OPERATIONAL'
  status: 'READY' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  lastRun: string
  nextRun: string
  format: 'PDF' | 'EXCEL' | 'CSV'
  size: string
}

interface KPI {
  name: string
  value: string
  change: number
  trend: 'up' | 'down' | 'stable'
  target: string
  status: 'good' | 'warning' | 'critical'
}

const ReportingDashboard: React.FC = () => {
  const [selectedPeriod, setSelectedPeriod] = useState('30')
  const [selectedWarehouse, setSelectedWarehouse] = useState('all')
  const [isLoading, setIsLoading] = useState(false)
  const [reports, setReports] = useState<ReportData[]>([])

  // Mock KPI data
  const kpis: KPI[] = [
    {
      name: 'Inventory Turnover',
      value: '4.2x',
      change: 12.5,
      trend: 'up',
      target: '4.0x',
      status: 'good'
    },
    {
      name: 'Stock Accuracy',
      value: '98.7%',
      change: -0.3,
      trend: 'down',
      target: '99.0%',
      status: 'warning'
    },
    {
      name: 'Order Fill Rate',
      value: '96.2%',
      change: 2.1,
      trend: 'up',
      target: '95.0%',
      status: 'good'
    },
    {
      name: 'Days Sales Outstanding',
      value: '28.5',
      change: -3.2,
      trend: 'down',
      target: '30.0',
      status: 'good'
    }
  ]

  // Mock report data
  useEffect(() => {
    const mockReports: ReportData[] = [
      {
        id: '1',
        name: 'Monthly Inventory Report',
        type: 'INVENTORY',
        status: 'READY',
        lastRun: '2024-01-15 09:00',
        nextRun: '2024-02-15 09:00',
        format: 'PDF',
        size: '2.4 MB'
      },
      {
        id: '2',
        name: 'Sales Performance Analysis',
        type: 'SALES',
        status: 'COMPLETED',
        lastRun: '2024-01-14 18:00',
        nextRun: '2024-01-21 18:00',
        format: 'EXCEL',
        size: '1.8 MB'
      },
      {
        id: '3',
        name: 'Supplier Performance Report',
        type: 'PURCHASING',
        status: 'PROCESSING',
        lastRun: '2024-01-13 12:00',
        nextRun: '2024-01-20 12:00',
        format: 'CSV',
        size: '0.9 MB'
      }
    ]
    setReports(mockReports)
  }, [])

  // Mock chart data
  const inventoryData = [
    { month: 'Jan', value: 1200, target: 1000 },
    { month: 'Feb', value: 1350, target: 1000 },
    { month: 'Mar', value: 1100, target: 1000 },
    { month: 'Apr', value: 1400, target: 1000 },
    { month: 'May', value: 1250, target: 1000 },
    { month: 'Jun', value: 1300, target: 1000 }
  ]

  const salesData = [
    { month: 'Jan', revenue: 45000, orders: 125 },
    { month: 'Feb', revenue: 52000, orders: 138 },
    { month: 'Mar', revenue: 48000, orders: 132 },
    { month: 'Apr', revenue: 55000, orders: 145 },
    { month: 'May', revenue: 51000, orders: 140 },
    { month: 'Jun', revenue: 58000, orders: 152 }
  ]

  const topProducts = [
    { name: 'Laptop Dell XPS 13', sales: 45, revenue: 58500, growth: 12.5 },
    { name: 'Wireless Mouse Logitech MX Master', sales: 38, revenue: 3040, growth: 8.2 },
    { name: 'USB-C Cable 3.1', sales: 120, revenue: 2400, growth: 15.3 },
    { name: 'External SSD 1TB', sales: 28, revenue: 8400, growth: 22.1 },
    { name: 'Wireless Keyboard', sales: 32, revenue: 2560, growth: 5.8 }
  ]

  const warehouseUtilization = [
    { name: 'Main Distribution Center', capacity: 85, status: 'good' },
    { name: 'Cold Storage Facility', capacity: 45, status: 'good' },
    { name: 'Secondary Warehouse', capacity: 92, status: 'warning' },
    { name: 'Regional Hub East', capacity: 78, status: 'good' },
    { name: 'Regional Hub West', capacity: 95, status: 'critical' }
  ]

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'good':
        return 'bg-green-100 text-green-800'
      case 'warning':
        return 'bg-yellow-100 text-yellow-800'
      case 'critical':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getTrendIcon = (trend: string) => {
    switch (trend) {
      case 'up':
        return <TrendingUp className="h-4 w-4 text-green-600" />
      case 'down':
        return <TrendingDown className="h-4 w-4 text-red-600" />
      default:
        return <Activity className="h-4 w-4 text-gray-600" />
    }
  }

  const getReportTypeColor = (type: string) => {
    switch (type) {
      case 'INVENTORY':
        return 'bg-blue-100 text-blue-800'
      case 'SALES':
        return 'bg-green-100 text-green-800'
      case 'PURCHASING':
        return 'bg-purple-100 text-purple-800'
      case 'FINANCIAL':
        return 'bg-orange-100 text-orange-800'
      case 'OPERATIONAL':
        return 'bg-gray-100 text-gray-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getReportStatusColor = (status: string) => {
    switch (status) {
      case 'READY':
        return 'bg-green-100 text-green-800'
      case 'PROCESSING':
        return 'bg-yellow-100 text-yellow-800'
      case 'COMPLETED':
        return 'bg-blue-100 text-blue-800'
      case 'FAILED':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const handleGenerateReport = (reportId: string) => {
    setIsLoading(true)
    // Simulate report generation
    setTimeout(() => {
      setReports(reports.map(report => 
        report.id === reportId 
          ? { ...report, status: 'COMPLETED' as const }
          : report
      ))
      setIsLoading(false)
    }, 2000)
  }

  const handleExportData = (format: string) => {
    console.log(`Exporting data in ${format} format...`)
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Reporting & Analytics Dashboard</h1>
          <p className="text-muted-foreground">
            Comprehensive insights into inventory, sales, and operational performance
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => handleExportData('PDF')}>
            <Download className="h-4 w-4 mr-2" />
            Export PDF
          </Button>
          <Button variant="outline" onClick={() => handleExportData('EXCEL')}>
            <Download className="h-4 w-4 mr-2" />
            Export Excel
          </Button>
          <Button onClick={() => setSelectedPeriod('30')}>
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh Data
          </Button>
        </div>
      </div>

      {/* Filters */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4 items-center">
            <div>
              <Label htmlFor="period">Time Period</Label>
              <Select value={selectedPeriod} onValueChange={setSelectedPeriod}>
                <SelectTrigger className="w-32">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="7">Last 7 days</SelectItem>
                  <SelectItem value="30">Last 30 days</SelectItem>
                  <SelectItem value="90">Last 90 days</SelectItem>
                  <SelectItem value="365">Last year</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div>
              <Label htmlFor="warehouse">Warehouse</Label>
              <Select value={selectedWarehouse} onValueChange={setSelectedWarehouse}>
                <SelectTrigger className="w-48">
                  <SelectValue placeholder="All Warehouses" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Warehouses</SelectItem>
                  <SelectItem value="main">Main Distribution Center</SelectItem>
                  <SelectItem value="cold">Cold Storage Facility</SelectItem>
                  <SelectItem value="secondary">Secondary Warehouse</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div>
              <Label htmlFor="date">Start Date</Label>
              <Input type="date" id="date" />
            </div>
            <div>
              <Label htmlFor="endDate">End Date</Label>
              <Input type="date" id="endDate" />
            </div>
          </div>
        </CardContent>
      </Card>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        {kpis.map((kpi, index) => (
          <Card key={index}>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <CardTitle className="text-sm font-medium">{kpi.name}</CardTitle>
              {getTrendIcon(kpi.trend)}
            </CardHeader>
            <CardContent>
              <div className="text-2xl font-bold">{kpi.value}</div>
              <div className="flex items-center justify-between text-xs">
                <span className={`${kpi.change >= 0 ? 'text-green-600' : 'text-red-600'}`}>
                  {kpi.change >= 0 ? '+' : ''}{kpi.change}%
                </span>
                <span className="text-muted-foreground">Target: {kpi.target}</span>
              </div>
              <div className="mt-2">
                <Badge className={getStatusColor(kpi.status)}>
                  {kpi.status.toUpperCase()}
                </Badge>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      {/* Main Content */}
      <Tabs defaultValue="overview" className="space-y-4">
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="inventory">Inventory Analytics</TabsTrigger>
          <TabsTrigger value="sales">Sales Analytics</TabsTrigger>
          <TabsTrigger value="operations">Operations</TabsTrigger>
          <TabsTrigger value="reports">Reports</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-4">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Inventory Levels Trend</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={inventoryData} type="Inventory Trend" />
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Sales Performance</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={salesData} type="Sales Trend" />
              </CardContent>
            </Card>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Top Performing Products</CardTitle>
              </CardHeader>
              <CardContent>
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Product</TableHead>
                      <TableHead>Sales</TableHead>
                      <TableHead>Revenue</TableHead>
                      <TableHead>Growth</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {topProducts.map((product, index) => (
                      <TableRow key={index}>
                        <TableCell className="font-medium">{product.name}</TableCell>
                        <TableCell>{product.sales}</TableCell>
                        <TableCell>${product.revenue.toLocaleString()}</TableCell>
                        <TableCell className="text-green-600">+{product.growth}%</TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Warehouse Utilization</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {warehouseUtilization.map((warehouse, index) => (
                    <div key={index}>
                      <div className="flex justify-between items-center mb-2">
                        <span className="text-sm font-medium">{warehouse.name}</span>
                        <span className="text-sm">{warehouse.capacity}%</span>
                      </div>
                      <Progress value={warehouse.capacity} className="h-2" />
                      <div className="mt-1">
                        <Badge className={getStatusColor(warehouse.status)}>
                          {warehouse.status.toUpperCase()}
                        </Badge>
                      </div>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          </div>
        </TabsContent>

        <TabsContent value="inventory" className="space-y-4">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Inventory Turnover by Category</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={[]} type="Inventory Turnover" />
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Stock Level Distribution</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={[]} type="Stock Distribution" />
              </CardContent>
            </Card>
          </div>

          <Card>
            <CardHeader>
              <CardTitle>Low Stock Alerts</CardTitle>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Product</TableHead>
                    <TableHead>Current Stock</TableHead>
                    <TableHead>Reorder Point</TableHead>
                    <TableHead>Days Until Stockout</TableHead>
                    <TableHead>Status</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  <TableRow>
                    <TableCell className="font-medium">USB-C Cable 3.1</TableCell>
                    <TableCell>8</TableCell>
                    <TableCell>20</TableCell>
                    <TableCell>2</TableCell>
                    <TableCell>
                      <Badge className="bg-red-100 text-red-800">CRITICAL</Badge>
                    </TableCell>
                  </TableRow>
                  <TableRow>
                    <TableCell className="font-medium">Wireless Mouse Logitech MX Master</TableCell>
                    <TableCell>15</TableCell>
                    <TableCell>30</TableCell>
                    <TableCell>5</TableCell>
                    <TableCell>
                      <Badge className="bg-yellow-100 text-yellow-800">LOW</Badge>
                    </TableCell>
                  </TableRow>
                </TableBody>
              </Table>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="sales" className="space-y-4">
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Revenue Trend</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={salesData} type="Revenue" />
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Order Volume</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={salesData} type="Orders" />
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Customer Segments</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={[]} type="Customer Segments" />
              </CardContent>
            </Card>
          </div>

          <Card>
            <CardHeader>
              <CardTitle>Sales by Region</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div className="text-center">
                  <div className="text-2xl font-bold text-blue-600">$125K</div>
                  <div className="text-sm text-muted-foreground">North America</div>
                  <div className="text-xs text-green-600">+15.2%</div>
                </div>
                <div className="text-center">
                  <div className="text-2xl font-bold text-green-600">$98K</div>
                  <div className="text-sm text-muted-foreground">Europe</div>
                  <div className="text-xs text-green-600">+8.7%</div>
                </div>
                <div className="text-center">
                  <div className="text-2xl font-bold text-orange-600">$67K</div>
                  <div className="text-sm text-muted-foreground">Asia Pacific</div>
                  <div className="text-xs text-red-600">-2.1%</div>
                </div>
                <div className="text-center">
                  <div className="text-2xl font-bold text-purple-600">$45K</div>
                  <div className="text-sm text-muted-foreground">Rest of World</div>
                  <div className="text-xs text-green-600">+12.3%</div>
                </div>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="operations" className="space-y-4">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <Card>
              <CardHeader>
                <CardTitle>Order Processing Time</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={[]} type="Processing Time" />
              </CardContent>
            </Card>
            <Card>
              <CardHeader>
                <CardTitle>Warehouse Efficiency</CardTitle>
              </CardHeader>
              <CardContent>
                <MockChart data={[]} type="Efficiency" />
              </CardContent>
            </Card>
          </div>

          <Card>
            <CardHeader>
              <CardTitle>Operational Metrics</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                <div className="text-center">
                  <div className="text-3xl font-bold text-blue-600">98.7%</div>
                  <div className="text-sm text-muted-foreground">Order Accuracy</div>
                  <div className="text-xs text-green-600">+0.5% vs last month</div>
                </div>
                <div className="text-center">
                  <div className="text-3xl font-bold text-green-600">2.3 hrs</div>
                  <div className="text-sm text-muted-foreground">Average Pick Time</div>
                  <div className="text-xs text-green-600">-0.2 hrs vs last month</div>
                </div>
                <div className="text-center">
                  <div className="text-3xl font-bold text-orange-600">95.2%</div>
                  <div className="text-sm text-muted-foreground">On-Time Delivery</div>
                  <div className="text-xs text-red-600">-1.1% vs last month</div>
                </div>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="reports" className="space-y-4">
          <Card>
            <CardHeader>
              <div className="flex justify-between items-center">
                <CardTitle>Available Reports</CardTitle>
                <Button variant="outline">
                  <FileText className="h-4 w-4 mr-2" />
                  Create Custom Report
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Report Name</TableHead>
                    <TableHead>Type</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Last Run</TableHead>
                    <TableHead>Next Run</TableHead>
                    <TableHead>Format</TableHead>
                    <TableHead>Size</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {reports.map(report => (
                    <TableRow key={report.id}>
                      <TableCell className="font-medium">{report.name}</TableCell>
                      <TableCell>
                        <Badge className={getReportTypeColor(report.type)}>
                          {report.type}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        <Badge className={getReportStatusColor(report.status)}>
                          {report.status}
                        </Badge>
                      </TableCell>
                      <TableCell>{report.lastRun}</TableCell>
                      <TableCell>{report.nextRun}</TableCell>
                      <TableCell>{report.format}</TableCell>
                      <TableCell>{report.size}</TableCell>
                      <TableCell>
                        <div className="flex gap-2">
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleGenerateReport(report.id)}
                            disabled={report.status === 'PROCESSING'}
                          >
                            <Eye className="h-4 w-4 mr-1" />
                            {report.status === 'PROCESSING' ? 'Processing...' : 'Generate'}
                          </Button>
                          <Button variant="outline" size="sm">
                            <Download className="h-4 w-4" />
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
      </Tabs>
    </div>
  )
}

export default ReportingDashboard
