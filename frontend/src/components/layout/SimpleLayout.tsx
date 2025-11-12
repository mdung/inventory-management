import React from 'react'
import { Outlet } from 'react-router-dom'

const SimpleLayout: React.FC = () => {
  return (
    <div className="min-h-screen bg-gray-50">
      {/* Simple Header */}
      <header className="bg-white shadow-sm border-b">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <div className="flex items-center">
              <h1 className="text-xl font-semibold text-gray-900">Inventory Management System</h1>
            </div>
            <div className="flex items-center space-x-4">
              <span className="text-sm text-gray-500">Welcome, Admin</span>
              <button className="text-sm text-blue-600 hover:text-blue-800">Logout</button>
            </div>
          </div>
        </div>
      </header>

      {/* Simple Sidebar */}
      <div className="flex">
        <nav className="w-64 bg-white shadow-sm min-h-screen">
          <div className="p-4">
            <ul className="space-y-2">
              <li>
                <a href="/dashboard" className="block px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg">
                  Dashboard
                </a>
              </li>
              <li>
                <a href="/products" className="block px-4 py-2 text-blue-600 bg-blue-50 hover:bg-blue-100 rounded-lg font-medium">
                  Products
                </a>
              </li>
              <li>
                <a href="/warehouses" className="block px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg">
                  Warehouses
                </a>
              </li>
              <li>
                <a href="/inventory" className="block px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg">
                  Inventory
                </a>
              </li>
              <li>
                <a href="/purchasing" className="block px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg">
                  Purchasing
                </a>
              </li>
              <li>
                <a href="/sales" className="block px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg">
                  Sales
                </a>
              </li>
              <li>
                <a href="/reports" className="block px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg">
                  Reports
                </a>
              </li>
            </ul>
          </div>
        </nav>

        {/* Main Content */}
        <main className="flex-1">
          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default SimpleLayout























