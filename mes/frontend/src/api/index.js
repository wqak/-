import request from '@/utils/request'

// 用户相关接口
export const userApi = {
  login: (data) => request.post('/user/login', data),
  register: (data) => request.post('/user/register', data),
  logout: () => request.post('/user/logout'),
  upgrade: (data) => request.post('/user/upgrade', data),
  updatePassword: (data) => request.put('/user/password', data),
  getInfo: () => request.get('/user/info')
}

// 公告相关接口
export const noticeApi = {
  getList: () => request.get('/notice/list'),
  search: (title) => request.get('/notice/search', { params: { title } }),
  getById: (id) => request.get(`/notice/${id}`),
  add: (data) => request.post('/notice/add', data),
  update: (data) => request.put('/notice/update', data),
  delete: (id) => request.delete(`/notice/${id}`),
  updateTop: (data) => request.put('/notice/top', data),
  updateStatus: (data) => request.put('/notice/status', data)
}

// 分类相关接口
export const categoryApi = {
  getList: () => request.get('/category/list'),
  add: (data) => request.post('/category/add', data),
  update: (data) => request.put('/category/update', data),
  delete: (id) => request.delete(`/category/${id}`)
}

// 评论相关接口
export const commentApi = {
  getList: (noticeId) => request.get(`/comment/list/${noticeId}`),
  add: (data) => request.post('/comment/add', data),
  delete: (id) => request.delete(`/comment/${id}`)
}

// 管理员-用户管理接口
export const adminUserApi = {
  getList: () => request.get('/admin/user/list'),
  updateStatus: (data) => request.put('/admin/user/status', data)
}
