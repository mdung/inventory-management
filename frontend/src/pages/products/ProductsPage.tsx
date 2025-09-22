import React, { useEffect } from 'react'
import ProductManagement from '@/components/products/ProductManagement'
import { useNavigate } from 'react-router-dom'

interface ProductsPageProps {
  isNew?: boolean
}

const ProductsPage: React.FC<ProductsPageProps> = ({ isNew = false }) => {
  const navigate = useNavigate()
  
  return <ProductManagement isNew={isNew} />
}

export default ProductsPage
