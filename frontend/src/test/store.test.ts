import { describe, it, expect } from 'vitest'
import { store } from '../store/store'
import { 
  loginStart, 
  loginSuccess, 
  loginFailure, 
  logout,
  updateToken,
  clearError,
  updateUser,
} from '../store/slices/authSlice'
import { 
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

describe('Redux Store', () => {
  describe('Auth Slice', () => {
    const initialState = {
      user: null,
      token: null,
      refreshToken: null,
      loading: false,
      error: null,
    }

    it('should have initial auth state', () => {
      const state = store.getState()
      expect(state.auth).toEqual(initialState)
    })

    it('should handle login start', () => {
      store.dispatch(loginStart())
      const state = store.getState()
      expect(state.auth.loading).toBe(true)
      expect(state.auth.error).toBe(null)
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

      store.dispatch(loginSuccess({
        user: mockUser,
        token: 'mock-token',
        refreshToken: 'mock-refresh-token',
      }))

      const state = store.getState()
      expect(state.auth.user).toEqual(mockUser)
      expect(state.auth.token).toBe('mock-token')
      expect(state.auth.refreshToken).toBe('mock-refresh-token')
      expect(state.auth.loading).toBe(false)
      expect(state.auth.error).toBe(null)
    })

    it('should handle login failure', () => {
      const errorMessage = 'Invalid credentials'
      store.dispatch(loginFailure(errorMessage))

      const state = store.getState()
      expect(state.auth.error).toBe(errorMessage)
      expect(state.auth.loading).toBe(false)
    })

    it('should handle logout', () => {
      // First login to set some state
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

      store.dispatch(loginSuccess({
        user: mockUser,
        token: 'mock-token',
        refreshToken: 'mock-refresh-token',
      }))

      // Then logout
      store.dispatch(logout())

      const state = store.getState()
      expect(state.auth.user).toBe(null)
      expect(state.auth.token).toBe(null)
      expect(state.auth.refreshToken).toBe(null)
      expect(state.auth.loading).toBe(false)
      expect(state.auth.error).toBe(null)
    })

    it('should handle update token', () => {
      store.dispatch(updateToken('new-token'))

      const state = store.getState()
      expect(state.auth.token).toBe('new-token')
    })

    it('should handle clear error', () => {
      // First set an error
      store.dispatch(loginFailure('Some error'))
      expect(store.getState().auth.error).toBe('Some error')

      // Then clear it
      store.dispatch(clearError())
      expect(store.getState().auth.error).toBe(null)
    })

    it('should handle update user', () => {
      // First login to set a user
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

      store.dispatch(loginSuccess({
        user: mockUser,
        token: 'mock-token',
        refreshToken: 'mock-refresh-token',
      }))

      // Then update the user
      store.dispatch(updateUser({ firstName: 'Updated' }))

      const state = store.getState()
      expect(state.auth.user?.firstName).toBe('Updated')
      expect(state.auth.user?.lastName).toBe('User') // Should remain unchanged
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

    it('should have initial UI state', () => {
      const state = store.getState()
      expect(state.ui).toEqual(initialState)
    })

    it('should handle toggle sidebar', () => {
      const initialState = store.getState().ui.sidebarCollapsed
      store.dispatch(toggleSidebar())
      
      const newState = store.getState().ui.sidebarCollapsed
      expect(newState).toBe(!initialState)
    })

    it('should handle set sidebar collapsed', () => {
      store.dispatch(setSidebarCollapsed(true))
      expect(store.getState().ui.sidebarCollapsed).toBe(true)
    })

    it('should handle set theme', () => {
      store.dispatch(setTheme('dark'))
      expect(store.getState().ui.theme).toBe('dark')

      store.dispatch(setTheme('light'))
      expect(store.getState().ui.theme).toBe('light')
    })

    it('should handle add notification', () => {
      const notification = {
        type: 'success' as const,
        title: 'Success',
        message: 'Operation completed successfully',
      }

      store.dispatch(addNotification(notification))

      const state = store.getState()
      expect(state.ui.notifications).toHaveLength(1)
      expect(state.ui.notifications[0].title).toBe('Success')
      expect(state.ui.notifications[0].message).toBe('Operation completed successfully')
      expect(state.ui.notifications[0].type).toBe('success')
      expect(state.ui.notifications[0].read).toBe(false)
      expect(state.ui.notifications[0].id).toBeDefined()
      expect(state.ui.notifications[0].timestamp).toBeInstanceOf(Date)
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

      store.dispatch(addNotification({
        type: 'info',
        title: 'Info',
        message: 'Some info',
      }))

      store.dispatch(markNotificationAsRead('1'))

      const newState = store.getState()
      expect(newState.ui.notifications[0].read).toBe(true)
    })

    it('should handle remove notification', () => {
      // First add some notifications
      store.dispatch(addNotification({
        type: 'info',
        title: 'Info',
        message: 'Some info',
      }))

      store.dispatch(addNotification({
        type: 'warning',
        title: 'Warning',
        message: 'Some warning',
      }))

      expect(store.getState().ui.notifications).toHaveLength(3) // Including previous test

      // Then remove one
      store.dispatch(removeNotification('1'))

      expect(store.getState().ui.notifications).toHaveLength(2)
    })

    it('should handle clear notifications', () => {
      // First add some notifications
      store.dispatch(addNotification({
        type: 'info',
        title: 'Info',
        message: 'Some info',
      }))

      store.dispatch(addNotification({
        type: 'warning',
        title: 'Warning',
        message: 'Some warning',
      }))

      expect(store.getState().ui.notifications).toHaveLength(3) // Including previous test

      // Then clear them
      store.dispatch(clearNotifications())
      expect(store.getState().ui.notifications).toHaveLength(0)
    })

    it('should handle set loading', () => {
      store.dispatch(setLoading(true))
      expect(store.getState().ui.loading).toBe(true)
    })

    it('should handle set error', () => {
      const errorMessage = 'Something went wrong'
      store.dispatch(setError(errorMessage))
      expect(store.getState().ui.error).toBe(errorMessage)
    })

    it('should handle clear UI error', () => {
      const stateWithError = { ...initialState, error: 'Some error' }
      store.dispatch(setError('Some error'))
      expect(store.getState().ui.error).toBe('Some error')

      store.dispatch(clearUIError())
      expect(store.getState().ui.error).toBe(null)
    })

    it('should handle open modal', () => {
      const modalData = { type: 'confirm', data: { id: '1' } }
      store.dispatch(openModal(modalData))

      const state = store.getState()
      expect(state.ui.modal.isOpen).toBe(true)
      expect(state.ui.modal.type).toBe('confirm')
      expect(state.ui.modal.data).toEqual({ id: '1' })
    })

    it('should handle close modal', () => {
      // First open a modal
      store.dispatch(openModal({ type: 'confirm', data: { id: '1' } }))
      expect(store.getState().ui.modal.isOpen).toBe(true)

      // Then close it
      store.dispatch(closeModal())

      const state = store.getState()
      expect(state.ui.modal.isOpen).toBe(false)
      expect(state.ui.modal.type).toBe(null)
      expect(state.ui.modal.data).toBe(null)
    })
  })
})
