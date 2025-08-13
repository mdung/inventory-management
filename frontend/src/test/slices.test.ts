import { describe, it, expect } from 'vitest'
import authReducer, {
  loginStart,
  loginSuccess,
  loginFailure,
  logout,
  updateToken,
  clearError,
  updateUser,
} from '../store/slices/authSlice'
import uiReducer, {
  toggleSidebar,
  setSidebarCollapsed,
  setTheme,
  addNotification,
  markNotificationAsRead,
  removeNotification,
  clearNotifications,
  setLoading,
  setError,
  clearError as clearUIError,
  openModal,
  closeModal,
} from '../store/slices/uiSlice'

describe('Redux Slices', () => {
  describe('Auth Slice', () => {
    const initialState = {
      user: null,
      token: null,
      refreshToken: null,
      loading: false,
      error: null,
    }

    it('should return initial state', () => {
      expect(authReducer(undefined, { type: 'unknown' })).toEqual(initialState)
    })

    it('should handle login start', () => {
      const action = loginStart()
      const newState = authReducer(initialState, action)

      expect(newState.loading).toBe(true)
      expect(newState.error).toBe(null)
    })

    it('should handle login success', () => {
      const mockUser = {
        id: '1',
        username: 'testuser',
        email: 'test@example.com',
        firstName: 'Test',
        lastName: 'User',
        status: 'ACTIVE',
        mustChangePassword: false,
        twoFactorEnabled: false,
        roleIds: ['admin'],
      }

      const action = loginSuccess({
        user: mockUser,
        token: 'mock-token',
        refreshToken: 'mock-refresh-token',
      })

      const newState = authReducer(initialState, action)

      expect(newState.user).toEqual(mockUser)
      expect(newState.token).toBe('mock-token')
      expect(newState.refreshToken).toBe('mock-refresh-token')
      expect(newState.loading).toBe(false)
      expect(newState.error).toBe(null)
    })

    it('should handle login failure', () => {
      const errorMessage = 'Invalid credentials'
      const action = loginFailure(errorMessage)
      const newState = authReducer(initialState, action)

      expect(newState.error).toBe(errorMessage)
      expect(newState.loading).toBe(false)
    })

    it('should handle logout', () => {
      const stateWithUser = {
        user: { id: '1', username: 'test' } as any,
        token: 'token',
        refreshToken: 'refresh',
        loading: false,
        error: null,
      }

      const action = logout()
      const newState = authReducer(stateWithUser, action)

      expect(newState).toEqual(initialState)
    })

    it('should handle update token', () => {
      const action = updateToken('new-token')
      const newState = authReducer(initialState, action)

      expect(newState.token).toBe('new-token')
    })

    it('should handle clear error', () => {
      const stateWithError = { ...initialState, error: 'Some error' }
      const action = clearError()
      const newState = authReducer(stateWithError, action)

      expect(newState.error).toBe(null)
    })

    it('should handle update user', () => {
      const stateWithUser = {
        ...initialState,
        user: {
          id: '1',
          username: 'testuser',
          firstName: 'Test',
          lastName: 'User',
        } as any,
      }

      const action = updateUser({ firstName: 'Updated' })
      const newState = authReducer(stateWithUser, action)

      expect(newState.user?.firstName).toBe('Updated')
      expect(newState.user?.lastName).toBe('User') // Should remain unchanged
    })
  })

  describe('UI Slice', () => {
    const initialState = {
      sidebarCollapsed: false,
      theme: 'system',
      notifications: [],
      loading: false,
      error: null,
      modal: {
        isOpen: false,
        type: null,
        data: null,
      },
    }

    it('should return initial state', () => {
      expect(uiReducer(undefined, { type: 'unknown' })).toEqual(initialState)
    })

    it('should handle toggle sidebar', () => {
      const action = toggleSidebar()
      const newState = uiReducer(initialState, action)

      expect(newState.sidebarCollapsed).toBe(true)
    })

    it('should handle set sidebar collapsed', () => {
      const action = setSidebarCollapsed(true)
      const newState = uiReducer(initialState, action)

      expect(newState.sidebarCollapsed).toBe(true)
    })

    it('should handle set theme', () => {
      const action = setTheme('dark')
      const newState = uiReducer(initialState, action)

      expect(newState.theme).toBe('dark')
    })

    it('should handle add notification', () => {
      const notification = {
        type: 'success' as const,
        title: 'Success',
        message: 'Operation completed',
      }

      const action = addNotification(notification)
      const newState = uiReducer(initialState, action)

      expect(newState.notifications).toHaveLength(1)
      expect(newState.notifications[0].title).toBe('Success')
      expect(newState.notifications[0].message).toBe('Operation completed')
      expect(newState.notifications[0].type).toBe('success')
      expect(newState.notifications[0].read).toBe(false)
      expect(newState.notifications[0].id).toBeDefined()
      expect(newState.notifications[0].timestamp).toBeInstanceOf(Date)
    })

    it('should handle mark notification as read', () => {
      const stateWithNotifications = {
        ...initialState,
        notifications: [
          {
            id: '1',
            type: 'info' as const,
            title: 'Info',
            message: 'Some info',
            timestamp: new Date(),
            read: false,
          },
        ],
      }

      const action = markNotificationAsRead('1')
      const newState = uiReducer(stateWithNotifications, action)

      expect(newState.notifications[0].read).toBe(true)
    })

    it('should handle remove notification', () => {
      const stateWithNotifications = {
        ...initialState,
        notifications: [
          {
            id: '1',
            type: 'info' as const,
            title: 'Info',
            message: 'Some info',
            timestamp: new Date(),
            read: false,
          },
          {
            id: '2',
            type: 'warning' as const,
            title: 'Warning',
            message: 'Some warning',
            timestamp: new Date(),
            read: false,
          },
        ],
      }

      const action = removeNotification('1')
      const newState = uiReducer(stateWithNotifications, action)

      expect(newState.notifications).toHaveLength(1)
      expect(newState.notifications[0].id).toBe('2')
    })

    it('should handle clear notifications', () => {
      const stateWithNotifications = {
        ...initialState,
        notifications: [
          {
            id: '1',
            type: 'info' as const,
            title: 'Info',
            message: 'Some info',
            timestamp: new Date(),
            read: false,
          },
        ],
      }

      const action = clearNotifications()
      const newState = uiReducer(stateWithNotifications, action)

      expect(newState.notifications).toHaveLength(0)
    })

    it('should handle set loading', () => {
      const action = setLoading(true)
      const newState = uiReducer(initialState, action)

      expect(newState.loading).toBe(true)
    })

    it('should handle set error', () => {
      const errorMessage = 'Something went wrong'
      const action = setError(errorMessage)
      const newState = uiReducer(initialState, action)

      expect(newState.error).toBe(errorMessage)
    })

    it('should handle clear UI error', () => {
      const stateWithError = { ...initialState, error: 'Some error' }
      const action = clearUIError()
      const newState = uiReducer(stateWithError, action)

      expect(newState.error).toBe(null)
    })

    it('should handle open modal', () => {
      const modalData = { type: 'confirm', data: { id: '1' } }
      const action = openModal(modalData)
      const newState = uiReducer(initialState, action)

      expect(newState.modal.isOpen).toBe(true)
      expect(newState.modal.type).toBe('confirm')
      expect(newState.modal.data).toEqual({ id: '1' })
    })

    it('should handle close modal', () => {
      const stateWithModal = {
        ...initialState,
        modal: {
          isOpen: true,
          type: 'confirm',
          data: { id: '1' },
        },
      }

      const action = closeModal()
      const newState = uiReducer(stateWithModal, action)

      expect(newState.modal.isOpen).toBe(false)
      expect(newState.modal.type).toBe(null)
      expect(newState.modal.data).toBe(null)
    })
  })
})
