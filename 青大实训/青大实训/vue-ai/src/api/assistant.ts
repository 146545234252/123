import request, { API_BASE_URL } from './request'

/** 智慧助手账号 */
export interface AssistantAccount {
  id?: number
  account: string
  displayName: string
  createdAt?: string
}

/** 智慧助手会话 */
export interface AssistantSession {
  id: number
  account: string
  title: string
  createdAt: string
  updatedAt: string
  messageCount?: number
}

/** 持久化的消息 */
export interface AssistantMessage {
  id: number
  sessionId: number
  account: string
  role: 'user' | 'assistant'
  content: string
  status: 'done' | 'stopped'
  createdAt: string
}

/** 发往流式接口的历史上下文消息 */
export interface ChatHistoryItem {
  role: 'user' | 'assistant'
  content: string
}

/** 流式对话请求体 */
export interface ChatStreamPayload {
  message: string
  account: string
  sessionId: number
  history: ChatHistoryItem[]
}

export interface SaveMessagePayload {
  account: string
  role: 'user' | 'assistant'
  content: string
  status?: 'done' | 'stopped'
}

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

/** 获取智慧助手账号列表 */
export function getAssistantAccounts() {
  return unwrap<AssistantAccount[]>(request.get('/assistant/accounts'))
}

/** 创建/确保账号存在（登录账号首次进入助手时使用） */
export function ensureAssistantAccount(account: string, displayName?: string) {
  return unwrap<AssistantAccount>(
    request.post('/assistant/accounts', { account, displayName: displayName || account })
  )
}

/** 获取指定账号的会话列表 */
export function getAssistantSessions(account: string) {
  return unwrap<AssistantSession[]>(request.get('/assistant/sessions', { params: { account } }))
}

/** 新建会话 */
export function createAssistantSession(account: string, title = '新对话') {
  return unwrap<AssistantSession>(request.post('/assistant/sessions', { account, title }))
}

/** 获取会话的历史消息 */
export function getAssistantMessages(sessionId: number, account: string) {
  return unwrap<AssistantMessage[]>(
    request.get(`/assistant/sessions/${sessionId}/messages`, { params: { account } })
  )
}

/** 保存一条消息 */
export function saveAssistantMessage(sessionId: number, payload: SaveMessagePayload) {
  return unwrap<AssistantMessage>(request.post(`/assistant/sessions/${sessionId}/messages`, payload))
}

/** 删除会话及其消息 */
export function deleteAssistantSession(sessionId: number, account: string) {
  return unwrap<void>(request.delete(`/assistant/sessions/${sessionId}`, { params: { account } }))
}

export interface StreamHandlers {
  signal?: AbortSignal
  onDelta: (delta: string) => void
}

function createAbortError() {
  const error = new Error('请求已取消')
  error.name = 'AbortError'
  return error
}

/**
 * 调用后端预留的 AI 流式接口（POST /ai/generateStream）
 * 请求体携带账号、会话 ID、历史上下文；解析 SSE 事件：
 * message -> {"content":"片段"}，done -> {"done":true}，error -> {"message":"错误"}
 */
export async function streamAssistantChat(
  payload: ChatStreamPayload,
  handlers: StreamHandlers
): Promise<void> {
  let response: Response
  try {
    response = await fetch(`${API_BASE_URL}/ai/generateStream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'text/event-stream',
      },
      body: JSON.stringify(payload),
      signal: handlers.signal,
    })
  } catch (error) {
    if ((error as Error)?.name === 'AbortError' || handlers.signal?.aborted) {
      throw createAbortError()
    }
    throw new Error('无法连接 AI 服务，请检查后端服务是否已启动')
  }

  if (!response.ok) {
    throw new Error(`AI 服务请求失败（${response.status}），请稍后重试`)
  }

  const contentType = response.headers.get('content-type') || ''
  if (!contentType.includes('text/event-stream')) {
    // 参数校验失败或服务异常时后端返回 ResultVO JSON
    const text = await response.text()
    let message = 'AI 服务暂时不可用，请稍后重试'
    try {
      const json = JSON.parse(text)
      if (json && typeof json.message === 'string' && json.message) {
        message = json.message
      }
    } catch {
      // 非 JSON 响应使用默认提示
    }
    throw new Error(message)
  }

  if (!response.body) {
    throw new Error('当前浏览器不支持流式响应')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''
  let completed = false

  const processEvent = (rawEvent: string) => {
    let eventName = 'message'
    const dataLines: string[] = []
    for (const line of rawEvent.split(/\r?\n/)) {
      if (!line || line.startsWith(':')) {
        continue
      }
      if (line.startsWith('event:')) {
        eventName = line.slice(6).trim()
      } else if (line.startsWith('data:')) {
        dataLines.push(line.slice(5).trimStart())
      }
    }
    if (!dataLines.length) {
      return
    }
    const dataText = dataLines.join('\n').trim()
    if (eventName === 'done' || dataText === '[DONE]') {
      completed = true
      return
    }
    if (eventName === 'error') {
      let message = 'AI 服务暂时不可用，请稍后重试'
      try {
        const obj = JSON.parse(dataText)
        if (obj && typeof obj.message === 'string' && obj.message) {
          message = obj.message
        }
      } catch {
        // 使用默认错误文案
      }
      throw new Error(message)
    }
    if (!dataText) {
      return
    }
    try {
      const obj = JSON.parse(dataText)
      const content = obj && typeof obj.content === 'string' ? obj.content : ''
      if (content) {
        handlers.onDelta(content)
      }
    } catch {
      // 兼容纯文本 data 片段
      handlers.onDelta(dataText)
    }
  }

  const drainBuffer = () => {
    const boundary = /\r?\n\r?\n/
    let match = boundary.exec(buffer)
    while (match && !completed) {
      const rawEvent = buffer.slice(0, match.index)
      buffer = buffer.slice(match.index + match[0].length)
      processEvent(rawEvent)
      match = boundary.exec(buffer)
    }
  }

  try {
    while (!completed) {
      let result: ReadableStreamReadResult<Uint8Array>
      try {
        result = await reader.read()
      } catch (error) {
        if ((error as Error)?.name === 'AbortError' || handlers.signal?.aborted) {
          throw createAbortError()
        }
        throw new Error('流式响应中断，请重试')
      }
      if (result.done) {
        break
      }
      buffer += decoder.decode(result.value, { stream: true })
      drainBuffer()
    }
    if (!completed) {
      buffer += decoder.decode()
      if (buffer.trim()) {
        processEvent(buffer)
      }
    }
  } finally {
    try {
      await reader.cancel()
    } catch {
      try {
        reader.releaseLock()
      } catch {
        // 忽略释放异常
      }
    }
  }

  if (!completed) {
    if (handlers.signal?.aborted) {
      throw createAbortError()
    }
    throw new Error('生成未完成，连接已断开，请重试')
  }
}
