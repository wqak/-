import request from '@/utils/request'

// 用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

// 用户注册
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

// 用户登出
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// 修改密码
export function updatePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}

// 升级为管理员
export function upgradeToAdmin(inviteCode) {
  return request({
    url: '/user/upgrade',
    method: 'post',
    data: { inviteCode }
  })
}

// ======== 管理员用户管理 ========

// 获取用户列表（管理员）
export function getUsers(params) {
  return request({
    url: '/admin/user/list',
    method: 'get',
    params
  })
}

// 更新用户状态（管理员）
export function updateUser(data) {
  return request({
    url: '/admin/user/status',
    method: 'put',
    data
  })
}

// 新建用户（管理员）
export function addUser(data) {
  return request({
    url: '/admin/user/add',
    method: 'post',
    data
  })
}

// 修改用户信息（管理员）
export function updateUserInfo(data) {
  return request({
    url: '/admin/user/update',
    method: 'put',
    data
  })
}

// 删除用户（管理员）
export function deleteUser(id) {
  return request({
    url: `/admin/user/delete/${id}`,
    method: 'delete'
  })
}

// 修改姓名
export function updateUserName(data) {
  return request({
    url: '/user/name',
    method: 'put',
    data
  })
}

// 上传图片（不自动更新用户信息）
export function uploadImage(formData) {
  return request({
    url: '/upload/image',
    method: 'post',
    data: formData
  })
}

// 上传头像（会自动更新当前登录用户的头像）
export function uploadAvatar(formData) {
  return request({
    url: '/upload/avatar',
    method: 'post',
    data: formData
  })
}
