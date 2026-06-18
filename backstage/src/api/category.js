import request from '@/utils/request'

// 获取分类列表
export function getCategories() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

// 创建分类
export function createCategory(data) {
  return request({
    url: '/category/add',
    method: 'post',
    data
  })
}

// 更新分类
export function updateCategory(data) {
  return request({
    url: '/category/update',
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id) {
  return request({
    url: `/category/delete/${id}`,
    method: 'delete'
  })
}
