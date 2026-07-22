import request from '@/utils/request'


export const getMyBookingService = () => request.get('/api/booking/my')

export const cancelBookingService = (bookingId) => request.put(`/api/booking/cancel/${bookingId}`)

export const createBookingService = (data) => request.post('/api/booking', data)
