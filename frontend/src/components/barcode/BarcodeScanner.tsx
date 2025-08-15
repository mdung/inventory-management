import React, { useState, useRef, useCallback, useEffect } from 'react'
import { Camera, QrCode, X, CheckCircle, AlertCircle, Upload, Download } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import { useToast } from '@/hooks/use-toast'
import { Spinner } from '@/components/ui/loading'

interface BarcodeScanResult {
  value: string
  type: string
  timestamp: Date
  isValid: boolean
  entityType?: string
  entityId?: string
}

interface BarcodeScannerProps {
  onScan: (result: BarcodeScanResult) => void
  onError?: (error: string) => void
  autoProcess?: boolean
  showHistory?: boolean
  className?: string
}

export const BarcodeScanner: React.FC<BarcodeScannerProps> = ({
  onScan,
  onError,
  autoProcess = false,
  showHistory = true,
  className
}) => {
  const [isScanning, setIsScanning] = useState(false)
  const [manualInput, setManualInput] = useState('')
  const [scanHistory, setScanHistory] = useState<BarcodeScanResult[]>([])
  const [isCameraOpen, setIsCameraOpen] = useState(false)
  const [cameraError, setCameraError] = useState<string | null>(null)
  const [isProcessing, setIsProcessing] = useState(false)
  
  const videoRef = useRef<HTMLVideoElement>(null)
  const streamRef = useRef<MediaStream | null>(null)
  const { toast } = useToast()

  // Camera setup
  const startCamera = useCallback(async () => {
    try {
      setCameraError(null)
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'environment' }
      })
      
      if (videoRef.current) {
        videoRef.current.srcObject = stream
        streamRef.current = stream
        setIsScanning(true)
      }
    } catch (error) {
      const errorMessage = error instanceof Error ? error.message : 'Failed to access camera'
      setCameraError(errorMessage)
      toast({
        title: "Camera Error",
        description: errorMessage,
        variant: "destructive"
      })
    }
  }, [toast])

  const stopCamera = useCallback(() => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(track => track.stop())
      streamRef.current = null
    }
    if (videoRef.current) {
      videoRef.current.srcObject = null
    }
    setIsScanning(false)
  }, [])

  // Cleanup camera on unmount
  useEffect(() => {
    return () => {
      stopCamera()
    }
  }, [stopCamera])

  // Process scanned barcode
  const processBarcode = useCallback(async (value: string, type: string = 'UNKNOWN') => {
    setIsProcessing(true)
    
    try {
      // Validate barcode format
      const isValid = validateBarcode(value, type)
      
      const result: BarcodeScanResult = {
        value,
        type,
        timestamp: new Date(),
        isValid,
        entityType: extractEntityType(value),
        entityId: extractEntityId(value)
      }

      // Add to history
      setScanHistory(prev => [result, ...prev.slice(0, 9)])
      
      // Call callback
      onScan(result)
      
      // Show success toast
      if (isValid) {
        toast({
          title: "Barcode Scanned",
          description: `Successfully scanned: ${value}`,
          variant: "success"
        })
      } else {
        toast({
          title: "Invalid Barcode",
          description: `Unrecognized format: ${value}`,
          variant: "warning"
        })
      }

      // Auto-process if enabled
      if (autoProcess && isValid) {
        // Additional processing logic here
        console.log('Auto-processing barcode:', value)
      }

    } catch (error) {
      const errorMessage = error instanceof Error ? error.message : 'Failed to process barcode'
      onError?.(errorMessage)
      toast({
        title: "Processing Error",
        description: errorMessage,
        variant: "destructive"
      })
    } finally {
      setIsProcessing(false)
    }
  }, [onScan, onError, autoProcess, toast])

  // Manual input handling
  const handleManualSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (manualInput.trim()) {
      processBarcode(manualInput.trim())
      setManualInput('')
    }
  }

  // Camera scan handling (simplified - in real app, you'd use a barcode library)
  const handleCameraScan = () => {
    // This is a placeholder - in a real implementation, you'd use a library like QuaggaJS or ZXing
    // For now, we'll simulate a scan
    const mockBarcode = generateMockBarcode()
    processBarcode(mockBarcode, 'CODE128')
  }

  // Validation functions
  const validateBarcode = (value: string, type: string): boolean => {
    if (!value || value.length < 3) return false
    
    // Basic validation based on type
    switch (type) {
      case 'EAN13':
        return value.length === 13 && /^\d+$/.test(value)
      case 'CODE128':
        return value.length >= 3 && /^[A-Za-z0-9]+$/.test(value)
      case 'QR_CODE':
        return value.length >= 10
      default:
        return value.length >= 3
    }
  }

  const extractEntityType = (value: string): string => {
    // Extract entity type from barcode value
    if (value.startsWith('PROD')) return 'PRODUCT'
    if (value.startsWith('WH')) return 'WAREHOUSE'
    if (value.startsWith('LOC')) return 'LOCATION'
    return 'UNKNOWN'
  }

  const extractEntityId = (value: string): string => {
    // Extract entity ID from barcode value
    const parts = value.split('-')
    return parts.length > 1 ? parts[1] : value
  }

  // Mock functions for demonstration
  const generateMockBarcode = (): string => {
    const types = ['PROD', 'WH', 'LOC']
    const type = types[Math.floor(Math.random() * types.length)]
    const id = Math.random().toString(36).substring(2, 8).toUpperCase()
    return `${type}-${id}`
  }

  return (
    <div className={className}>
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <QrCode className="h-5 w-5" />
            Barcode Scanner
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          <Tabs defaultValue="camera" className="w-full">
            <TabsList className="grid w-full grid-cols-3">
              <TabsTrigger value="camera">Camera</TabsTrigger>
              <TabsTrigger value="manual">Manual Input</TabsTrigger>
              <TabsTrigger value="history">History</TabsTrigger>
            </TabsList>

            {/* Camera Tab */}
            <TabsContent value="camera" className="space-y-4">
              <div className="flex flex-col items-center space-y-4">
                {!isScanning ? (
                  <div className="text-center">
                    <Camera className="h-16 w-16 mx-auto mb-4 text-muted-foreground" />
                    <p className="text-muted-foreground mb-4">
                      Click start to begin scanning with your camera
                    </p>
                    <Button onClick={startCamera} disabled={isProcessing}>
                      <Camera className="mr-2 h-4 w-4" />
                      Start Camera
                    </Button>
                  </div>
                ) : (
                  <div className="relative">
                    <video
                      ref={videoRef}
                      autoPlay
                      playsInline
                      className="w-full max-w-md rounded-lg border"
                    />
                    <div className="absolute inset-0 flex items-center justify-center">
                      <div className="border-2 border-primary rounded-lg p-2">
                        <div className="w-32 h-32 border border-primary rounded-lg"></div>
                      </div>
                    </div>
                    <div className="mt-4 flex justify-center space-x-2">
                      <Button 
                        onClick={handleCameraScan}
                        disabled={isProcessing}
                        className="bg-green-600 hover:bg-green-700"
                      >
                        {isProcessing ? (
                          <Spinner size="sm" className="mr-2" />
                        ) : (
                          <CheckCircle className="mr-2 h-4 w-4" />
                        )}
                        Scan Barcode
                      </Button>
                      <Button 
                        onClick={stopCamera}
                        variant="outline"
                        disabled={isProcessing}
                      >
                        <X className="mr-2 h-4 w-4" />
                        Stop Camera
                      </Button>
                    </div>
                  </div>
                )}

                {cameraError && (
                  <div className="text-center p-4 bg-red-50 rounded-lg">
                    <AlertCircle className="h-5 w-5 text-red-500 mx-auto mb-2" />
                    <p className="text-sm text-red-600">{cameraError}</p>
                  </div>
                )}
              </div>
            </TabsContent>

            {/* Manual Input Tab */}
            <TabsContent value="manual" className="space-y-4">
              <form onSubmit={handleManualSubmit} className="space-y-4">
                <div>
                  <label htmlFor="barcode-input" className="block text-sm font-medium mb-2">
                    Enter Barcode Value
                  </label>
                  <Input
                    id="barcode-input"
                    value={manualInput}
                    onChange={(e) => setManualInput(e.target.value)}
                    placeholder="Enter barcode manually..."
                    className="w-full"
                    disabled={isProcessing}
                  />
                </div>
                <Button 
                  type="submit" 
                  disabled={!manualInput.trim() || isProcessing}
                  className="w-full"
                >
                  {isProcessing ? (
                    <Spinner size="sm" className="mr-2" />
                  ) : (
                    <CheckCircle className="mr-2 h-4 w-4" />
                  )}
                  Process Barcode
                </Button>
              </form>
            </TabsContent>

            {/* History Tab */}
            <TabsContent value="history" className="space-y-4">
              {showHistory && scanHistory.length > 0 ? (
                <div className="space-y-2 max-h-64 overflow-y-auto">
                  {scanHistory.map((scan, index) => (
                    <div
                      key={index}
                      className={`flex items-center justify-between p-3 rounded-lg border ${
                        scan.isValid ? 'bg-green-50 border-green-200' : 'bg-red-50 border-red-200'
                      }`}
                    >
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <span className="font-mono text-sm">{scan.value}</span>
                          <Badge variant={scan.isValid ? 'default' : 'destructive'}>
                            {scan.type}
                          </Badge>
                        </div>
                        <div className="text-xs text-muted-foreground mt-1">
                          {scan.timestamp.toLocaleTimeString()}
                          {scan.entityType && ` • ${scan.entityType}`}
                        </div>
                      </div>
                      <div className="flex items-center gap-2">
                        {scan.isValid ? (
                          <CheckCircle className="h-4 w-4 text-green-600" />
                        ) : (
                          <AlertCircle className="h-4 w-4 text-red-600" />
                        )}
                        <Button
                          size="sm"
                          variant="ghost"
                          onClick={() => processBarcode(scan.value, scan.type)}
                        >
                          Rescan
                        </Button>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8 text-muted-foreground">
                  <QrCode className="h-12 w-12 mx-auto mb-2 opacity-50" />
                  <p>No scan history yet</p>
                  <p className="text-sm">Start scanning to see results here</p>
                </div>
              )}
            </TabsContent>
          </Tabs>
        </CardContent>
      </Card>
    </div>
  )
}
