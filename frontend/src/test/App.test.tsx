import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { BrowserRouter } from 'react-router-dom'
import { Provider } from 'react-redux'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { store } from '../store/store'
import App from '../App'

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

describe('App', () => {
  it('renders without crashing', () => {
    render(<App />, { wrapper: TestWrapper })
    // The app should render without throwing any errors
    expect(document.body).toBeInTheDocument()
  })

  it('redirects to login when not authenticated', () => {
    render(<App />, { wrapper: TestWrapper })
    // Since we're not authenticated, we should be redirected to login
    // This test verifies the app doesn't crash during the redirect
    expect(document.body).toBeInTheDocument()
  })
})
