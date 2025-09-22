import axios from 'axios';
const API_URL = 'http://localhost:8080/api'; // Will be replaced by Vite during build

const getAuthToken = () => {
  return localStorage.getItem('accessToken') || '';
};

export interface UpdateProfileData {
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
}

export interface UpdatePasswordData {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}

export interface UserProfile {
  id: string;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  status: string;
  createdAt: string;
  updatedAt: string;
}

const getAuthHeader = () => ({
  headers: {
    Authorization: `Bearer ${getAuthToken()}`,
  },
});

export const profileService = {
  async getProfile(): Promise<UserProfile> {
    const response = await axios.get(`${API_URL}/v1/profile`, getAuthHeader());
    return response.data.data;
  },

  async updateProfile(profileData: UpdateProfileData): Promise<UserProfile> {
    const response = await axios.put(
      `${API_URL}/v1/profile`,
      profileData,
      getAuthHeader()
    );
    return response.data.data;
  },

  async updatePassword(passwordData: UpdatePasswordData): Promise<void> {
    await axios.put(
      `${API_URL}/v1/profile/password`,
      passwordData,
      getAuthHeader()
    );
  },
};

export default profileService;
