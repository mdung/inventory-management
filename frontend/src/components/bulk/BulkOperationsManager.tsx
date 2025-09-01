import React, { useState, useCallback } from 'react'
import { CheckSquare, Square, Trash2, Edit, Copy, Archive, Download, Upload, Settings, AlertTriangle } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Progress } from '@/components/ui/progress'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { useToast } from '@/hooks/use-toast'

export interface BulkOperation {
  id: string
  name: string
  description: string
  icon: React.ReactNode
  action: (selectedIds: string[]) => Promise<{ success: boolean; message: string; affectedCount: number }>
  requiresConfirmation: boolean
  confirmationMessage?: string
  batchSize?: number
  isDestructive?: boolean
}

export interface BulkOperationResult {
  operationId: string
  success: boolean
  message: string
  affectedCount: number
  timestamp: string
  errors?: string[]
}

interface BulkOperationsManagerProps {
  selectedItems: string[]
  totalItems: number
  availableOperations: BulkOperation[]
  onSelectionChange: (selectedIds: string[]) => void
  onOperationComplete?: (result: BulkOperationResult) => void
  className?: string
}

const BulkOperationsManager: React.FC<BulkOperationsManagerProps> = ({
  selectedItems,
  totalItems,
  availableOperations,
  onSelectionChange,
  onOperationComplete,
  className = ''
}) => {
  const { toast } = useToast()
  const [isProcessing, setIsProcessing] = useState(false)
  const [operationProgress, setOperationProgress] = useState<{
    current: number
    total: number
    operation: string
    status: 'preparing' | 'processing' | 'complete' | 'error'
  } | null>(null)
  const [operationHistory, setOperationHistory] = useState<BulkOperationResult[]>([])
  const [isHistoryOpen, setIsHistoryOpen] = useState(false)

  const selectedCount = selectedItems.length
  const isAllSelected = selectedCount === totalItems && totalItems > 0
  const isIndeterminate = selectedCount > 0 && selectedCount < totalItems

  // Select all items
  const selectAll = useCallback(() => {
    // This would typically fetch all item IDs from the current view
    // For now, we'll simulate it
    const allIds = Array.from({ length: totalItems }, (_, i) => `item-${i + 1}`)
    onSelectionChange(allIds)
  }, [totalItems, onSelectionChange])

  // Deselect all items
  const deselectAll = useCallback(() => {
    onSelectionChange([])
  }, [onSelectionChange])

  // Toggle selection of all items
  const toggleSelectAll = useCallback(() => {
    if (isAllSelected) {
      deselectAll()
    } else {
      selectAll()
    }
  }, [isAllSelected, selectAll, deselectAll])

  // Execute bulk operation
  const executeOperation = useCallback(async (operation: BulkOperation) => {
    if (selectedCount === 0) {
      toast({
        title: "No Items Selected",
        description: "Please select items to perform this operation",
        variant: "destructive"
      })
      return
    }

    // Show confirmation for destructive operations
    if (operation.requiresConfirmation) {
      const confirmed = window.confirm(
        operation.confirmationMessage || 
        `Are you sure you want to ${operation.name.toLowerCase()} ${selectedCount} selected items?`
      )
      if (!confirmed) return
    }

    setIsProcessing(true)
    setOperationProgress({
      current: 0,
      total: selectedCount,
      operation: operation.name,
      status: 'preparing'
    })

    try {
      // Process in batches if specified
      const batchSize = operation.batchSize || selectedCount
      const batches = Math.ceil(selectedCount / batchSize)
      let processedCount = 0
      let errors: string[] = []

      for (let i = 0; i < batches; i++) {
        const start = i * batchSize
        const end = Math.min(start + batchSize, selectedCount)
        const batchIds = selectedItems.slice(start, end)

        setOperationProgress(prev => prev ? {
          ...prev,
          current: processedCount,
          status: 'processing'
        } : null)

        try {
          const result = await operation.action(batchIds)
          processedCount += result.affectedCount
          
          if (!result.success) {
            errors.push(result.message)
          }
        } catch (error) {
          errors.push(`Batch ${i + 1} failed: ${error instanceof Error ? error.message : 'Unknown error'}`)
        }

        // Small delay to show progress
        await new Promise(resolve => setTimeout(resolve, 100))
      }

      // Create operation result
      const operationResult: BulkOperationResult = {
        operationId: operation.id,
        success: errors.length === 0,
        message: `Successfully processed ${processedCount} items`,
        affectedCount: processedCount,
        timestamp: new Date().toISOString(),
        errors: errors.length > 0 ? errors : undefined
      }

      // Add to history
      setOperationHistory(prev => [operationResult, ...prev.slice(0, 49)]) // Keep last 50

      // Update progress
      setOperationProgress(prev => prev ? {
        ...prev,
        current: processedCount,
        status: errors.length === 0 ? 'complete' : 'error'
      } : null)

      // Show result toast
      if (errors.length === 0) {
        toast({
          title: "Operation Complete",
          description: operationResult.message,
          variant: "success"
        })
      } else {
        toast({
          title: "Operation Completed with Errors",
          description: `${processedCount} items processed, ${errors.length} errors occurred`,
          variant: "warning"
        })
      }

      // Notify parent component
      onOperationComplete?.(operationResult)

      // Clear selection after successful operation
      if (errors.length === 0) {
        onSelectionChange([])
      }

    } catch (error) {
      console.error('Bulk operation failed:', error)
      
      const operationResult: BulkOperationResult = {
        operationId: operation.id,
        success: false,
        message: error instanceof Error ? error.message : 'Operation failed',
        affectedCount: 0,
        timestamp: new Date().toISOString(),
        errors: [error instanceof Error ? error.message : 'Unknown error']
      }

      setOperationHistory(prev => [operationResult, ...prev.slice(0, 49)])
      setOperationProgress(prev => prev ? { ...prev, status: 'error' } : null)

      toast({
        title: "Operation Failed",
        description: operationResult.message,
        variant: "destructive"
      })

      onOperationComplete?.(operationResult)
    } finally {
      // Clear progress after a delay
      setTimeout(() => {
        setOperationProgress(null)
        setIsProcessing(false)
      }, 2000)
    }
  }, [selectedCount, selectedItems, onSelectionChange, onOperationComplete, toast])

  // Get selection status icon
  const getSelectionIcon = () => {
    if (isAllSelected) {
      return <CheckSquare className="h-5 w-5" />
    } else if (isIndeterminate) {
      return <div className="h-5 w-5 border-2 border-current rounded" />
    } else {
      return <Square className="h-5 w-5" />
    }
  }

  // Get selection status text
  const getSelectionText = () => {
    if (selectedCount === 0) {
      return "No items selected"
    } else if (isAllSelected) {
      return `All ${totalItems} items selected`
    } else {
      return `${selectedCount} of ${totalItems} items selected`
    }
  }

  return (
    <div className={`space-y-4 ${className}`}>
      {/* Selection Status */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <Button
                variant="ghost"
                size="sm"
                onClick={toggleSelectAll}
                className="p-1"
              >
                {getSelectionIcon()}
              </Button>
              <div>
                <p className="font-medium">{getSelectionText()}</p>
                <p className="text-sm text-muted-foreground">
                  Click to {isAllSelected ? 'deselect all' : 'select all'}
                </p>
              </div>
            </div>
            
            {selectedCount > 0 && (
              <div className="flex items-center gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  onClick={deselectAll}
                >
                  Clear Selection
                </Button>
                <Badge variant="secondary">
                  {selectedCount} selected
                </Badge>
              </div>
            )}
          </div>
        </CardContent>
      </Card>

      {/* Bulk Operations */}
      {selectedCount > 0 && (
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Settings className="h-5 w-5" />
              Bulk Operations
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
              {availableOperations.map(operation => (
                <Button
                  key={operation.id}
                  variant={operation.isDestructive ? "destructive" : "outline"}
                  onClick={() => executeOperation(operation)}
                  disabled={isProcessing}
                  className="h-auto p-4 flex flex-col items-center gap-2 text-center"
                >
                  {operation.icon}
                  <div>
                    <div className="font-medium">{operation.name}</div>
                    <div className="text-xs text-muted-foreground">
                      {operation.description}
                    </div>
                  </div>
                </Button>
              ))}
            </div>
          </CardContent>
        </Card>
      )}

      {/* Operation Progress */}
      {operationProgress && (
        <Card>
          <CardContent className="pt-6">
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span className="font-medium">{operationProgress.operation}</span>
                <span className="text-sm text-muted-foreground">
                  {operationProgress.current} / {operationProgress.total}
                </span>
              </div>
              <Progress 
                value={(operationProgress.current / operationProgress.total) * 100} 
                className="w-full" 
              />
              <div className="flex items-center gap-2 text-sm">
                <div className={`w-2 h-2 rounded-full ${
                  operationProgress.status === 'complete' ? 'bg-green-500' :
                  operationProgress.status === 'error' ? 'bg-red-500' :
                  'bg-blue-500'
                }`} />
                <span className="capitalize">{operationProgress.status}</span>
              </div>
            </div>
          </CardContent>
        </Card>
      )}

      {/* Operation History */}
      <div className="flex justify-between items-center">
        <h3 className="text-lg font-medium">Operation History</h3>
        <Dialog open={isHistoryOpen} onOpenChange={setIsHistoryOpen}>
          <DialogTrigger asChild>
            <Button variant="outline" size="sm">
              View Full History
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-4xl max-h-[80vh] overflow-y-auto">
            <DialogHeader>
              <DialogTitle>Operation History</DialogTitle>
            </DialogHeader>
            <div className="space-y-3">
              {operationHistory.map((result, index) => (
                <div key={index} className="p-3 border rounded-lg">
                  <div className="flex items-center justify-between mb-2">
                    <div className="flex items-center gap-2">
                      <Badge variant={result.success ? "default" : "destructive"}>
                        {result.success ? "Success" : "Failed"}
                      </Badge>
                      <span className="font-medium">
                        {availableOperations.find(op => op.id === result.operationId)?.name || 'Unknown Operation'}
                      </span>
                    </div>
                    <span className="text-sm text-muted-foreground">
                      {new Date(result.timestamp).toLocaleString()}
                    </span>
                  </div>
                  <p className="text-sm mb-2">{result.message}</p>
                  <div className="flex items-center gap-4 text-xs text-muted-foreground">
                    <span>Affected: {result.affectedCount}</span>
                    {result.errors && result.errors.length > 0 && (
                      <span className="text-red-500">
                        Errors: {result.errors.length}
                      </span>
                    )}
                  </div>
                  {result.errors && result.errors.length > 0 && (
                    <div className="mt-2 p-2 bg-red-50 rounded text-xs">
                      {result.errors.map((error, i) => (
                        <div key={i} className="text-red-700">• {error}</div>
                      ))}
                    </div>
                  )}
                </div>
              ))}
              {operationHistory.length === 0 && (
                <div className="text-center py-8 text-muted-foreground">
                  <AlertTriangle className="h-12 w-12 mx-auto mb-4 opacity-50" />
                  <p>No operations performed yet</p>
                </div>
              )}
            </div>
          </DialogContent>
        </Dialog>
      </div>

      {/* Recent Operations */}
      <div className="space-y-2">
        {operationHistory.slice(0, 3).map((result, index) => (
          <div key={index} className="p-3 border rounded-lg bg-muted/30">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Badge variant={result.success ? "default" : "destructive"} className="text-xs">
                  {result.success ? "✓" : "✗"}
                </Badge>
                <span className="text-sm font-medium">
                  {availableOperations.find(op => op.id === result.operationId)?.name || 'Unknown Operation'}
                </span>
                <span className="text-xs text-muted-foreground">
                  {result.affectedCount} items
                </span>
              </div>
              <span className="text-xs text-muted-foreground">
                {new Date(result.timestamp).toLocaleTimeString()}
              </span>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

export default BulkOperationsManager


