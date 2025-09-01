import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { Provider } from 'react-redux'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ReactQueryDevtools } from '@tanstack/react-query-devtools'
import { Toaster } from 'react-hot-toast'

import App from './App.tsx'
import { store } from './store/store.ts'
import './index.css'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 5 * 60 * 1000, // 5 minutes
      cacheTime: 10 * 60 * 1000, // 10 minutes
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
})

// Service Worker Registration
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('/sw.js')
      .then((registration) => {
        console.log('SW registered: ', registration)
        
        // Check for updates
        registration.addEventListener('updatefound', () => {
          const newWorker = registration.installing
          if (newWorker) {
            newWorker.addEventListener('statechange', () => {
              if (newWorker.state === 'installed' && navigator.serviceWorker.controller) {
                // New version available
                if (confirm('A new version is available. Reload to update?')) {
                  window.location.reload()
                }
              }
            })
          }
        })
      })
      .catch((registrationError) => {
        console.log('SW registration failed: ', registrationError)
      })
  })
}

// Real-time Service Initialization
import realtimeService from './services/realtimeService.ts'

// Initialize real-time service when user is authenticated
const initializeRealtimeService = () => {
  const token = localStorage.getItem('accessToken')
  const tenantId = localStorage.getItem('tenantId')
  const userId = localStorage.getItem('userId') // You might need to add this to your auth system
  
  if (token && tenantId && userId) {
    realtimeService.connect({
      url: import.meta.env.VITE_REALTIME_URL || 'ws://localhost:8080',
      tenantId,
      userId,
      autoReconnect: true,
      reconnectDelay: 1000
    }).catch(error => {
      console.warn('Failed to connect to real-time service:', error)
    })
  }
}

// Initialize real-time service on mount
initializeRealtimeService()

// Listen for auth changes to reconnect real-time service
window.addEventListener('storage', (e) => {
  if (e.key === 'accessToken' || e.key === 'tenantId') {
    if (e.newValue) {
      // Token was added/updated, try to connect
      setTimeout(initializeRealtimeService, 100)
    } else {
      // Token was removed, disconnect
      realtimeService.disconnect()
    }
  }
})

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <Provider store={store}>
      <QueryClientProvider client={queryClient}>
        <BrowserRouter>
          <App />
          <Toaster 
            position="top-right"
            toastOptions={{
              duration: 4000,
              style: {
                background: '#363636',
                color: '#fff',
              },
            }}
          />
        </BrowserRouter>
        <ReactQueryDevtools initialIsOpen={false} />
      </QueryClientProvider>
    </Provider>
  </React.StrictMode>,
)
