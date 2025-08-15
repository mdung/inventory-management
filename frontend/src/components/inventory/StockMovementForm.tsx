import React, { useState, useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Textarea } from '@/components/ui/textarea'
import { CalendarIcon, Package, Warehouse, MapPin, ArrowRight } from 'lucide-react'
import { format } from 'date-fns'
import { Calendar } from '@/components/ui/calendar'
import { Popover, PopoverContent, PopoverTrigger } from '@/components/ui/popover'
import { cn } from '@/lib/utils'

const movementFormSchema = z.object({
  productId: z.string().min(1, 'Product is required'),
  warehouseId: z.string().min(1, 'Warehouse is required'),
  locationId: z.string().min(1, 'Location is required'),
  movementType: z.enum([
    'RECEIPT',
    'ISSUE',
    'TRANSFER_IN',
    'TRANSFER_OUT',
    'ADJUSTMENT_POSITIVE',
    'ADJUSTMENT_NEGATIVE',
    'RETURN',
    'SALES_RETURN'
  ]),
  quantity: z.number().positive('Quantity must be positive'),
  unitCost: z.number().min(0, 'Unit cost cannot be negative'),
  referenceNumber: z.string().optional(),
  referenceType: z.enum(['PO', 'SO', 'TRANSFER', 'ADJUSTMENT', 'RETURN', 'OTHER']).optional(),
  movementDate: z.date(),
  notes: z.string().optional(),
  lotNumber: z.string().optional(),
  serialNumber: z.string().optional(),
  expiryDate: z.date().optional()
})

type MovementFormData = z.infer<typeof movementFormSchema>

interface Product {
  id: string
  name: string
  code: string
  trackLots: boolean
  trackSerialNumbers: boolean
  trackExpiry: boolean
}

interface Warehouse {
  id: string
  name: string
  code: string
}

interface Location {
  id: string
  name: string
  code: string
  warehouseId: string
}

interface StockMovementFormProps {
  products?: Product[]
  warehouses?: Warehouse[]
  locations?: Location[]
  isLoading?: boolean
  onSubmit?: (data: MovementFormData) => void
  onCancel?: () => void
}

