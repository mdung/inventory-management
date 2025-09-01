import React, { useState, useCallback } from 'react'
import { 
  Upload, Download, Edit, Trash2, Archive, RotateCcw, 
  CheckCircle, XCircle, Clock, AlertTriangle, Settings,
  Database, FileText, Shield, Sync, Validation
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { useToast } from '@/hooks/use-toast'
import { BulkOperationsDto } from '@/types/bulk-operations'

export interface BulkOperationJob {
  id: string
  operationType: string
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED' | 'CANCELLED'
  totalRecords: number
  processedRecords: number
  successRecords: number
  errorRecords: number
  createdAt: string
  completedAt?: string
  errors?: string[]
}

export interface BulkOperationResult {
  jobId: string
  success: boolean
  message: string
  affectedCount: number
  timestamp: string
  errors?: string[]
}

interface EnhancedBulkOperationsProps {
  selectedItems: string[]
  totalItems: number
  onSelectionChange: (selectedIds: string[]) => void
}

const EnhancedBulkOperations: React.FC<EnhancedBulkOperationsProps> = ({
  selectedItems,
  totalItems,
  onSelectionChange
}) => {
  const [activeTab, setActiveTab] = useState('import')
  const [operationHistory, setOperationHistory] = useState<BulkOperationResult[]>([])
  const [activeJobs, setActiveJobs] = useState<BulkOperationJob[]>([])
  const [isProcessing, setIsProcessing] = useState(false)
  const [progress, setProgress] = useState(0)
  const { toast } = useToast()

  const selectedCount = selectedItems.length

  // Bulk Operations Configuration
  const bulkOperations = [
    {
      id: 'bulk-import',
      name: 'Bulk Import',
      description: 'Import data from CSV/Excel files',
      icon: <Upload className="h-5 w-5" />,
      category: 'import'
    },
    {
      id: 'bulk-export',
      name: 'Bulk Export',
      description: 'Export data to various formats',
      icon: <Download className="h-5 w-5" />,
      category: 'export'
    },
    {
      id: 'bulk-update',
      name: 'Bulk Update',
      description: 'Update multiple entities at once',
      icon: <Edit className="h-5 w-5" />,
      category: 'update'
    },
    {
      id: 'bulk-delete',
      name: 'Bulk Delete',
      description: 'Delete multiple entities safely',
      icon: <Trash2 className="h-5 w-5" />,
      category: 'delete'
    },
    {
      id: 'bulk-inventory-adjustment',
      name: 'Inventory Adjustments',
      description: 'Bulk inventory quantity adjustments',
      icon: <Database className="h-5 w-5" />,
      category: 'inventory'
    },
    {
      id: 'bulk-sync',
      name: 'Data Synchronization',
      description: 'Sync data with external systems',
      icon: <Sync className="h-5 w-5" />,
      category: 'sync'
    },
    {
      id: 'bulk-validation',
      name: 'Data Validation',
      description: 'Validate data against business rules',
      icon: <Validation className="h-5 w-5" />,
      category: 'validation'
    },
    {
      id: 'bulk-archival',
      name: 'Data Archival',
      description: 'Archive data according to policies',
      icon: <Archive className="h-5 w-5" />,
      category: 'archival'
    }
  ]

  const executeBulkOperation = useCallback(async (operationId: string) => {
    if (selectedCount === 0) {
      toast({
        title: "No items selected",
        description: "Please select items to perform bulk operations on",
        variant: "destructive"
      })
      return
    }

    setIsProcessing(true)
    setProgress(0)

    try {
      // Simulate bulk operation execution
      for (let i = 0; i <= 100; i += 10) {
        setProgress(i)
        await new Promise(resolve => setTimeout(resolve, 200))
      }

      // Create operation result
      const result: BulkOperationResult = {
        jobId: `job_${Date.now()}`,
        success: true,
        message: `Successfully processed ${selectedCount} items`,
        affectedCount: selectedCount,
        timestamp: new Date().toISOString()
      }

      setOperationHistory(prev => [result, ...prev.slice(0, 49)])
      
      toast({
        title: "Operation completed",
        description: result.message,
        variant: "default"
      })

      // Clear selection after successful operation
      onSelectionChange([])

    } catch (error) {
      toast({
        title: "Operation failed",
        description: error instanceof Error ? error.message : "Unknown error occurred",
        variant: "destructive"
      })
    } finally {
      setIsProcessing(false)
      setProgress(0)
    }
  }, [selectedCount, toast, onSelectionChange])

  const cancelJob = useCallback(async (jobId: string) => {
    try {
      // Simulate job cancellation
      await new Promise(resolve => setTimeout(resolve, 500))
      
      setActiveJobs(prev => prev.map(job => 
        job.id === jobId 
          ? { ...job, status: 'CANCELLED', completedAt: new Date().toISOString() }
          : job
      ))

      toast({
        title: "Job cancelled",
        description: "The bulk operation job has been cancelled successfully",
        variant: "default"
      })
    } catch (error) {
      toast({
        title: "Cancellation failed",
        description: "Failed to cancel the job",
        variant: "destructive"
      })
    }
  }, [toast])

  const getOperationIcon = (category: string) => {
    switch (category) {
      case 'import': return <Upload className="h-4 w-4" />
      case 'export': return <Download className="h-4 w-4" />
      case 'update': return <Edit className="h-4 w-4" />
      case 'delete': return <Trash2 className="h-4 w-4" />
      case 'inventory': return <Database className="h-4 w-4" />
      case 'sync': return <Sync className="h-4 w-4" />
      case 'validation': return <Validation className="h-4 w-4" />
      case 'archival': return <Archive className="h-4 w-4" />
      default: return <Settings className="h-4 w-4" />
    }
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'COMPLETED': return 'bg-green-100 text-green-800'
      case 'PROCESSING': return 'bg-blue-100 text-blue-800'
      case 'FAILED': return 'bg-red-100 text-red-800'
      case 'CANCELLED': return 'bg-gray-100 text-gray-800'
      default: return 'bg-yellow-100 text-yellow-800'
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold">Enhanced Bulk Operations</h2>
          <p className="text-gray-600">
            {selectedCount > 0 
              ? `${selectedCount} of ${totalItems} items selected`
              : 'Select items to perform bulk operations'
            }
          </p>
        </div>
        
        {selectedCount > 0 && (
          <Button
            variant="outline"
            onClick={() => onSelectionChange([])}
          >
            Clear Selection
          </Button>
        )}
      </div>

      {/* Progress Bar */}
      {isProcessing && (
        <Card>
          <CardContent className="pt-6">
            <div className="space-y-2">
              <div className="flex items-center justify-between text-sm">
                <span>Processing bulk operation...</span>
                <span>{progress}%</span>
              </div>
              <Progress value={progress} className="w-full" />
            </div>
          </CardContent>
        </Card>
      )}

      {/* Main Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="grid w-full grid-cols-5">
          <TabsTrigger value="import">Import</TabsTrigger>
          <TabsTrigger value="export">Export</TabsTrigger>
          <TabsTrigger value="update">Update</TabsTrigger>
          <TabsTrigger value="inventory">Inventory</TabsTrigger>
          <TabsTrigger value="advanced">Advanced</TabsTrigger>
        </TabsList>

        {/* Import Tab */}
        <TabsContent value="import" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {bulkOperations
              .filter(op => op.category === 'import')
              .map(operation => (
                <Card key={operation.id} className="hover:shadow-md transition-shadow">
                  <CardHeader className="pb-3">
                    <div className="flex items-center space-x-2">
                      {operation.icon}
                      <CardTitle className="text-lg">{operation.name}</CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-gray-600 mb-4">{operation.description}</p>
                    <Button 
                      onClick={() => executeBulkOperation(operation.id)}
                      disabled={selectedCount === 0 || isProcessing}
                      className="w-full"
                    >
                      {operation.name}
                    </Button>
                  </CardContent>
                </Card>
              ))}
          </div>
        </TabsContent>

        {/* Export Tab */}
        <TabsContent value="export" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {bulkOperations
              .filter(op => op.category === 'export')
              .map(operation => (
                <Card key={operation.id} className="hover:shadow-md transition-shadow">
                  <CardHeader className="pb-3">
                    <div className="flex items-center space-x-2">
                      {operation.icon}
                      <CardTitle className="text-lg">{operation.name}</CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-gray-600 mb-4">{operation.description}</p>
                    <Button 
                      onClick={() => executeBulkOperation(operation.id)}
                      disabled={selectedCount === 0 || isProcessing}
                      className="w-full"
                    >
                      {operation.name}
                    </Button>
                  </CardContent>
                </Card>
              ))}
          </div>
        </TabsContent>

        {/* Update Tab */}
        <TabsContent value="update" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {bulkOperations
              .filter(op => op.category === 'update' || op.category === 'delete')
              .map(operation => (
                <Card key={operation.id} className="hover:shadow-md transition-shadow">
                  <CardHeader className="pb-3">
                    <div className="flex items-center space-x-2">
                      {operation.icon}
                      <CardTitle className="text-lg">{operation.name}</CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-gray-600 mb-4">{operation.description}</p>
                    <Button 
                      onClick={() => executeBulkOperation(operation.id)}
                      disabled={selectedCount === 0 || isProcessing}
                      variant={operation.category === 'delete' ? 'destructive' : 'default'}
                      className="w-full"
                    >
                      {operation.name}
                    </Button>
                  </CardContent>
                </Card>
              ))}
          </div>
        </TabsContent>

        {/* Inventory Tab */}
        <TabsContent value="inventory" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {bulkOperations
              .filter(op => op.category === 'inventory')
              .map(operation => (
                <Card key={operation.id} className="hover:shadow-md transition-shadow">
                  <CardHeader className="pb-3">
                    <div className="flex items-center space-x-2">
                      {operation.icon}
                      <CardTitle className="text-lg">{operation.name}</CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-gray-600 mb-4">{operation.description}</p>
                    <Button 
                      onClick={() => executeBulkOperation(operation.id)}
                      disabled={selectedCount === 0 || isProcessing}
                      className="w-full"
                    >
                      {operation.name}
                    </Button>
                  </CardContent>
                </Card>
              ))}
          </div>
        </TabsContent>

        {/* Advanced Tab */}
        <TabsContent value="advanced" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {bulkOperations
              .filter(op => ['sync', 'validation', 'archival'].includes(op.category))
              .map(operation => (
                <Card key={operation.id} className="hover:shadow-md transition-shadow">
                  <CardHeader className="pb-3">
                    <div className="flex items-center space-x-2">
                      {operation.icon}
                      <CardTitle className="text-lg">{operation.name}</CardTitle>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-gray-600 mb-4">{operation.description}</p>
                    <Button 
                      onClick={() => executeBulkOperation(operation.id)}
                      disabled={selectedCount === 0 || isProcessing}
                      className="w-full"
                    >
                      {operation.name}
                    </Button>
                  </CardContent>
                </Card>
              ))}
          </div>
        </TabsContent>
      </Tabs>

      {/* Operation History */}
      {operationHistory.length > 0 && (
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center space-x-2">
              <CheckCircle className="h-5 w-5 text-green-600" />
              <span>Operation History</span>
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {operationHistory.slice(0, 5).map((result, index) => (
                <div key={index} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                  <div className="flex items-center space-x-3">
                    {result.success ? (
                      <CheckCircle className="h-5 w-5 text-green-600" />
                    ) : (
                      <XCircle className="h-5 w-5 text-red-600" />
                    )}
                    <div>
                      <p className="font-medium">{result.message}</p>
                      <p className="text-sm text-gray-600">
                        {new Date(result.timestamp).toLocaleString()}
                      </p>
                    </div>
                  </div>
                  <Badge variant={result.success ? "default" : "destructive"}>
                    {result.success ? "Success" : "Failed"}
                  </Badge>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      )}

      {/* Active Jobs */}
      {activeJobs.length > 0 && (
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center space-x-2">
              <Clock className="h-5 w-5 text-blue-600" />
              <span>Active Jobs</span>
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {activeJobs.map((job) => (
                <div key={job.id} className="flex items-center justify-between p-3 bg-blue-50 rounded-lg">
                  <div className="flex items-center space-x-3">
                    <div className="flex items-center space-x-2">
                      {getOperationIcon(job.operationType.toLowerCase())}
                      <span className="font-medium">{job.operationType}</span>
                    </div>
                    <div className="text-sm text-gray-600">
                      {job.processedRecords} / {job.totalRecords} processed
                    </div>
                  </div>
                  <div className="flex items-center space-x-2">
                    <Badge className={getStatusColor(job.status)}>
                      {job.status}
                    </Badge>
                    {job.status === 'PROCESSING' && (
                      <Button
                        size="sm"
                        variant="outline"
                        onClick={() => cancelJob(job.id)}
                      >
                        Cancel
                      </Button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      )}
    </div>
  )
}

export default EnhancedBulkOperations


