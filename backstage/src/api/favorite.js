import request from '@/utils/request'

// 添加收藏
export function addFavorite(noticeId) {
  return request({
    url: '/favorite/add',
    method: 'post',
    data: { noticeId }
  })
}

// 取消收藏
export function removeFavorite(noticeId) {
  return request({
    url: '/favorite/remove',
    method: 'delete',
    params: { noticeId }
  })
}

// 获取我的收藏
export function getMyFavorites() {
  return request({
    url: '/favorite/my',
    method: 'get'
  })
}

// 获取我的收藏（含公告详情）
export function getMyFavoritesWithNotice() {
  return request({
    url: '/favorite/my/details',
    method: 'get'
  })
}

// 检查是否已收藏
export function checkFavorite(noticeId) {
  return request({
    url: '/favorite/check',
    method: 'get',
    params: { noticeId }
  })
}

// 获取收藏数
export function getFavoriteCount(noticeId) {
  return request({
    url: '/favorite/count',
    method: 'get',
    params: { noticeId }
  })
}
