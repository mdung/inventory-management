import React, { useState, useRef, useCallback } from 'react'
import { Printer, FileText, Settings, Download, Eye, Layout, Palette, Paperclip } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Checkbox } from '@/components/ui/checkbox'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Badge } from '@/components/ui/badge'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import { useToast } from '@/hooks/use-toast'
import { useReactToPrint } from 'react-to-print'

export interface PrintLayout {
  id: string
  name: string
  description: string
  orientation: 'portrait' | 'landscape'
  pageSize: 'A4' | 'A3' | 'Letter' | 'Legal'
  margins: {
    top: number
    right: number
    bottom: number
    left: number
  }
  header?: boolean
  footer?: boolean
  showPageNumbers?: boolean
  showTimestamp?: boolean
  showLogo?: boolean
}

export interface PrintTemplate {
  id: string
  name: string
  description: string
  layout: PrintLayout
  content: React.ReactNode
  preview?: string
}

export interface PrintConfig {
  layout: PrintLayout
  copies: number
  includeHeaders: boolean
  includeFooters: boolean
  showPageNumbers: boolean
  showTimestamp: boolean
  showLogo: boolean
  colorMode: 'color' | 'grayscale' | 'blackAndWhite'
  quality: 'draft' | 'normal' | 'high'
  paperSize: string
  orientation: 'portrait' | 'landscape'
  margins: {
    top: number
    right: number
    bottom: number
    left: number
  }
}

interface PrintManagerProps {
  templates: PrintTemplate[]
  defaultLayout?: PrintLayout
  onPrintStart?: (config: PrintConfig) => void
  onPrintComplete?: (success: boolean, message: string) => void
  className?: string
}

