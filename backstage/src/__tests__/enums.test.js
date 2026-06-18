import { UserRole, NoticeStatus, NotificationType, HttpStatus, ApiPrefix } from '@/types/enums'

describe('UserRole', () => {
  it('should return correct label', () => {
    expect(UserRole.getLabel(0)).toBe('学生')
    expect(UserRole.getLabel(1)).toBe('管理员')
    expect(UserRole.getLabel(99)).toBe('未知')
  })

  it('should return correct key', () => {
    expect(UserRole.getKey(1)).toBe('admin')
    expect(UserRole.getKey(0)).toBe('student')
  })
})

describe('NoticeStatus', () => {
  it('should return correct label and type', () => {
    expect(NoticeStatus.getLabel(0)).toBe('草稿')
    expect(NoticeStatus.getLabel(1)).toBe('已发布')
    expect(NoticeStatus.getLabel(2)).toBe('已归档')

    expect(NoticeStatus.getType(0)).toBe('info')
    expect(NoticeStatus.getType(1)).toBe('success')
  })
})

describe('NotificationType', () => {
  it('should return correct label', () => {
    expect(NotificationType.getLabel('comment')).toBe('评论通知')
    expect(NotificationType.getLabel('reply')).toBe('回复通知')
    expect(NotificationType.getLabel('system')).toBe('系统通知')
    expect(NotificationType.getLabel('unknown')).toBe('未知')
  })
})

describe('HttpStatus', () => {
  it('should have correct status codes', () => {
    expect(HttpStatus.SUCCESS).toBe(200)
    expect(HttpStatus.UNAUTHORIZED).toBe(401)
    expect(HttpStatus.FORBIDDEN).toBe(403)
    expect(HttpStatus.INTERNAL_ERROR).toBe(500)
  })
})

describe('ApiPrefix', () => {
  it('should be /api/v1', () => {
    expect(ApiPrefix).toBe('/api/v1')
  })
})
