import React from 'react'
import UserForm from '@/components/users/UserForm'

const AdminPage: React.FC = () => {
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Administration</h1>
        <p className="text-gray-600 dark:text-gray-400">Manage system settings and user access</p>
      </div>
      <UserForm />
    </div>
  )
}

export default AdminPage