const StockMovementForm: React.FC<StockMovementFormProps> = ({
  products = [],
  warehouses = [],
  locations = [],
  isLoading = false,
  onSubmit,
  onCancel
}) => {
  const [selectedWarehouse, setSelectedWarehouse] = useState<string>('')
  const [filteredLocations, setFilteredLocations] = useState<Location[]>([])
  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    setValue,
    watch,
    reset
  } = useForm<MovementFormData>({
    resolver: zodResolver(movementFormSchema),
    defaultValues: {
      movementDate: new Date(),
      unitCost: 0,
      quantity: 1
    }
  })

  const watchedWarehouse = watch('warehouseId')
  const watchedProduct = watch('productId')
  const watchedMovementType = watch('movementType')

  // Filter locations based on selected warehouse
  useEffect(() => {
    if (watchedWarehouse) {
      const filtered = locations.filter(loc => loc.warehouseId === watchedWarehouse)
      setFilteredLocations(filtered)
      // Reset location if current selection is not in filtered list
      if (!filtered.find(loc => loc.id === watch('locationId'))) {
        setValue('locationId', '')
      }
    } else {
      setFilteredLocations([])
      setValue('locationId', '')
    }
  }, [watchedWarehouse, locations, setValue, watch])

  // Set selected product when product changes
  useEffect(() => {
    if (watchedProduct) {
      const product = products.find(p => p.id === watchedProduct)
      setSelectedProduct(product || null)
    } else {
      setSelectedProduct(null)
    }
  }, [watchedProduct, products])

  const handleFormSubmit = (data: MovementFormData) => {
    onSubmit?.(data)
  }

  const isInboundMovement = (type: string) => {
    return ['RECEIPT', 'TRANSFER_IN', 'ADJUSTMENT_POSITIVE', 'SALES_RETURN'].includes(type)
  }

  const isOutboundMovement = (type: string) => {
    return ['ISSUE', 'TRANSFER_OUT', 'ADJUSTMENT_NEGATIVE'].includes(type)
  }

  const getMovementTypeLabel = (type: string) => {
    const labels: Record<string, string> = {
      RECEIPT: 'Receipt',
      ISSUE: 'Issue',
      TRANSFER_IN: 'Transfer In',
      TRANSFER_OUT: 'Transfer Out',
      ADJUSTMENT_POSITIVE: 'Positive Adjustment',
      ADJUSTMENT_NEGATIVE: 'Negative Adjustment',
      RETURN: 'Return',
      SALES_RETURN: 'Sales Return'
    }
    return labels[type] || type
  }

  const getMovementTypeIcon = (type: string) => {
    if (isInboundMovement(type)) {
      return <ArrowRight className="h-4 w-4 text-green-600 rotate-45" />
    } else if (isOutboundMovement(type)) {
      return <ArrowRight className="h-4 w-4 text-red-600 -rotate-45" />
    }
    return <ArrowRight className="h-4 w-4 text-gray-600" />
  }

  return (
    <Card className="w-full max-w-4xl mx-auto">
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <Package className="h-5 w-5" />
          Stock Movement
        </CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-6">
          {/* Movement Type Selection */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="movementType">Movement Type *</Label>
              <Select
                onValueChange={(value) => setValue('movementType', value as any)}
                defaultValue={watch('movementType')}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select movement type" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="RECEIPT">Receipt</SelectItem>
                  <SelectItem value="ISSUE">Issue</SelectItem>
                  <SelectItem value="TRANSFER_IN">Transfer In</SelectItem>
                  <SelectItem value="TRANSFER_OUT">Transfer Out</SelectItem>
                  <SelectItem value="ADJUSTMENT_POSITIVE">Positive Adjustment</SelectItem>
                  <SelectItem value="ADJUSTMENT_NEGATIVE">Negative Adjustment</SelectItem>
                  <SelectItem value="RETURN">Return</SelectItem>
                  <SelectItem value="SALES_RETURN">Sales Return</SelectItem>
                </SelectContent>
              </Select>
              {errors.movementType && (
                <p className="text-sm text-red-600">{errors.movementType.message}</p>
              )}
            </div>

            <div className="space-y-2">
              <Label htmlFor="movementDate">Movement Date *</Label>
              <Popover>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    className={cn(
                      "w-full justify-start text-left font-normal",
                      !watch('movementDate') && "text-muted-foreground"
                    )}
                  >
                    <CalendarIcon className="mr-2 h-4 w-4" />
                    {watch('movementDate') ? (
                      format(watch('movementDate'), "PPP")
                    ) : (
                      <span>Pick a date</span>
                    )}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-auto p-0">
                  <Calendar
                    mode="single"
                    selected={watch('movementDate')}
                    onSelect={(date) => date && setValue('movementDate', date)}
                    initialFocus
                  />
                </PopoverContent>
              </Popover>
              {errors.movementDate && (
                <p className="text-sm text-red-600">{errors.movementDate.message}</p>
              )}
            </div>
          </div>

          {/* Product and Warehouse Selection */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="productId">Product *</Label>
              <Select
                onValueChange={(value) => setValue('productId', value)}
                defaultValue={watch('productId')}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select product" />
                </SelectTrigger>
                <SelectContent>
                  {products.map((product) => (
                    <SelectItem key={product.id} value={product.id}>
                      {product.code} - {product.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              {errors.productId && (
                <p className="text-sm text-red-600">{errors.productId.message}</p>
              )}
            </div>

            <div className="space-y-2">
              <Label htmlFor="warehouseId">Warehouse *</Label>
              <Select
                onValueChange={(value) => setValue('warehouseId', value)}
                defaultValue={watch('warehouseId')}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select warehouse" />
                </SelectTrigger>
                <SelectContent>
                  {warehouses.map((warehouse) => (
                    <SelectItem key={warehouse.id} value={warehouse.id}>
                      {warehouse.code} - {warehouse.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              {errors.warehouseId && (
                <p className="text-sm text-red-600">{errors.warehouseId.message}</p>
              )}
            </div>
          </div>

          {/* Location Selection */}
          <div className="space-y-2">
            <Label htmlFor="locationId">Location *</Label>
            <Select
              onValueChange={(value) => setValue('locationId', value)}
              defaultValue={watch('locationId')}
              disabled={!watchedWarehouse}
            >
              <SelectTrigger>
                <SelectValue placeholder={watchedWarehouse ? "Select location" : "Select warehouse first"} />
              </SelectTrigger>
              <SelectContent>
                {filteredLocations.map((location) => (
                  <SelectItem key={location.id} value={location.id}>
                    {location.code} - {location.name}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {errors.locationId && (
              <p className="text-sm text-red-600">{errors.locationId.message}</p>
              )}
          </div>

          {/* Quantity and Cost */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="quantity">Quantity *</Label>
              <Input
                type="number"
                step="0.01"
                min="0.01"
                {...register('quantity', { valueAsNumber: true })}
                placeholder="Enter quantity"
              />
              {errors.quantity && (
                <p className="text-sm text-red-600">{errors.quantity.message}</p>
              )}
            </div>

            <div className="space-y-2">
              <Label htmlFor="unitCost">Unit Cost *</Label>
              <Input
                type="number"
                step="0.01"
                min="0"
                {...register('unitCost', { valueAsNumber: true })}
                placeholder="Enter unit cost"
              />
              {errors.unitCost && (
                <p className="text-sm text-red-600">{errors.unitCost.message}</p>
              )}
            </div>
          </div>

          {/* Reference Information */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="referenceType">Reference Type</Label>
              <Select
                onValueChange={(value) => setValue('referenceType', value as any)}
                defaultValue={watch('referenceType')}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select reference type" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="PO">Purchase Order</SelectItem>
                  <SelectItem value="SO">Sales Order</SelectItem>
                  <SelectItem value="TRANSFER">Transfer</SelectItem>
                  <SelectItem value="ADJUSTMENT">Adjustment</SelectItem>
                  <SelectItem value="RETURN">Return</SelectItem>
                  <SelectItem value="OTHER">Other</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-2">
              <Label htmlFor="referenceNumber">Reference Number</Label>
              <Input
                {...register('referenceNumber')}
                placeholder="Enter reference number"
              />
            </div>
          </div>

          {/* Lot/Serial/Expiry Tracking */}
          {selectedProduct?.trackLots && (
            <div className="space-y-2">
              <Label htmlFor="lotNumber">Lot Number</Label>
              <Input
                {...register('lotNumber')}
                placeholder="Enter lot number"
              />
            </div>
          )}

          {selectedProduct?.trackSerialNumbers && (
            <div className="space-y-2">
              <Label htmlFor="serialNumber">Serial Number</Label>
              <Input
                {...register('serialNumber')}
                placeholder="Enter serial number"
              />
            </div>
          )}

          {selectedProduct?.trackExpiry && (
            <div className="space-y-2">
              <Label htmlFor="expiryDate">Expiry Date</Label>
              <Popover>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    className={cn(
                      "w-full justify-start text-left font-normal",
                      !watch('expiryDate') && "text-muted-foreground"
                    )}
                  >
                    <CalendarIcon className="mr-2 h-4 w-4" />
                    {watch('expiryDate') ? (
                      format(watch('expiryDate'), "PPP")
                    ) : (
                      <span>Pick expiry date</span>
                    )}
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-auto p-0">
                  <Calendar
                    mode="single"
                    selected={watch('expiryDate')}
                    onSelect={(date) => date && setValue('expiryDate', date)}
                    initialFocus
                  />
                </PopoverContent>
              </Popover>
            </div>
          )}

          {/* Notes */}
          <div className="space-y-2">
            <Label htmlFor="notes">Notes</Label>
            <Textarea
              {...register('notes')}
              placeholder="Enter any additional notes"
              rows={3}
            />
          </div>

          {/* Form Actions */}
          <div className="flex justify-end gap-3 pt-4">
            <Button
              type="button"
              variant="outline"
              onClick={onCancel}
              disabled={isSubmitting}
            >
              Cancel
            </Button>
            <Button
              type="submit"
              disabled={isSubmitting || isLoading}
              className="min-w-[100px]"
            >
              {isSubmitting ? 'Saving...' : 'Save Movement'}
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  )
}

export default StockMovementForm
