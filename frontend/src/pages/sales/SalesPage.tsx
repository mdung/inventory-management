import React from 'react'
import SalesOrderManagement from '@/components/sales/SalesOrderManagement'

interface SalesPageProps {
  isNew?: boolean
}

const SalesPage: React.FC<SalesPageProps> = ({ isNew = false }) => {
  return <SalesOrderManagement isNew={isNew} />
}

export default SalesPage
