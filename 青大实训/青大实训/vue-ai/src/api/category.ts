import request from './request'

/** 分类列表项（与后端 Category 实体对应） */
export interface CategoryItem {
  id: number
  name: string
  sort: number
  bookCount?: number
  createTime: string
  updateTime: string
}

/** 分类新增/编辑提交参数（与后端 CategoryDTO 对应） */
export interface CategoryPayload {
  id?: number
  name: string
  sort: number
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

/** 查询全部分类（按 sort 升序，附带各分类图书种数） */
export function getCategories() {
  return unwrap<CategoryItem[]>(request.get('/category'))
}

/** 新增分类（管理员） */
export function createCategory(payload: CategoryPayload) {
  return unwrap<void>(request.post('/category', payload))
}

/** 编辑分类（管理员） */
export function updateCategory(payload: CategoryPayload) {
  return unwrap<void>(request.put('/category', payload))
}

/** 删除分类（管理员，逻辑删除） */
export function deleteCategory(id: number) {
  return unwrap<void>(request.delete(`/category/${id}`))
}
