import React from 'react'
import StockCountingInterface from '@/components/inventory/StockCountingInterface'

interface CountingPageProps {
  isNew?: boolean
}

const CountingPage: React.FC<CountingPageProps> = ({ isNew = false }) => {
  return <StockCountingInterface isNew={isNew} />
}

export default CountingPage
