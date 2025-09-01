import React, { useState } from 'react'
import { Wifi, WifiOff, Download, Search, CheckSquare, Printer, Zap, Database, FileText, Settings } from 'lucide-react'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { useToast } from '@/hooks/use-toast'
import realtimeService from '@/services/realtimeService'
import DataExportManager from '@/components/export/DataExportManager'
import AdvancedSearch from '@/components/search/AdvancedSearch'
import BulkOperationsManager from '@/components/bulk/BulkOperationsManager'
import PrintManager from '@/components/print/PrintManager'

const AdvancedFeaturesDemo: React.FC = () => {
  const { toast } = useToast()
  const [selectedItems, setSelectedItems] = useState<string[]>([])
  const [isRealtimeConnected, setIsRealtimeConnected] = useState(false)

  // Mock data for demo
  const mockProducts = [
    { id: '1', name: 'Laptop', category: 'Electronics', price: 999.99, stock: 50 },
    { id: '2', name: 'Mouse', category: 'Electronics', price: 29.99, stock: 100 },
    { id: '3', name: 'Keyboard', category: 'Electronics', price: 79.99, stock: 75 },
    { id: '4', name: 'Monitor', category: 'Electronics', price: 299.99, stock: 25 },
    { id: '5', name: 'Headphones', category: 'Electronics', price: 149.99, stock: 60 }
  ]

  // Mock search configuration
  const searchConfig = {
    entityType: 'products',
    availableFields: [
      { key: 'name', label: 'Product Name', type: 'text' },
      { key: 'category', label: 'Category', type: 'select', options: ['Electronics', 'Clothing', 'Books'] },
      { key: 'price', label: 'Price', type: 'number' },
      { key: 'stock', label: 'Stock Level', type: 'number' },
      { key: 'status', label: 'Status', type: 'select', options: ['Active', 'Inactive', 'Discontinued'] }
    ],
    operators: [
      { key: 'equals', label: 'Equals', types: ['text', 'number', 'boolean', 'select'] },
      { key: 'contains', label: 'Contains', types: ['text'] },
      { key: 'greater_than', label: 'Greater Than', types: ['number', 'date'] },
      { key: 'less_than', label: 'Less Than', types: ['number', 'date'] }
    ]
  }

  // Mock bulk operations
  const bulkOperations = [
    {
      id: 'activate',
      name: 'Activate',
      description: 'Activate selected products',
      icon: <Zap className="h-5 w-5" />,
      action: async (ids: string[]) => {
        await new Promise(resolve => setTimeout(resolve, 1000))
        return { success: true, message: `Activated ${ids.length} products`, affectedCount: ids.length }
      },
      requiresConfirmation: false
    },
    {
      id: 'deactivate',
      name: 'Deactivate',
      description: 'Deactivate selected products',
      icon: <WifiOff className="h-5 w-5" />,
      action: async (ids: string[]) => {
        await new Promise(resolve => setTimeout(resolve, 1000))
        return { success: true, message: `Deactivated ${ids.length} products`, affectedCount: ids.length }
      },
      requiresConfirmation: true,
      confirmationMessage: 'Are you sure you want to deactivate these products?'
    },
    {
      id: 'export',
      name: 'Export',
      description: 'Export selected products',
      icon: <Download className="h-5 w-5" />,
      action: async (ids: string[]) => {
        await new Promise(resolve => setTimeout(resolve, 1500))
        return { success: true, message: `Exported ${ids.length} products`, affectedCount: ids.length }
      },
      requiresConfirmation: false
    }
  ]

  // Mock print templates
  const printTemplates = [
    {
      id: 'product-list',
      name: 'Product List',
      description: 'Simple list of products with basic information',
      layout: {
        id: 'a4-portrait',
        name: 'A4 Portrait',
        description: 'Standard A4 portrait layout',
        orientation: 'portrait' as const,
        pageSize: 'A4' as const,
        margins: { top: 20, right: 20, bottom: 20, left: 20 },
        header: true,
        footer: true,
        showPageNumbers: true,
        showTimestamp: true,
        showLogo: false
      },
      content: (
        <div className="space-y-4">
          <h1 className="text-2xl font-bold text-center">Product Inventory Report</h1>
          <div className="text-sm text-gray-600 text-center">
            Generated on {new Date().toLocaleDateString()}
          </div>
          <table className="w-full border-collapse border border-gray-300">
            <thead>
              <tr className="bg-gray-100">
                <th className="border border-gray-300 p-2 text-left">ID</th>
                <th className="border border-gray-300 p-2 text-left">Name</th>
                <th className="border border-gray-300 p-2 text-left">Category</th>
                <th className="border border-gray-300 p-2 text-left">Price</th>
                <th className="border border-gray-300 p-2 text-left">Stock</th>
              </tr>
            </thead>
            <tbody>
              {mockProducts.map(product => (
                <tr key={product.id}>
                  <td className="border border-gray-300 p-2">{product.id}</td>
                  <td className="border border-gray-300 p-2">{product.name}</td>
                  <td className="border border-gray-300 p-2">{product.category}</td>
                  <td className="border border-gray-300 p-2">${product.price}</td>
                  <td className="border border-gray-300 p-2">{product.stock}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )
    }
  ]

  // Handle search
  const handleSearch = (criteria: any[]) => {
    toast({
      title: "Search Executed",
      description: `Found ${criteria.length} search criteria`,
      variant: "success"
    })
  }

  // Handle search clear
  const handleSearchClear = () => {
    toast({
      title: "Search Cleared",
      description: "All search criteria have been cleared",
      variant: "info"
    })
  }

  // Handle export
  const handleExport = (config: any) => {
    toast({
      title: "Export Started",
      description: `Exporting ${config.dataType} to ${config.format}`,
      variant: "info"
    })
  }

  // Handle export complete
  const handleExportComplete = (result: any) => {
    if (result.success) {
      toast({
        title: "Export Complete",
        description: result.fileUrl ? `File saved as ${result.fileUrl}` : "Export completed successfully",
        variant: "success"
      })
    } else {
      toast({
        title: "Export Failed",
        description: result.error || "Export failed",
        variant: "destructive"
      })
    }
  }

  // Handle bulk operation complete
  const handleBulkOperationComplete = (result: any) => {
    if (result.success) {
      toast({
        title: "Bulk Operation Complete",
        description: result.message,
        variant: "success"
      })
    } else {
      toast({
        title: "Bulk Operation Failed",
        description: result.message,
        variant: "destructive"
      })
    }
  }

  // Handle print start
  const handlePrintStart = (config: any) => {
    toast({
      title: "Print Started",
      description: `Preparing to print with ${config.layout.name} layout`,
      variant: "info"
    })
  }

  // Handle print complete
  const handlePrintComplete = (success: boolean, message: string) => {
    if (success) {
      toast({
        title: "Print Complete",
        description: message,
        variant: "success"
      })
    } else {
      toast({
        title: "Print Failed",
        description: message,
        variant: "destructive"
      })
    }
  }

  // Toggle real-time connection
  const toggleRealtime = () => {
    if (isRealtimeConnected) {
      realtimeService.disconnect()
      setIsRealtimeConnected(false)
      toast({
        title: "Disconnected",
        description: "Real-time updates have been disabled",
        variant: "info"
      })
    } else {
      realtimeService.connect({
        url: 'ws://localhost:8080',
        tenantId: 'demo-tenant',
        userId: 'demo-user',
        autoReconnect: true,
        reconnectDelay: 1000
      }).then(() => {
        setIsRealtimeConnected(true)
        toast({
          title: "Connected",
          description: "Real-time updates are now active",
          variant: "success"
        })
      }).catch(error => {
        toast({
          title: "Connection Failed",
          description: "Could not connect to real-time service",
          variant: "destructive"
        })
      })
    }
  }

  return (
    <div className="container mx-auto p-6 space-y-6">
      <div className="text-center space-y-4">
        <h1 className="text-4xl font-bold">Advanced Features Demo</h1>
        <p className="text-xl text-muted-foreground">
          Explore the powerful advanced features of the Inventory Management System
        </p>
      </div>

      <Tabs value="overview" className="w-full">
        <TabsList className="grid w-full grid-cols-6">
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="realtime">Real-time</TabsTrigger>
          <TabsTrigger value="offline">Offline</TabsTrigger>
          <TabsTrigger value="export">Export</TabsTrigger>
          <TabsTrigger value="search">Search</TabsTrigger>
          <TabsTrigger value="bulk">Bulk Ops</TabsTrigger>
          <TabsTrigger value="print">Print</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Zap className="h-5 w-5 text-blue-500" />
                  Real-time Updates
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground mb-4">
                  Live data synchronization with WebSocket support for instant updates across all users.
                </p>
                <div className="flex items-center gap-2">
                  <Badge variant="secondary">WebSocket</Badge>
                  <Badge variant="secondary">Live Sync</Badge>
                  <Badge variant="secondary">Multi-tenant</Badge>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <WifiOff className="h-5 w-5 text-green-500" />
                  Offline Support
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground mb-4">
                  PWA capabilities with service worker for offline functionality and background sync.
                </p>
                <div className="flex items-center gap-2">
                  <Badge variant="secondary">Service Worker</Badge>
                  <Badge variant="secondary">PWA</Badge>
                  <Badge variant="secondary">Offline Cache</Badge>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Download className="h-5 w-5 text-purple-500" />
                  Data Export
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground mb-4">
                  Multi-format export including Excel, CSV, PDF, and JSON with compression support.
                </p>
                <div className="flex items-center gap-2">
                  <Badge variant="secondary">Excel</Badge>
                  <Badge variant="secondary">PDF</Badge>
                  <Badge variant="secondary">CSV</Badge>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Search className="h-5 w-5 text-orange-500" />
                  Advanced Search
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground mb-4">
                  Multi-criteria search with saved filters, search history, and complex operators.
                </p>
                <div className="flex items-center gap-2">
                  <Badge variant="secondary">Multi-criteria</Badge>
                  <Badge variant="secondary">Saved Filters</Badge>
                  <Badge variant="secondary">History</Badge>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <CheckSquare className="h-5 w-5 text-red-500" />
                  Bulk Operations
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground mb-4">
                  Multi-select tables with batch processing, progress tracking, and operation history.
                </p>
                <div className="flex items-center gap-2">
                  <Badge variant="secondary">Multi-select</Badge>
                  <Badge variant="secondary">Batch Processing</Badge>
                  <Badge variant="secondary">Progress</Badge>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Printer className="h-5 w-5 text-gray-500" />
                  Print Functionality
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-muted-foreground mb-4">
                  Professional print layouts with templates, preview, and multiple format support.
                </p>
                <div className="flex items-center gap-2">
                  <Badge variant="secondary">Templates</Badge>
                  <Badge variant="secondary">Preview</Badge>
                  <Badge variant="secondary">Layouts</Badge>
                </div>
              </CardContent>
            </Card>
          </div>
        </TabsContent>

        <TabsContent value="realtime" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Zap className="h-5 w-5" />
                Real-time Updates
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-muted-foreground">
                    WebSocket-based real-time updates for live data synchronization
                  </p>
                  <div className="flex items-center gap-2 mt-2">
                    <Badge variant={isRealtimeConnected ? "default" : "secondary"}>
                      {isRealtimeConnected ? "Connected" : "Disconnected"}
                    </Badge>
                    <div className={`w-2 h-2 rounded-full ${
                      isRealtimeConnected ? 'bg-green-500' : 'bg-gray-400'
                    }`} />
                  </div>
                </div>
                <Button onClick={toggleRealtime} variant={isRealtimeConnected ? "destructive" : "default"}>
                  {isRealtimeConnected ? "Disconnect" : "Connect"}
                </Button>
              </div>
              
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="p-4 border rounded-lg">
                  <h4 className="font-medium mb-2">Features</h4>
                  <ul className="text-sm text-muted-foreground space-y-1">
                    <li>• WebSocket connection management</li>
                    <li>• Auto-reconnection with configurable delays</li>
                    <li>• Multi-tenant support</li>
                    <li>• Event-based architecture</li>
                    <li>• Real-time notifications</li>
                  </ul>
                </div>
                <div className="p-4 border rounded-lg">
                  <h4 className="font-medium mb-2">Event Types</h4>
                  <ul className="text-sm text-muted-foreground space-y-1">
                    <li>• Stock updates</li>
                    <li>• Order changes</li>
                    <li>• Inventory alerts</li>
                    <li>• System notifications</li>
                    <li>• Custom events</li>
                  </ul>
                </div>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="offline" className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <WifiOff className="h-5 w-5" />
                Offline Support & PWA
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <h4 className="font-medium mb-3">Service Worker</h4>
                  <ul className="text-sm text-muted-foreground space-y-2">
                    <li>• Static file caching</li>
                    <li>• API response caching</li>
                    <li>• Offline fallback pages</li>
                    <li>• Background sync</li>
                    <li>• Push notifications</li>
                  </ul>
                </div>
                <div>
                  <h4 className="font-medium mb-3">PWA Features</h4>
                  <ul className="text-sm text-muted-foreground space-y-2">
                    <li>• Installable app</li>
                    <li>• Offline functionality</li>
                    <li>• App shortcuts</li>
                    <li>• Splash screen</li>
                    <li>• Theme colors</li>
                  </ul>
                </div>
              </div>
              
              <div className="p-4 bg-blue-50 border border-blue-200 rounded-lg">
                <h4 className="font-medium text-blue-900 mb-2">How to Test</h4>
                <ol className="text-sm text-blue-800 space-y-1 list-decimal list-inside">
                  <li>Open Chrome DevTools → Application → Service Workers</li>
                  <li>Check "Offline" checkbox to simulate offline mode</li>
                  <li>Navigate to different pages to see offline fallback</li>
                  <li>Refresh the page to see cached content</li>
                </ol>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="export" className="space-y-6">
          <DataExportManager
            onExportStart={handleExport}
            onExportComplete={handleExportComplete}
            availableDataTypes={['products', 'inventory', 'orders', 'customers', 'suppliers']}
            defaultFilters={{ status: 'active' }}
          />
        </TabsContent>

        <TabsContent value="search" className="space-y-6">
          <AdvancedSearch
            config={searchConfig}
            onSearch={handleSearch}
            onClear={handleSearchClear}
          />
        </TabsContent>

        <TabsContent value="bulk" className="space-y-6">
          <div className="space-y-4">
            <div className="flex items-center gap-2">
              <CheckSquare className="h-5 w-5" />
              <h3 className="text-lg font-medium">Product Selection</h3>
            </div>
            
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
              {mockProducts.map(product => (
                <div
                  key={product.id}
                  className={`p-3 border rounded-lg cursor-pointer transition-colors ${
                    selectedItems.includes(product.id)
                      ? 'border-primary bg-primary/5'
                      : 'border-border hover:border-primary/50'
                  }`}
                  onClick={() => {
                    setSelectedItems(prev => 
                      prev.includes(product.id)
                        ? prev.filter(id => id !== product.id)
                        : [...prev, product.id]
                    )
                  }}
                >
                  <div className="flex items-center justify-between">
                    <div>
                      <h4 className="font-medium">{product.name}</h4>
                      <p className="text-sm text-muted-foreground">{product.category}</p>
                    </div>
                    <div className="text-right">
                      <p className="font-medium">${product.price}</p>
                      <p className="text-sm text-muted-foreground">Stock: {product.stock}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
          
          <BulkOperationsManager
            selectedItems={selectedItems}
            totalItems={mockProducts.length}
            availableOperations={bulkOperations}
            onSelectionChange={setSelectedItems}
            onOperationComplete={handleBulkOperationComplete}
          />
        </TabsContent>

        <TabsContent value="print" className="space-y-6">
          <PrintManager
            templates={printTemplates}
            onPrintStart={handlePrintStart}
            onPrintComplete={handlePrintComplete}
          />
        </TabsContent>
      </Tabs>
    </div>
  )
}

export default AdvancedFeaturesDemo


