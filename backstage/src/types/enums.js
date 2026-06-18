/**
 * 枚举常量定义
 */

/** 用户角色 */
export const UserRole = {
  STUDENT: 0,
  ADMIN: 1,

  /** 获取角色显示文本 */
  getLabel(role) {
    const map = { 0: '学生', 1: '管理员' }
    return map[role] || '未知'
  },

  /** 获取角色标识（用于存储） */
  getKey(role) {
    return role === 1 ? 'admin' : 'student'
  }
}

/** 公告状态 */
export const NoticeStatus = {
  DRAFT: 0,
  PUBLISHED: 1,
  ARCHIVED: 2,

  getLabel(status) {
    const map = { 0: '草稿', 1: '已发布', 2: '已归档' }
    return map[status] || '未知'
  },

  getType(status) {
    const map = { 0: 'info', 1: 'success', 2: 'warning' }
    return map[status] || 'info'
  }
}

/** 通知类型 */
export const NotificationType = {
  COMMENT: 'comment',
  REPLY: 'reply',
  SYSTEM: 'system',

  getLabel(type) {
    const map = { comment: '评论通知', reply: '回复通知', system: '系统通知' }
    return map[type] || '未知'
  }
}

/** HTTP 状态码 */
export const HttpStatus = {
  SUCCESS: 200,
  BAD_REQUEST: 400,
  UNAUTHORIZED: 401,
  FORBIDDEN: 403,
  NOT_FOUND: 404,
  INTERNAL_ERROR: 500
}

/** API 路径前缀 */
export const ApiPrefix = '/api/v1'
