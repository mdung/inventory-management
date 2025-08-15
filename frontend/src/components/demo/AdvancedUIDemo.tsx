import React, { useState } from 'react'
import { 
  Toast, 
  ToastAction, 
  ToastClose, 
  ToastDescription, 
  ToastProvider, 
  ToastTitle, 
  ToastViewport,
  Toaster,
  ErrorBoundary,
  Spinner,
  SkeletonLoader,
  TableSkeleton,
  CardSkeleton,
  FormSkeleton,
  ProgressBar,
  LoadingOverlay,
  LoadingButton,
  BarcodeScanner,
  FileUpload,
  ImageUpload,
  DocumentUpload,
  BulkUpload,
  Button,
  Card,
  CardContent,
  CardHeader,
  CardTitle,
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
  Badge
} from '@/components'
import { useToast } from '@/hooks/use-toast'

const AdvancedUIDemo: React.FC = () => {
  const { toast } = useToast()
  const [isLoading, setIsLoading] = useState(false)
  const [progress, setProgress] = useState(0)
  const [showError, setShowError] = useState(false)

  // Toast demo functions
  const showSuccessToast = () => {
    toast({
      title: "Success!",
      description: "This is a success toast notification.",
      variant: "success"
    })
  }

  const showErrorToast = () => {
    toast({
      title: "Error!",
      description: "This is an error toast notification.",
      variant: "destructive"
    })
  }

  const showWarningToast = () => {
    toast({
      title: "Warning!",
      description: "This is a warning toast notification.",
      variant: "warning"
    })
  }

  const showInfoToast = () => {
    toast({
      title: "Info!",
      description: "This is an info toast notification.",
      variant: "info"
    })
  }

  // Loading demo functions
  const simulateLoading = () => {
    setIsLoading(true)
    setProgress(0)
    
    const interval = setInterval(() => {
      setProgress(prev => {
        if (prev >= 100) {
          clearInterval(interval)
          setIsLoading(false)
          return 100
        }
        return prev + 10
      })
    }, 200)
  }

  // Barcode scanning demo
  const handleBarcodeScan = (result: any) => {
    console.log('Barcode scanned:', result)
    toast({
      title: "Barcode Scanned",
      description: `Scanned: ${result.value} (${result.type})`,
      variant: result.isValid ? "success" : "warning"
    })
  }

  // File upload demo
  const handleFilesSelect = (files: File[]) => {
    console.log('Files selected:', files)
    toast({
      title: "Files Selected",
      description: `${files.length} file(s) selected for upload.`,
      variant: "success"
    })
  }

  // Error boundary demo
  const throwError = () => {
    setShowError(true)
  }

  if (showError) {
    throw new Error('This is a demo error for the Error Boundary component!')
  }

  return (
    <div className="min-h-screen bg-background p-6">
      <div className="mx-auto max-w-7xl space-y-8">
        <div className="text-center">
          <h1 className="text-4xl font-bold tracking-tight">Advanced UI Components Demo</h1>
          <p className="mt-4 text-lg text-muted-foreground">
            Showcasing all the advanced UI components for the Inventory Management System
          </p>
        </div>

        <Tabs defaultValue="toasts" className="w-full">
          <TabsList className="grid w-full grid-cols-5">
            <TabsTrigger value="toasts">Toast Notifications</TabsTrigger>
            <TabsTrigger value="loading">Loading States</TabsTrigger>
            <TabsTrigger value="errors">Error Handling</TabsTrigger>
            <TabsTrigger value="barcode">Barcode Scanner</TabsTrigger>
            <TabsTrigger value="upload">File Upload</TabsTrigger>
          </TabsList>

          {/* Toast Notifications Tab */}
          <TabsContent value="toasts" className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Toast Notification System</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <p className="text-muted-foreground">
                  Click the buttons below to see different types of toast notifications.
                </p>
                <div className="flex flex-wrap gap-2">
                  <Button onClick={showSuccessToast} className="bg-green-600 hover:bg-green-700">
                    Success Toast
                  </Button>
                  <Button onClick={showErrorToast} variant="destructive">
                    Error Toast
                  </Button>
                  <Button onClick={showWarningToast} className="bg-yellow-600 hover:bg-yellow-700">
                    Warning Toast
                  </Button>
                  <Button onClick={showInfoToast} className="bg-blue-600 hover:bg-blue-700">
                    Info Toast
                  </Button>
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Loading States Tab */}
          <TabsContent value="loading" className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Loading States & Progress</CardTitle>
              </CardHeader>
              <CardContent className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  {/* Spinners */}
                  <div className="space-y-4">
                    <h3 className="font-semibold">Spinners</h3>
                    <div className="flex items-center gap-4">
                      <Spinner size="sm" />
                      <Spinner size="md" />
                      <Spinner size="lg" />
                      <Spinner size="xl" />
                    </div>
                  </div>

                  {/* Progress Bar */}
                  <div className="space-y-4">
                    <h3 className="font-semibold">Progress Bar</h3>
                    <ProgressBar value={progress} showLabel />
                    <Button onClick={simulateLoading} disabled={isLoading}>
                      {isLoading ? <Spinner size="sm" className="mr-2" /> : null}
                      Simulate Loading
                    </Button>
                  </div>
                </div>

                {/* Loading Button */}
                <div className="space-y-4">
                  <h3 className="font-semibold">Loading Button</h3>
                  <LoadingButton
                    isLoading={isLoading}
                    onClick={simulateLoading}
                    loadingText="Processing..."
                  >
                    Click to Load
                  </LoadingButton>
                </div>

                {/* Skeletons */}
                <div className="space-y-4">
                  <h3 className="font-semibold">Skeleton Loaders</h3>
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <CardSkeleton />
                    <FormSkeleton fields={3} />
                    <TableSkeleton rows={3} columns={2} />
                  </div>
                </div>

                {/* Loading Overlay */}
                <div className="space-y-4">
                  <h3 className="font-semibold">Loading Overlay</h3>
                  <LoadingOverlay isLoading={isLoading} message="Processing files...">
                    <div className="h-32 bg-muted/20 rounded-lg flex items-center justify-center">
                      <p className="text-muted-foreground">Content that gets covered by loading overlay</p>
                    </div>
                  </LoadingOverlay>
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Error Handling Tab */}
          <TabsContent value="errors" className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Error Handling & Boundaries</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <p className="text-muted-foreground">
                  The Error Boundary component catches React errors and displays a user-friendly error message.
                </p>
                <Button onClick={throwError} variant="destructive">
                  Throw Demo Error
                </Button>
                <div className="p-4 bg-muted/50 rounded-lg">
                  <p className="text-sm text-muted-foreground">
                    <strong>Note:</strong> This page is wrapped in an Error Boundary. If you click the button above, 
                    it will trigger an error that gets caught and displayed gracefully.
                  </p>
                </div>
              </CardContent>
            </Card>
          </TabsContent>

          {/* Barcode Scanner Tab */}
          <TabsContent value="barcode" className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>Barcode Scanner Interface</CardTitle>
              </CardHeader>
              <CardContent>
                <BarcodeScanner
                  onScan={handleBarcodeScan}
                  onError={(error) => {
                    toast({
                      title: "Scanner Error",
                      description: error,
                      variant: "destructive"
                    })
                  }}
                  autoProcess={false}
                  showHistory={true}
                />
              </CardContent>
            </Card>
          </TabsContent>

          {/* File Upload Tab */}
          <TabsContent value="upload" className="space-y-6">
            <Card>
              <CardHeader>
                <CardTitle>File Upload Components</CardTitle>
              </CardHeader>
              <CardContent className="space-y-8">
                {/* General File Upload */}
                <div className="space-y-4">
                  <h3 className="font-semibold">General File Upload</h3>
                  <FileUpload
                    onFilesSelect={handleFilesSelect}
                    multiple={true}
                    maxSize={5 * 1024 * 1024} // 5MB
                    maxFiles={5}
                    showProgress={true}
                    dragAndDrop={true}
                  />
                </div>

                {/* Image Upload */}
                <div className="space-y-4">
                  <h3 className="font-semibold">Image Upload</h3>
                  <ImageUpload
                    onFilesSelect={handleFilesSelect}
                    multiple={true}
                    maxSize={2 * 1024 * 1024} // 2MB
                    maxFiles={10}
                    showPreview={true}
                  />
                </div>

                {/* Document Upload */}
                <div className="space-y-4">
                  <h3 className="font-semibold">Document Upload</h3>
                  <DocumentUpload
                    onFilesSelect={handleFilesSelect}
                    multiple={true}
                    maxSize={10 * 1024 * 1024} // 10MB
                    maxFiles={20}
                    allowedTypes={['.pdf', '.doc', '.docx', '.txt', '.csv', '.xlsx']}
                  />
                </div>

                {/* Bulk Upload */}
                <div className="space-y-4">
                  <h3 className="font-semibold">Bulk Upload with Template</h3>
                  <BulkUpload
                    onFilesSelect={handleFilesSelect}
                    maxFiles={100}
                    maxSize={50 * 1024 * 1024} // 50MB
                    templateUrl="/templates/bulk-import.csv"
                    onTemplateDownload={() => {
                      toast({
                        title: "Template Download",
                        description: "Template download started!",
                        variant: "info"
                      })
                    }}
                  />
                </div>
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>

        {/* Component Status */}
        <Card>
          <CardHeader>
            <CardTitle>Component Implementation Status</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>Toast Notifications</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>Loading States & Error Handling</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>Error Boundaries</span>
                </div>
              </div>
              <div className="space-y-2">
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>Barcode Scanning Interface</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>File Upload Components</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="w-3 h-3 bg-green-500 rounded-full"></div>
                  <span>Advanced UI Components</span>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Toast Container */}
      <Toaster />
    </div>
  )
}

// Wrap the component with Error Boundary for demo purposes
const AdvancedUIDemoWithErrorBoundary: React.FC = () => (
  <ErrorBoundary>
    <AdvancedUIDemo />
  </ErrorBoundary>
)

export default AdvancedUIDemoWithErrorBoundary
