# Frontend Components Documentation

This document provides a comprehensive overview of all the React components implemented for the Inventory Management System frontend.

## 🏗️ Component Architecture

The frontend is built using:
- **React 18** with TypeScript
- **TailwindCSS** for styling
- **React Hook Form** with Zod validation
- **Lucide React** for icons
- **Responsive design** with mobile-first approach

## 📦 Component Categories

### 1. Product Management Components

#### ProductForm
**File:** `src/components/products/ProductForm.tsx`

A comprehensive form for creating and editing products with the following features:
- **Basic Information**: SKU, name, description, unit of measure
- **Pricing & Costs**: Standard cost, selling price
- **Inventory Management**: Min/max stock levels, reorder points, lead time
- **Physical Properties**: Weight, dimensions
- **Tracking Options**: Lot numbers, serial numbers, expiry dates
- **Form Validation**: Zod schema validation with error handling
- **Responsive Design**: Mobile-friendly grid layout

**Props:**
```typescript
interface ProductFormProps {
  product?: Product
  onSubmit: (data: ProductFormData) => void
  onCancel: () => void
  isLoading?: boolean
}
```

#### ProductTable
**File:** `src/components/products/ProductTable.tsx`

A feature-rich data table for displaying and managing products:
- **Search & Filtering**: By name, SKU, description, status
- **Sorting**: Clickable column headers with visual indicators
- **Actions**: View, edit, delete operations
- **Status Indicators**: Active/inactive status with icons
- **Tracking Badges**: Visual indicators for lot/serial/expiry tracking
- **Responsive Design**: Horizontal scrolling on mobile

**Props:**
```typescript
interface ProductTableProps {
  products: Product[]
  onEdit: (product: Product) => void
  onDelete: (productId: string) => void
  onView: (product: Product) => void
  onCreate: () => void
  isLoading?: boolean
}
```

### 2. Inventory Management Components

#### StockLevelDisplay
**File:** `src/components/inventory/StockLevelDisplay.tsx`

Real-time inventory level monitoring dashboard:
- **Summary Cards**: Total items, quantity, value, critical items
- **Stock Status**: Color-coded status indicators (healthy, low, critical, out-of-stock)
- **Grid Layout**: Responsive card-based display
- **Real-time Updates**: Live inventory data
- **Alert System**: Visual warnings for low stock items

**Props:**
```typescript
interface StockLevelDisplayProps {
  stockItems: StockItem[]
  isLoading?: boolean
}
```

#### StockMovementForm
**File:** `src/components/inventory/StockMovementForm.tsx`

Comprehensive form for recording stock movements:
- **Movement Types**: Receipt, issue, transfer, adjustment, return, damaged
- **Product Selection**: Dropdown with SKU and name
- **Warehouse/Location**: Hierarchical selection
- **Reference System**: Type and number for tracking
- **Validation**: Quantity validation, required fields
- **Dynamic Form**: Conditional fields based on movement type

**Props:**
```typescript
interface StockMovementFormProps {
  products: Product[]
  warehouses: Warehouse[]
  locations: Location[]
  onSubmit: (data: MovementFormData) => void
  onCancel: () => void
  isLoading?: boolean
  initialData?: Partial<MovementFormData>
}
```

### 3. Warehouse Management Components

#### WarehouseForm
**File:** `src/components/warehouses/WarehouseForm.tsx`

Complete warehouse management form:
- **Basic Information**: Name, code, description
- **Address Details**: Full address with country selection
- **Contact Information**: Phone, email, website
- **Manager Details**: Name, phone, email
- **Properties**: Capacity, security level, special features
- **Validation**: Required fields, email format, URL format

**Props:**
```typescript
interface WarehouseFormProps {
  warehouse?: Warehouse
  onSubmit: (data: WarehouseFormData) => void
  onCancel: () => void
  isLoading?: boolean
}
```

### 4. Purchasing Components

#### PurchaseOrderForm
**File:** `src/components/purchasing/PurchaseOrderForm.tsx`

Advanced purchase order creation and management:
- **Order Header**: Number, dates, supplier, warehouse
- **Line Items**: Dynamic product lines with quantity, price, delivery dates
- **Currency Support**: Multiple currency options
- **Reference System**: PO, SO, transfer order references
- **Terms & Notes**: Additional order information
- **Real-time Calculations**: Line totals and order totals
- **Form Validation**: Comprehensive validation rules

**Props:**
```typescript
interface PurchaseOrderFormProps {
  products: Product[]
  suppliers: Supplier[]
  warehouses: Warehouse[]
  purchaseOrder?: PurchaseOrder
  onSubmit: (data: PurchaseOrderFormData) => void
  onCancel: () => void
  isLoading?: boolean
}
```

### 5. Reporting Components

#### DashboardSummary
**File:** `src/components/reporting/DashboardSummary.tsx`

Comprehensive dashboard with KPIs and metrics:
- **Metric Cards**: 8 key performance indicators
- **Visual Indicators**: Icons, colors, and trend arrows
- **Quick Actions**: Common task shortcuts
- **Alert System**: Real-time notifications and warnings
- **Responsive Layout**: Grid-based responsive design
- **Loading States**: Skeleton loading animations

