import React from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Textarea } from '@/components/ui/textarea'
import { Checkbox } from '@/components/ui/checkbox'
import { 
  Building2, 
  MapPin, 
  Phone, 
  Mail, 
  User, 
  Shield, 
  Truck,
  Thermometer,
  Snowflake
} from 'lucide-react'

const warehouseFormSchema = z.object({
  code: z.string().min(1, 'Warehouse code is required').max(20, 'Code must be 20 characters or less'),
  name: z.string().min(1, 'Warehouse name is required').max(100, 'Name must be 100 characters or less'),
  description: z.string().optional(),
  type: z.enum(['DISTRIBUTION', 'PRODUCTION', 'COLD_STORAGE', 'HAZARDOUS', 'BONDED', 'RETAIL']),
  status: z.enum(['ACTIVE', 'INACTIVE', 'MAINTENANCE', 'CLOSED']),
  
  // Address Information
  addressLine1: z.string().min(1, 'Address is required'),
  addressLine2: z.string().optional(),
  city: z.string().min(1, 'City is required'),
  state: z.string().min(1, 'State/Province is required'),
  postalCode: z.string().min(1, 'Postal code is required'),
  country: z.string().min(1, 'Country is required'),
  
  // Contact Information
  phone: z.string().optional(),
  email: z.string().email('Invalid email format').optional(),
  website: z.string().url('Invalid URL format').optional(),
  
  // Manager Information
  managerName: z.string().optional(),
  managerPhone: z.string().optional(),
  managerEmail: z.string().email('Invalid email format').optional(),
  
  // Warehouse Properties
  totalArea: z.number().min(0, 'Total area cannot be negative').optional(),
  totalAreaUnit: z.enum(['SQ_FT', 'SQ_M', 'ACRES', 'HECTARES']).optional(),
  storageCapacity: z.number().min(0, 'Storage capacity cannot be negative').optional(),
  storageCapacityUnit: z.enum(['PALLETS', 'CUBIC_FT', 'CUBIC_M', 'TONS']).optional(),
  
  // Security and Features
  securityLevel: z.enum(['LOW', 'MEDIUM', 'HIGH', 'MAXIMUM']),
  hasClimateControl: z.boolean().default(false),
  hasRefrigeration: z.boolean().default(false),
  hasHazardousStorage: z.boolean().default(false),
  hasBondedStorage: z.boolean().default(false),
  
  // Operating Hours
  operatingDays: z.array(z.enum(['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'])),
  operatingHoursStart: z.string().optional(),
  operatingHoursEnd: z.string().optional(),
  
  // Additional Properties
  timezone: z.string().optional(),
  currency: z.string().optional(),
  notes: z.string().optional()
})

type WarehouseFormData = z.infer<typeof warehouseFormSchema>

interface WarehouseFormProps {
  warehouse?: Partial<WarehouseFormData>
  isLoading?: boolean
  onSubmit?: (data: WarehouseFormData) => void
  onCancel?: () => void
}

