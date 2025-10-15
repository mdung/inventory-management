import axios from 'axios'

// Resolve API base URL with sensible fallbacks
// Preference:
// 1) VITE_API_BASE_URL (full base like http://host:port/api)
// 2) VITE_API_URL + '/api' (if only root URL is provided)
// 3) '/api' (vite proxy or same-origin backend)
const viteEnv: any = (import.meta as any)?.env || {}
const envApiBase = viteEnv?.VITE_API_BASE_URL as string | undefined
const envApiRoot = viteEnv?.VITE_API_URL as string | undefined

const normalizedRoot = envApiRoot ? envApiRoot.replace(/\/$/, '') : undefined
let resolvedBaseUrl = (envApiBase && envApiBase.replace(/\/$/, ''))
  || (normalizedRoot ? `${normalizedRoot}/api` : undefined)
  || '/api'

// If no explicit env is set and we're running the Vite dev server on port 3000,
// default to the backend at http://localhost:8080/api to avoid proxy misconfiguration.
try {
  if ((!envApiBase && !envApiRoot) && typeof window !== 'undefined') {
    const loc = window.location
    if (loc.hostname === 'localhost' && (loc.port === '3000' || loc.port === '5173')) {
      resolvedBaseUrl = 'http://localhost:8080/api'
    }
  }
} catch {}

// Create axios instance with base configuration
const api = axios.create({
  baseURL: resolvedBaseUrl,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add auth token and tenant ID
api.interceptors.request.use(
  (config) => {
    // Prefer values from localStorage set by the real auth flow
    let token = localStorage.getItem('accessToken')
    let tenantId = localStorage.getItem('tenantId')

    // Dev fallbacks: allow configuring via Vite env when running locally
    // This helps when testing forms without going through login first
    try {
      const viteEnv: any = (import.meta as any)?.env || {}
      if (!token && viteEnv?.VITE_ACCESS_TOKEN) {
        token = viteEnv.VITE_ACCESS_TOKEN as string
      }
      if (!tenantId && viteEnv?.VITE_TENANT_ID) {
        tenantId = viteEnv.VITE_TENANT_ID as string
      }
    } catch {}
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    if (tenantId) {
      (config.headers as any)['X-Tenant-Id'] = tenantId
    }
    
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor to handle common errors
api.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid, redirect to login
      localStorage.removeItem('accessToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('tenantId')
      window.location.href = '/login'
    }
    
    return Promise.reject(error)
  }
)

export { api }
