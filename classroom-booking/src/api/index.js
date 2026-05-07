import axios from 'axios'

/**
 * 基础配置
 * 后端地址通常由开发环境决定，目前设置为本地 8080 端口
 */
const api = axios.create({
  baseURL: 'http://localhost:8080', 
  timeout: 10000,
})

/**
 * 请求拦截器
 * 每次请求都会自动从本地存储获取 token 并放入请求头
 */
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

/**
 * 响应拦截器
 * 统一处理 401 鉴权失败，自动跳转登录页[cite: 16]
 */
api.interceptors.response.use(
  res => res.data,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

/**
 * 统一接口管理
 */
export default {
  // === 鉴权模块 ===
  login: (data) => api.post('/api/auth/login', data),
  logout: () => api.post('/api/auth/logout'),

  // === 教室管理模块 ===
  // 搜索可用教室[cite: 16]
  searchRooms: (params) => api.get('/api/rooms/available', { params }),
  // 获取所有教室列表（管理端使用）[cite: 16]
  getRoomList: (params) => api.get('/api/rooms', { params }),
  addRoom: (data) => api.post('/api/rooms', data),
  updateRoom: (id, data) => api.put(`/api/rooms/${id}`, data),
  deleteRoom: (id) => api.delete(`/api/rooms/${id}`),

  // === 预约模块 ===
  createBooking: (data) => api.post('/api/bookings', data),
  getMyBookings: () => api.get('/api/bookings/my'),
  cancelBooking: (id) => api.put(`/api/bookings/${id}/cancel`),
  
  // 履约流程接口[cite: 16]
  // 第八步：拍照打卡[cite: 16]
  checkin: (id, formData) => api.post(`/api/bookings/${id}/checkin`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  // 第九步：离场签退并提交设备反馈[cite: 16]
  checkoutWithFeedback: (id, data) => api.post(`/api/bookings/${id}/checkout`, data),

  // === 审批模块 ===
  getPendingApprovals: () => api.get('/api/approvals/pending'),
  approve: (id, data) => api.put(`/api/approvals/${id}/approve`, data),
  reject: (id, data) => api.put(`/api/approvals/${id}/reject`, data),

  // === 课表模块 (第八步补充) ===
  // 导入全校课表[cite: 16]
  importSchedule: (formData) => api.post('/api/schedule/import', formData),
  // 获取当前教师的个人课表
  getTeacherSchedule: (params) => api.get('/api/schedule/my', { params }),

  // === 统计与看板模块 ===
  getStats: (params) => api.get('/api/stats/overview', { params }),
}