import axios from 'axios';
import { AUTH_EXPIRED_EVENT, clearSession, getToken } from './tokenStorage.js';
import { normalizeError } from '../utils/httpError.js';

const baseURL = import.meta.env.VITE_API_URL;

if (!baseURL) {
  console.error(
    'VITE_API_URL não está definida. Copie .env.example para .env e informe a URL do back-end.',
  );
}

const api = axios.create({
  baseURL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

// Envia o JWT em toda requisição quando houver sessão.
api.interceptors.request.use((config) => {
  const token = getToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Normaliza erros e encerra a sessão quando o token deixa de valer (401).
// Chamadas marcadas com skipAuthExpiry (ex.: login) não derrubam a sessão.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status;
    if (status === 401 && getToken() && !error.config?.skipAuthExpiry) {
      clearSession();
      window.dispatchEvent(new Event(AUTH_EXPIRED_EVENT));
    }
    return Promise.reject(normalizeError(error));
  },
);

export default api;
