import request from "@/utils/request";

// 获取用户信息（Layout用，返回模拟数据）
export const userInfoService = () => {
  return Promise.resolve({
    data: {
      username: 'admin',
      avatar: ''
    }
  })
}

// 登录
export const loginService = (loginName, password) => 
  request.post('/api/user/login', null, { params: { loginName, password } })

// 分页查询用户
export const getUserPageService = (pageNum, pageSize) => 
  request.get('/api/user/page', { params: { pageNum, pageSize } })

// 根据ID查用户
export const getUserByIdService = (id) => 
  request.get(`/api/user/${id}`)

