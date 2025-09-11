import { api } from './api'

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

export const authApi = {
  login: (credentials: LoginRequest) => 
    api.post<{ success: boolean; data: LoginResponse; message?: string }>(
      '/v1/auth/login',
      credentials,
      { headers: { 'X-Tenant-ID': credentials.tenantId } }
    ),
  
  refreshToken: (request: RefreshTokenRequest) => 
    api.post<{ success: boolean; data: RefreshTokenResponse; message?: string }>('/auth/refresh', request),
  
  logout: () => 
    api.post<{ success: boolean; message?: string }>('/auth/logout'),
  
  health: () => 
    api.get<{ success: boolean; data: string; message?: string }>('/auth/health')
}
