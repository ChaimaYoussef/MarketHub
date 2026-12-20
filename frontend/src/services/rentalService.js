import api from './api';

export const rentalService = {
  getAll: (params) => api.get('/rentals', { params }),
  getById: (id) => api.get(`/rentals/${id}`),
  reserve: (id, payload) => api.post(`/rentals/${id}/reservations`, payload),
};