const PrintManager: React.FC<PrintManagerProps> = ({
  templates,
  defaultLayout,
  onPrintStart,
  onPrintComplete,
  className = ''
}) => {
  const { toast } = useToast()
  const [selectedTemplate, setSelectedTemplate] = useState<PrintTemplate | null>(null)
  const [printConfig, setPrintConfig] = useState<PrintConfig>({
    layout: defaultLayout || {
      id: 'default',
      name: 'Default',
      description: 'Standard print layout',
      orientation: 'portrait',
      pageSize: 'A4',
      margins: { top: 20, right: 20, bottom: 20, left: 20 },
      header: true,
      footer: true,
      showPageNumbers: true,
      showTimestamp: true,
      showLogo: false
    },
    copies: 1,
    includeHeaders: true,
    includeFooters: true,
    showPageNumbers: true,
    showTimestamp: true,
    showLogo: false,
    colorMode: 'color',
    quality: 'normal',
    paperSize: 'A4',
    orientation: 'portrait',
    margins: { top: 20, right: 20, bottom: 20, left: 20 }
  })
  
  const [isPrinting, setIsPrinting] = useState(false)
  const [isPreviewOpen, setIsPreviewOpen] = useState(false)
  const [isSettingsOpen, setIsSettingsOpen] = useState(false)
  const printRef = useRef<HTMLDivElement>(null)

  // Handle print configuration changes
  const handleConfigChange = (key: keyof PrintConfig, value: any) => {
    setPrintConfig(prev => ({
      ...prev,
      [key]: value
    }))
  }

  // Handle layout selection
  const handleLayoutChange = (layout: PrintLayout) => {
    setPrintConfig(prev => ({
      ...prev,
      layout,
      orientation: layout.orientation,
      pageSize: layout.pageSize,
      margins: layout.margins,
      includeHeaders: layout.header || false,
      includeFooters: layout.footer || false,
      showPageNumbers: layout.showPageNumbers || false,
      showTimestamp: layout.showTimestamp || false,
      showLogo: layout.showLogo || false
    }))
  }

  // Print function using react-to-print
  const handlePrint = useReactToPrint({
    content: () => printRef.current,
    onBeforeGetContent: () => {
      setIsPrinting(true)
      onPrintStart?.(printConfig)
      
      toast({
        title: "Preparing Print",
        description: "Getting content ready for printing...",
        variant: "info"
      })
    },
    onAfterPrint: () => {
      setIsPrinting(false)
      onPrintComplete?.(true, "Print job sent successfully")
      
      toast({
        title: "Print Complete",
        description: "Print job has been sent to the printer",
        variant: "success"
      })
    },
    onPrintError: (error) => {
      setIsPrinting(false)
      onPrintComplete?.(false, error.message || "Print failed")
      
      toast({
        title: "Print Failed",
        description: error.message || "An error occurred while printing",
        variant: "destructive"
      })
    }
  })

  // Execute print
  const executePrint = () => {
    if (!selectedTemplate) {
      toast({
        title: "No Template Selected",
        description: "Please select a template to print",
        variant: "destructive"
      })
      return
    }

    handlePrint()
  }

  // Preview print content
  const previewPrint = () => {
    if (!selectedTemplate) {
      toast({
        title: "No Template Selected",
        description: "Please select a template to preview",
        variant: "destructive"
      })
      return
    }

    setIsPreviewOpen(true)
  }

  // Download as PDF (placeholder)
  const downloadPDF = () => {
    if (!selectedTemplate) {
      toast({
        title: "No Template Selected",
        description: "Please select a template to download",
        variant: "destructive"
      })
      return
    }

    toast({
      title: "PDF Download",
      description: "PDF download functionality coming soon",
      variant: "info"
    })
  }

  // Get paper size options
  const getPaperSizeOptions = () => {
    return [
      { value: 'A4', label: 'A4 (210 × 297 mm)' },
      { value: 'A3', label: 'A3 (297 × 420 mm)' },
      { value: 'Letter', label: 'Letter (8.5 × 11 in)' },
      { value: 'Legal', label: 'Legal (8.5 × 14 in)' }
    ]
  }

  // Get orientation options
  const getOrientationOptions = () => {
    return [
      { value: 'portrait', label: 'Portrait' },
      { value: 'landscape', label: 'Landscape' }
    ]
  }

  // Get color mode options
  const getColorModeOptions = () => {
    return [
      { value: 'color', label: 'Color' },
      { value: 'grayscale', label: 'Grayscale' },
      { value: 'blackAndWhite', label: 'Black & White' }
    ]
  }

  // Get quality options
  const getQualityOptions = () => {
    return [
      { value: 'draft', label: 'Draft (Fast)' },
      { value: 'normal', label: 'Normal' },
      { value: 'high', label: 'High Quality (Slow)' }
    ]
  }

  return (
    <div className={`space-y-4 ${className}`}>
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Printer className="h-5 w-5" />
            Print Manager
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-6">
          <Tabs value="templates" className="w-full">
            <TabsList className="grid w-full grid-cols-3">
              <TabsTrigger value="templates">Templates</TabsTrigger>
              <TabsTrigger value="layout">Layout</TabsTrigger>
              <TabsTrigger value="settings">Settings</TabsTrigger>
            </TabsList>

            <TabsContent value="templates" className="space-y-4">
              {/* Template Selection */}
              <div className="space-y-3">
                <Label>Select Print Template</Label>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {templates.map(template => (
                    <div
                      key={template.id}
                      className={`p-4 border rounded-lg cursor-pointer transition-colors ${
                        selectedTemplate?.id === template.id
                          ? 'border-primary bg-primary/5'
                          : 'border-border hover:border-primary/50'
                      }`}
                      onClick={() => setSelectedTemplate(template)}
                    >
                      <div className="flex items-start justify-between">
                        <div className="flex-1">
                          <h4 className="font-medium">{template.name}</h4>
                          <p className="text-sm text-muted-foreground mt-1">
                            {template.description}
                          </p>
                          <div className="flex items-center gap-2 mt-2">
                            <Badge variant="outline" className="text-xs">
                              {template.layout.pageSize}
                            </Badge>
                            <Badge variant="outline" className="text-xs">
                              {template.layout.orientation}
                            </Badge>
                          </div>
                        </div>
                        {selectedTemplate?.id === template.id && (
                          <Badge variant="default" className="text-xs">
                            Selected
                          </Badge>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </TabsContent>

            <TabsContent value="layout" className="space-y-4">
              {/* Layout Configuration */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label>Paper Size</Label>
                  <Select
                    value={printConfig.paperSize}
                    onValueChange={(value) => handleConfigChange('paperSize', value)}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {getPaperSizeOptions().map(option => (
                        <SelectItem key={option.value} value={option.value}>
                          {option.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-2">
                  <Label>Orientation</Label>
                  <Select
                    value={printConfig.orientation}
                    onValueChange={(value) => handleConfigChange('orientation', value as 'portrait' | 'landscape')}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {getOrientationOptions().map(option => (
                        <SelectItem key={option.value} value={option.value}>
                          {option.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-2">
                  <Label>Color Mode</Label>
                  <Select
                    value={printConfig.colorMode}
                    onValueChange={(value) => handleConfigChange('colorMode', value as any)}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {getColorModeOptions().map(option => (
                        <SelectItem key={option.value} value={option.value}>
                          {option.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-2">
                  <Label>Print Quality</Label>
                  <Select
                    value={printConfig.quality}
                    onValueChange={(value) => handleConfigChange('quality', value as any)}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {getQualityOptions().map(option => (
                        <SelectItem key={option.value} value={option.value}>
                          {option.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-2">
                  <Label>Number of Copies</Label>
                  <Input
                    type="number"
                    min="1"
                    max="100"
                    value={printConfig.copies}
                    onChange={(e) => handleConfigChange('copies', parseInt(e.target.value) || 1)}
                  />
                </div>
              </div>

              {/* Margin Settings */}
              <div className="space-y-3">
                <Label>Page Margins (mm)</Label>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                  <div className="space-y-2">
                    <Label className="text-xs">Top</Label>
                    <Input
                      type="number"
                      value={printConfig.margins.top}
                      onChange={(e) => handleConfigChange('margins', {
                        ...printConfig.margins,
                        top: parseInt(e.target.value) || 0
                      })}
                    />
                  </div>
                  <div className="space-y-2">
                    <Label className="text-xs">Right</Label>
                    <Input
                      type="number"
                      value={printConfig.margins.right}
                      onChange={(e) => handleConfigChange('margins', {
                        ...printConfig.margins,
                        right: parseInt(e.target.value) || 0
                      })}
                    />
                  </div>
                  <div className="space-y-2">
                    <Label className="text-xs">Bottom</Label>
                    <Input
                      type="number"
                      value={printConfig.margins.bottom}
                      onChange={(e) => handleConfigChange('margins', {
                        ...printConfig.margins,
                        bottom: parseInt(e.target.value) || 0
                      })}
                    />
                  </div>
                  <div className="space-y-2">
                    <Label className="text-xs">Left</Label>
                    <Input
                      type="number"
                      value={printConfig.margins.left}
                      onChange={(e) => handleConfigChange('margins', {
                        ...printConfig.margins,
                        left: parseInt(e.target.value) || 0
                      })}
                    />
                  </div>
                </div>
              </div>
            </TabsContent>

            <TabsContent value="settings" className="space-y-4">
              {/* Print Options */}
              <div className="space-y-4">
                <Label>Print Options</Label>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="includeHeaders"
                      checked={printConfig.includeHeaders}
                      onCheckedChange={(checked) => handleConfigChange('includeHeaders', checked)}
                    />
                    <Label htmlFor="includeHeaders">Include Headers</Label>
                  </div>

                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="includeFooters"
                      checked={printConfig.includeFooters}
                      onCheckedChange={(checked) => handleConfigChange('includeFooters', checked)}
                    />
                    <Label htmlFor="includeFooters">Include Footers</Label>
                  </div>

                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="showPageNumbers"
                      checked={printConfig.showPageNumbers}
                      onCheckedChange={(checked) => handleConfigChange('showPageNumbers', checked)}
                    />
                    <Label htmlFor="showPageNumbers">Show Page Numbers</Label>
                  </div>

                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="showTimestamp"
                      checked={printConfig.showTimestamp}
                      onCheckedChange={(checked) => handleConfigChange('showTimestamp', checked)}
                    />
                    <Label htmlFor="showTimestamp">Show Timestamp</Label>
                  </div>

                  <div className="flex items-center space-x-2">
                    <Checkbox
                      id="showLogo"
                      checked={printConfig.showLogo}
                      onCheckedChange={(checked) => handleConfigChange('showLogo', checked)}
                    />
                    <Label htmlFor="showLogo">Show Company Logo</Label>
                  </div>
                </div>
              </div>
            </TabsContent>
          </Tabs>

          {/* Action Buttons */}
          <div className="flex gap-2 pt-4">
            <Button
              onClick={executePrint}
              disabled={!selectedTemplate || isPrinting}
              className="flex-1"
            >
              <Printer className="h-4 w-4 mr-2" />
              {isPrinting ? 'Printing...' : 'Print'}
            </Button>
            
            <Button
              variant="outline"
              onClick={previewPrint}
              disabled={!selectedTemplate}
            >
              <Eye className="h-4 w-4 mr-2" />
              Preview
            </Button>
            
            <Button
              variant="outline"
              onClick={downloadPDF}
              disabled={!selectedTemplate}
            >
              <Download className="h-4 w-4 mr-2" />
              PDF
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* Print Preview Dialog */}
      <Dialog open={isPreviewOpen} onOpenChange={setIsPreviewOpen}>
        <DialogContent className="max-w-4xl max-h-[80vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Print Preview</DialogTitle>
          </DialogHeader>
          <div className="border rounded-lg p-4 bg-white">
            <div
              ref={printRef}
              className="print-content"
              style={{
                width: printConfig.orientation === 'portrait' ? '210mm' : '297mm',
                minHeight: printConfig.orientation === 'portrait' ? '297mm' : '210mm',
                margin: `${printConfig.margins.top}mm ${printConfig.margins.right}mm ${printConfig.margins.bottom}mm ${printConfig.margins.left}mm`,
                padding: '20px',
                backgroundColor: 'white',
                color: 'black'
              }}
            >
              {selectedTemplate?.content}
            </div>
          </div>
        </DialogContent>
      </Dialog>

      {/* Print Styles */}
      <style jsx>{`
        @media print {
          .print-content {
            width: 100% !important;
            height: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
          }
        }
      `}</style>
    </div>
  )
}

export default PrintManager


