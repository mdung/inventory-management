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
    const token = localStorage.getItem('accessToken')
    const tenantId = localStorage.getItem('tenantId')
    
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    if (tenantId) {
      config.headers['X-Tenant-ID'] = tenantId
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
