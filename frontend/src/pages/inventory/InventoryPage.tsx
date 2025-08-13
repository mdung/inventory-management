import React from 'react'
import { BarChart3 } from 'lucide-react'

const InventoryPage: React.FC = () => {
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Inventory</h1>
        <p className="text-gray-600 dark:text-gray-400">Monitor and manage your stock levels</p>
      </div>
      
      <div className="bg-white dark:bg-gray-800 rounded-lg shadow p-6 border border-gray-200 dark:border-gray-700">
        <div className="text-center text-gray-500 dark:text-gray-400">
          <BarChart3 className="h-12 w-12 mx-auto mb-4" />
          <p>Inventory management interface will be implemented here</p>
        </div>
      </div>
    </div>
  )
}

export default InventoryPage
