/**
 * API 类型定义（JSDoc）
 *
 * @typedef {Object} ApiResult
 * @property {number} code - 状态码（200=成功）
 * @property {string} message - 提示信息
 * @property {*} data - 响应数据
 * @property {number} timestamp - 时间戳
 *
 * @typedef {Object} LoginRequest
 * @property {string} stuNo - 学号/账号
 * @property {string} password - 密码
 *
 * @typedef {Object} LoginResponse
 * @property {string} token - JWT token
 * @property {UserInfo} user - 用户信息
 *
 * @typedef {Object} UserInfo
 * @property {number} id - 用户ID
 * @property {string} stuNo - 学号
 * @property {string} name - 姓名
 * @property {number} role - 角色（1=管理员, 0=学生）
 * @property {string} [avatar] - 头像URL
 *
 * @typedef {Object} NoticeInfo
 * @property {number} id - 公告ID
 * @property {string} title - 标题
 * @property {string} content - 内容
 * @property {number} categoryId - 分类ID
 * @property {string} categoryName - 分类名称
 * @property {number} status - 状态
 * @property {number} authorId - 作者ID
 * @property {string} authorName - 作者姓名
 * @property {number} viewCount - 浏览次数
 * @property {string} createTime - 创建时间
 * @property {string} updateTime - 更新时间
 *
 * @typedef {Object} PageResponse
 * @property {Array} list - 数据列表
 * @property {number} total - 总记录数
 * @property {number} page - 当前页码
 * @property {number} pageSize - 每页大小
 * @property {number} totalPages - 总页数
 *
 * @typedef {Object} CommentInfo
 * @property {number} id - 评论ID
 * @property {number} noticeId - 公告ID
 * @property {string} content - 评论内容
 * @property {number} userId - 用户ID
 * @property {string} userName - 用户名
 * @property {string} userStuNo - 用户学号
 * @property {string} [avatar] - 用户头像
 * @property {number} [parentId] - 父评论ID
 * @property {number} isDelete - 是否删除
 * @property {string} createTime - 创建时间
 * @property {CommentInfo[]} [replies] - 子回复列表
 *
 * @typedef {Object} CategoryInfo
 * @property {number} id - 分类ID
 * @property {string} name - 分类名称
 * @property {number} sort - 排序
 * @property {number} status - 状态
 *
 * @typedef {Object} NotificationInfo
 * @property {number} id - 通知ID
 * @property {number} userId - 接收用户ID
 * @property {string} type - 通知类型
 * @property {string} title - 通知标题
 * @property {string} content - 通知内容
 * @property {number} isRead - 是否已读
 * @property {string} createTime - 创建时间
 */

export default {}
