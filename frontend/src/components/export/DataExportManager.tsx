import React, { useState, useCallback } from 'react'
import { Download, FileText, FileSpreadsheet, FileImage, Database, Filter, Calendar, Settings } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Checkbox } from '@/components/ui/checkbox'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Progress } from '@/components/ui/progress'
import { useToast } from '@/hooks/use-toast'
import { exportToExcel, exportToCSV, exportToPDF, exportToJSON } from '@/utils/exportUtils'

export interface ExportConfig {
  format: 'excel' | 'csv' | 'pdf' | 'json'
  dataType: 'products' | 'inventory' | 'orders' | 'customers' | 'suppliers' | 'custom'
  dateRange: {
    start: string
    end: string
  }
  filters: Record<string, any>
  columns: string[]
  includeHeaders: boolean
  fileName: string
  compression: boolean
}

export interface ExportProgress {
  current: number
  total: number
  status: 'preparing' | 'exporting' | 'compressing' | 'complete' | 'error'
  message: string
}

interface DataExportManagerProps {
  onExportStart?: (config: ExportConfig) => void
  onExportComplete?: (result: { success: boolean; fileUrl?: string; error?: string }) => void
  availableDataTypes?: string[]
  defaultFilters?: Record<string, any>
}

const DataExportManager: React.FC<DataExportManagerProps> = ({
  onExportStart,
  onExportComplete,
  availableDataTypes = ['products', 'inventory', 'orders', 'customers', 'suppliers'],
  defaultFilters = {}
}) => {
  const { toast } = useToast()
  const [exportConfig, setExportConfig] = useState<ExportConfig>({
    format: 'excel',
    dataType: 'products',
    dateRange: {
      start: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      end: new Date().toISOString().split('T')[0]
    },
    filters: defaultFilters,
    columns: [],
    includeHeaders: true,
    fileName: 'inventory-export',
    compression: false
  })
  
  const [exportProgress, setExportProgress] = useState<ExportProgress | null>(null)
  const [isExporting, setIsExporting] = useState(false)

  // Column options for different data types
  const getColumnOptions = useCallback((dataType: string) => {
    const columnMap: Record<string, string[]> = {
      products: ['id', 'sku', 'name', 'category', 'price', 'cost', 'stockLevel', 'supplier', 'status'],
      inventory: ['id', 'productName', 'warehouseName', 'locationName', 'quantity', 'availableQuantity', 'reservedQuantity', 'lastMovementDate'],
      orders: ['id', 'orderNumber', 'customerName', 'orderDate', 'status', 'totalAmount', 'items'],
      customers: ['id', 'name', 'email', 'phone', 'address', 'status', 'totalOrders'],
      suppliers: ['id', 'name', 'email', 'phone', 'address', 'status', 'totalProducts']
    }
    return columnMap[dataType] || []
  }, [])

  // Update available columns when data type changes
  React.useEffect(() => {
    const columns = getColumnOptions(exportConfig.dataType)
    setExportConfig(prev => ({
      ...prev,
      columns: columns.slice(0, 5) // Select first 5 columns by default
    }))
  }, [exportConfig.dataType, getColumnOptions])

  // Handle export configuration changes
  const handleConfigChange = (key: keyof ExportConfig, value: any) => {
    setExportConfig(prev => ({
      ...prev,
      [key]: value
    }))
  }

  // Handle column selection
  const handleColumnToggle = (column: string, checked: boolean) => {
    setExportConfig(prev => ({
      ...prev,
      columns: checked 
        ? [...prev.columns, column]
        : prev.columns.filter(col => col !== column)
    }))
  }

  // Handle select all columns
  const handleSelectAllColumns = () => {
    const allColumns = getColumnOptions(exportConfig.dataType)
    setExportConfig(prev => ({
      ...prev,
      columns: allColumns
    }))
  }

  // Handle clear all columns
  const handleClearAllColumns = () => {
    setExportConfig(prev => ({
      ...prev,
      columns: []
    }))
  }

  // Start export process
  const handleExport = async () => {
    if (exportConfig.columns.length === 0) {
      toast({
        title: "Export Error",
        description: "Please select at least one column to export",
        variant: "destructive"
      })
      return
    }

    if (!exportConfig.fileName.trim()) {
      toast({
        title: "Export Error",
        description: "Please provide a file name",
        variant: "destructive"
      })
      return
    }

    setIsExporting(true)
    setExportProgress({
      current: 0,
      total: 100,
      status: 'preparing',
      message: 'Preparing export...'
    })

    try {
      onExportStart?.(exportConfig)

      // Simulate export process
      await simulateExport()

      const result = await performExport(exportConfig)
      
      if (result.success) {
        toast({
          title: "Export Complete",
          description: `Data exported successfully to ${exportConfig.fileName}.${exportConfig.format}`,
          variant: "success"
        })
        onExportComplete?.({ success: true, fileUrl: result.fileUrl })
      } else {
        throw new Error(result.error)
      }

    } catch (error) {
      console.error('Export failed:', error)
      toast({
        title: "Export Failed",
        description: error instanceof Error ? error.message : "An error occurred during export",
        variant: "destructive"
      })
      onExportComplete?.({ success: false, error: error instanceof Error ? error.message : "Unknown error" })
    } finally {
      setIsExporting(false)
      setExportProgress(null)
    }
  }

  // Simulate export progress
  const simulateExport = async () => {
    const steps = [
      { status: 'preparing', message: 'Preparing data...', progress: 20 },
      { status: 'exporting', message: 'Exporting data...', progress: 60 },
      { status: 'compressing', message: 'Compressing file...', progress: 90 },
      { status: 'complete', message: 'Export complete!', progress: 100 }
    ]

    for (const step of steps) {
      await new Promise(resolve => setTimeout(resolve, 800))
      setExportProgress(prev => prev ? {
        ...prev,
        current: step.progress,
        status: step.status as any,
        message: step.message
      } : null)
    }
  }

  // Perform actual export
  const performExport = async (config: ExportConfig): Promise<{ success: boolean; fileUrl?: string; error?: string }> => {
    try {
      let fileUrl: string

      switch (config.format) {
        case 'excel':
          fileUrl = await exportToExcel(config)
          break
        case 'csv':
          fileUrl = await exportToCSV(config)
          break
        case 'pdf':
          fileUrl = await exportToPDF(config)
          break
        case 'json':
          fileUrl = await exportToJSON(config)
          break
        default:
          throw new Error(`Unsupported export format: ${config.format}`)
      }

      return { success: true, fileUrl }
    } catch (error) {
      return { success: false, error: error instanceof Error ? error.message : "Export failed" }
    }
  }

  // Get format icon
  const getFormatIcon = (format: string) => {
    switch (format) {
      case 'excel':
        return <FileSpreadsheet className="h-4 w-4" />
      case 'csv':
        return <FileText className="h-4 w-4" />
      case 'pdf':
        return <FileImage className="h-4 w-4" />
      case 'json':
        return <Database className="h-4 w-4" />
      default:
        return <FileText className="h-4 w-4" />
    }
  }

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Download className="h-5 w-5" />
            Data Export Manager
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-6">
          <Tabs value="configuration" className="w-full">
            <TabsList className="grid w-full grid-cols-3">
              <TabsTrigger value="configuration">Configuration</TabsTrigger>
              <TabsTrigger value="filters">Filters</TabsTrigger>
              <TabsTrigger value="columns">Columns</TabsTrigger>
            </TabsList>

            <TabsContent value="configuration" className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="dataType">Data Type</Label>
                  <Select
                    value={exportConfig.dataType}
                    onValueChange={(value) => handleConfigChange('dataType', value)}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {availableDataTypes.map(type => (
                        <SelectItem key={type} value={type}>
                          {type.charAt(0).toUpperCase() + type.slice(1)}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="format">Export Format</Label>
                  <Select
                    value={exportConfig.format}
                    onValueChange={(value) => handleConfigChange('format', value)}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="excel">Excel (.xlsx)</SelectItem>
                      <SelectItem value="csv">CSV (.csv)</SelectItem>
                      <SelectItem value="pdf">PDF (.pdf)</SelectItem>
                      <SelectItem value="json">JSON (.json)</SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="startDate">Start Date</Label>
                  <Input
                    type="date"
                    value={exportConfig.dateRange.start}
                    onChange={(e) => handleConfigChange('dateRange', {
                      ...exportConfig.dateRange,
                      start: e.target.value
                    })}
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="endDate">End Date</Label>
                  <Input
                    type="date"
                    value={exportConfig.dateRange.end}
                    onChange={(e) => handleConfigChange('dateRange', {
                      ...exportConfig.dateRange,
                      end: e.target.value
                    })}
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="fileName">File Name</Label>
                  <Input
                    value={exportConfig.fileName}
                    onChange={(e) => handleConfigChange('fileName', e.target.value)}
                    placeholder="Enter file name"
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="compression">Compression</Label>
                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="compression"
                      checked={exportConfig.compression}
                      onCheckedChange={(checked) => handleConfigChange('compression', checked)}
                    />
                    <Label htmlFor="compression">Compress file (ZIP)</Label>
                  </div>
                </div>
              </div>
            </TabsContent>

            <TabsContent value="filters" className="space-y-4">
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <Label>Export Filters</Label>
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={() => handleConfigChange('filters', {})}
                  >
                    Clear Filters
                  </Button>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div className="space-y-2">
                    <Label>Status</Label>
                    <Select
                      value={(exportConfig.filters.status ?? 'all') as string}
                      onValueChange={(value) => handleConfigChange('filters', {
                        ...exportConfig.filters,
                        status: value === 'all' ? undefined : value
                      })}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="All Statuses" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="all">All Statuses</SelectItem>
                        <SelectItem value="active">Active</SelectItem>
                        <SelectItem value="inactive">Inactive</SelectItem>
                        <SelectItem value="pending">Pending</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>

                  <div className="space-y-2">
                    <Label>Category</Label>
                    <Select
                      value={(exportConfig.filters.category ?? 'all') as string}
                      onValueChange={(value) => handleConfigChange('filters', {
                        ...exportConfig.filters,
                        category: value === 'all' ? undefined : value
                      })}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="All Categories" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="all">All Categories</SelectItem>
                        <SelectItem value="electronics">Electronics</SelectItem>
                        <SelectItem value="clothing">Clothing</SelectItem>
                        <SelectItem value="books">Books</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
              </div>
            </TabsContent>

            <TabsContent value="columns" className="space-y-4">
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <Label>Select Columns</Label>
                  <div className="flex gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={handleSelectAllColumns}
                    >
                      Select All
                    </Button>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={handleClearAllColumns}
                    >
                      Clear All
                    </Button>
                  </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {getColumnOptions(exportConfig.dataType).map(column => (
                    <div key={column} className="flex items-center space-x-2">
                      <Checkbox
                        id={column}
                        checked={exportConfig.columns.includes(column)}
                        onCheckedChange={(checked) => handleColumnToggle(column, checked as boolean)}
                      />
                      <Label htmlFor={column} className="capitalize">
                        {column.replace(/([A-Z])/g, ' $1').trim()}
                      </Label>
                    </div>
                  ))}
                </div>

                <div className="flex items-center space-x-2">
                  <Checkbox
                    id="includeHeaders"
                    checked={exportConfig.includeHeaders}
                    onCheckedChange={(checked) => handleConfigChange('includeHeaders', checked)}
                  />
                  <Label htmlFor="includeHeaders">Include column headers</Label>
                </div>
              </div>
            </TabsContent>
          </Tabs>

          {/* Export Progress */}
          {exportProgress && (
            <Card>
              <CardContent className="pt-6">
                <div className="space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="text-sm font-medium">{exportProgress.message}</span>
                    <span className="text-sm text-muted-foreground">
                      {exportProgress.current}% Complete
                    </span>
                  </div>
                  <Progress value={exportProgress.current} className="w-full" />
                  <div className="flex items-center gap-2 text-sm text-muted-foreground">
                    <div className={`w-2 h-2 rounded-full ${
                      exportProgress.status === 'complete' ? 'bg-green-500' :
                      exportProgress.status === 'error' ? 'bg-red-500' :
                      'bg-blue-500'
                    }`} />
                    {exportProgress.status.charAt(0).toUpperCase() + exportProgress.status.slice(1)}
                  </div>
                </div>
              </CardContent>
            </Card>
          )}

          {/* Export Button */}
          <div className="flex justify-end">
            <Button
              onClick={handleExport}
              disabled={isExporting || exportConfig.columns.length === 0}
              className="flex items-center gap-2"
            >
              {getFormatIcon(exportConfig.format)}
              {isExporting ? 'Exporting...' : `Export to ${exportConfig.format.toUpperCase()}`}
            </Button>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}

export default DataExportManager


