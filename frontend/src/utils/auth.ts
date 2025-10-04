import { message } from 'antd';

/**
 * Retrieves the authentication header with JWT token
 * @returns Headers object with Authorization and other required headers
 */
export const getAuthHeader = (): Record<string, string> => {
  const token = localStorage.getItem('accessToken');
  const tenantId = localStorage.getItem('tenantId');
  
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  };
  
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  
  if (tenantId) {
    headers['X-Tenant-ID'] = tenantId;
  }
  
  return headers;
};

/**
 * Handles API errors consistently across the application
 * @param error The error object from axios or other sources
 * @param defaultMessage Default error message to show
 */
export const handleApiError = (error: any, defaultMessage = 'An error occurred'): void => {
  console.error('API Error:', error);
  
  if (error.response) {
    // The request was made and the server responded with a status code
    // that falls out of the range of 2xx
    const { status, data } = error.response;
    
    if (status === 401) {
      // Handle unauthorized (token expired, invalid token, etc.)
      message.error('Your session has expired. Please log in again.');
      // Redirect to login or refresh token logic would go here
      return;
    }
    
    if (status === 403) {
      // Handle forbidden (no permission)
      message.error('You do not have permission to perform this action.');
      return;
    }
    
    if (status === 400 && data?.message) {
      // Handle validation errors or bad requests
      message.error(data.message);
      return;
    }
    
    if (data?.message) {
      message.error(data.message);
      return;
    }
  } else if (error.request) {
    // The request was made but no response was received
    console.error('No response received:', error.request);
    message.error('No response from server. Please check your connection.');
    return;
  }
  
  // Something happened in setting up the request that triggered an Error
  message.error(defaultMessage);
};

/**
 * Checks if the current user has a specific permission
 * @param permission The permission to check
 * @returns boolean indicating if the user has the permission
 */
export const hasPermission = (permission: string): boolean => {
  const permissions = JSON.parse(localStorage.getItem('userPermissions') || '[]');
  return permissions.includes(permission);
};

/**
 * Checks if the current user has any of the specified permissions
 * @param requiredPermissions Array of permissions to check
 * @returns boolean indicating if the user has at least one of the permissions
 */
export const hasAnyPermission = (requiredPermissions: string[]): boolean => {
  const userPermissions = JSON.parse(localStorage.getItem('userPermissions') || '[]');
  return requiredPermissions.some(permission => userPermissions.includes(permission));
};

/**
 * Checks if the current user has all of the specified permissions
 * @param requiredPermissions Array of permissions to check
 * @returns boolean indicating if the user has all of the permissions
 */
export const hasAllPermissions = (requiredPermissions: string[]): boolean => {
  const userPermissions = JSON.parse(localStorage.getItem('userPermissions') || '[]');
  return requiredPermissions.every(permission => userPermissions.includes(permission));
};
