import request from './request'

/** 借阅记录列表项（与后端 BorrowRecord 实体对应） */
export interface BorrowRecordItem {
  id: number
  bookId: number
  bookNo: string
  bookTitle: string
  userId: number
  username: string
  borrowTime: string
  dueTime: string
  returnTime: string | null
  status: number
  overdue: number
  overdueDays?: number
  createTime: string
}

/** 借阅记录分页查询参数（与后端 BorrowController#list 对应） */
export interface BorrowQuery {
  page: number
  pageSize: number
  searchField?: 'bookTitle' | 'bookNo' | 'username'
  keyword?: string
  status?: number
  overdue?: number
  bookId?: number
}

/** 后端分页返回结构 */
export interface BorrowPageResult<T> {
  page: number
  pageSize: number
  total: number
  rows: T[]
}

/** 后端统一响应结构 */
interface ApiResult<T> {
  code: number
  message: string
  data: T
}

/** 校验业务状态码，code 不为 200 时抛出后端返回的提示信息 */
async function unwrap<T>(promise: Promise<{ data: ApiResult<T> }>): Promise<T> {
  const { data: res } = await promise
  if (!res || res.code !== 200) {
    throw new Error(res?.message || '操作失败，请稍后重试')
  }
  return res.data
}

/** 分页查询借阅记录（管理员看全部，普通用户仅看自己的） */
export function getBorrowRecords(params: BorrowQuery) {
  return unwrap<BorrowPageResult<BorrowRecordItem>>(request.get('/borrow', { params }))
}

/** 借阅图书（当前登录用户本人借阅） */
export function borrowBook(bookId: number) {
  return unwrap<void>(request.post('/borrow', { bookId }))
}

/** 归还图书（管理员可归还任意记录，普通用户仅可归还本人记录） */
export function returnBook(id: number) {
  return unwrap<void>(request.put(`/borrow/${id}/return`))
}
