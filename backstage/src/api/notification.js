import request from '@/utils/request'

// 获取通知列表
export function getNotifications() {
  return request({
    url: '/notification/list',
    method: 'get'
  })
}

// 获取未读数量
export function getUnreadCount() {
  return request({
    url: '/notification/unread',
    method: 'get'
  })
}

// 标记已读
export function markAsRead(id) {
  return request({
    url: `/notification/read/${id}`,
    method: 'put'
  })
}

// 全部标记已读
export function markAllRead() {
  return request({
    url: '/notification/readAll',
    method: 'put'
  })
}

// 删除单条通知
export function deleteNotification(id) {
  return request({
    url: `/notification/${id}`,
    method: 'delete'
  })
}

// 清空所有通知
export function clearNotifications() {
  return request({
    url: '/notification/clear',
    method: 'delete'
  })
}
