import React from 'react'
import { useSelector } from 'react-redux'
import { RootState } from '@/store/store'

const AuthDebug: React.FC = () => {
  const auth = useSelector((state: RootState) => state.auth)
  
  return (
    <div className="fixed top-4 right-4 bg-white p-4 border rounded shadow-lg z-50">
      <h3 className="font-bold mb-2">Auth Debug</h3>
      <div className="text-xs space-y-1">
        <div>Authenticated: {auth.isAuthenticated ? 'Yes' : 'No'}</div>
        <div>Token: {auth.token ? 'Present' : 'Missing'}</div>
        <div>User: {auth.user ? auth.user.username : 'None'}</div>
        <div>Loading: {auth.isLoading ? 'Yes' : 'No'}</div>
        <div>Error: {auth.error || 'None'}</div>
        <div>LocalStorage Token: {localStorage.getItem('accessToken') ? 'Present' : 'Missing'}</div>
      </div>
    </div>
  )
}

export default AuthDebug

