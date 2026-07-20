import request from "@/utils/request";

// 预订房间
export const createBookingService = (data) => 
  request.post('/api/booking', data)

// 我的预订列表
export const getMyBookingService = (userId) => 
  request.get('/api/booking/user/' + userId)

// 取消预订
export const cancelBookingService = (id) => 
  request.put('/api/booking/cancel/' + id)
