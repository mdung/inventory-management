import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import LoginPage from '../pages/auth/LoginPage'
import DashboardPage from '../pages/dashboard/DashboardPage'
import ProductsPage from '../pages/products/ProductsPage'
import WarehousesPage from '../pages/warehouses/WarehousesPage'
import InventoryPage from '../pages/inventory/InventoryPage'
import PurchasingPage from '../pages/purchasing/PurchasingPage'
import SalesPage from '../pages/sales/SalesPage'
import CountingPage from '../pages/counting/CountingPage'
import ReportsPage from '../pages/reports/ReportsPage'
import AdminPage from '../pages/admin/AdminPage'
import NotFoundPage from '../pages/NotFoundPage'

describe('Page Components', () => {
  describe('LoginPage', () => {
    it('renders login form', () => {
      render(<LoginPage />)
      
      expect(screen.getByText('Sign in to your account')).toBeInTheDocument()
      expect(screen.getByText('Inventory & Stock Management System')).toBeInTheDocument()
      expect(screen.getByLabelText('Tenant ID')).toBeInTheDocument()
      expect(screen.getByLabelText('Username')).toBeInTheDocument()
      expect(screen.getByLabelText('Password')).toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Sign in' })).toBeInTheDocument()
    })

    it('shows demo credentials', () => {
      render(<LoginPage />)
      
      expect(screen.getByText(/Demo: tenant1 \/ admin \/ admin123/)).toBeInTheDocument()
    })

    it('has password visibility toggle', () => {
      render(<LoginPage />)
      
      const passwordInput = screen.getByLabelText('Password')
      expect(passwordInput).toHaveAttribute('type', 'password')
    })
  })

  describe('DashboardPage', () => {
    it('renders dashboard content', () => {
      render(<DashboardPage />)
      
      expect(screen.getByText('Dashboard')).toBeInTheDocument()
      expect(screen.getByText('Welcome to your inventory management dashboard')).toBeInTheDocument()
    })

    it('renders all stat cards', () => {
      render(<DashboardPage />)
      
      expect(screen.getByText('Total Products')).toBeInTheDocument()
      expect(screen.getByText('Active Warehouses')).toBeInTheDocument()
      expect(screen.getByText('Stock Value')).toBeInTheDocument()
      expect(screen.getByText('Low Stock Items')).toBeInTheDocument()
      expect(screen.getByText('Active Users')).toBeInTheDocument()
      expect(screen.getByText('Pending Orders')).toBeInTheDocument()
    })

    it('renders chart placeholder', () => {
      render(<DashboardPage />)
      
      expect(screen.getByText('Inventory Trends')).toBeInTheDocument()
      expect(screen.getByText('Chart will be displayed here')).toBeInTheDocument()
    })

    it('renders recent activity', () => {
      render(<DashboardPage />)
      
      expect(screen.getByText('Recent Activity')).toBeInTheDocument()
      expect(screen.getByText('Product received')).toBeInTheDocument()
      expect(screen.getByText('Order shipped')).toBeInTheDocument()
    })

    it('renders quick actions', () => {
      render(<DashboardPage />)
      
      expect(screen.getByText('Quick Actions')).toBeInTheDocument()
      expect(screen.getByText('Add Product')).toBeInTheDocument()
      expect(screen.getByText('Create PO')).toBeInTheDocument()
      expect(screen.getByText('New Order')).toBeInTheDocument()
      expect(screen.getByText('Stock Count')).toBeInTheDocument()
    })
  })

  describe('Placeholder Pages', () => {
    it('renders ProductsPage placeholder', () => {
      render(<ProductsPage />)
      
      expect(screen.getByText('Products')).toBeInTheDocument()
      expect(screen.getByText('Manage your product catalog')).toBeInTheDocument()
      expect(screen.getByText('Products management interface will be implemented here')).toBeInTheDocument()
    })

    it('renders WarehousesPage placeholder', () => {
      render(<WarehousesPage />)
      
      expect(screen.getByText('Warehouses')).toBeInTheDocument()
      expect(screen.getByText('Manage your warehouse locations')).toBeInTheDocument()
      expect(screen.getByText('Warehouse management interface will be implemented here')).toBeInTheDocument()
    })

    it('renders InventoryPage placeholder', () => {
      render(<InventoryPage />)
      
      expect(screen.getByText('Inventory')).toBeInTheDocument()
      expect(screen.getByText('Monitor and manage your stock levels')).toBeInTheDocument()
      expect(screen.getByText('Inventory management interface will be implemented here')).toBeInTheDocument()
    })

    it('renders PurchasingPage placeholder', () => {
      render(<PurchasingPage />)
      
      expect(screen.getByText('Purchasing')).toBeInTheDocument()
      expect(screen.getByText('Manage purchase orders and supplier relationships')).toBeInTheDocument()
      expect(screen.getByText('Purchasing management interface will be implemented here')).toBeInTheDocument()
    })

    it('renders SalesPage placeholder', () => {
      render(<SalesPage />)
      
      expect(screen.getByText('Sales')).toBeInTheDocument()
      expect(screen.getByText('Manage sales orders and customer fulfillment')).toBeInTheDocument()
      expect(screen.getByText('Sales management interface will be implemented here')).toBeInTheDocument()
    })

    it('renders CountingPage placeholder', () => {
      render(<CountingPage />)
      
      expect(screen.getByText('Stock Counting')).toBeInTheDocument()
      expect(screen.getByText('Manage cycle counts and stocktakes')).toBeInTheDocument()
      expect(screen.getByText('Stock counting interface will be implemented here')).toBeInTheDocument()
    })

    it('renders ReportsPage placeholder', () => {
      render(<ReportsPage />)
      
      expect(screen.getByText('Reports & Analytics')).toBeInTheDocument()
      expect(screen.getByText('Generate insights and analyze your inventory data')).toBeInTheDocument()
      expect(screen.getByText('Reports and analytics interface will be implemented here')).toBeInTheDocument()
    })

    it('renders AdminPage placeholder', () => {
      render(<AdminPage />)
      
      expect(screen.getByText('Administration')).toBeInTheDocument()
      expect(screen.getByText('Manage system settings and user access')).toBeInTheDocument()
      expect(screen.getByText('Administration interface will be implemented here')).toBeInTheDocument()
    })
  })

  describe('NotFoundPage', () => {
    it('renders 404 content', () => {
      render(<NotFoundPage />)
      
      expect(screen.getByText('404')).toBeInTheDocument()
      expect(screen.getByText('Page Not Found')).toBeInTheDocument()
      expect(screen.getByText("The page you're looking for doesn't exist or has been moved.")).toBeInTheDocument()
    })

    it('renders navigation buttons', () => {
      render(<NotFoundPage />)
      
      expect(screen.getByRole('link', { name: 'Go to Dashboard' })).toBeInTheDocument()
      expect(screen.getByRole('button', { name: 'Go Back' })).toBeInTheDocument()
    })
  })
})
