import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Plus, Search, Filter, Download, Upload } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Badge } from '@/components/ui/badge'
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog'
import ProductForm from './ProductForm'
import ProductTable from './ProductTable'
import { productApi, type ProductResponse } from '@/services/productApi'

// View model aligned with ProductTable expectations
interface TableProduct {
  id: string
  sku: string
  name: string
  description?: string
  categoryName?: string
  unitOfMeasure: string
  standardCost?: number
  sellingPrice?: number
  minStockLevel?: number
  maxStockLevel?: number
  reorderPoint?: number
  isActive: boolean
  trackLots: boolean
  trackSerials: boolean
  trackExpiry: boolean
  createdAt: string
  updatedAt: string
}

const ProductManagement: React.FC = () => {
  const navigate = useNavigate()
  const [products, setProducts] = useState<TableProduct[]>([])
  const [filteredProducts, setFilteredProducts] = useState<TableProduct[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('all')
  const [statusFilter, setStatusFilter] = useState('all')
  const [isFormOpen, setIsFormOpen] = useState(false)
  const [editingProduct, setEditingProduct] = useState<TableProduct | null>(null)
  const [isLoading, setIsLoading] = useState(false)

  // Fetch products from backend
  useEffect(() => {
    let isMounted = true
    const fetchProducts = async () => {
      try {
        setIsLoading(true)
        const res = await productApi.search({}, 0, 50)
        const page = res.data.data
        const items: ProductResponse[] = page?.content ?? []
        const mapped: TableProduct[] = items.map(p => ({
          id: p.id,
          sku: p.sku,
          name: p.name,
          description: p.description,
          categoryName: p.categoryName,
          unitOfMeasure: p.unitOfMeasure || '-',
          standardCost: p.standardCost as unknown as number | undefined,
          sellingPrice: p.listPrice as unknown as number | undefined,
          minStockLevel: undefined,
          maxStockLevel: undefined,
          reorderPoint: (p.reorderPoint as unknown as number) ?? undefined,
          isActive: (p.status ?? 'ACTIVE') === 'ACTIVE',
          trackLots: !!p.isLotTracked,
          trackSerials: !!p.isSerialized,
          trackExpiry: !!p.isExpiryTracked,
          createdAt: p.createdAt ? String(p.createdAt) : new Date().toISOString(),
          updatedAt: p.updatedAt ? String(p.updatedAt) : new Date().toISOString(),
        }))
        if (!isMounted) return
        setProducts(mapped)
        setFilteredProducts(mapped)
      } catch (e) {
        // If API fails, keep empty state
        console.error('Failed to load products', e)
      } finally {
        if (isMounted) setIsLoading(false)
      }
    }
    fetchProducts()
    return () => { isMounted = false }
  }, [])

  // Filter products based on search and filters
  useEffect(() => {
    let filtered = products

    if (searchTerm) {
      filtered = filtered.filter(product =>
        product.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        product.sku.toLowerCase().includes(searchTerm.toLowerCase())
      )
    }

    if (categoryFilter && categoryFilter !== 'all') {
      filtered = filtered.filter(product => (product.categoryName || '') === categoryFilter)
    }

    if (statusFilter && statusFilter !== 'all') {
      const wantActive = statusFilter === 'active'
      filtered = filtered.filter(product => product.isActive === wantActive)
    }

    setFilteredProducts(filtered)
  }, [products, searchTerm, categoryFilter, statusFilter])

  const handleAddProduct = () => {
    setEditingProduct(null)
    setIsFormOpen(true)
  }

  const handleEditProduct = (product: Product) => {
    setEditingProduct(product)
    setIsFormOpen(true)
  }

  const handleDeleteProduct = (productId: string) => {
    setProducts(products.filter(p => p.id !== productId))
  }

  const handleViewProduct = (product: TableProduct) => {
    navigate(`/products/${product.id}`)
  }

  const handleFormSubmit = (productData: any) => {
    if (editingProduct) {
      // Update existing product
      setProducts(products.map(p => p.id === editingProduct.id ? { ...p, ...productData } : p))
    } else {
      // Add new product
      const newProduct = {
        ...productData,
        id: Date.now().toString(),
        lastUpdated: new Date().toISOString().split('T')[0]
      }
      setProducts([...products, newProduct])
    }
    setIsFormOpen(false)
    setEditingProduct(null)
  }

  const handleExport = () => {
    // Implement export functionality
    console.log('Exporting products...')
  }

  const handleImport = () => {
    // Implement import functionality
    console.log('Importing products...')
  }

  const getStatusColor = (isActive: boolean) => {
    switch (isActive ? 'ACTIVE' : 'INACTIVE') {
      case 'ACTIVE':
        return 'bg-green-100 text-green-800'
      case 'INACTIVE':
        return 'bg-gray-100 text-gray-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getStockStatus = (stockLevel: number, reorderPoint: number) => {
    if (stockLevel === 0) return { status: 'Out of Stock', color: 'text-red-600' }
    if (stockLevel <= reorderPoint) return { status: 'Low Stock', color: 'text-orange-600' }
    return { status: 'In Stock', color: 'text-green-600' }
  }

  const categories = ['all', ...Array.from(new Set(products.map(p => p.categoryName).filter(Boolean))) as string[]]
  const statuses = ['all', 'active', 'inactive']

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Product Management</h1>
          <p className="text-muted-foreground">
            Manage your product catalog, inventory, and pricing
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={handleImport}>
            <Upload className="h-4 w-4 mr-2" />
            Import
          </Button>
          <Button variant="outline" onClick={handleExport}>
            <Download className="h-4 w-4 mr-2" />
            Export
          </Button>
          <Button onClick={handleAddProduct}>
            <Plus className="h-4 w-4 mr-2" />
            Add Product
          </Button>
        </div>
      </div>

      {/* Filters and Search */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4 items-center">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 h-4 w-4" />
                <Input
                  placeholder="Search products by name, SKU, or supplier..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <Select value={categoryFilter} onValueChange={setCategoryFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Categories" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Categories</SelectItem>
                {categories.map(category => (
                  <SelectItem key={category} value={category}>{category}</SelectItem>
                ))}
              </SelectContent>
            </Select>
            <Select value={statusFilter} onValueChange={setStatusFilter}>
              <SelectTrigger className="w-48">
                <SelectValue placeholder="All Statuses" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Statuses</SelectItem>
                {statuses.map(status => (
                  <SelectItem key={status} value={status}>{status}</SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Main Content */}
      <Tabs defaultValue="table" className="space-y-4">
        <TabsList>
          <TabsTrigger value="table">Product Table</TabsTrigger>
          <TabsTrigger value="cards">Card View</TabsTrigger>
          <TabsTrigger value="analytics">Analytics</TabsTrigger>
        </TabsList>

        <TabsContent value="table" className="space-y-4">
          <ProductTable
            products={filteredProducts as any}
            onEdit={handleEditProduct as any}
            onDelete={handleDeleteProduct}
            onView={handleViewProduct}
            onCreate={handleAddProduct}
            isLoading={isLoading}
          />
        </TabsContent>

        <TabsContent value="cards" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {filteredProducts.map(product => (
              <Card key={product.id} className="hover:shadow-lg transition-shadow">
                <CardHeader className="pb-3">
                  <div className="flex justify-between items-start">
                    <div className="space-y-1">
                      <CardTitle className="text-lg">{product.name}</CardTitle>
                      <p className="text-sm text-muted-foreground">{product.sku}</p>
                    </div>
                    <Badge className={getStatusColor(product.isActive)}>
                      {product.isActive ? 'Active' : 'Inactive'}
                    </Badge>
                  </div>
                </CardHeader>
                <CardContent className="space-y-3">
                  <div className="flex justify-between text-sm">
                    <span>Category:</span>
                    <span className="font-medium">{product.categoryName || '-'}</span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span>Price:</span>
                    <span className="font-medium">{product.sellingPrice !== undefined ? `$${product.sellingPrice.toFixed(2)}` : '-'}</span>
                    <Button
                      variant="outline"
                      size="sm"
                      className="flex-1"
                      onClick={() => handleDeleteProduct(product.id)}
                    >
                      Delete
                    </Button>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>

        <TabsContent value="analytics" className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <Card>
              <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                <CardTitle className="text-sm font-medium">Total Products</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="text-2xl font-bold">{products.length}</div>
                <p className="text-xs text-muted-foreground">
                  {products.filter(p => p.isActive).length} active
                </p>
              </CardContent>
            </Card>
          </div>
        </TabsContent>
      </Tabs>

      {/* Product Form Dialog */}
      <Dialog open={isFormOpen} onOpenChange={setIsFormOpen}>
        <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>
              {editingProduct ? 'Edit Product' : 'Add New Product'}
            </DialogTitle>
          </DialogHeader>
          <ProductForm
            product={editingProduct}
            onSubmit={handleFormSubmit}
            onCancel={() => setIsFormOpen(false)}
          />
        </DialogContent>
      </Dialog>
    </div>
  )
}

export default ProductManagement
