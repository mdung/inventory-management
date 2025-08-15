import React, { useState, useRef, useCallback, useMemo } from 'react'
import { Upload, X, File, Image, FileText, CheckCircle, AlertCircle, Trash2, Download } from 'lucide-react'
import { Button } from './button'
import { Progress } from './progress'
import { Badge } from './badge'
import { cn } from '@/lib/utils'

interface FileWithPreview extends File {
  preview?: string
  id: string
  status: 'uploading' | 'success' | 'error' | 'pending'
  progress: number
  error?: string
}

interface FileUploadProps {
  onFilesSelect: (files: File[]) => void
  onFileRemove?: (fileId: string) => void
  onFileRetry?: (fileId: string) => void
  accept?: string
  multiple?: boolean
  maxSize?: number // in bytes
  maxFiles?: number
  disabled?: boolean
  className?: string
  showPreview?: boolean
  showProgress?: boolean
  dragAndDrop?: boolean
}

interface FileUploadAreaProps {
  onFilesSelect: (files: File[]) => void
  accept?: string
  multiple?: boolean
  maxSize?: number
  maxFiles?: number
  disabled?: boolean
  className?: string
  dragAndDrop?: boolean
}

interface FileListProps {
  files: FileWithPreview[]
  onRemove?: (fileId: string) => void
  onRetry?: (fileId: string) => void
  showPreview?: boolean
  showProgress?: boolean
  className?: string
}

// Main File Upload Component
export const FileUpload: React.FC<FileUploadProps> = ({
  onFilesSelect,
  onFileRemove,
  onFileRetry,
  accept = '*/*',
  multiple = false,
  maxSize = 10 * 1024 * 1024, // 10MB default
  maxFiles = 10,
  disabled = false,
  className,
  showPreview = true,
  showProgress = true,
  dragAndDrop = true
}) => {
  const [files, setFiles] = useState<FileWithPreview[]>([])
  const fileInputRef = useRef<HTMLInputElement>(null)

  const handleFilesSelect = useCallback((selectedFiles: File[]) => {
    const validFiles = selectedFiles.filter(file => {
      // Check file size
      if (file.size > maxSize) {
        console.warn(`File ${file.name} is too large. Max size: ${maxSize} bytes`)
        return false
      }
      return true
    }).slice(0, maxFiles)

    const filesWithPreview: FileWithPreview[] = validFiles.map(file => ({
      ...file,
      id: `${file.name}-${Date.now()}-${Math.random()}`,
      status: 'pending' as const,
      progress: 0
    }))

    setFiles(prev => [...prev, ...filesWithPreview])
    onFilesSelect(validFiles)
  }, [maxSize, maxFiles, onFilesSelect])

  const handleFileRemove = useCallback((fileId: string) => {
    setFiles(prev => prev.filter(f => f.id !== fileId))
    onFileRemove?.(fileId)
  }, [onFileRemove])

  const handleFileRetry = useCallback((fileId: string) => {
    setFiles(prev => prev.map(f => 
      f.id === fileId ? { ...f, status: 'pending', progress: 0, error: undefined } : f
    ))
    onFileRetry?.(fileId)
  }, [onFileRetry])

  const handleBrowseClick = () => {
    fileInputRef.current?.click()
  }

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFiles = Array.from(e.target.files || [])
    if (selectedFiles.length > 0) {
      handleFilesSelect(selectedFiles)
    }
    // Reset input value to allow selecting the same file again
    if (e.target) {
      e.target.value = ''
    }
  }

  return (
    <div className={cn('space-y-4', className)}>
      <FileUploadArea
        onFilesSelect={handleFilesSelect}
        accept={accept}
        multiple={multiple}
        maxSize={maxSize}
        maxFiles={maxFiles}
        disabled={disabled}
        dragAndDrop={dragAndDrop}
        onBrowseClick={handleBrowseClick}
      />
      
      <input
        ref={fileInputRef}
        type="file"
        accept={accept}
        multiple={multiple}
        onChange={handleInputChange}
        className="hidden"
        disabled={disabled}
      />

      {files.length > 0 && (
        <FileList
          files={files}
          onRemove={handleFileRemove}
          onRetry={handleFileRetry}
          showPreview={showPreview}
          showProgress={showProgress}
        />
      )}
    </div>
  )
}

