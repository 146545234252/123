export interface CurrentUser {
  id: number
  username: string
  realname: string
  role: number
  roleName?: string
}

const STORAGE_USER_KEY = 'nct_user'
const STORAGE_ASSISTANT_ACCOUNT = 'nct_assistant_account'

/** 读取当前登录用户（未登录或数据损坏返回 null） */
export function getCurrentUser(): CurrentUser | null {
  try {
    const raw = localStorage.getItem(STORAGE_USER_KEY)
    if (!raw) {
      return null
    }
    const user = JSON.parse(raw) as CurrentUser
    if (!user || typeof user.username !== 'string' || !user.username.trim()) {
      return null
    }
    return user
  } catch {
    return null
  }
}

/** 登录成功写入登录态，同时同步智慧助手账号 */
export function setCurrentUser(user: CurrentUser) {
  localStorage.setItem(STORAGE_USER_KEY, JSON.stringify({
    id: user.id,
    username: user.username,
    realname: user.realname,
    role: user.role,
    roleName: user.roleName,
  }))
  localStorage.setItem(STORAGE_ASSISTANT_ACCOUNT, user.username.trim())
}

/** 退出登录清除登录态与助手账号记忆 */
export function clearCurrentUser() {
  localStorage.removeItem(STORAGE_USER_KEY)
  localStorage.removeItem(STORAGE_ASSISTANT_ACCOUNT)
}

/** 是否管理员（role=1；2 商家 / 3 用户均按普通用户处理） */
export function isAdminUser(user: CurrentUser | null = getCurrentUser()): boolean {
  return !!user && Number(user.role) === 1
}
