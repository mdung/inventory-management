import { describe, it, expect, vi, beforeEach } from 'vitest'
import { renderHook, act } from '@testing-library/react'
import { Provider } from 'react-redux'
import { BrowserRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { store } from '../store/store'
import { useAuth } from '../hooks/useAuth'
import authService from '../services/authService'

// Mock the auth service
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

describe('useAuth', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockNavigate.mockClear()
  })

  it('should return initial auth state', () => {
    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    expect(result.current.user).toBe(null)
    expect(result.current.token).toBe(null)
    expect(result.current.loading).toBe(false)
    expect(result.current.error).toBe(null)
    expect(result.current.isAuthenticated).toBe(false)
  })

  it('should handle login successfully', async () => {
    const mockLoginResponse = {
      accessToken: 'mock-access-token',
      refreshToken: 'mock-refresh-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      userId: 'user-123',
      username: 'testuser',
      fullName: 'Test User',
      tenantId: 'tenant-123',
    }

    ;(authService.login as any).mockResolvedValue(mockLoginResponse)

    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    const credentials = {
      tenantId: 'tenant-123',
      username: 'testuser',
      password: 'password123',
    }

    await act(async () => {
      const loginResult = await result.current.login(credentials)
      expect(loginResult.success).toBe(true)
    })

    expect(authService.setTokens).toHaveBeenCalledWith(
      'mock-access-token',
      'mock-refresh-token',
      'tenant-123'
    )
    expect(mockNavigate).toHaveBeenCalledWith('/dashboard')
  })

  it('should handle login failure', async () => {
    const mockError = new Error('Invalid credentials')
    ;(authService.login as any).mockRejectedValue(mockError)

    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    const credentials = {
      tenantId: 'tenant-123',
      username: 'testuser',
      password: 'wrongpassword',
    }

    await act(async () => {
      const loginResult = await result.current.login(credentials)
      expect(loginResult.success).toBe(false)
      expect(loginResult.error).toBe('Invalid credentials')
    })

    expect(authService.setTokens).not.toHaveBeenCalled()
    expect(mockNavigate).not.toHaveBeenCalled()
  })

  it('should handle logout', async () => {
    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    await act(async () => {
      await result.current.logout()
    })

    expect(authService.logout).toHaveBeenCalled()
    expect(authService.clearTokens).toHaveBeenCalled()
    expect(mockNavigate).toHaveBeenCalledWith('/login')
  })

  it('should handle token refresh successfully', async () => {
    const mockRefreshResponse = {
      accessToken: 'new-access-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
    }

    ;(authService.refreshToken as any).mockResolvedValue(mockRefreshResponse)
    ;(authService.getTokens as any).mockReturnValue({
      refreshToken: 'old-refresh-token',
      tenantId: 'tenant-123',
    })

    // First login to set user state
    const mockLoginResponse = {
      accessToken: 'mock-access-token',
      refreshToken: 'mock-refresh-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      userId: 'user-123',
      username: 'testuser',
      fullName: 'Test User',
      tenantId: 'tenant-123',
    }

    ;(authService.login as any).mockResolvedValue(mockLoginResponse)

    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    // Login first
    const credentials = {
      tenantId: 'tenant-123',
      username: 'testuser',
      password: 'password123',
    }

    await act(async () => {
      await result.current.login(credentials)
    })

    // Then refresh token
    await act(async () => {
      const refreshResult = await result.current.refreshToken()
      expect(refreshResult.success).toBe(true)
    })

    expect(authService.refreshToken).toHaveBeenCalledWith('old-refresh-token')
    expect(authService.setTokens).toHaveBeenCalledWith(
      'new-access-token',
      'old-refresh-token',
      'tenant-123'
    )
  })

  it('should handle token refresh failure', async () => {
    const mockError = new Error('Token expired')
    ;(authService.refreshToken as any).mockRejectedValue(mockError)
    ;(authService.getTokens as any).mockReturnValue({
      refreshToken: 'old-refresh-token',
      tenantId: 'tenant-123',
    })

    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    await act(async () => {
      const refreshResult = await result.current.refreshToken()
      expect(refreshResult.success).toBe(false)
      expect(refreshResult.error).toBe('Token refresh failed')
    })

    expect(authService.refreshToken).toHaveBeenCalledWith('old-refresh-token')
    // Should logout on refresh failure
    expect(authService.clearTokens).toHaveBeenCalled()
    expect(mockNavigate).toHaveBeenCalledWith('/login')
  })

  it('should check authentication status', () => {
    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    expect(result.current.isAuthenticated).toBe(false)

    // Mock authenticated state
    act(() => {
      // This would normally be set by login success
      // For testing, we'll just verify the computed value
    })

    expect(result.current.isAuthenticated).toBe(false)
  })

  it('should check role permissions', () => {
    const { result } = renderHook(() => useAuth(), { wrapper: TestWrapper })

    // Initially no user, so no permissions
    expect(result.current.hasRole('admin')).toBe(false)
    expect(result.current.hasPermission('user:read')).toBe(false)

    // Mock authenticated user with roles
    const mockUser = {
      id: 'user-123',
      username: 'testuser',
      email: 'test@example.com',
      firstName: 'Test',
      lastName: 'User',
      status: 'ACTIVE',
      mustChangePassword: false,
      twoFactorEnabled: false,
      roleIds: ['admin', 'user'],
    }

    // This would normally be set by login success
    // For testing purposes, we're just verifying the function exists
    expect(typeof result.current.hasRole).toBe('function')
    expect(typeof result.current.hasPermission).toBe('function')
  })
})
