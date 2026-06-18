import request from '@/utils/request'

// 获取公告列表
export function getNotices(params) {
  return request({
    url: '/notice/list',
    method: 'get',
    params
  })
}

// 获取所有公告（管理员用，包括草稿）
export function getAdminNotices() {
  return request({
    url: '/notice/admin/list',
    method: 'get'
  })
}

// 搜索公告
export function searchNotices(title) {
  return request({
    url: '/notice/search',
    method: 'get',
    params: { title }
  })
}

// 获取公告详情
export function getNoticeById(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}

// 创建公告
export function createNotice(data) {
  return request({
    url: '/notice/add',
    method: 'post',
    data
  })
}

// 更新公告
export function updateNotice(data) {
  return request({
    url: '/notice/update',
    method: 'put',
    data
  })
}

// 删除公告
export function deleteNotice(id) {
  return request({
    url: `/notice/delete/${id}`,
    method: 'delete'
  })
}

// 更新置顶状态
export function updateTopStatus(id, isTop) {
  return request({
    url: '/notice/top',
    method: 'put',
    data: { id, isTop }
  })
}

// 更新公告状态
export function updateNoticeStatus(id, status) {
  return request({
    url: '/notice/status',
    method: 'put',
    data: { id, status }
  })
}
