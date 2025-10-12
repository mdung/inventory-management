// src/services/profileService.ts
import { api } from './api'

export interface UpdateProfileData {
  firstName: string
  lastName: string
  email: string
  phone?: string
}

export interface UpdatePasswordData {
  currentPassword: string
  newPassword: string
  confirmPassword: string
}

export interface UserProfile {
  id: string
  username: string
  email: string
  firstName: string
  lastName: string
  phone?: string
  status: string
  createdAt: string
  updatedAt: string
}

export const profileService = {
  async getProfile(): Promise<UserProfile> {
    const res = await api.get('/v1/profile')
    return res.data.data as UserProfile
  },

  async updateProfile(profileData: UpdateProfileData): Promise<UserProfile> {
    const res = await api.put('/v1/profile', profileData)
    return res.data.data as UserProfile
  },

  async updatePassword(passwordData: UpdatePasswordData): Promise<void> {
    await api.put('/v1/profile/password', passwordData)
  },
}

export default profileService
