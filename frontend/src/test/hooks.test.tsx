import { describe, it, expect, vi } from 'vitest'
import { renderHook } from '@testing-library/react'
import { Provider } from 'react-redux'
import { BrowserRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { store } from '../store/store'
import { useAuth } from '../hooks/useAuth'

// Mock the useAuth hook dependencies
vi.mock('../services/authService', () => ({
  default: {
    login: vi.fn(),
    logout: vi.fn(),
    refreshToken: vi.fn(),
    setTokens: vi.fn(),
    clearTokens: vi.fn(),
    getTokens: vi.fn(),
    isAuthenticated: vi.fn(),
  },
}))

// Mock react-router-dom
const mockNavigate = vi.fn()
vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom')
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  }
})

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

describe('Hooks', () => {
  describe('useAuth', () => {
    it('should return initial auth state', () => {
      const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

      expect(result.current.user).toBe(null)
      expect(result.current.token).toBe(null)
      expect(result.current.loading).toBe(false)
      expect(result.current.error).toBe(null)
      expect(result.current.isAuthenticated).toBe(false)
    })

    it('should have all required methods', () => {
      const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

      expect(typeof result.current.login).toBe('function')
      expect(typeof result.current.logout).toBe('function')
      expect(typeof result.current.refreshToken).toBe('function')
      expect(typeof result.current.hasRole).toBe('function')
      expect(typeof result.current.hasPermission).toBe('function')
    })
  })
})
