import axiosInstance from './axiosInstance';

export const bookingApi = {
  lockSeats: (data) => axiosInstance.post('/api/bookings/lock-seats', data),
  confirmBooking: (data) => axiosInstance.post('/api/bookings/confirm', data),
  cancelBooking: (id) => axiosInstance.post(`/api/bookings/cancel/${id}`),
  getMyBookings: () => axiosInstance.get('/api/bookings/my-bookings'),
};
