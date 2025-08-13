import { describe, it, expect, vi, beforeEach } from 'vitest'
import authService from '../services/authService'
import { LoginRequest, LoginResponse, RefreshTokenResponse } from '../services/authService'

// Mock localStorage
const localStorageMock = {
  getItem: vi.fn(),
  setItem: vi.fn(),
  removeItem: vi.fn(),
  clear: vi.fn(),
}
Object.defineProperty(window, 'localStorage', {
  value: localStorageMock,
})

// Mock fetch
global.fetch = vi.fn()

describe('AuthService', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    localStorageMock.getItem.mockReturnValue(null)
  })

  describe('login', () => {
    it('should make login request and return response', async () => {
      const mockResponse: LoginResponse = {
        accessToken: 'mock-access-token',
        refreshToken: 'mock-refresh-token',
        tokenType: 'Bearer',
        expiresIn: 3600,
        userId: 'user-123',
        username: 'testuser',
        fullName: 'Test User',
        tenantId: 'tenant-123',
      }

      const mockFetchResponse = {
        ok: true,
        json: async () => ({ success: true, data: mockResponse }),
      }

      ;(fetch as any).mockResolvedValue(mockFetchResponse)

      const credentials: LoginRequest = {
        tenantId: 'tenant-123',
        username: 'testuser',
        password: 'password123',
      }

      const result = await authService.login(credentials)

      expect(fetch).toHaveBeenCalledWith('/api/v1/auth/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(credentials),
      })

      expect(result).toEqual(mockResponse)
    })

    it('should throw error on failed request', async () => {
      const mockFetchResponse = {
        ok: false,
        status: 401,
        statusText: 'Unauthorized',
      }

      ;(fetch as any).mockResolvedValue(mockFetchResponse)

      const credentials: LoginRequest = {
        tenantId: 'tenant-123',
        username: 'testuser',
        password: 'wrongpassword',
      }

      await expect(authService.login(credentials)).rejects.toThrow('Login failed')
    })
  })

  describe('refreshToken', () => {
    it('should make refresh token request and return response', async () => {
      const mockResponse: RefreshTokenResponse = {
        accessToken: 'new-access-token',
        tokenType: 'Bearer',
        expiresIn: 3600,
      }

      const mockFetchResponse = {
        ok: true,
        json: async () => ({ success: true, data: mockResponse }),
      }

      ;(fetch as any).mockResolvedValue(mockFetchResponse)

      const result = await authService.refreshToken('old-refresh-token')

      expect(fetch).toHaveBeenCalledWith('/api/v1/auth/refresh', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ refreshToken: 'old-refresh-token' }),
      })

      expect(result).toEqual(mockResponse)
    })
  })

  describe('logout', () => {
    it('should make logout request', async () => {
      const mockFetchResponse = {
        ok: true,
        json: async () => ({ success: true }),
      }

      ;(fetch as any).mockResolvedValue(mockFetchResponse)

      await authService.logout()

      expect(fetch).toHaveBeenCalledWith('/api/v1/auth/logout', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
      })
    })

    it('should not throw error on failed logout', async () => {
      const mockFetchResponse = {
        ok: false,
        status: 500,
      }

      ;(fetch as any).mockResolvedValue(mockFetchResponse)

      // Should not throw error
      await expect(authService.logout()).resolves.toBeUndefined()
    })
  })

  describe('token management', () => {
    it('should set tokens in localStorage', () => {
      authService.setTokens('access-token', 'refresh-token', 'tenant-123')

      expect(localStorageMock.setItem).toHaveBeenCalledWith('accessToken', 'access-token')
      expect(localStorageMock.setItem).toHaveBeenCalledWith('refreshToken', 'refresh-token')
      expect(localStorageMock.setItem).toHaveBeenCalledWith('tenantId', 'tenant-123')
    })

    it('should get tokens from localStorage', () => {
      localStorageMock.getItem
        .mockReturnValueOnce('access-token')
        .mockReturnValueOnce('refresh-token')
        .mockReturnValueOnce('tenant-123')

      const tokens = authService.getTokens()

      expect(tokens).toEqual({
        accessToken: 'access-token',
        refreshToken: 'refresh-token',
        tenantId: 'tenant-123',
      })
    })

    it('should clear tokens from localStorage', () => {
      authService.clearTokens()

      expect(localStorageMock.removeItem).toHaveBeenCalledWith('accessToken')
      expect(localStorageMock.removeItem).toHaveBeenCalledWith('refreshToken')
      expect(localStorageMock.removeItem).toHaveBeenCalledWith('tenantId')
    })
  })

  describe('authentication status', () => {
    it('should return true when token exists', () => {
      localStorageMock.getItem.mockReturnValue('access-token')

      expect(authService.isAuthenticated()).toBe(true)
    })

    it('should return false when no token', () => {
      localStorageMock.getItem.mockReturnValue(null)

      expect(authService.isAuthenticated()).toBe(false)
    })

    it('should get current tenant ID', () => {
      localStorageMock.getItem.mockReturnValue('tenant-123')

      expect(authService.getCurrentTenantId()).toBe('tenant-123')
    })
  })
})
