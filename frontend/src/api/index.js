import axios from 'axios';

const BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

// Attach Basic Auth from sessionStorage on every request
api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('cwms_auth');
  if (token) {
    config.headers['Authorization'] = `Basic ${token}`;
  }
  return config;
});

// Global error handler
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      sessionStorage.removeItem('cwms_auth');
      sessionStorage.removeItem('cwms_user');
      window.location.href = '/login';
    }
    return Promise.reject(err);
  }
);

// --- Auth ---
export const login = (username, password) => {
  const token = btoa(`${username}:${password}`);
  sessionStorage.setItem('cwms_auth', token);
  sessionStorage.setItem('cwms_user', JSON.stringify({ username }));
  return api.get('/api/dashboard');
};

export const logout = () => {
  sessionStorage.removeItem('cwms_auth');
  sessionStorage.removeItem('cwms_user');
};

// --- Dashboard ---
export const getDashboard = () => api.get('/api/dashboard');

// --- Workers ---
export const getWorkers = () => api.get('/api/workers');
export const getWorker = (id) => api.get(`/api/workers/${id}`);
export const searchWorkers = (params) => api.get('/api/workers/search', { params });
export const createWorker = (data) => api.post('/api/workers', data);
export const updateWorker = (id, data) => api.put(`/api/workers/${id}`, data);
export const deleteWorker = (id) => api.delete(`/api/workers/${id}`);

// --- Sites ---
export const getSites = () => api.get('/api/sites');
export const getActiveSites = () => api.get('/api/sites/active');
export const getSite = (id) => api.get(`/api/sites/${id}`);
export const createSite = (data) => api.post('/api/sites', data);
export const updateSite = (id, data) => api.put(`/api/sites/${id}`, data);
export const deleteSite = (id) => api.delete(`/api/sites/${id}`);

// --- Attendance ---
export const clockIn = (data) => api.post('/api/attendance/clock-in', data);
export const clockOut = (data) => api.post('/api/attendance/clock-out', data);
export const getActiveWorkers = () => api.get('/api/attendance/active');
export const getAttendanceLogs = (params) => api.get('/api/attendance/log', { params });

// --- Overtime ---
export const getOvertimeSummary = (workerId, year, month) =>
  api.get(`/api/overtime/summary/${workerId}`, { params: { year, month } });
export const settleOvertime = (workerId, year, month) =>
  api.post(`/api/overtime/settle/${workerId}`, null, { params: { year, month } });

export default api;
