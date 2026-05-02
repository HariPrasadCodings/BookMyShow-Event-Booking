import axios from 'axios';

const API_BASE = 'http://localhost:8080/api/v1';

export const eventAPI = {
    getAllEvents: () => axios.get(`${API_BASE}/events/getAllEvents`),
    getEventById: (id) => axios.get(`${API_BASE}/events/getEventById/${id}`),
    getEventsByCategory: (category) => axios.get(`${API_BASE}/events/getEventsByCategory/${category}`),
    searchEvents: (keyword) => axios.get(`${API_BASE}/events/searchEvents?keyword=${keyword}`),
    getAvailableEvents: () => axios.get(`${API_BASE}/events/getAvailableEvents`),
};

export const bookingAPI = {
    createBooking: (data) => axios.post(`${API_BASE}/bookings/create`, data),
    getBookingsByUserId: (userId) => axios.get(`${API_BASE}/bookings/getBookingsByUserId/${userId}`),
    confirmBooking: (id) => axios.put(`${API_BASE}/bookings/confirmBooking/${id}`),
    cancelBooking: (id) => axios.put(`${API_BASE}/bookings/cancelBooking/${id}`),
};

export const notificationAPI = {
    getNotificationsByUserId: (userId) => axios.get(`${API_BASE}/notifications/getNotificationsByUserId/${userId}`),
};
