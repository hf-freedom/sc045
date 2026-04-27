import axios from 'axios';

const API_BASE_URL = 'http://localhost:8002/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.response.use(
  (response) => {
    if (response.data && response.data.success) {
      return response.data;
    }
    return Promise.reject(new Error(response.data?.message || '请求失败'));
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '网络错误';
    return Promise.reject(new Error(message));
  }
);

export const serviceItemApi = {
  getAll: () => api.get('/service-items'),
  getById: (id) => api.get(`/service-items/${id}`),
  create: (data) => api.post('/service-items', data),
  update: (id, data) => api.put(`/service-items/${id}`, data),
  delete: (id) => api.delete(`/service-items/${id}`),
};

export const serviceWorkerApi = {
  getAll: () => api.get('/service-workers'),
  getById: (id) => api.get(`/service-workers/${id}`),
  create: (data) => api.post('/service-workers', data),
  update: (id, data) => api.put(`/service-workers/${id}`, data),
  delete: (id) => api.delete(`/service-workers/${id}`),
};

export const orderApi = {
  getAll: () => api.get('/orders'),
  getById: (id) => api.get(`/orders/${id}`),
  reserve: (data) => api.post('/orders/reserve', data),
  getByStatus: (status) => api.get(`/orders/status/${status}`),
  getByWorker: (workerId) => api.get(`/orders/worker/${workerId}`),
  accept: (orderId, workerId) => api.post(`/orders/${orderId}/accept?workerId=${workerId}`),
  arrive: (orderId) => api.post(`/orders/${orderId}/arrive`),
  complete: (orderId, data) => api.post(`/orders/${orderId}/complete`, data),
  confirm: (orderId) => api.post(`/orders/${orderId}/confirm`),
  cancel: (orderId, data) => api.post(`/orders/${orderId}/cancel`, data || {}),
};

export const complaintApi = {
  getAll: () => api.get('/complaints'),
  getById: (id) => api.get(`/complaints/${id}`),
  create: (data) => api.post('/complaints', data),
  getByStatus: (status) => api.get(`/complaints/status/${status}`),
  getByOrder: (orderId) => api.get(`/complaints/order/${orderId}`),
  handle: (id, data) => api.post(`/complaints/${id}/handle`, data),
  reject: (id, reason) => api.post(`/complaints/${id}/reject?reason=${encodeURIComponent(reason || '')}`),
};

export const settlementApi = {
  getAll: () => api.get('/settlements'),
  getById: (id) => api.get(`/settlements/${id}`),
  getByWorker: (workerId) => api.get(`/settlements/worker/${workerId}`),
  getByStatus: (status) => api.get(`/settlements/status/${status}`),
  settle: (id) => api.post(`/settlements/${id}/settle`),
  adjust: (id, amount, reason) => 
    api.post(`/settlements/${id}/adjust?adjustmentAmount=${amount}&reason=${encodeURIComponent(reason || '')}`),
  cancel: (id, reason) => 
    api.post(`/settlements/${id}/cancel?reason=${encodeURIComponent(reason || '')}`),
};

export const dashboardApi = {
  getStats: () => api.get('/dashboard/stats'),
};

export default api;
