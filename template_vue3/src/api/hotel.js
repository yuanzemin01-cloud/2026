import request from "@/utils/request";

// 酒店分页列表
export const getHotelPageService = (pageNum, pageSize) => 
  request.get('/api/hotel/list', { params: { pageNum, pageSize } })

// 酒店详情
export const getHotelByIdService = (id) => 
  request.get(`/api/hotel/${id}`)

// 根据酒店ID查房间列表
export const getRoomsByHotelIdService = (hotelId) => 
  request.get('/api/room/hotel/' + hotelId)

// 新增酒店
export const addHotelService = (data) => 
  request.post('/api/hotel', data)

// 修改酒店
export const updateHotelService = (data) => 
  request.put('/api/hotel', data)

// 删除酒店
export const deleteHotelService = (id) => 
  request.delete('/api/hotel/' + id)

 // 酒店列表搜索（提供给预订页面搜索框使用）
 export const getHotelListService = (params) => request.get('/api/hotel/list', { params })
