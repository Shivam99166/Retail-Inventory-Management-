import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 45000, // Accommodate free-tier cold-start wake-up up to 45s
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request Interceptor: Attach JWT token if present
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('retailhub_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    if (import.meta.env.DEV) {
      config.metadata = { startTime: performance.now() };
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response Interceptor: Handle errors globally
api.interceptors.response.use(
  (response) => {
    if (import.meta.env.DEV && response.config?.metadata?.startTime) {
      const durationMs = Math.round(performance.now() - response.config.metadata.startTime);
      console.debug(`[API] ${response.config.method?.toUpperCase()} ${response.config.url} -> ${response.status} (${durationMs}ms)`);
    }
    return response.data;
  },
  (error) => {
    if (import.meta.env.DEV && error.config?.metadata?.startTime) {
      const durationMs = Math.round(performance.now() - error.config.metadata.startTime);
      console.debug(`[API] ${error.config.method?.toUpperCase()} ${error.config.url} -> ERR (${durationMs}ms)`);
    }

    const isAuthEndpoint = error.config?.url?.includes('/auth/');
    if (error.response && error.response.status === 401 && !isAuthEndpoint) {
      // Clear stale credentials only for non-auth requests
      localStorage.removeItem('retailhub_token');
      localStorage.removeItem('retailhub_user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }

    // Handle timeouts and cold-start / gateway unavailability clearly
    if (error.code === 'ECONNABORTED' || error.message?.toLowerCase().includes('timeout')) {
      return Promise.reject(new Error('Request timed out while waiting for the server. If the backend was sleeping, please try again in a few seconds.'));
    }

    if (error.response && (error.response.status === 502 || error.response.status === 503 || error.response.status === 504)) {
      return Promise.reject(new Error('Server is temporarily starting up or unavailable. Please retry in a few seconds.'));
    }

    // Extract the best error message from the response
    const responseData = error.response?.data;
    const message =
      responseData?.message ||
      (typeof responseData === 'string' ? responseData : null) ||
      error.message ||
      'An error occurred';
    return Promise.reject(new Error(message));
  }
);

export default api;
