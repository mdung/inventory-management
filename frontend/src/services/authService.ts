import api from './api'

export interface LoginRequest {
  tenantId: string
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  userId: string
  username: string
  fullName: string
  tenantId: string
}

export interface RefreshTokenRequest {
  refreshToken: string
}

export interface RefreshTokenResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
}

class AuthService {
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    const response = await api.post('/v1/auth/login', credentials)
    return response.data.data
  }

  async refreshToken(refreshToken: string): Promise<RefreshTokenResponse> {
    const response = await api.post('/v1/auth/refresh', { refreshToken })
    return response.data.data
  }

  async logout(): Promise<void> {
    try {
      await api.post('/v1/auth/logout')
    } catch (error) {
      // Even if logout fails, clear local storage
      console.warn('Logout API call failed, but clearing local storage')
    }
  }

  // Store tokens in localStorage
  setTokens(accessToken: string, refreshToken: string, tenantId: string): void {
    localStorage.setItem('accessToken', accessToken)
    localStorage.setItem('refreshToken', refreshToken)
    localStorage.setItem('tenantId', tenantId)
  }

  // Get tokens from localStorage
  getTokens(): { accessToken: string | null; refreshToken: string | null; tenantId: string | null } {
    return {
      accessToken: localStorage.getItem('accessToken'),
      refreshToken: localStorage.getItem('refreshToken'),
      tenantId: localStorage.getItem('tenantId'),
    }
  }

  // Clear tokens from localStorage
  clearTokens(): void {
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('tenantId')
  }

  // Check if user is authenticated
  isAuthenticated(): boolean {
    const token = localStorage.getItem('accessToken')
    return !!token
  }

  // Get current tenant ID
  getCurrentTenantId(): string | null {
    return localStorage.getItem('tenantId')
  }
}

export default new AuthService()
