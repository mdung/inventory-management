import React from 'react'
import PurchaseOrderManagement from '@/components/purchasing/PurchaseOrderManagement'

interface PurchasingPageProps {
  isNew?: boolean
}

const PurchasingPage: React.FC<PurchasingPageProps> = ({ isNew = false }) => {
  return <PurchaseOrderManagement isNew={isNew} />
}

export default PurchasingPage