**Props:**
```typescript
interface DashboardSummaryProps {
  metrics: DashboardMetrics
  isLoading?: boolean
  currency?: string
}
```

### 6. User Management Components

#### UserForm
**File:** `src/components/users/UserForm.tsx`

Complete user administration form:
- **Basic Information**: Username, names, email
- **Work Details**: Department, position, phone
- **Security**: Role assignment, active status
- **Password Management**: Secure password creation with requirements
- **Validation**: Username length, email format, password strength
- **Role-based Access**: Role selection from available roles

**Props:**
```typescript
interface UserFormProps {
  roles: Role[]
  user?: User
  onSubmit: (data: UserFormData) => void
  onCancel: () => void
  isLoading?: boolean
  isEdit?: boolean
}
```

## 🎨 Design System

### Color Scheme
- **Primary**: Blue (#3B82F6)
- **Success**: Green (#10B981)
- **Warning**: Yellow (#F59E0B)
- **Error**: Red (#EF4444)
- **Info**: Purple (#8B5CF6)
- **Neutral**: Gray scale for backgrounds and text

### Typography
- **Headings**: Inter font family with appropriate weights
- **Body Text**: System font stack for readability
- **Sizes**: Consistent scale from xs to 2xl

### Spacing
- **Grid System**: 6-unit spacing system (1.5rem)
- **Component Spacing**: Consistent padding and margins
- **Responsive Breakpoints**: TailwindCSS standard breakpoints

## 📱 Responsive Design

All components are built with mobile-first responsive design:
- **Mobile**: Single column layouts, touch-friendly buttons
- **Tablet**: Two-column grids where appropriate
- **Desktop**: Multi-column layouts with hover effects

## 🔧 Technical Features

### Form Handling
- **React Hook Form**: Efficient form state management
- **Zod Validation**: Type-safe schema validation
- **Error Handling**: Comprehensive error display and validation
- **Loading States**: Loading indicators and disabled states

### State Management
- **Local State**: Component-level state for UI interactions
- **Form State**: Controlled form inputs with validation
- **Loading States**: Async operation handling

### Accessibility
- **ARIA Labels**: Proper labeling for screen readers
- **Keyboard Navigation**: Full keyboard support
- **Focus Management**: Proper focus indicators and management
- **Color Contrast**: WCAG compliant color combinations

## 🚀 Usage Examples

### Basic Component Import
```typescript
import { ProductForm, ProductTable } from '@/components'

// Use in your component
<ProductForm
  onSubmit={handleSubmit}
  onCancel={handleCancel}
  isLoading={false}
/>
```

### Form Integration
```typescript
const handleSubmit = async (data: ProductFormData) => {
  try {
    await createProduct(data)
    // Handle success
  } catch (error) {
    // Handle error
  }
}
```

### Table Integration
```typescript
<ProductTable
  products={products}
  onEdit={handleEdit}
  onDelete={handleDelete}
  onView={handleView}
  onCreate={handleCreate}
  isLoading={loading}
/>
```

## 🔄 Component Lifecycle

### Mounting
1. **Initialization**: Props validation and default values
2. **State Setup**: Form state, loading states, UI state
3. **Event Binding**: Form handlers, button click handlers

### Updates
1. **Prop Changes**: React to new data or configuration
2. **State Updates**: Handle user interactions and form changes
3. **Validation**: Real-time form validation and error display

### Unmounting
1. **Cleanup**: Remove event listeners and timers
2. **State Reset**: Clear form state and temporary data

## 🧪 Testing Considerations

### Unit Testing
- **Component Rendering**: Test component mounts correctly
- **Props Handling**: Test prop validation and default values
- **Event Handling**: Test user interactions and callbacks

### Integration Testing
- **Form Submission**: Test complete form workflows
- **Data Flow**: Test data passing between components
- **Error Handling**: Test error states and edge cases

### Accessibility Testing
- **Screen Reader**: Test with screen reader software
- **Keyboard Navigation**: Test full keyboard accessibility
- **Color Contrast**: Verify WCAG compliance

## 📚 Future Enhancements

### Planned Features
- **Real-time Updates**: WebSocket integration for live data
- **Advanced Filtering**: Multi-criteria search and filtering
- **Bulk Operations**: Multi-select and batch processing
- **Export Functionality**: PDF, Excel, CSV export options
- **Mobile App**: React Native companion app

### Performance Optimizations
- **Virtual Scrolling**: For large data tables
- **Lazy Loading**: Component and data lazy loading
- **Memoization**: React.memo and useMemo optimizations
- **Bundle Splitting**: Code splitting for better performance

## 🤝 Contributing

### Development Guidelines
1. **TypeScript**: Use strict TypeScript configuration
2. **Component Structure**: Follow established patterns
3. **Styling**: Use TailwindCSS utility classes
4. **Testing**: Include unit tests for new components
5. **Documentation**: Update this document for new components

### Code Standards
- **Naming**: Use PascalCase for components, camelCase for functions
- **Props**: Define clear interfaces for all props
- **Error Handling**: Implement comprehensive error handling
- **Loading States**: Always include loading state management

## 📞 Support

For questions or issues with these components:
1. Check the component documentation
2. Review the TypeScript interfaces
3. Examine the example usage patterns
4. Contact the development team

---

*This documentation is maintained by the development team and should be updated with each new component or major change.*
