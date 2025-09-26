import { useCallback } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { RootState } from '@/store/store'
import { loginStart, loginSuccess, loginFailure, logout as logoutAction } from '@/store/slices/authSlice'
import { authApi } from '@/services/authApi'

export interface LoginCredentials {
  tenantId: string
  username: string
  password: string
}

export interface LoginResult {
  success: boolean
  error?: string
}

export const useAuth = () => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const { user, token, isLoading: loading, error } = useSelector((state: RootState) => state.auth)

  const login = useCallback(async (credentials: LoginCredentials): Promise<LoginResult> => {
    try {
      dispatch(loginStart())
      
      const response = await authApi.login(credentials)
      
      if (response.data.success) {
        const { data } = response.data
        dispatch(loginSuccess({
          user: {
            id: data.userId,
            username: data.username,
            firstName: data.fullName.split(' ')[0] || '',
            lastName: data.fullName.split(' ').slice(1).join(' ') || '',
            email: data.username, // Assuming username is email for now
            tenantId: data.tenantId,
            roles: []
          },
          token: data.accessToken,
          refreshToken: data.refreshToken
        }))
        
        navigate('/products')
        return { success: true }
      } else {
        dispatch(loginFailure(response.data.message || 'Login failed'))
        return { success: false, error: response.data.message || 'Login failed' }
      }
    } catch (error: any) {
      const errorMessage = error.response?.data?.message || error.message || 'Login failed'
      dispatch(loginFailure(errorMessage))
      return { success: false, error: errorMessage }
    }
  }, [dispatch, navigate])

  const logout = useCallback(() => {
    dispatch(logoutAction())
    navigate('/login')
  }, [dispatch, navigate])

  const isAuthenticated = !!token

  return {
    user,
    token,
    loading,
    error,
    isAuthenticated,
    login,
    logout
  }
}
