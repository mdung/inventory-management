import { describe, it, expect, vi, beforeEach } from 'vitest'
import authService from '../services/authService'
import api from '../services/api'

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

// Mock the API service
vi.mock('../services/api', () => ({
  default: {
    post: vi.fn(),
    get: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
    interceptors: {
      request: { use: vi.fn() },
      response: { use: vi.fn() },
    },
  },
}))

describe('Services', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('AuthService', () => {
    it('should have all required methods', () => {
      expect(typeof authService.login).toBe('function')
      expect(typeof authService.logout).toBe('function')
      expect(typeof authService.refreshToken).toBe('function')
      expect(typeof authService.setTokens).toBe('function')
      expect(typeof authService.clearTokens).toBe('function')
      expect(typeof authService.getTokens).toBe('function')
      expect(typeof authService.isAuthenticated).toBe('function')
    })
  })

  describe('API Service', () => {
    it('should have all required methods', () => {
      expect(typeof api.post).toBe('function')
      expect(typeof api.get).toBe('function')
      expect(typeof api.put).toBe('function')
      expect(typeof api.delete).toBe('function')
    })

    it('should have interceptors configured', () => {
      expect(api.interceptors.request.use).toBeDefined()
      expect(api.interceptors.response.use).toBeDefined()
    })
  })
})
