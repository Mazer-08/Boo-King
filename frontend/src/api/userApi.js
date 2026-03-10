import axiosInstance from './axiosInstance';

export const userApi = {
  register: (data) => axiosInstance.post('/api/users/register', data),
  login: (data) => axiosInstance.post('/api/users/login', data),
  getProfile: () => axiosInstance.get('/api/users/profile'),
  updateProfile: (data) => axiosInstance.put('/api/users/profile', data),
};
