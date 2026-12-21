import api from './api';

export const orderService = {
  getAll: (params) => api.get('/orders', { params }),
  getSellerOrders: (params) => api.get('/orders/seller', { params }),
  getById: (id) => api.get(`/orders/${id}`),
  create: (shippingAddress) => api.post('/orders', { shippingAddress }),
  cancel: (id, reason) => api.post(`/orders/${id}/cancel`, reason ? { reason } : {}),
};
