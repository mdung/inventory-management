import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import DashboardPage from '../pages/dashboard/DashboardPage'

describe('DashboardPage', () => {
  it('renders dashboard title and description', () => {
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

  it('renders recent activity section', () => {
    render(<DashboardPage />)
    
    expect(screen.getByText('Recent Activity')).toBeInTheDocument()
    expect(screen.getByText('Product received')).toBeInTheDocument()
    expect(screen.getByText('Order shipped')).toBeInTheDocument()
    expect(screen.getByText('Stock adjustment')).toBeInTheDocument()
  })

  it('renders quick actions section', () => {
    render(<DashboardPage />)
    
    expect(screen.getByText('Quick Actions')).toBeInTheDocument()
    expect(screen.getByText('Add Product')).toBeInTheDocument()
    expect(screen.getByText('Create PO')).toBeInTheDocument()
    expect(screen.getByText('New Order')).toBeInTheDocument()
    expect(screen.getByText('Stock Count')).toBeInTheDocument()
  })

  it('displays correct stat values', () => {
    render(<DashboardPage />)
    
    expect(screen.getByText('1,234')).toBeInTheDocument() // Total Products
    expect(screen.getByText('8')).toBeInTheDocument() // Active Warehouses
    expect(screen.getByText('$45,678')).toBeInTheDocument() // Stock Value
    expect(screen.getByText('23')).toBeInTheDocument() // Low Stock Items
  })

  it('shows activity timestamps', () => {
    render(<DashboardPage />)
    
    expect(screen.getByText('2 minutes ago')).toBeInTheDocument()
    expect(screen.getByText('15 minutes ago')).toBeInTheDocument()
    expect(screen.getByText('1 hour ago')).toBeInTheDocument()
  })
})
