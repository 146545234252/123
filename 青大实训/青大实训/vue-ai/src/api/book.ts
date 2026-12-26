import request from './request'

/** 图书列表项（与后端 Book 实体对应） */
export interface BookItem {
  id: number
  bookNo: string
  title: string
  author: string
  publisher: string
  isbn: string
  categoryId: number
  categoryName?: string
  totalStock: number
  availableStock: number
  cover: string
  description: string
  createTime: string
  updateTime: string
}

/** 图书分页查询参数（与后端 BookController#list 对应） */
export interface BookQuery {
  page: number
  pageSize: number
  searchField?: 'title' | 'bookNo' | 'author' | 'isbn'
  keyword?: string
  categoryId?: number
  stockState?: number
}

/** 图书新增/编辑提交参数（与后端 BookDTO 对应） */
export interface BookPayload {
  id?: number
  bookNo: string
  title: string
  author: string
  publisher: string
  isbn: string
  categoryId: number
  totalStock: number
  cover?: string
  description?: string
}

/** Excel 导入结果（与后端 BookImportResultVO 对应） */
export interface BookImportResult {
  total: number
  successCount: number
  failCount: number
  errors: string[]
}

/** 分类维度统计 */
export interface CategoryStat {
  categoryId: number
  categoryName: string
  bookCount: number
  totalStock: number
  availableStock: number
}

/** 图书借阅热度 */
export interface HotBook {
  bookId: number
  bookNo: string
  title: string
  borrowCount: number
  borrowingCount: number
}

/** 图书统计（与后端 BookStatisticsVO 对应） */
export interface BookStatistics {
  bookTypeCount: number
  totalStock: number
  availableStock: number
  borrowedStock: number
  categoryCount: number
  borrowTotal: number
  borrowingCount: number
  overdueCount: number
  returnedCount: number
  categoryStats: CategoryStat[]
  hotBooks: HotBook[]
}

/** 后端分页返回结构 */
export interface PageResult<T> {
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

/** 分页查询图书列表 */
export function getBooks(params: BookQuery) {
  return unwrap<PageResult<BookItem>>(request.get('/book', { params }))
}

/** 查询图书详情 */
export function getBookDetail(id: number) {
  return unwrap<BookItem>(request.get(`/book/${id}`))
}

/** 新增图书（管理员） */
export function createBook(payload: BookPayload) {
  return unwrap<void>(request.post('/book', payload))
}

/** 编辑图书（管理员） */
export function updateBook(payload: BookPayload) {
  return unwrap<void>(request.put('/book', payload))
}

/** 删除图书（管理员，逻辑删除） */
export function deleteBook(id: number) {
  return unwrap<void>(request.delete(`/book/${id}`))
}

/** 查询图书统计 */
export function getBookStatistics() {
  return unwrap<BookStatistics>(request.get('/book/statistics'))
}

/** Excel 批量导入图书（管理员） */
export function importBooks(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return unwrap<BookImportResult>(
    request.post('/book/import', formData, { timeout: 60000 })
  )
}

/** 下载图书导入模板（管理员） */
export async function downloadBookTemplate(): Promise<Blob> {
  const res = await request.get('/book/import-template', { responseType: 'blob' })
  return res.data as Blob
}
