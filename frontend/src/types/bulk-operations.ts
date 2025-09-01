export interface BulkOperationsDto {
  BulkStatusUpdateRequest: {
    productSkus: string[]
    newStatus: string
    reason?: string
    notes?: string
  }

  BulkDeleteRequest: {
    entityIds: string[]
    entityType: string
    reason?: string
    forceDelete?: boolean
    archiveInstead?: boolean
  }

  BulkFieldUpdateRequest: {
    entityIds: string[]
    entityType: string
    fieldsToUpdate: Record<string, any>
    reason?: string
    notes?: string
  }

  BulkInventoryAdjustmentRequest: {
    adjustments: InventoryAdjustmentItem[]
    reason: string
    adjustmentType: string
    notes?: string
    referenceNumber?: string
  }

  BulkSyncRequest: {
    sourceSystem: string
    entityType: string
    syncOptions: Record<string, any>
    fullSync?: boolean
    syncMode?: string
    entityIds?: string[]
  }

  BulkValidationRequest: {
    dataToValidate: Record<string, any>[]
    validationRules: string
    entityType: string
    strictMode?: boolean
    customValidators?: string[]
  }

  BulkTransformationRequest: {
    dataToTransform: Record<string, any>[]
    transformationRules: string
    entityType: string
    outputFormat?: string
    transformationOptions?: Record<string, any>
  }

  BulkArchiveRequest: {
    entityIds: string[]
    entityType: string
    reason: string
    archiveLocation?: string
    retentionPolicy?: string
    includeRelatedData?: boolean
  }

  BulkRestoreRequest: {
    entityIds: string[]
    entityType: string
    restoreLocation?: string
    overwriteExisting?: boolean
    restoreReason?: string
  }
}

export interface InventoryAdjustmentItem {
  productSku: string
  warehouse: string
  location?: string
  quantityAdjustment: number
  unitCost: number
  lotNumber?: string
  serialNumber?: string
  expiryDate?: string
}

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

export interface BulkImportResult {
  jobId: string
  totalRecords: number
  successRecords: number
  errorRecords: number
  errors?: string[]
  status: string
}

export interface BulkUpdateResult {
  jobId: string
  totalRecords: number
  successRecords: number
  errorRecords: number
  errors?: string[]
  status: string
}

export interface BulkDeleteResult {
  jobId: string
  totalRecords: number
  successRecords: number
  errorRecords: number
  errors?: string[]
  status: string
}

export interface BulkOperationConfig {
  id: string
  name: string
  description: string
  category: 'import' | 'export' | 'update' | 'delete' | 'inventory' | 'sync' | 'validation' | 'archival'
  requiresSelection: boolean
  maxSelectionSize?: number
  supportedFormats?: string[]
  confirmationRequired?: boolean
  confirmationMessage?: string
  isDestructive?: boolean
  permissions?: string[]
}

export interface BulkOperationTemplate {
  id: string
  name: string
  description: string
  entityType: string
  fields: BulkOperationField[]
  validationRules?: string[]
  sampleData?: Record<string, any>[]
}

export interface BulkOperationField {
  name: string
  label: string
  type: 'string' | 'number' | 'boolean' | 'date' | 'select' | 'textarea'
  required: boolean
  validation?: string
  options?: string[]
  defaultValue?: any
  description?: string
}

export interface BulkOperationProgress {
  jobId: string
  current: number
  total: number
  status: 'preparing' | 'processing' | 'complete' | 'error'
  message?: string
  errors?: string[]
}


