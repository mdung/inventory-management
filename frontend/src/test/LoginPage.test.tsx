import { describe, it, expect, vi } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { BrowserRouter } from 'react-router-dom'
import { Provider } from 'react-redux'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { store } from '../store/store'
import LoginPage from '../pages/auth/LoginPage'

// Mock the useAuth hook
vi.mock('../hooks/useAuth', () => ({
  useAuth: () => ({
    login: vi.fn(),
    loading: false,
    error: null,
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

describe('LoginPage', () => {
  it('renders login form', () => {
    render(<LoginPage />, { wrapper: TestWrapper })
    
    expect(screen.getByText('Sign in to your account')).toBeInTheDocument()
    expect(screen.getByLabelText('Tenant ID')).toBeInTheDocument()
    expect(screen.getByLabelText('Username')).toBeInTheDocument()
    expect(screen.getByLabelText('Password')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Sign in' })).toBeInTheDocument()
  })

  it('displays demo credentials', () => {
    render(<LoginPage />, { wrapper: TestWrapper })
    
    expect(screen.getByText(/Demo: tenant1 \/ admin \/ admin123/)).toBeInTheDocument()
  })

  it('shows password toggle button', () => {
    render(<LoginPage />, { wrapper: TestWrapper })
    
    const passwordInput = screen.getByLabelText('Password')
    const toggleButton = screen.getByRole('button', { name: '' }) // Eye icon button
    
    expect(passwordInput).toHaveAttribute('type', 'password')
    
    fireEvent.click(toggleButton)
    expect(passwordInput).toHaveAttribute('type', 'text')
    
    fireEvent.click(toggleButton)
    expect(passwordInput).toHaveAttribute('type', 'password')
  })

  it('has correct form structure', () => {
    render(<LoginPage />, { wrapper: TestWrapper })
    
    const form = screen.getByRole('form')
    expect(form).toBeInTheDocument()
    
    const inputs = screen.getAllByRole('textbox')
    expect(inputs).toHaveLength(2) // Tenant ID and Username
    
    const passwordInput = screen.getByLabelText('Password')
    expect(passwordInput).toBeInTheDocument()
    
    const submitButton = screen.getByRole('button', { name: 'Sign in' })
    expect(submitButton).toBeInTheDocument()
  })
})
