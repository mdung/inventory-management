import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { BrowserRouter } from 'react-router-dom'
import { Provider } from 'react-redux'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { store } from '../store/store'
import Layout from '../components/layout/Layout'
import Sidebar from '../components/layout/Sidebar'
import Header from '../components/layout/Header'

// Mock the useAuth hook
vi.mock('../hooks/useAuth', () => ({
  useAuth: () => ({
    user: {
      id: '1',
      username: 'testuser',
      firstName: 'Test',
      lastName: 'User',
    },
    logout: vi.fn(),
  }),
}))

// Create a new QueryClient for testing
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: false,
    },
  },
})

// Wrapper component for testing
const TestWrapper = ({ children }: { children: React.ReactNode }) => (
  <Provider store={store}>
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        {children}
      </BrowserRouter>
    </QueryClientProvider>
  </Provider>
)

describe('Layout Components', () => {
  describe('Layout', () => {
    it('renders without crashing', () => {
      render(<Layout />, { wrapper: TestWrapper })
      expect(document.body).toBeInTheDocument()
    })

    it('renders sidebar and header', () => {
      render(<Layout />, { wrapper: TestWrapper })
      
      // Check if sidebar and header are rendered
      expect(document.querySelector('[class*="fixed left-0"]')).toBeInTheDocument() // Sidebar
      expect(document.querySelector('[class*="border-b border-gray-200"]')).toBeInTheDocument() // Header
    })
  })

  describe('Sidebar', () => {
    it('renders navigation menu', () => {
      render(<Sidebar />, { wrapper: TestWrapper })
      
      expect(screen.getByText('Inventory')).toBeInTheDocument()
      expect(screen.getByText('Dashboard')).toBeInTheDocument()
      expect(screen.getByText('Products')).toBeInTheDocument()
      expect(screen.getByText('Warehouses')).toBeInTheDocument()
      expect(screen.getByText('Inventory')).toBeInTheDocument()
      expect(screen.getByText('Purchasing')).toBeInTheDocument()
      expect(screen.getByText('Sales')).toBeInTheDocument()
      expect(screen.getByText('Counting')).toBeInTheDocument()
      expect(screen.getByText('Reports')).toBeInTheDocument()
      expect(screen.getByText('Admin')).toBeInTheDocument()
    })

    it('renders user info when expanded', () => {
      render(<Sidebar />, { wrapper: TestWrapper })
      
      expect(screen.getByText('User Name')).toBeInTheDocument()
      expect(screen.getByText('user@example.com')).toBeInTheDocument()
    })

    it('has toggle button for collapse/expand', () => {
      render(<Sidebar />, { wrapper: TestWrapper })
      
      const toggleButton = screen.getByRole('button')
      expect(toggleButton).toBeInTheDocument()
    })
  })

  describe('Header', () => {
    it('renders search input', () => {
      render(<Header />, { wrapper: TestWrapper })
      
      expect(screen.getByPlaceholderText('Search...')).toBeInTheDocument()
    })

    it('renders theme toggle buttons', () => {
      render(<Header />, { wrapper: TestWrapper })
      
      // Theme toggle should have sun, moon, and monitor icons
      expect(document.querySelector('[class*="text-blue-600"]')).toBeInTheDocument()
    })

    it('renders notifications button', () => {
      render(<Header />, { wrapper: TestWrapper })
      
      // Bell icon should be present
      expect(document.querySelector('[class*="Bell"]')).toBeInTheDocument()
    })

    it('renders user menu', () => {
      render(<Header />, { wrapper: TestWrapper })
      
      expect(screen.getByText('Test User')).toBeInTheDocument()
      expect(screen.getByText('testuser')).toBeInTheDocument()
    })

    it('renders user avatar with initials', () => {
      render(<Header />, { wrapper: TestWrapper })
      
      expect(screen.getByText('T')).toBeInTheDocument() // Initial from "Test User"
    })
  })
})
