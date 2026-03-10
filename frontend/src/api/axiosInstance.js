import axios from 'axios';
import { store } from '../store/store';

/**
 * Axios Base Instance with JWT Interceptor.
 *
 * WHY an interceptor?
 *   Without interceptor: every API call must manually add:
 *     headers: { Authorization: `Bearer ${token}` }
 *   With interceptor: add it ONCE here. All API calls get the token automatically.
 *
 * The interceptor reads the token from Redux store at the time of each request.
 * This means if the token changes (login/logout), future requests automatically use the new token.
 */
const axiosInstance = axios.create({
  baseURL: 'http://localhost:8080', // API Gateway
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor: attach JWT token from Redux store to every request
axiosInstance.interceptors.request.use(
  (config) => {
    const state = store.getState();
    const token = state.auth.token;
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor: handle 401 (token expired) globally
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid — could dispatch logout action here
      console.warn('Unauthorized — token may be expired');
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
