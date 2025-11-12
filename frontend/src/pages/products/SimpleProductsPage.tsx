import React, { useState, useEffect } from 'react'

interface Product {
  id: string
  name: string
  sku: string
  category: string
  status: 'ACTIVE' | 'INACTIVE' | 'DISCONTINUED'
  price: number
  cost: number
  stockLevel: number
  reorderPoint: number
  supplier: string
  lastUpdated: string
}

const SimpleProductsPage: React.FC = () => {
  const [products, setProducts] = useState<Product[]>([])
  const [searchTerm, setSearchTerm] = useState('')
  const [isLoading, setIsLoading] = useState(true)

  // Mock data
  useEffect(() => {
    const mockProducts: Product[] = [
      {
        id: '1',
        name: 'Laptop Dell XPS 13',
        sku: 'LAP-DELL-XPS13-001',
        category: 'Electronics',
        status: 'ACTIVE',
        price: 1299.99,
        cost: 899.99,
        stockLevel: 25,
        reorderPoint: 10,
        supplier: 'Dell Inc.',
        lastUpdated: '2024-01-15'
      },
      {
        id: '2',
        name: 'Wireless Mouse Logitech MX Master',
        sku: 'ACC-LOG-MXMASTER-001',
        category: 'Accessories',
        status: 'ACTIVE',
        price: 79.99,
        cost: 45.99,
        stockLevel: 150,
        reorderPoint: 30,
        supplier: 'Logitech',
        lastUpdated: '2024-01-14'
      },
      {
        id: '3',
        name: 'USB-C Cable 3.1',
        sku: 'CAB-USB-C-31-001',
        category: 'Cables',
        status: 'ACTIVE',
        price: 19.99,
        cost: 8.99,
        stockLevel: 8,
        reorderPoint: 20,
        supplier: 'CableCo',
        lastUpdated: '2024-01-13'
      }
    ]
    
    setTimeout(() => {
      setProducts(mockProducts)
      setIsLoading(false)
    }, 1000)
  }, [])

  const filteredProducts = products.filter(product =>
    product.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    product.sku.toLowerCase().includes(searchTerm.toLowerCase()) ||
    product.supplier.toLowerCase().includes(searchTerm.toLowerCase())
  )

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACTIVE':
        return 'bg-green-100 text-green-800'
      case 'INACTIVE':
        return 'bg-gray-100 text-gray-800'
      case 'DISCONTINUED':
        return 'bg-red-100 text-red-800'
      default:
        return 'bg-gray-100 text-gray-800'
    }
  }

  const getStockStatus = (stockLevel: number, reorderPoint: number) => {
    if (stockLevel === 0) return { status: 'Out of Stock', color: 'text-red-600' }
    if (stockLevel <= reorderPoint) return { status: 'Low Stock', color: 'text-orange-600' }
    return { status: 'In Stock', color: 'text-green-600' }
  }

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gray-50 p-8">
        <div className="max-w-7xl mx-auto">
          <div className="animate-pulse">
            <div className="h-8 bg-gray-200 rounded w-1/4 mb-4"></div>
            <div className="h-4 bg-gray-200 rounded w-1/2 mb-8"></div>
            <div className="space-y-4">
              {[...Array(5)].map((_, i) => (
                <div key={i} className="h-16 bg-gray-200 rounded"></div>
              ))}
            </div>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Product Management</h1>
          <p className="text-gray-600">Manage your product catalog, inventory, and pricing</p>
        </div>

        {/* Search */}
        <div className="mb-6">
          <div className="relative">
            <input
              type="text"
              placeholder="Search products by name, SKU, or supplier..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>
        </div>

        {/* Products Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredProducts.map(product => (
            <div key={product.id} className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow">
              <div className="flex justify-between items-start mb-4">
                <div>
                  <h3 className="text-lg font-semibold text-gray-900">{product.name}</h3>
                  <p className="text-sm text-gray-500">{product.sku}</p>
                </div>
                <span className={`px-2 py-1 rounded-full text-xs font-medium ${getStatusColor(product.status)}`}>
                  {product.status}
                </span>
              </div>
              
              <div className="space-y-2 mb-4">
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Category:</span>
                  <span className="font-medium">{product.category}</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Price:</span>
                  <span className="font-medium">${product.price.toFixed(2)}</span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Stock:</span>
                  <span className={`font-medium ${getStockStatus(product.stockLevel, product.reorderPoint).color}`}>
                    {product.stockLevel} ({getStockStatus(product.stockLevel, product.reorderPoint).status})
                  </span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Supplier:</span>
                  <span className="font-medium">{product.supplier}</span>
                </div>
              </div>
              
              <div className="flex gap-2">
                <button className="flex-1 px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-lg hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500">
                  Edit
                </button>
                <button className="flex-1 px-4 py-2 bg-red-600 text-white text-sm font-medium rounded-lg hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-red-500">
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>

        {filteredProducts.length === 0 && (
          <div className="text-center py-12">
            <div className="text-gray-500 text-lg">No products found</div>
            <div className="text-gray-400 text-sm">Try adjusting your search terms</div>
          </div>
        )}

        {/* Add Product Button */}
        <div className="mt-8">
          <button className="px-6 py-3 bg-green-600 text-white font-medium rounded-lg hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-green-500">
            + Add New Product
          </button>
        </div>
      </div>
    </div>
  )
}

export default SimpleProductsPage























