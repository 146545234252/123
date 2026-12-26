import request from './request'

/** 用户列表项（与后端 User 实体对应） */
export interface UserItem {
  id: number
  username: string
  realname: string
  /** 密码（MD5 密文，由管理/详情接口返回，用于列表展示） */
  password?: string
  role: number
  roleName?: string
  status: number
}

/** 用户分页查询参数（与后端 UserController#list 对应） */
export interface UserQuery {
  page: number
  pageSize: number
  username?: string
  realname?: string
  role?: number
  status?: number
}

/** 后端分页返回结构 */
export interface PageResult<T> {
  page: number
  pageSize: number
  total: number
  rows: T[]
}

/** 新增/编辑用户提交参数（与后端 UserDTO 对应） */
export interface UserPayload {
  id?: number
  username: string
  realname: string
  password?: string
  role: number
  status: number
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

/** 登录提交参数（与后端 LoginDTO 对应） */
export interface LoginPayload {
  username: string
  password: string
}

/** 用户登录：成功返回用户信息（含 role / roleName） */
export function loginUser(payload: LoginPayload) {
  return unwrap<UserItem>(request.post('/user/login', payload))
}

/** 分页查询用户列表 */
export function getUsers(params: UserQuery) {
  return unwrap<PageResult<UserItem>>(request.get('/user', { params }))
}

/** 校验用户名是否已存在：true=已存在 */
export function checkUsername(username: string) {
  return unwrap<boolean>(request.get('/user/check', { params: { username } }))
}

/** 根据 id 查询用户详情 */
export function getUserDetail(id: number) {
  return unwrap<UserItem>(request.get(`/user/${id}`))
}

/** 新增用户 */
export function createUser(payload: UserPayload) {
  return unwrap<void>(request.post('/user', payload))
}

/** 修改用户（密码留空表示不修改） */
export function updateUser(payload: UserPayload) {
  return unwrap<void>(request.put('/user', payload))
}

/** 删除用户 */
export function deleteUser(id: number) {
  return unwrap<void>(request.delete(`/user/${id}`))
}
