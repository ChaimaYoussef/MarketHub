import api from './api';

export const shopService = {
  getAll: () => api.get('/shops'),
  getMine: () => api.get('/shops/my'),
  getById: (id) => api.get(`/shops/${id}`),
  create: (payload) => api.post('/shops', payload),
  update: (id, payload) => api.put(`/shops/${id}`, payload),
};
