/** 将后端 LocalDateTime 字符串（2026-12-26T11:30:00）格式化为 2026-12-26 11:30 */
export function formatDateTime(value?: string | null): string {
  if (!value) {
    return '-'
  }
  const text = String(value).replace('T', ' ')
  return text.length >= 16 ? text.slice(0, 16) : text
}

/** 仅保留日期部分：2026-12-26 */
export function formatDate(value?: string | null): string {
  if (!value) {
    return '-'
  }
  return String(value).slice(0, 10)
}
