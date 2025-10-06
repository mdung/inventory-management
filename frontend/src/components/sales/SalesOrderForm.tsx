import React, { useState, useEffect } from 'react'
import { useForm, useFieldArray } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Textarea } from '@/components/ui/textarea'
import { Badge } from '@/components/ui/badge'
import { 
  ShoppingCart, 
  User, 
  Building2, 
  Calendar, 
  Package, 
  DollarSign,
  Plus,
  Trash2,
  Eye,
  Truck,
  CheckCircle
} from 'lucide-react'
import { format } from 'date-fns'

const salesOrderLineSchema = z.object({
  productId: z.string().min(1, 'Product is required'),
  productName: z.string().optional(),
  productCode: z.string().optional(),
  quantity: z.number().positive('Quantity must be positive'),
  unitPrice: z.number().min(0, 'Unit price cannot be negative'),
  discountPercent: z.number().min(0).max(100).default(0),
  lineTotal: z.number().min(0, 'Line total cannot be negative')
})

const salesOrderFormSchema = z.object({
  orderNumber: z.string().min(1, 'Order number is required'),
  customerId: z.string().min(1, 'Customer is required'),
  customerName: z.string().optional(),
  orderDate: z.date(),
  requestedDeliveryDate: z.date().optional(),
  warehouseId: z.string().min(1, 'Warehouse is required'),
  warehouseName: z.string().optional(),
  currency: z.string().default('USD'),
  status: z.enum(['DRAFT', 'CONFIRMED', 'PROCESSING', 'PICKING', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED']),
  priority: z.enum(['LOW', 'MEDIUM', 'HIGH', 'URGENT']).default('MEDIUM'),
  
  // Order Lines
  orderLines: z.array(salesOrderLineSchema).min(1, 'At least one order line is required'),
  
  // Shipping Information
  shippingAddress: z.object({
    addressLine1: z.string().min(1, 'Shipping address is required'),
    addressLine2: z.string().optional(),
    city: z.string().min(1, 'City is required'),
    state: z.string().min(1, 'State/Province is required'),
    postalCode: z.string().min(1, 'Postal code is required'),
    country: z.string().min(1, 'Country is required')
  }),
  
  // Additional Information
  notes: z.string().optional(),
  internalNotes: z.string().optional(),
  
  // Totals (calculated)
  subtotal: z.number().min(0),
  totalDiscount: z.number().min(0),
  taxAmount: z.number().min(0),
  shippingAmount: z.number().min(0),
  totalAmount: z.number().min(0)
})

type SalesOrderFormData = z.infer<typeof salesOrderFormSchema>
type SalesOrderLine = z.infer<typeof salesOrderLineSchema>

interface Customer {
  id: string
  name: string
  code: string
  email?: string
  phone?: string
}

interface Product {
  id: string
  name: string
  sku: string
  listPrice?: number
  standardCost?: number
}

interface Warehouse {
  id: string
  name: string
  code: string
}

interface SalesOrderFormProps {
  salesOrder?: Partial<SalesOrderFormData>
  customers?: Customer[]
  products?: Product[]
  warehouses?: Warehouse[]
  isLoading?: boolean
  onSubmit?: (data: SalesOrderFormData) => void
  onCancel?: () => void
}

const SalesOrderForm: React.FC<SalesOrderFormProps> = ({
  salesOrder,
  customers = [],
  products = [],
  warehouses = [],
  isLoading = false,
  onSubmit,
  onCancel
}) => {
  const [selectedCustomer, setSelectedCustomer] = useState<Customer | null>(null)
  const [selectedWarehouse, setSelectedWarehouse] = useState<Warehouse | null>(null)

  // Debug logging
  console.log('SalesOrderForm Debug:', {
    customers: customers.length,
    warehouses: warehouses.length,
    products: products.length,
    isLoading,
    customersData: customers,
    warehousesData: warehouses
  })

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    setValue,
    watch,
    control
  } = useForm<SalesOrderFormData>({
    resolver: zodResolver(salesOrderFormSchema),
    defaultValues: {
      orderDate: new Date(),
      currency: 'USD',
      status: 'DRAFT',
      priority: 'MEDIUM',
      orderLines: [{ productId: '', quantity: 1, unitPrice: 0, discountPercent: 0, lineTotal: 0 }],
      subtotal: 0,
      totalDiscount: 0,
      taxAmount: 0,
      shippingAmount: 0,
      totalAmount: 0,
      ...salesOrder
    }
  })

  const { fields, append, remove } = useFieldArray({
    control,
    name: 'orderLines'
  })

  const watchedOrderLines = watch('orderLines')
  const watchedCustomer = watch('customerId')
  const watchedWarehouse = watch('warehouseId')

  // Set selected customer when customer changes
  useEffect(() => {
    if (watchedCustomer) {
      const customer = customers.find(c => c.id === watchedCustomer)
      setSelectedCustomer(customer || null)
      if (customer) {
        setValue('customerName', customer.name)
      }
    } else {
      setSelectedCustomer(null)
      setValue('customerName', '')
    }
  }, [watchedCustomer, customers, setValue])

  // Set selected warehouse when warehouse changes
  useEffect(() => {
    if (watchedWarehouse) {
      const warehouse = warehouses.find(w => w.id === watchedWarehouse)
      setSelectedWarehouse(warehouse || null)
      if (warehouse) {
        setValue('warehouseName', warehouse.name)
      }
    } else {
      setSelectedWarehouse(null)
      setValue('warehouseName', '')
    }
  }, [watchedWarehouse, warehouses, setValue])

  const handleFormSubmit = (data: SalesOrderFormData) => {
    onSubmit?.(data)
  }

  const addOrderLine = () => {
    append({
      productId: '',
      quantity: 1,
      unitPrice: 0,
      discountPercent: 0,
      lineTotal: 0
    })
  }

  const removeOrderLine = (index: number) => {
    if (fields.length > 1) {
      remove(index)
    }
  }

  const updateOrderLine = (index: number, field: keyof SalesOrderLine, value: any) => {
    const updatedLines = [...watchedOrderLines]
    updatedLines[index] = { ...updatedLines[index], [field]: value }
    
    // Calculate line total
    const line = updatedLines[index]
    const discountAmount = (line.unitPrice * line.quantity * line.discountPercent) / 100
    updatedLines[index].lineTotal = (line.unitPrice * line.quantity) - discountAmount
    
    setValue('orderLines', updatedLines)
    
    // Recalculate totals
    calculateTotals(updatedLines)
  }

  const calculateTotals = (lines: SalesOrderLine[]) => {
    const subtotal = lines.reduce((sum, line) => sum + line.lineTotal, 0)
    const totalDiscount = lines.reduce((sum, line) => {
      const discountAmount = (line.unitPrice * line.quantity * line.discountPercent) / 100
      return sum + discountAmount
    }, 0)
    
    // For now, set tax and shipping to 0 (can be enhanced later)
    const taxAmount = 0
    const shippingAmount = 0
    const totalAmount = subtotal + taxAmount + shippingAmount
    
    setValue('subtotal', subtotal)
    setValue('totalDiscount', totalDiscount)
    setValue('taxAmount', taxAmount)
    setValue('shippingAmount', shippingAmount)
    setValue('totalAmount', totalAmount)
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'DRAFT': return 'bg-gray-100 text-gray-800'
      case 'CONFIRMED': return 'bg-blue-100 text-blue-800'
      case 'PROCESSING': return 'bg-yellow-100 text-yellow-800'
      case 'PICKING': return 'bg-orange-100 text-orange-800'
      case 'PACKED': return 'bg-purple-100 text-purple-800'
      case 'SHIPPED': return 'bg-indigo-100 text-indigo-800'
      case 'DELIVERED': return 'bg-green-100 text-green-800'
      case 'CANCELLED': return 'bg-red-100 text-red-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  const getPriorityColor = (priority: string) => {
    switch (priority) {
      case 'LOW': return 'bg-gray-100 text-gray-800'
      case 'MEDIUM': return 'bg-blue-100 text-blue-800'
      case 'HIGH': return 'bg-orange-100 text-orange-800'
      case 'URGENT': return 'bg-red-100 text-red-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'PICKING': return <Package className="h-4 w-4" />
      case 'PACKED': return <Package className="h-4 w-4" />
      case 'SHIPPED': return <Truck className="h-4 w-4" />
      case 'DELIVERED': return <CheckCircle className="h-4 w-4" />
      default: return <ShoppingCart className="h-4 w-4" />
    }
  }

  return (
    <Card className="w-full max-w-7xl mx-auto">
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <ShoppingCart className="h-5 w-5" />
          {salesOrder ? 'Edit Sales Order' : 'Create New Sales Order'}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-8">
          {/* Order Header */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Order Information</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              <div className="space-y-2">
                <Label htmlFor="orderNumber">Order Number *</Label>
                <Input
                  {...register('orderNumber')}
                  placeholder="SO-001"
                  className={errors.orderNumber ? 'border-red-500' : ''}
                />
                {errors.orderNumber && (
                  <p className="text-sm text-red-600">{errors.orderNumber.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="orderDate">Order Date *</Label>
                <Input
                  type="date"
                  {...register('orderDate', { valueAsDate: true })}
                  className={errors.orderDate ? 'border-red-500' : ''}
                />
                {errors.orderDate && (
                  <p className="text-sm text-red-600">{errors.orderDate.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="status">Status *</Label>
                <Select
                  onValueChange={(value) => setValue('status', value as any)}
                  defaultValue={watch('status')}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select status" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="DRAFT">Draft</SelectItem>
                    <SelectItem value="CONFIRMED">Confirmed</SelectItem>
                    <SelectItem value="PROCESSING">Processing</SelectItem>
                    <SelectItem value="PICKING">Picking</SelectItem>
                    <SelectItem value="PACKED">Packed</SelectItem>
                    <SelectItem value="SHIPPED">Shipped</SelectItem>
                    <SelectItem value="DELIVERED">Delivered</SelectItem>
                    <SelectItem value="CANCELLED">Cancelled</SelectItem>
                  </SelectContent>
                </Select>
                {errors.status && (
                  <p className="text-sm text-red-600">{errors.status.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="priority">Priority</Label>
                <Select
                  onValueChange={(value) => setValue('priority', value as any)}
                  defaultValue={watch('priority')}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select priority" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="LOW">Low</SelectItem>
                    <SelectItem value="MEDIUM">Medium</SelectItem>
                    <SelectItem value="HIGH">High</SelectItem>
                    <SelectItem value="URGENT">Urgent</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="customerId">Customer *</Label>
                <Select
                  onValueChange={(value) => setValue('customerId', value)}
                  defaultValue={watch('customerId')}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select customer" />
                  </SelectTrigger>
                  <SelectContent>
                    {customers.map((customer) => (
                      <SelectItem key={customer.id} value={customer.id}>
                        {customer.code} - {customer.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                {errors.customerId && (
                  <p className="text-sm text-red-600">{errors.customerId.message}</p>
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

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="requestedDeliveryDate">Requested Delivery Date</Label>
                <Input
                  type="date"
                  {...register('requestedDeliveryDate', { valueAsDate: true })}
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="currency">Currency</Label>
                <Select
                  onValueChange={(value) => setValue('currency', value)}
                  defaultValue={watch('currency')}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select currency" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="USD">USD</SelectItem>
                    <SelectItem value="EUR">EUR</SelectItem>
                    <SelectItem value="GBP">GBP</SelectItem>
                    <SelectItem value="JPY">JPY</SelectItem>
                    <SelectItem value="CAD">CAD</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
          </div>

          {/* Order Lines */}
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-lg font-semibold border-b pb-2">Order Lines</h3>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={addOrderLine}
              >
                <Plus className="h-4 w-4 mr-2" />
                Add Line
              </Button>
            </div>

            <div className="space-y-4">
              {fields.map((field, index) => (
                <Card key={field.id} className="p-4">
                  <div className="grid grid-cols-1 md:grid-cols-6 gap-4 items-end">
                    <div className="space-y-2">
                      <Label>Product *</Label>
                      <Select
                        onValueChange={(value) => {
                          const product = products.find(p => p.id === value)
                          if (product) {
                            updateOrderLine(index, 'productId', value)
                            updateOrderLine(index, 'productName', product.name)
                            updateOrderLine(index, 'productCode', product.sku)
                            updateOrderLine(index, 'unitPrice', product.listPrice || product.standardCost || 0)
                          }
                        }}
                        value={watchedOrderLines[index]?.productId || ''}
                      >
                        <SelectTrigger>
                          <SelectValue placeholder="Select product" />
                        </SelectTrigger>
                        <SelectContent>
                          {products.map((product) => (
                            <SelectItem key={product.id} value={product.id}>
                              {product.sku} - {product.name}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>

                    <div className="space-y-2">
                      <Label>Quantity *</Label>
                      <Input
                        type="number"
                        min="1"
                        value={watchedOrderLines[index]?.quantity || 1}
                        onChange={(e) => updateOrderLine(index, 'quantity', parseInt(e.target.value) || 1)}
                        className="w-20"
                      />
                    </div>

                    <div className="space-y-2">
                      <Label>Unit Price</Label>
                      <Input
                        type="number"
                        step="0.01"
                        min="0"
                        value={watchedOrderLines[index]?.unitPrice || 0}
                        onChange={(e) => updateOrderLine(index, 'unitPrice', parseFloat(e.target.value) || 0)}
                        className="w-24"
                      />
                    </div>

                    <div className="space-y-2">
                      <Label>Discount %</Label>
                      <Input
                        type="number"
                        step="0.01"
                        min="0"
                        max="100"
                        value={watchedOrderLines[index]?.discountPercent || 0}
                        onChange={(e) => updateOrderLine(index, 'discountPercent', parseFloat(e.target.value) || 0)}
                        className="w-20"
                      />
                    </div>

                    <div className="space-y-2">
                      <Label>Line Total</Label>
                      <div className="text-sm font-medium p-2 bg-gray-50 rounded">
                        ${(watchedOrderLines[index]?.lineTotal || 0).toFixed(2)}
                      </div>
                    </div>

                    <div className="flex gap-2">
                      <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => removeOrderLine(index)}
                        disabled={fields.length === 1}
                      >
                        <Trash2 className="h-4 w-4" />
                      </Button>
                    </div>
                  </div>
                </Card>
              ))}
            </div>

            {errors.orderLines && (
              <p className="text-sm text-red-600">{errors.orderLines.message}</p>
            )}
          </div>

          {/* Shipping Information */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Shipping Information</h3>
            <div className="space-y-4">
              <div className="space-y-2">
                <Label htmlFor="shippingAddress.addressLine1">Shipping Address *</Label>
                <Input
                  {...register('shippingAddress.addressLine1')}
                  placeholder="Street address"
                  className={errors.shippingAddress?.addressLine1 ? 'border-red-500' : ''}
                />
                {errors.shippingAddress?.addressLine1 && (
                  <p className="text-sm text-red-600">{errors.shippingAddress.addressLine1.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="shippingAddress.addressLine2">Address Line 2</Label>
                <Input
                  {...register('shippingAddress.addressLine2')}
                  placeholder="Apartment, suite, etc."
                />
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="shippingAddress.city">City *</Label>
                  <Input
                    {...register('shippingAddress.city')}
                    placeholder="City"
                    className={errors.shippingAddress?.city ? 'border-red-500' : ''}
                  />
                  {errors.shippingAddress?.city && (
                    <p className="text-sm text-red-600">{errors.shippingAddress.city.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="shippingAddress.state">State/Province *</Label>
                  <Input
                    {...register('shippingAddress.state')}
                    placeholder="State/Province"
                    className={errors.shippingAddress?.state ? 'border-red-500' : ''}
                  />
                  {errors.shippingAddress?.state && (
                    <p className="text-sm text-red-600">{errors.shippingAddress.state.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="shippingAddress.postalCode">Postal Code *</Label>
                  <Input
                    {...register('shippingAddress.postalCode')}
                    placeholder="Postal Code"
                    className={errors.shippingAddress?.postalCode ? 'border-red-500' : ''}
                  />
                  {errors.shippingAddress?.postalCode && (
                    <p className="text-sm text-red-600">{errors.shippingAddress.postalCode.message}</p>
                  )}
                </div>
              </div>

              <div className="space-y-2">
                <Label htmlFor="shippingAddress.country">Country *</Label>
                <Input
                  {...register('shippingAddress.country')}
                  placeholder="Country"
                  className={errors.shippingAddress?.country ? 'border-red-500' : ''}
                />
                {errors.shippingAddress?.country && (
                  <p className="text-sm text-red-600">{errors.shippingAddress.country.message}</p>
                )}
              </div>
            </div>
          </div>

          {/* Order Totals */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Order Totals</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
              <div className="space-y-3">
                <div className="flex justify-between">
                  <span className="text-gray-600">Subtotal:</span>
                  <span className="font-medium">${watch('subtotal')?.toFixed(2) || '0.00'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-600">Total Discount:</span>
                  <span className="font-medium text-red-600">-${watch('totalDiscount')?.toFixed(2) || '0.00'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-600">Tax:</span>
                  <span className="font-medium">${watch('taxAmount')?.toFixed(2) || '0.00'}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-gray-600">Shipping:</span>
                  <span className="font-medium">${watch('shippingAmount')?.toFixed(2) || '0.00'}</span>
                </div>
                <div className="border-t pt-2">
                  <div className="flex justify-between text-lg font-bold">
                    <span>Total:</span>
                    <span>${watch('totalAmount')?.toFixed(2) || '0.00'}</span>
                  </div>
                </div>
              </div>

              <div className="space-y-3">
                <div className="flex items-center gap-2">
                  <span className="text-sm text-gray-600">Status:</span>
                  <Badge className={getStatusColor(watch('status') || 'DRAFT')}>
                    {getStatusIcon(watch('status') || 'DRAFT')}
                    {watch('status')?.replace('_', ' ')}
                  </Badge>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-sm text-gray-600">Priority:</span>
                  <Badge className={getPriorityColor(watch('priority') || 'MEDIUM')}>
                    {watch('priority')}
                  </Badge>
                </div>
                <div className="text-sm text-gray-600">
                  <div>Customer: {selectedCustomer?.name || 'Not selected'}</div>
                  <div>Warehouse: {selectedWarehouse?.name || 'Not selected'}</div>
                </div>
              </div>
            </div>
          </div>

          {/* Notes */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Notes</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="notes">Customer Notes</Label>
                <Textarea
                  {...register('notes')}
                  placeholder="Notes visible to customer"
                  rows={3}
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="internalNotes">Internal Notes</Label>
                <Textarea
                  {...register('internalNotes')}
                  placeholder="Internal notes (not visible to customer)"
                  rows={3}
                />
              </div>
            </div>
          </div>

          {/* Form Actions */}
          <div className="flex justify-end gap-3 pt-6 border-t">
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
              className="min-w-[120px]"
            >
              {isSubmitting ? 'Saving...' : (salesOrder ? 'Update Order' : 'Create Order')}
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  )
}

export default SalesOrderForm
