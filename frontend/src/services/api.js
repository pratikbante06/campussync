import axios from 'axios'
const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
const api = axios.create({ baseURL: API_BASE, headers: { 'Content-Type': 'application/json' }, timeout: 15000 })
api.interceptors.request.use(config => {
  const token = localStorage.getItem('campussync_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
}, error => Promise.reject(error))
api.interceptors.response.use(response => response, error => {
  if (error.response?.status === 401) {
    localStorage.removeItem('campussync_token'); localStorage.removeItem('campussync_user')
    if (!window.location.pathname.includes('/login')) window.location.href = '/login'
  }
  return Promise.reject(error)
})
export default api
export const authApi = { login: d => api.post('/auth/login', d), register: d => api.post('/auth/register', d) }
export const eventsApi = {
  getFeatured: () => api.get('/events/featured'),
  getUpcoming: (limit=8) => api.get(`/events/upcoming?limit=${limit}`),
  getPublic: (page=0,size=9,sortBy='startTime') => api.get(`/events/public?page=${page}&size=${size}&sortBy=${sortBy}`),
  search: (q,page=0,size=9) => api.get(`/events/search?q=${encodeURIComponent(q)}&page=${page}&size=${size}`),
  getStats: () => api.get('/events/stats'),
  getById: id => api.get(`/events/${id}`),
  getAdminEvents: (page=0,size=10) => api.get(`/events/admin/all?page=${page}&size=${size}`),
  create: d => api.post('/events', d),
  update: (id,d) => api.put(`/events/${id}`, d),
  delete: id => api.delete(`/events/${id}`),
}
export const registrationsApi = {
  register: eventId => api.post(`/registrations/events/${eventId}`),
  cancel: eventId => api.delete(`/registrations/events/${eventId}`),
  getMyRegistrations: () => api.get('/registrations/my'),
  getEventRegistrations: eventId => api.get(`/registrations/events/${eventId}`),
}
export const attendanceApi = {
  checkIn: qrContent => api.post('/attendance/check-in', { qrContent }),
  checkOut: (userId, eventId) => api.post('/attendance/check-out', { userId, eventId }),
  getEventAttendance: eventId => api.get(`/attendance/events/${eventId}`),
  processAbsentees: eventId => api.post(`/attendance/events/${eventId}/process-absentees`),
}
export const notificationsApi = {
  getAll: (page=0,size=15) => api.get(`/notifications?page=${page}&size=${size}`),
  getUnreadCount: () => api.get('/notifications/unread-count'),
  markAllRead: () => api.patch('/notifications/mark-all-read'),
  markRead: id => api.patch(`/notifications/${id}/read`),
}
export const feedbackApi = {
  getForm: eventId => api.get(`/feedback/events/${eventId}/form`),
  submit: d => api.post('/feedback/submit', d),
  getAnalytics: eventId => api.get(`/feedback/events/${eventId}/analytics`),
}
export const analyticsApi = {
  getOverview: () => api.get('/analytics/overview'),
  getResourcePlan: eventId => api.get(`/analytics/events/${eventId}/resource-plan`),
}
export const departmentsApi = { getAll: () => api.get('/departments'), getById: id => api.get(`/departments/${id}`) }
export const categoriesApi = { getAll: () => api.get('/categories') }
export const usersApi = {
  getMe: () => api.get('/users/me'),
  getAll: () => api.get('/users'),
  getDeptUsers: deptId => api.get(`/users/department/${deptId}`),
  deactivate: id => api.patch(`/users/${id}/deactivate`),
}
