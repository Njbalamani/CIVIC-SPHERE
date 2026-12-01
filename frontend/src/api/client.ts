import axios from 'axios';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api/v1',
  timeout: 20000
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('civicsphere.token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('civicsphere.token');
      if (!location.pathname.includes('/login')) location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export interface AuthResponse {
  token: string;
  tokenType: string;
  role: string;
  userId: number;
  citizenId: number | null;
  expiresInMs: number;
}

export function saveAuth(auth: AuthResponse) {
  localStorage.setItem('civicsphere.token', auth.token);
  localStorage.setItem('civicsphere.auth', JSON.stringify(auth));
}

export function currentAuth(): AuthResponse | null {
  const raw = localStorage.getItem('civicsphere.auth');
  return raw ? JSON.parse(raw) as AuthResponse : null;
}

export function clearAuth() {
  localStorage.removeItem('civicsphere.token');
  localStorage.removeItem('civicsphere.auth');
}

export default api;
