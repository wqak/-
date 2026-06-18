import request from '@/utils/request'

// 获取评论列表（按公告ID）
export function getComments(noticeId) {
  return request({
    url: `/comment/list/${noticeId}`,
    method: 'get'
  })
}

// 获取所有评论（管理员用）
export function getAllComments() {
  return request({
    url: '/comment/all',
    method: 'get'
  })
}

// 发表评论
export function createComment(data) {
  return request({
    url: '/comment/add',
    method: 'post',
    data
  })
}

// 删除评论（逻辑删除）
export function deleteComment(id) {
  return request({
    url: `/comment/delete/${id}`,
    method: 'delete'
  })
}

// 获取我的评论列表
export function getMyComments() {
  return request({
    url: '/comment/my',
    method: 'get'
  })
}

// 获取我的评论列表（含公告标题和分类）
export function getMyCommentsWithNotice() {
  return request({
    url: '/comment/my/details',
    method: 'get'
  })
}