const WarehouseForm: React.FC<WarehouseFormProps> = ({
  warehouse,
  isLoading = false,
  onSubmit,
  onCancel
}) => {
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    setValue,
    watch,
    reset
  } = useForm<WarehouseFormData>({
    resolver: zodResolver(warehouseFormSchema),
    defaultValues: {
      type: 'DISTRIBUTION',
      status: 'ACTIVE',
      securityLevel: 'MEDIUM',
      hasClimateControl: false,
      hasRefrigeration: false,
      hasHazardousStorage: false,
      hasBondedStorage: false,
      operatingDays: ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'],
      ...warehouse
    }
  })

  const watchedType = watch('type')
  const watchedStatus = watch('status')

  const handleFormSubmit = (data: WarehouseFormData) => {
    onSubmit?.(data)
  }

  const handleOperatingDayToggle = (day: string) => {
    const currentDays = watch('operatingDays')
    const newDays = currentDays.includes(day as any)
      ? currentDays.filter(d => d !== day)
      : [...currentDays, day as any]
    setValue('operatingDays', newDays)
  }

  const getWarehouseTypeIcon = (type: string) => {
    switch (type) {
      case 'COLD_STORAGE':
        return <Snowflake className="h-4 w-4" />
      case 'HAZARDOUS':
        return <Shield className="h-4 w-4" />
      case 'BONDED':
        return <Building2 className="h-4 w-4" />
      case 'RETAIL':
        return <Truck className="h-4 w-4" />
      default:
        return <Building2 className="h-4 w-4" />
    }
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACTIVE': return 'text-green-600'
      case 'INACTIVE': return 'text-gray-600'
      case 'MAINTENANCE': return 'text-yellow-600'
      case 'CLOSED': return 'text-red-600'
      default: return 'text-gray-600'
    }
  }

  return (
    <Card className="w-full max-w-6xl mx-auto">
      <CardHeader>
        <CardTitle className="flex items-center gap-2">
          <Building2 className="h-5 w-5" />
          {warehouse ? 'Edit Warehouse' : 'Create New Warehouse'}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-8">
          {/* Basic Information */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Basic Information</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="code">Warehouse Code *</Label>
                <Input
                  {...register('code')}
                  placeholder="e.g., WH-001"
                  className={errors.code ? 'border-red-500' : ''}
                />
                {errors.code && (
                  <p className="text-sm text-red-600">{errors.code.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="name">Warehouse Name *</Label>
                <Input
                  {...register('name')}
                  placeholder="e.g., Main Distribution Center"
                  className={errors.name ? 'border-red-500' : ''}
                />
                {errors.name && (
                  <p className="text-sm text-red-600">{errors.name.message}</p>
                )}
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="type">Warehouse Type *</Label>
                <Select
                  onValueChange={(value) => setValue('type', value as any)}
                  defaultValue={watch('type')}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select warehouse type" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="DISTRIBUTION">Distribution Center</SelectItem>
                    <SelectItem value="PRODUCTION">Production Warehouse</SelectItem>
                    <SelectItem value="COLD_STORAGE">Cold Storage</SelectItem>
                    <SelectItem value="HAZARDOUS">Hazardous Materials</SelectItem>
                    <SelectItem value="BONDED">Bonded Warehouse</SelectItem>
                    <SelectItem value="RETAIL">Retail Store</SelectItem>
                  </SelectContent>
                </Select>
                {errors.type && (
                  <p className="text-sm text-red-600">{errors.type.message}</p>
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
                    <SelectItem value="ACTIVE">Active</SelectItem>
                    <SelectItem value="INACTIVE">Inactive</SelectItem>
                    <SelectItem value="MAINTENANCE">Maintenance</SelectItem>
                    <SelectItem value="CLOSED">Closed</SelectItem>
                  </SelectContent>
                </Select>
                {errors.status && (
                  <p className="text-sm text-red-600">{errors.status.message}</p>
                )}
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="description">Description</Label>
              <Textarea
                {...register('description')}
                placeholder="Brief description of the warehouse"
                rows={3}
              />
            </div>
          </div>

          {/* Address Information */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2 flex items-center gap-2">
              <MapPin className="h-4 w-4" />
              Address Information
            </h3>
            <div className="space-y-4">
              <div className="space-y-2">
                <Label htmlFor="addressLine1">Address Line 1 *</Label>
                <Input
                  {...register('addressLine1')}
                  placeholder="Street address"
                  className={errors.addressLine1 ? 'border-red-500' : ''}
                />
                {errors.addressLine1 && (
                  <p className="text-sm text-red-600">{errors.addressLine1.message}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="addressLine2">Address Line 2</Label>
                <Input
                  {...register('addressLine2')}
                  placeholder="Apartment, suite, etc."
                />
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="city">City *</Label>
                  <Input
                    {...register('city')}
                    placeholder="City"
                    className={errors.city ? 'border-red-500' : ''}
                  />
                  {errors.city && (
                    <p className="text-sm text-red-600">{errors.city.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="state">State/Province *</Label>
                  <Input
                    {...register('state')}
                    placeholder="State/Province"
                    className={errors.state ? 'border-red-500' : ''}
                  />
                  {errors.state && (
                    <p className="text-sm text-red-600">{errors.state.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="postalCode">Postal Code *</Label>
                  <Input
                    {...register('postalCode')}
                    placeholder="Postal Code"
                    className={errors.postalCode ? 'border-red-500' : ''}
                  />
                  {errors.postalCode && (
                    <p className="text-sm text-red-600">{errors.postalCode.message}</p>
                  )}
                </div>
              </div>

              <div className="space-y-2">
                <Label htmlFor="country">Country *</Label>
                <Input
                  {...register('country')}
                  placeholder="Country"
                  className={errors.country ? 'border-red-500' : ''}
                />
                {errors.country && (
                  <p className="text-sm text-red-600">{errors.country.message}</p>
                )}
              </div>
            </div>
          </div>

          {/* Contact Information */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2 flex items-center gap-2">
              <Phone className="h-4 w-4" />
              Contact Information
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="phone">Phone</Label>
                <Input
                  {...register('phone')}
                  placeholder="+1 (555) 123-4567"
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="email">Email</Label>
                <Input
                  {...register('email')}
                  type="email"
                  placeholder="warehouse@company.com"
                  className={errors.email ? 'border-red-500' : ''}
                />
                {errors.email && (
                  <p className="text-sm text-red-600">{errors.email.message}</p>
                )}
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="website">Website</Label>
              <Input
                {...register('website')}
                type="url"
                placeholder="https://www.company.com"
                className={errors.website ? 'border-red-500' : ''}
              />
              {errors.website && (
                <p className="text-sm text-red-600">{errors.website.message}</p>
              )}
            </div>
          </div>

          {/* Manager Information */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2 flex items-center gap-2">
              <User className="h-4 w-4" />
              Manager Information
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="space-y-2">
                <Label htmlFor="managerName">Manager Name</Label>
                <Input
                  {...register('managerName')}
                  placeholder="Manager's full name"
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="managerPhone">Manager Phone</Label>
                <Input
                  {...register('managerPhone')}
                  placeholder="+1 (555) 123-4567"
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="managerEmail">Manager Email</Label>
                <Input
                  {...register('managerEmail')}
                  type="email"
                  placeholder="manager@company.com"
                  className={errors.managerEmail ? 'border-red-500' : ''}
                />
                {errors.managerEmail && (
                  <p className="text-sm text-red-600">{errors.managerEmail.message}</p>
                )}
              </div>
            </div>
          </div>

          {/* Warehouse Properties */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2 flex items-center gap-2">
              <Building2 className="h-4 w-4" />
              Warehouse Properties
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="totalArea">Total Area</Label>
                <div className="flex gap-2">
                  <Input
                    type="number"
                    step="0.01"
                    min="0"
                    {...register('totalArea', { valueAsNumber: true })}
                    placeholder="0.00"
                  />
                  <Select
                    onValueChange={(value) => setValue('totalAreaUnit', value as any)}
                    defaultValue={watch('totalAreaUnit')}
                  >
                    <SelectTrigger className="w-32">
                      <SelectValue placeholder="Unit" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="SQ_FT">sq ft</SelectItem>
                      <SelectItem value="SQ_M">sq m</SelectItem>
                      <SelectItem value="ACRES">acres</SelectItem>
                      <SelectItem value="HECTARES">hectares</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>

              <div className="space-y-2">
                <Label htmlFor="storageCapacity">Storage Capacity</Label>
                <div className="flex gap-2">
                  <Input
                    type="number"
                    step="0.01"
                    min="0"
                    {...register('storageCapacity', { valueAsNumber: true })}
                    placeholder="0.00"
                  />
                  <Select
                    onValueChange={(value) => setValue('storageCapacityUnit', value as any)}
                    defaultValue={watch('storageCapacityUnit')}
                  >
                    <SelectTrigger className="w-32">
                      <SelectValue placeholder="Unit" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="PALLETS">pallets</SelectItem>
                      <SelectItem value="CUBIC_FT">cu ft</SelectItem>
                      <SelectItem value="CUBIC_M">cu m</SelectItem>
                      <SelectItem value="TONS">tons</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="securityLevel">Security Level *</Label>
              <Select
                onValueChange={(value) => setValue('securityLevel', value as any)}
                defaultValue={watch('securityLevel')}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select security level" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="LOW">Low</SelectItem>
                  <SelectItem value="MEDIUM">Medium</SelectItem>
                  <SelectItem value="HIGH">High</SelectItem>
                  <SelectItem value="MAXIMUM">Maximum</SelectItem>
                </SelectContent>
              </Select>
              {errors.securityLevel && (
                <p className="text-sm text-red-600">{errors.securityLevel.message}</p>
              )}
            </div>
          </div>

          {/* Special Features */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2 flex items-center gap-2">
              <Shield className="h-4 w-4" />
              Special Features
            </h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="flex items-center space-x-2">
                <Checkbox
                  id="hasClimateControl"
                  checked={watch('hasClimateControl')}
                  onCheckedChange={(checked) => setValue('hasClimateControl', checked as boolean)}
                />
                <Label htmlFor="hasClimateControl" className="flex items-center gap-2">
                  <Thermometer className="h-4 w-4" />
                  Climate Control
                </Label>
              </div>

              <div className="flex items-center space-x-2">
                <Checkbox
                  id="hasRefrigeration"
                  checked={watch('hasRefrigeration')}
                  onCheckedChange={(checked) => setValue('hasRefrigeration', checked as boolean)}
                />
                <Label htmlFor="hasRefrigeration" className="flex items-center gap-2">
                  <Snowflake className="h-4 w-4" />
                  Refrigeration
                </Label>
              </div>

              <div className="flex items-center space-x-2">
                <Checkbox
                  id="hasHazardousStorage"
                  checked={watch('hasHazardousStorage')}
                  onCheckedChange={(checked) => setValue('hasHazardousStorage', checked as boolean)}
                />
                <Label htmlFor="hasHazardousStorage" className="flex items-center gap-2">
                  <Shield className="h-4 w-4" />
                  Hazardous Materials Storage
                </Label>
              </div>

              <div className="flex items-center space-x-2">
                <Checkbox
                  id="hasBondedStorage"
                  checked={watch('hasBondedStorage')}
                  onCheckedChange={(checked) => setValue('hasBondedStorage', checked as boolean)}
                />
                <Label htmlFor="hasBondedStorage" className="flex items-center gap-2">
                  <Building2 className="h-4 w-4" />
                  Bonded Storage
                </Label>
              </div>
            </div>
          </div>

          {/* Operating Hours */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Operating Hours</h3>
            <div className="space-y-4">
              <div className="space-y-2">
                <Label>Operating Days</Label>
                <div className="flex flex-wrap gap-2">
                  {['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'].map((day) => (
                    <Button
                      key={day}
                      type="button"
                      variant={watch('operatingDays').includes(day as any) ? 'default' : 'outline'}
                      size="sm"
                      onClick={() => handleOperatingDayToggle(day)}
                    >
                      {day.slice(0, 3)}
                    </Button>
                  ))}
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="operatingHoursStart">Opening Time</Label>
                  <Input
                    type="time"
                    {...register('operatingHoursStart')}
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="operatingHoursEnd">Closing Time</Label>
                  <Input
                    type="time"
                    {...register('operatingHoursEnd')}
                  />
                </div>
              </div>
            </div>
          </div>

          {/* Additional Properties */}
          <div className="space-y-4">
            <h3 className="text-lg font-semibold border-b pb-2">Additional Properties</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="timezone">Timezone</Label>
                <Input
                  {...register('timezone')}
                  placeholder="e.g., America/New_York"
                />
              </div>

              <div className="space-y-2">
                <Label htmlFor="currency">Currency</Label>
                <Input
                  {...register('currency')}
                  placeholder="e.g., USD"
                />
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="notes">Additional Notes</Label>
              <Textarea
                {...register('notes')}
                placeholder="Any additional information about the warehouse"
                rows={3}
              />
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
              {isSubmitting ? 'Saving...' : (warehouse ? 'Update Warehouse' : 'Create Warehouse')}
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  )
}

export default WarehouseForm