// File Upload Area Component
export const FileUploadArea: React.FC<FileUploadAreaProps & { onBrowseClick: () => void }> = ({
  onFilesSelect,
  accept,
  multiple,
  maxSize,
  maxFiles,
  disabled,
  className,
  dragAndDrop = true,
  onBrowseClick
}) => {
  const [isDragOver, setIsDragOver] = useState(false)
  const [dragCounter, setDragCounter] = useState(0)

  const handleDragEnter = useCallback((e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setDragCounter(prev => prev + 1)
    setIsDragOver(true)
  }, [])

  const handleDragLeave = useCallback((e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setDragCounter(prev => prev - 1)
    if (dragCounter === 0) {
      setIsDragOver(false)
    }
  }, [dragCounter])

  const handleDragOver = useCallback((e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
  }, [])

  const handleDrop = useCallback((e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setIsDragOver(false)
    setDragCounter(0)

    const droppedFiles = Array.from(e.dataTransfer.files)
    if (droppedFiles.length > 0) {
      onFilesSelect(droppedFiles)
    }
  }, [onFilesSelect])

  const getAcceptTypes = useMemo(() => {
    if (accept === '*/*') return 'All files'
    
    const types = accept.split(',').map(type => {
      if (type.startsWith('.')) {
        return type.substring(1).toUpperCase()
      }
      return type
    })
    return types.join(', ')
  }, [accept])

  const getMaxSizeText = useMemo(() => {
    if (maxSize >= 1024 * 1024) {
      return `${Math.round(maxSize / (1024 * 1024))}MB`
    }
    if (maxSize >= 1024) {
      return `${Math.round(maxSize / 1024)}KB`
    }
    return `${maxSize} bytes`
  }, [maxSize])

  return (
    <div
      className={cn(
        'border-2 border-dashed rounded-lg p-6 text-center transition-colors',
        {
          'border-primary bg-primary/5': isDragOver && !disabled,
          'border-muted-foreground/25 bg-muted/25': !isDragOver && !disabled,
          'border-muted-foreground/10 bg-muted/10 opacity-50': disabled,
        },
        className
      )}
      onDragEnter={dragAndDrop ? handleDragEnter : undefined}
      onDragLeave={dragAndDrop ? handleDragLeave : undefined}
      onDragOver={dragAndDrop ? handleDragOver : undefined}
      onDrop={dragAndDrop ? handleDrop : undefined}
    >
      <Upload className={cn(
        'mx-auto h-12 w-12 mb-4',
        {
          'text-primary': isDragOver && !disabled,
          'text-muted-foreground': !isDragOver || disabled,
        }
      )} />
      
      <div className="space-y-2">
        <h3 className="text-lg font-medium">
          {isDragOver ? 'Drop files here' : 'Upload files'}
        </h3>
        
        <p className="text-sm text-muted-foreground">
          {dragAndDrop ? 'Drag and drop files here, or ' : ''}
          <button
            type="button"
            onClick={onBrowseClick}
            disabled={disabled}
            className="text-primary hover:underline disabled:opacity-50 disabled:cursor-not-allowed"
          >
            browse
          </button>
          {' to select files'}
        </p>
        
        <div className="text-xs text-muted-foreground space-y-1">
          <p>Accepted formats: {getAcceptTypes}</p>
          <p>Maximum file size: {getMaxSizeText}</p>
          {multiple && <p>Maximum files: {maxFiles}</p>}
        </div>
      </div>
    </div>
  )
}

// File List Component
export const FileList: React.FC<FileListProps> = ({
  files,
  onRemove,
  onRetry,
  showPreview = true,
  showProgress = true,
  className
}) => {
  const getFileIcon = (file: File) => {
    if (file.type.startsWith('image/')) return Image
    if (file.type.includes('pdf') || file.type.includes('document')) return FileText
    return File
  }

  const getFileSize = (bytes: number) => {
    if (bytes === 0) return '0 Bytes'
    const k = 1024
    const sizes = ['Bytes', 'KB', 'MB', 'GB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
  }

  const getStatusIcon = (status: FileWithPreview['status']) => {
    switch (status) {
      case 'success':
        return <CheckCircle className="h-4 w-4 text-green-600" />
      case 'error':
        return <AlertCircle className="h-4 w-4 text-red-600" />
      case 'uploading':
        return <div className="h-4 w-4 animate-spin rounded-full border-2 border-primary border-t-transparent" />
      default:
        return <div className="h-4 w-4 rounded-full border-2 border-muted-foreground" />
    }
  }

  const getStatusColor = (status: FileWithPreview['status']) => {
    switch (status) {
      case 'success':
        return 'bg-green-50 border-green-200'
      case 'error':
        return 'bg-red-50 border-red-200'
      case 'uploading':
        return 'bg-blue-50 border-blue-200'
      default:
        return 'bg-muted/50 border-muted-foreground/25'
    }
  }

  return (
    <div className={cn('space-y-2', className)}>
      {files.map((file) => {
        const FileIcon = getFileIcon(file)
        
        return (
          <div
            key={file.id}
            className={cn(
              'flex items-center gap-3 p-3 rounded-lg border transition-colors',
              getStatusColor(file.status)
            )}
          >
            {/* File Icon */}
            <div className="flex-shrink-0">
              <FileIcon className="h-8 w-8 text-muted-foreground" />
            </div>

            {/* File Info */}
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <p className="text-sm font-medium truncate">{file.name}</p>
                <Badge variant="outline" className="text-xs">
                  {getFileSize(file.size)}
                </Badge>
                {getStatusIcon(file.status)}
              </div>
              
              {file.error && (
                <p className="text-xs text-red-600">{file.error}</p>
              )}
              
              {showProgress && file.status === 'uploading' && (
                <Progress value={file.progress} className="h-1" />
              )}
            </div>

            {/* Actions */}
            <div className="flex items-center gap-2 flex-shrink-0">
              {file.status === 'error' && onRetry && (
                <Button
                  size="sm"
                  variant="outline"
                  onClick={() => onRetry(file.id)}
                  className="h-8 px-2"
                >
                  Retry
                </Button>
              )}
              
              {onRemove && (
                <Button
                  size="sm"
                  variant="ghost"
                  onClick={() => onRemove(file.id)}
                  className="h-8 w-8 p-0 text-muted-foreground hover:text-foreground"
                >
                  <Trash2 className="h-4 w-4" />
                </Button>
              )}
            </div>
          </div>
        )
      })}
    </div>
  )
}

// Image Upload Component
export const ImageUpload: React.FC<Omit<FileUploadProps, 'accept'> & {
  aspectRatio?: number
  maxWidth?: number
  maxHeight?: number
}> = ({
  aspectRatio,
  maxWidth = 800,
  maxHeight = 600,
  showPreview = true,
  ...props
}) => {
  return (
    <FileUpload
      {...props}
      accept="image/*"
      showPreview={showPreview}
      showProgress={true}
    />
  )
}

// Document Upload Component
export const DocumentUpload: React.FC<Omit<FileUploadProps, 'accept'> & {
  allowedTypes?: string[]
}> = ({
  allowedTypes = ['.pdf', '.doc', '.docx', '.txt', '.csv', '.xlsx', '.xls'],
  ...props
}) => {
  const accept = allowedTypes.join(',')
  
  return (
    <FileUpload
      {...props}
      accept={accept}
      showPreview={false}
      showProgress={true}
    />
  )
}

// Bulk Upload Component
export const BulkUpload: React.FC<Omit<FileUploadProps, 'multiple'> & {
  templateUrl?: string
  onTemplateDownload?: () => void
}> = ({
  templateUrl,
  onTemplateDownload,
  maxFiles = 100,
  ...props
}) => {
  return (
    <div className="space-y-4">
      {templateUrl && (
        <div className="flex items-center justify-between p-4 bg-muted/50 rounded-lg">
          <div>
            <h4 className="font-medium">Download Template</h4>
            <p className="text-sm text-muted-foreground">
              Use our template to ensure your data is formatted correctly
            </p>
          </div>
          <Button
            variant="outline"
            onClick={onTemplateDownload}
            className="flex items-center gap-2"
          >
            <Download className="h-4 w-4" />
            Download Template
          </Button>
        </div>
      )}
      
      <FileUpload
        {...props}
        multiple={true}
        maxFiles={maxFiles}
        showPreview={false}
        showProgress={true}
        dragAndDrop={true}
      />
    </div>
  )
}
