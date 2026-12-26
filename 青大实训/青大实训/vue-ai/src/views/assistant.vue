<template>
  <div class="assistant-page" :class="{ 'sidebar-open': sidebarOpen }">
    <!-- 移动端遮罩 -->
    <div class="sidebar-mask" @click="sidebarOpen = false"></div>

    <!-- 左侧：账号 + 会话列表 -->
    <aside class="session-side">
      <div class="side-head">
        <div class="side-brand">
          <span class="brand-dot"></span>
          <div>
            <strong>AI COPILOT</strong>
            <small>智慧助手 · 多轮对话</small>
          </div>
        </div>
        <button class="icon-btn mobile-close" aria-label="关闭会话列表" @click="sidebarOpen = false">
          <el-icon><Close /></el-icon>
        </button>
      </div>

      <div class="account-box">
        <div class="field-label">
          <span>ACCOUNT</span>
          <em>数据按账号隔离</em>
        </div>
        <el-select
          :model-value="currentAccount"
          :loading="accountsLoading"
          :disabled="accountsLoading || !accounts.length"
          placeholder="请选择账号"
          class="account-select"
          @change="handleAccountChange"
        >
          <el-option
            v-for="item in accounts"
            :key="item.account"
            :label="`${item.displayName} · ${item.account}`"
            :value="item.account"
          ></el-option>
        </el-select>
      </div>

      <button class="new-chat-btn" :disabled="!currentAccount || creatingSession" @click="newConversation">
        <el-icon v-if="creatingSession" class="is-loading"><Loading /></el-icon>
        <el-icon v-else><Plus /></el-icon>
        <span>新建对话</span>
        <em>NEW CHAT</em>
      </button>

      <div class="session-list-head">
        <span>会话记录</span>
        <b>{{ sessions.length }}</b>
      </div>

      <div class="session-list" v-loading="sessionsLoading" element-loading-text="加载会话中...">
        <div v-if="sessionsError" class="side-error">
          <span>{{ sessionsError }}</span>
          <button class="mini-btn" @click="loadSessions(currentAccount)">重试</button>
        </div>
        <template v-else-if="sessions.length">
          <div
            v-for="session in sessions"
            :key="session.id"
            class="session-item"
            :class="{ active: session.id === currentSessionId }"
            @click="selectSession(session)"
          >
            <div class="session-main">
              <div class="session-title">{{ session.title || '新对话' }}</div>
              <div class="session-meta">
                <span>{{ formatSessionTime(session.updatedAt) }}</span>
                <i></i>
                <span>{{ session.messageCount ?? 0 }} 条消息</span>
              </div>
            </div>
            <button class="session-del" title="删除会话" @click.stop="deleteSessionItem(session)">
              <el-icon><Delete /></el-icon>
            </button>
          </div>
        </template>
        <div v-else-if="!sessionsLoading" class="side-empty">
          <span class="side-empty-mark">NO CHAT</span>
          <p>还没有会话记录<br />点击上方“新建对话”开始</p>
        </div>
      </div>

      <div class="side-foot">
        <span>NCT-127 / AI HUB</span>
        <span>V1.0</span>
      </div>
    </aside>

    <!-- 右侧：对话区域 -->
    <section class="chat-panel">
      <header class="chat-head">
        <button class="icon-btn mobile-menu" aria-label="打开会话列表" @click="sidebarOpen = true">
          <el-icon><Fold /></el-icon>
        </button>
        <div class="chat-title-wrap">
          <div class="chat-title-line">
            <span class="chat-title-mark"></span>
            <h2>{{ currentSession ? currentSession.title : '智慧助手' }}</h2>
          </div>
          <div class="chat-sub">
            <span>ACCOUNT // {{ currentAccount || '未选择' }}</span>
            <span class="dot"></span>
            <span>{{ generating ? '正在生成回复...' : '在线 · 随时待命' }}</span>
          </div>
        </div>
        <div class="chat-head-right">
          <span class="status-chip" :class="{ busy: generating }">
            <i></i>{{ generating ? 'GENERATING' : 'READY' }}
          </span>
        </div>
      </header>

      <!-- 账号初始化状态 -->
      <div v-if="accountsLoading" class="chat-state">
        <div class="state-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>正在初始化智慧助手...</span>
        </div>
      </div>
      <div v-else-if="accountsError" class="chat-state">
        <div class="state-card">
          <el-icon class="state-icon"><WarningFilled /></el-icon>
          <h3>加载账号失败</h3>
          <p>{{ accountsError }}</p>
          <button class="sticker-btn primary" @click="initAccounts">重新加载</button>
        </div>
      </div>

      <template v-else>
        <div ref="messageListRef" class="message-list" @scroll="handleMessageScroll">
          <div v-if="messagesError" class="state-card inline">
            <el-icon class="state-icon"><WarningFilled /></el-icon>
            <h3>历史记录加载失败</h3>
            <p>{{ messagesError }}</p>
            <button class="sticker-btn primary" @click="reloadCurrentMessages">重新加载</button>
          </div>

          <div v-else-if="messagesLoading" class="messages-loading">
            <span class="typing-dots"><span></span><span></span><span></span></span>
            <em>正在加载历史消息...</em>
          </div>

          <div v-else-if="!messages.length" class="chat-empty">
            <div class="town-illustration" aria-hidden="true">
              <svg viewBox="0 0 260 170" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="198" cy="42" r="26" fill="#F3E9D2" />
                <circle cx="198" cy="42" r="17" fill="#F8F0DE" />
                <path d="M52 38c4-10 18-11 24-3 7-4 17 0 17 8H46c-4 0-4-5 0-5z" fill="#FFFFFF" opacity=".85" />
                <path d="M128 24c3-7 13-8 17-2 5-3 12 0 12 6h-31c-3 0-3-4 0-4z" fill="#FFFFFF" opacity=".75" />
                <path d="M8 136c34-26 68-31 102-16 32-19 78-20 122 5 10 6 20 9 28 10v25H8v-24z" fill="#DDE8DF" />
                <path d="M0 150c44-14 88-14 130-2 45 12 86 8 130-8v20H0v-10z" fill="#C8D8CE" opacity=".85" />
                <path d="M74 118l22-19 22 19v26H74v-26z" fill="#FAF8F0" stroke="#627858" stroke-width="2" stroke-linejoin="round" />
                <path d="M69 119l27-23 27 23" stroke="#627858" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" />
                <rect x="91" y="125" width="10" height="13" rx="2.5" fill="#F3E9D2" stroke="#627858" stroke-width="1.5" />
                <path d="M128 126l16-14 16 14v18h-32v-18z" fill="#F3E9D2" stroke="#627858" stroke-width="1.8" stroke-linejoin="round" />
                <path d="M125 127l19-16 19 16" stroke="#627858" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
                <rect x="141" y="131" width="7" height="9" rx="2" fill="#FAF8F0" stroke="#627858" stroke-width="1.3" />
                <path d="M176 144v-20" stroke="#627858" stroke-width="1.8" stroke-linecap="round" />
                <path d="M176 126c-11 0-15-12-8-17 1-9 14-11 18-4 9 2 10 14 2 17-1 4-6 5-12 4z" fill="#AEC3A8" />
                <circle cx="46" cy="141" r="4" fill="#D9B8A8" />
                <circle cx="55" cy="145" r="3" fill="#D9B8A8" opacity=".7" />
                <path d="M28 82c18-8 34 4 52-3 15-6 28-3 38 4" stroke="#8FA592" stroke-width="1.8" stroke-linecap="round" />
                <path d="M42 98c12-5 22 2 34-2" stroke="#8FA592" stroke-width="1.5" stroke-linecap="round" opacity=".65" />
                <path d="M166 72c10-5 20 0 32-4" stroke="#8FA592" stroke-width="1.5" stroke-linecap="round" opacity=".65" />
                <path d="M216 88l20-8-8 14-4-5-8-1z" fill="#FAF8F0" stroke="#627858" stroke-width="1.6" stroke-linejoin="round" />
                <path d="M22 158h28M188 160h22" stroke="#B9C7B7" stroke-width="1.6" stroke-linecap="round" stroke-dasharray="2 7" />
              </svg>
            </div>
            <div class="empty-note">— 慢慢说，我在听 —</div>
            <h3>今天想聊点什么？</h3>
            <p>
              我可以协助你处理客户运营、客户管理与服务中台相关的问题。<br />
              同一账号下的多轮对话会自动保留上下文。
            </p>
            <div class="suggestions">
              <button v-for="item in suggestions" :key="item" @click="sendSuggestion(item)">
                {{ item }}
              </button>
            </div>
            <span class="empty-hint">会话会自动保存在「{{ currentAccount }}」账号下</span>
          </div>

          <template v-else>
            <div
              v-for="msg in messages"
              :key="msg.key"
              class="message-row"
              :class="[msg.role, 'status-' + msg.status]"
            >
              <div class="msg-body">
                <div class="msg-meta">
                  <span class="msg-author">{{ msg.role === 'user' ? 'YOU // 你' : 'NCT AI // 助手' }}</span>
                  <span v-if="msg.createdAt" class="msg-time">{{ formatMessageTime(msg.createdAt) }}</span>
                  <span v-if="msg.role === 'assistant' && msg.status === 'stopped'" class="msg-tag">已停止生成</span>
                  <span v-if="msg.role === 'assistant' && msg.status === 'streaming'" class="msg-tag live">生成中</span>
                </div>
                <div class="msg-bubble">
                  <div v-if="msg.role === 'user'" class="msg-text">{{ msg.content }}</div>
                  <template v-else>
                    <div
                      v-if="msg.content"
                      class="msg-text markdown"
                      v-html="renderMarkdown(msg.content)"
                    ></div>
                    <div v-else-if="msg.status === 'streaming'" class="typing-dots">
                      <span></span><span></span><span></span><em>正在思考...</em>
                    </div>
                    <span v-if="msg.status === 'streaming' && msg.content" class="stream-cursor"></span>
                    <div v-if="msg.status === 'error'" class="msg-error">
                      <el-icon><WarningFilled /></el-icon>
                      <span>{{ msg.error || '生成失败，请重试' }}</span>
                      <button class="retry-btn" :disabled="generating" @click="retryMessage(msg)">
                        <el-icon><RefreshRight /></el-icon>重试
                      </button>
                    </div>
                  </template>
                </div>
                <div v-if="isTrailingUser(msg)" class="trailing-reply">
                  <span>该消息还没有回复</span>
                  <button class="retry-btn" :disabled="generating || messagesLoading" @click="regenerateLastUser">
                    <el-icon><RefreshRight /></el-icon>重新生成
                  </button>
                </div>
              </div>
            </div>
          </template>
        </div>

        <button
          v-if="showScrollBottom && messages.length"
          class="scroll-bottom"
          aria-label="滚动到底部"
          @click="scrollToBottom(true)"
        >
          <el-icon><ArrowDown /></el-icon>
        </button>

        <footer class="composer">
          <div class="composer-box" :class="{ disabled: !currentAccount }">
            <textarea
              ref="inputRef"
              v-model="inputText"
              class="composer-input"
              rows="1"
              maxlength="4000"
              :disabled="!currentAccount"
              :placeholder="generating ? '回复生成中，可继续输入下一条消息...' : '输入你的问题，Enter 发送，Shift + Enter 换行'"
              @input="resizeComposer"
              @keydown="handleComposerKeydown"
            ></textarea>
            <div class="composer-actions">
              <span class="composer-count">{{ inputText.length }}/4000</span>
              <button v-if="generating" class="composer-btn stop" @click="stopActiveStream">
                <el-icon><VideoPause /></el-icon><span>停止生成</span>
              </button>
              <button
                v-else
                class="composer-btn send"
                :disabled="!inputText.trim() || !currentAccount || creatingSession"
                @click="sendMessage"
              >
                <el-icon><Promotion /></el-icon><span>发送</span>
              </button>
            </div>
          </div>
          <div class="composer-foot">
            <span>/// AI 生成内容仅供参考，请结合实际业务判断</span>
            <span>{{ currentAccount ? 'ACCOUNT: ' + currentAccount : 'NO ACCOUNT' }}</span>
          </div>
        </footer>
      </template>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowDown,
  Close,
  Delete,
  Fold,
  Loading,
  Plus,
  Promotion,
  RefreshRight,
  VideoPause,
  WarningFilled,
} from '@element-plus/icons-vue'
import { renderMarkdown } from '@/utils/markdown'
import {
  createAssistantSession,
  deleteAssistantSession,
  ensureAssistantAccount,
  getAssistantAccounts,
  getAssistantMessages,
  getAssistantSessions,
  saveAssistantMessage,
  streamAssistantChat,
} from '@/api/assistant'
import type { AssistantAccount, AssistantSession, ChatHistoryItem } from '@/api/assistant'

type MessageStatus = 'done' | 'streaming' | 'stopped' | 'error'

interface UiMessage {
  key: string
  id?: number
  role: 'user' | 'assistant'
  content: string
  status: MessageStatus
  createdAt?: string
  error?: string
}

const STORAGE_ACCOUNT = 'nct_assistant_account'
const STORAGE_SESSION_PREFIX = 'nct_assistant_session_'
const MAX_HISTORY = 20

const suggestions = [
  '帮我梳理本周客户反馈的高频问题',
  '为新客户设计一套首访回访话术',
  '如何对客户做分层运营？',
  '总结服务中台常见的响应超时原因',
]

const accounts = ref<AssistantAccount[]>([])
const accountsLoading = ref(true)
const accountsError = ref('')
const currentAccount = ref('')

const sessions = ref<AssistantSession[]>([])
const sessionsLoading = ref(false)
const sessionsError = ref('')
const currentSessionId = ref<number | null>(null)
const creatingSession = ref(false)

const messages = ref<UiMessage[]>([])
const messagesLoading = ref(false)
const messagesError = ref('')

const inputText = ref('')
const generating = ref(false)
const sidebarOpen = ref(false)
const autoScroll = ref(true)
const showScrollBottom = ref(false)

const messageListRef = ref<HTMLElement>()
const inputRef = ref<HTMLTextAreaElement>()

let keySeed = 0
let sessionLoadSeq = 0
let messageLoadSeq = 0
let activeController: AbortController | null = null

const currentSession = computed(
  () => sessions.value.find((item) => item.id === currentSessionId.value) || null
)

const nextKey = () => `local-${Date.now()}-${++keySeed}`

const errorText = (error: unknown, fallback: string) => {
  if (error instanceof Error && error.message) {
    return error.message
  }
  return fallback
}

const updateMessageByKey = (key: string, patch: Partial<UiMessage>) => {
  const target = messages.value.find((item) => item.key === key)
  if (target) {
    Object.assign(target, patch)
  }
}

const removeMessageByKey = (key: string) => {
  messages.value = messages.value.filter((item) => item.key !== key)
}

const toUiMessage = (item: {
  id: number
  role: 'user' | 'assistant'
  content: string
  status: string
  createdAt?: string
}): UiMessage => ({
  key: `msg-${item.id}`,
  id: item.id,
  role: item.role,
  content: item.content,
  status: item.status === 'stopped' ? 'stopped' : 'done',
  createdAt: item.createdAt,
})

const pad = (value: number) => (value < 10 ? `0${value}` : `${value}`)

const formatSessionTime = (value?: string) => {
  if (!value) {
    return ''
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return ''
  }
  const now = new Date()
  const sameDay =
    date.getFullYear() === now.getFullYear() &&
    date.getMonth() === now.getMonth() &&
    date.getDate() === now.getDate()
  const time = `${pad(date.getHours())}:${pad(date.getMinutes())}`
  if (sameDay) {
    return time
  }
  if (date.getFullYear() === now.getFullYear()) {
    return `${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${time}`
  }
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

const formatMessageTime = (value?: string) => {
  if (!value) {
    return ''
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return ''
  }
  return `${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const buildLocalTitle = (content: string) => {
  const singleLine = content.replace(/\s+/g, ' ').trim()
  return singleLine.length <= 20 ? singleLine : `${singleLine.slice(0, 20)}…`
}

const confirmAction = (title: string, message: string, confirmButtonText = '确定') =>
  ElMessageBox.confirm(message, title, {
    confirmButtonText,
    cancelButtonText: '取消',
    type: 'warning',
  })

/* ---------------- 数据加载 ---------------- */
const initAccounts = async () => {
  accountsLoading.value = true
  accountsError.value = ''
  try {
    let list = await getAssistantAccounts()
    const saved = (localStorage.getItem(STORAGE_ACCOUNT) || '').trim()
    if (saved && !list.some((item) => item.account === saved)) {
      try {
        const created = await ensureAssistantAccount(saved, saved)
        list = [...list, created]
      } catch {
        // 账号创建失败时回退到已有账号
      }
    }
    accounts.value = list
    if (!list.length) {
      currentAccount.value = ''
      accountsError.value = '暂无可用账号，请检查后端初始化脚本是否执行'
      return
    }
    const preferred = list.find((item) => item.account === saved) || list[0]
    currentAccount.value = preferred.account
    localStorage.setItem(STORAGE_ACCOUNT, preferred.account)
    await loadSessions(preferred.account)
  } catch (error) {
    accountsError.value = errorText(error, '加载账号列表失败')
  } finally {
    accountsLoading.value = false
  }
}

const loadSessions = async (account: string) => {
  if (!account) {
    sessions.value = []
    currentSessionId.value = null
    messages.value = []
    return
  }
  const seq = ++sessionLoadSeq
  messageLoadSeq++
  sessionsLoading.value = true
  sessionsError.value = ''
  messagesError.value = ''
  messagesLoading.value = false
  messages.value = []
  currentSessionId.value = null
  try {
    const list = await getAssistantSessions(account)
    if (seq !== sessionLoadSeq || account !== currentAccount.value) {
      return
    }
    sessions.value = list
    const storedSessionId = Number(localStorage.getItem(STORAGE_SESSION_PREFIX + account))
    const preferred = list.find((item) => item.id === storedSessionId) || list[0] || null
    if (preferred) {
      currentSessionId.value = preferred.id
      localStorage.setItem(STORAGE_SESSION_PREFIX + account, String(preferred.id))
      await loadMessages(preferred.id, account)
    }
  } catch (error) {
    if (seq === sessionLoadSeq && account === currentAccount.value) {
      sessions.value = []
      currentSessionId.value = null
      messages.value = []
      sessionsError.value = errorText(error, '加载会话列表失败')
    }
  } finally {
    if (seq === sessionLoadSeq && account === currentAccount.value) {
      sessionsLoading.value = false
    }
  }
}

const loadMessages = async (sessionId: number, account: string) => {
  const seq = ++messageLoadSeq
  messagesLoading.value = true
  messagesError.value = ''
  messages.value = []
  try {
    const list = await getAssistantMessages(sessionId, account)
    if (
      seq !== messageLoadSeq ||
      currentSessionId.value !== sessionId ||
      currentAccount.value !== account
    ) {
      return
    }
    messages.value = list.map(toUiMessage)
    autoScroll.value = true
    scrollToBottom(true)
  } catch (error) {
    if (
      seq === messageLoadSeq &&
      currentSessionId.value === sessionId &&
      currentAccount.value === account
    ) {
      messagesError.value = errorText(error, '加载历史消息失败')
    }
  } finally {
    if (
      seq === messageLoadSeq &&
      currentSessionId.value === sessionId &&
      currentAccount.value === account
    ) {
      messagesLoading.value = false
    }
  }
}

const reloadCurrentMessages = () => {
  if (currentSessionId.value && currentAccount.value) {
    loadMessages(currentSessionId.value, currentAccount.value)
  } else if (currentAccount.value) {
    loadSessions(currentAccount.value)
  }
}

const refreshSessionsSilently = async (account: string) => {
  try {
    const list = await getAssistantSessions(account)
    if (account === currentAccount.value) {
      sessions.value = list
    }
  } catch {
    // 静默刷新失败不影响当前对话
  }
}

/* ---------------- 账号 / 会话操作 ---------------- */
const handleAccountChange = async (account: string) => {
  if (!account || account === currentAccount.value) {
    return
  }
  if (generating.value) {
    try {
      await confirmAction('切换账号', '当前回复正在生成，切换账号会停止当前生成，是否继续？', '停止并切换')
    } catch {
      return
    }
    stopActiveStream()
  }
  currentAccount.value = account
  localStorage.setItem(STORAGE_ACCOUNT, account)
  sidebarOpen.value = false
  await loadSessions(account)
}

const selectSession = async (session: AssistantSession) => {
  if (session.id === currentSessionId.value) {
    sidebarOpen.value = false
    return
  }
  if (generating.value) {
    try {
      await confirmAction('切换会话', '当前回复正在生成，切换会话会停止当前生成，是否继续？', '停止并切换')
    } catch {
      return
    }
    stopActiveStream()
  }
  currentSessionId.value = session.id
  localStorage.setItem(STORAGE_SESSION_PREFIX + currentAccount.value, String(session.id))
  sidebarOpen.value = false
  await loadMessages(session.id, currentAccount.value)
}

const newConversation = async () => {
  if (!currentAccount.value || creatingSession.value) {
    return
  }
  if (generating.value) {
    try {
      await confirmAction('新建对话', '当前回复正在生成，新建对话会停止当前生成，是否继续？', '停止并新建')
    } catch {
      return
    }
    stopActiveStream()
  }
  const current = sessions.value.find((item) => item.id === currentSessionId.value)
  if (
    current &&
    current.title === '新对话' &&
    (current.messageCount ?? 0) === 0 &&
    messages.value.length === 0
  ) {
    sidebarOpen.value = false
    focusInput()
    return
  }
  creatingSession.value = true
  try {
    const session = await createAssistantSession(currentAccount.value, '新对话')
    sessions.value.unshift(session)
    currentSessionId.value = session.id
    localStorage.setItem(STORAGE_SESSION_PREFIX + currentAccount.value, String(session.id))
    messages.value = []
    messagesError.value = ''
    sidebarOpen.value = false
    focusInput()
    scrollToBottom(true)
  } catch (error) {
    ElMessage.error(errorText(error, '新建会话失败，请稍后重试'))
  } finally {
    creatingSession.value = false
  }
}

const deleteSessionItem = async (session: AssistantSession) => {
  const account = currentAccount.value
  if (!account) {
    return
  }
  const isCurrent = session.id === currentSessionId.value
  try {
    if (generating.value && isCurrent) {
      await confirmAction(
        '删除会话',
        '该会话正在生成回复，删除将停止生成并清空全部聊天记录，是否继续？',
        '停止并删除'
      )
    } else {
      await confirmAction(
        '删除会话',
        `确认删除会话「${session.title || '新对话'}」吗？删除后该会话的历史记录不可恢复。`,
        '删除'
      )
    }
  } catch {
    return
  }
  if (generating.value && isCurrent) {
    stopActiveStream()
  }
  try {
    await deleteAssistantSession(session.id, account)
    sessions.value = sessions.value.filter((item) => item.id !== session.id)
    ElMessage.success('会话已删除')
    if (isCurrent) {
      localStorage.removeItem(STORAGE_SESSION_PREFIX + account)
      const next = sessions.value[0] || null
      if (next && account === currentAccount.value) {
        currentSessionId.value = next.id
        localStorage.setItem(STORAGE_SESSION_PREFIX + account, String(next.id))
        await loadMessages(next.id, account)
      } else {
        currentSessionId.value = null
        messages.value = []
        messagesError.value = ''
      }
    }
  } catch (error) {
    ElMessage.error(errorText(error, '删除会话失败，请稍后重试'))
  }
}

/* ---------------- 消息发送与流式生成 ---------------- */
const stopActiveStream = () => {
  if (!activeController) {
    return
  }
  const controller = activeController
  activeController = null
  generating.value = false
  controller.abort()
}

const isCurrentView = (sessionId: number, account: string) =>
  currentSessionId.value === sessionId && currentAccount.value === account

interface GenerationParams {
  account: string
  sessionId: number
  userText: string
  assistantKey: string
  history: ChatHistoryItem[]
}

const runGeneration = async ({
  account,
  sessionId,
  userText,
  assistantKey,
  history,
}: GenerationParams) => {
  const controller = new AbortController()
  activeController = controller
  generating.value = true
  let streamed = ''
  try {
    await streamAssistantChat(
      { message: userText, account, sessionId, history },
      {
        signal: controller.signal,
        onDelta: (delta) => {
          streamed += delta
          updateMessageByKey(assistantKey, { content: streamed, status: 'streaming' })
          if (isCurrentView(sessionId, account)) {
            scrollToBottom(false)
          }
        },
      }
    )
    if (streamed.trim()) {
      updateMessageByKey(assistantKey, { content: streamed, status: 'done' })
      if (isCurrentView(sessionId, account)) {
        scrollToBottom(false)
      }
      try {
        const saved = await saveAssistantMessage(sessionId, {
          account,
          role: 'assistant',
          content: streamed,
          status: 'done',
        })
        updateMessageByKey(assistantKey, { id: saved.id, createdAt: saved.createdAt })
      } catch (saveError) {
        ElMessage.warning(`回复已生成，但保存失败：${errorText(saveError, '请检查后端服务')}`)
      }
      refreshSessionsSilently(account)
    } else {
      updateMessageByKey(assistantKey, {
        status: 'error',
        error: 'AI 未返回有效内容，请重试',
      })
    }
  } catch (error) {
    const aborted = controller.signal.aborted || (error as Error)?.name === 'AbortError'
    if (aborted) {
      if (streamed.trim()) {
        updateMessageByKey(assistantKey, { content: streamed, status: 'stopped' })
        if (isCurrentView(sessionId, account)) {
          scrollToBottom(false)
        }
        try {
          const saved = await saveAssistantMessage(sessionId, {
            account,
            role: 'assistant',
            content: streamed,
            status: 'stopped',
          })
          updateMessageByKey(assistantKey, { id: saved.id, createdAt: saved.createdAt })
        } catch {
          // 停止后的部分回复保存失败不阻断界面
        }
        refreshSessionsSilently(account)
      } else {
        removeMessageByKey(assistantKey)
      }
    } else {
      const message = errorText(error, '生成失败，请重试')
      updateMessageByKey(assistantKey, { content: streamed, status: 'error', error: message })
      if (isCurrentView(sessionId, account)) {
        scrollToBottom(false)
      }
    }
  } finally {
    if (activeController === controller) {
      activeController = null
      generating.value = false
    }
    if (isCurrentView(sessionId, account)) {
      scrollToBottom(false)
    }
  }
}

const sendMessage = async () => {
  const content = inputText.value.trim()
  if (!content || generating.value || creatingSession.value || !currentAccount.value) {
    return
  }
  if (content.length > 4000) {
    ElMessage.warning('单条消息不能超过 4000 字')
    return
  }
  const account = currentAccount.value
  inputText.value = ''
  nextTick(() => resizeComposer())

  let sessionId = currentSessionId.value
  if (!sessionId) {
    creatingSession.value = true
    try {
      const created = await createAssistantSession(account, '新对话')
      if (account !== currentAccount.value) {
        return
      }
      sessions.value.unshift(created)
      sessionId = created.id
      currentSessionId.value = sessionId
      localStorage.setItem(STORAGE_SESSION_PREFIX + account, String(sessionId))
      messages.value = []
    } catch (error) {
      ElMessage.error(errorText(error, '新建会话失败，请稍后重试'))
      inputText.value = content
      nextTick(() => resizeComposer())
      return
    } finally {
      creatingSession.value = false
    }
  }

  const userKey = nextKey()
  messages.value.push({ key: userKey, role: 'user', content, status: 'done' })
  autoScroll.value = true
  scrollToBottom(true)

  try {
    const saved = await saveAssistantMessage(sessionId, {
      account,
      role: 'user',
      content,
      status: 'done',
    })
    updateMessageByKey(userKey, { id: saved.id, createdAt: saved.createdAt })
  } catch (error) {
    ElMessage.error(`消息保存失败：${errorText(error, '请检查后端服务')}`)
  }

  const session = sessions.value.find((item) => item.id === sessionId)
  if (session && (!session.title || session.title === '新对话')) {
    session.title = buildLocalTitle(content)
    session.messageCount = (session.messageCount || 0) + 1
  }

  const history: ChatHistoryItem[] = messages.value
    .filter(
      (item) =>
        item.key !== userKey &&
        (item.status === 'done' || item.status === 'stopped') &&
        item.content.trim()
    )
    .slice(-MAX_HISTORY)
    .map((item) => ({ role: item.role, content: item.content }))

  const assistantKey = nextKey()
  messages.value.push({ key: assistantKey, role: 'assistant', content: '', status: 'streaming' })
  scrollToBottom(true)

  await runGeneration({ account, sessionId, userText: content, assistantKey, history })
}

const sendSuggestion = (suggestion: string) => {
  if (generating.value || creatingSession.value || !currentAccount.value) {
    return
  }
  inputText.value = suggestion
  sendMessage()
}

const retryMessage = async (msg: UiMessage) => {
  if (generating.value || !currentSessionId.value || !currentAccount.value) {
    return
  }
  const sessionId = currentSessionId.value
  const account = currentAccount.value
  const index = messages.value.findIndex((item) => item.key === msg.key)
  if (index < 0) {
    return
  }
  let userIndex = -1
  for (let i = index - 1; i >= 0; i--) {
    if (messages.value[i].role === 'user') {
      userIndex = i
      break
    }
  }
  if (userIndex < 0) {
    return
  }
  const userText = messages.value[userIndex].content
  const history: ChatHistoryItem[] = messages.value
    .slice(0, userIndex)
    .filter(
      (item) =>
        (item.status === 'done' || item.status === 'stopped') && item.content.trim()
    )
    .slice(-MAX_HISTORY)
    .map((item) => ({ role: item.role, content: item.content }))

  const target = messages.value[index]
  target.content = ''
  target.status = 'streaming'
  target.error = undefined
  scrollToBottom(true)

  await runGeneration({
    account,
    sessionId,
    userText,
    assistantKey: target.key,
    history,
  })
}

const regenerateLastUser = async () => {
  if (
    generating.value ||
    messagesLoading.value ||
    !currentSessionId.value ||
    !currentAccount.value
  ) {
    return
  }
  const last = messages.value[messages.value.length - 1]
  if (!last || last.role !== 'user') {
    return
  }
  const sessionId = currentSessionId.value
  const account = currentAccount.value
  const history: ChatHistoryItem[] = messages.value
    .slice(0, -1)
    .filter(
      (item) =>
        (item.status === 'done' || item.status === 'stopped') && item.content.trim()
    )
    .slice(-MAX_HISTORY)
    .map((item) => ({ role: item.role, content: item.content }))

  const assistantKey = nextKey()
  messages.value.push({ key: assistantKey, role: 'assistant', content: '', status: 'streaming' })
  scrollToBottom(true)

  await runGeneration({
    account,
    sessionId,
    userText: last.content,
    assistantKey,
    history,
  })
}

const isTrailingUser = (msg: UiMessage) => {
  if (generating.value || messagesLoading.value || msg.role !== 'user') {
    return false
  }
  const last = messages.value[messages.value.length - 1]
  return Boolean(last && last.key === msg.key)
}

/* ---------------- 交互辅助 ---------------- */
const scrollToBottom = (force = false) => {
  nextTick(() => {
    const el = messageListRef.value
    if (!el) {
      return
    }
    if (force) {
      autoScroll.value = true
      showScrollBottom.value = false
    }
    if (autoScroll.value || force) {
      el.scrollTop = el.scrollHeight
    }
  })
}

const handleMessageScroll = () => {
  const el = messageListRef.value
  if (!el) {
    return
  }
  const distance = el.scrollHeight - el.scrollTop - el.clientHeight
  autoScroll.value = distance < 80
  showScrollBottom.value = distance > 160
}

const resizeComposer = () => {
  const el = inputRef.value
  if (!el) {
    return
  }
  el.style.height = 'auto'
  el.style.height = `${Math.min(Math.max(el.scrollHeight, 24), 132)}px`
}

const focusInput = () => {
  nextTick(() => {
    inputRef.value?.focus()
  })
}

const handleComposerKeydown = (event: KeyboardEvent) => {
  if (event.key !== 'Enter' || event.shiftKey || event.isComposing || event.keyCode === 229) {
    return
  }
  event.preventDefault()
  if (!generating.value) {
    sendMessage()
  }
}

onMounted(() => {
  initAccounts()
})

onBeforeUnmount(() => {
  sessionLoadSeq++
  messageLoadSeq++
  stopActiveStream()
})
</script>

<style scoped>
.assistant-page {
  position: relative;
  height: 100%;
  min-height: 0;
  display: flex;
  gap: 16px;
  color: #3a3a34;
}

/* ---------------- 左侧会话栏 ---------------- */
.session-side {
  position: relative;
  width: 268px;
  flex: 0 0 268px;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background: #faf8f0;
  border: 1px solid #f0f1e7;
  border-radius: 18px;
  box-shadow: 0 8px 20px rgba(98, 120, 88, 0.07);
  overflow: hidden;
}
.side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 16px 10px;
}
.side-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.brand-dot {
  width: 12px;
  height: 12px;
  flex: 0 0 12px;
  background: #9db695;
  border-radius: 50% 0 50% 50%;
  transform: rotate(-45deg);
}
.side-brand strong {
  display: block;
  font-family: Georgia, "Times New Roman", "STKaiti", serif;
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.06em;
  line-height: 1.2;
  color: #3a3a34;
}
.side-brand small {
  display: block;
  margin-top: 3px;
  font-size: 11px;
  letter-spacing: 0.03em;
  color: #9a9c92;
}
.icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  background: #fffdf8;
  color: #627858;
  border: 1px solid #e7e9df;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.18s ease;
}
.icon-btn:hover {
  border-color: #cfd9c9;
  background: #eef3ee;
  color: #4f6447;
}
.mobile-close,
.mobile-menu {
  display: none;
}
.account-box {
  padding: 4px 14px 12px;
}
.field-label {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 7px;
}
.field-label span {
  font-family: Georgia, "Times New Roman", serif;
  font-style: italic;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: #627858;
}
.field-label em {
  font-style: normal;
  font-size: 11px;
  color: #a6a79e;
  letter-spacing: 0.01em;
}
.account-box :deep(.el-select) {
  width: 100%;
}
.account-box :deep(.el-select__wrapper) {
  min-height: 38px;
  border-radius: 10px;
}
.new-chat-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 14px 12px;
  padding: 0 14px;
  height: 42px;
  background: #627858;
  color: #faf8f0;
  border: none;
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(98, 120, 88, 0.22);
  cursor: pointer;
  font-family: inherit;
  font-size: 13.5px;
  font-weight: 600;
  letter-spacing: 0.02em;
  transition: all 0.18s ease;
}
.new-chat-btn em {
  margin-left: auto;
  font-style: italic;
  font-family: Georgia, "Times New Roman", serif;
  font-size: 10px;
  font-weight: 400;
  letter-spacing: 0.08em;
  opacity: 0.72;
}
.new-chat-btn:hover:not(:disabled) {
  background: #566b4e;
  transform: translateY(-1px);
  box-shadow: 0 6px 14px rgba(98, 120, 88, 0.26);
}
.new-chat-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 3px 8px rgba(98, 120, 88, 0.2);
}
.new-chat-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.new-chat-btn .el-icon {
  font-size: 16px;
}
.session-list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 11px 16px 9px;
  border-top: 1px dashed #e8e4d5;
  font-size: 11.5px;
  font-weight: 600;
  letter-spacing: 0.05em;
  color: #8f9087;
}
.session-list-head b {
  min-width: 24px;
  padding: 1px 9px;
  text-align: center;
  background: #f3e9d2;
  border: 1px solid #eadfc6;
  border-radius: 999px;
  color: #7a6a48;
  font-family: Georgia, "Times New Roman", serif;
  font-size: 11px;
  font-weight: 600;
}
.session-list {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 2px 12px 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.session-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 8px 10px 12px;
  background: #f7f6ef;
  border: 1px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: background-color 0.18s ease, border-color 0.18s ease, box-shadow 0.18s ease;
}
.session-item:hover {
  background: #f1f4ec;
  border-color: #e4eadf;
}
.session-item.active {
  background: #e7efe3;
  border-color: #d2dfcc;
  box-shadow: inset 3px 0 0 #8fae84;
}
.session-main {
  flex: 1;
  min-width: 0;
}
.session-title {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.01em;
  color: #4f5048;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.session-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 5px;
  font-size: 11px;
  color: #a0a198;
  white-space: nowrap;
  overflow: hidden;
}
.session-meta i {
  width: 3px;
  height: 3px;
  flex: 0 0 3px;
  border-radius: 50%;
  background: currentColor;
  opacity: 0.65;
}
.session-item.active .session-title {
  color: #3f573a;
  font-weight: 700;
}
.session-item.active .session-meta {
  color: #7b8a74;
}
.session-del {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  flex: 0 0 26px;
  padding: 0;
  background: transparent;
  border: none;
  border-radius: 8px;
  color: #b3b5ac;
  cursor: pointer;
  opacity: 0.75;
  transition: all 0.18s ease;
}
.session-del:hover {
  opacity: 1;
  color: #b96a5c;
  background: #f7ece7;
}
.session-item.active .session-del {
  color: #7b8a74;
  opacity: 0.85;
}
.session-item.active .session-del:hover {
  color: #b96a5c;
  background: #f7ece7;
}
.side-empty {
  margin: auto 4px;
  padding: 24px 8px;
  text-align: center;
}
.side-empty-mark {
  display: inline-block;
  padding: 4px 8px;
  font-family: Georgia, "Times New Roman", serif;
  font-style: italic;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: #a6a79e;
  border-bottom: 1px dashed #d9ded3;
}
.side-empty p {
  margin: 14px 0 0;
  font-size: 12px;
  line-height: 1.9;
  color: #a6a79e;
}
.side-error {
  padding: 20px 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  line-height: 1.8;
  color: #b96a5c;
  text-align: center;
}
.mini-btn {
  padding: 5px 12px;
  background: #faf8f0;
  color: #627858;
  border: 1px solid #cfd9c9;
  border-radius: 9px;
  font-family: inherit;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.18s ease;
}
.mini-btn:hover {
  background: #eef3ee;
  border-color: #afc2a9;
}
.side-foot {
  display: flex;
  justify-content: space-between;
  padding: 10px 16px 12px;
  border-top: 1px dashed #e8e4d5;
  font-family: Georgia, "Times New Roman", serif;
  font-style: italic;
  font-size: 10px;
  letter-spacing: 0.08em;
  color: #b0b3aa;
}

/* ---------------- 右侧对话面板 ---------------- */
.chat-panel {
  position: relative;
  flex: 1;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background: #faf8f0;
  border: 1px solid #f0f1e7;
  border-radius: 18px;
  box-shadow: 0 8px 22px rgba(98, 120, 88, 0.07);
  overflow: hidden;
}
.chat-head {
  position: relative;
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 20px 14px;
  background: #f7f6ef;
  border-bottom: 1px dashed #e8e4d5;
}
.chat-title-wrap {
  flex: 1;
  min-width: 0;
}
.chat-title-line {
  display: flex;
  align-items: center;
  gap: 9px;
  min-width: 0;
}
.chat-title-mark {
  width: 9px;
  height: 9px;
  flex: 0 0 9px;
  background: #9db695;
  border-radius: 50% 0 50% 50%;
  transform: rotate(-45deg);
}
.chat-title-line h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.02em;
  color: #3a3a34;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.chat-sub {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-top: 5px;
  font-size: 11px;
  letter-spacing: 0.02em;
  color: #9a9c92;
  white-space: nowrap;
  overflow: hidden;
}
.chat-sub .dot {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: #afc2a9;
}
.chat-head-right {
  flex: 0 0 auto;
}
.status-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  font-family: Georgia, "Times New Roman", serif;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: #7a6a48;
  background: #f3e9d2;
  border: 1px solid #eadfc6;
  border-radius: 999px;
}
.status-chip i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #8fae84;
}
.status-chip.busy {
  background: #e7efe3;
  color: #4f6447;
  border-color: #cbdac5;
}
.status-chip.busy i {
  background: #627858;
  animation: chipPulse 1.4s ease-in-out infinite;
}
@keyframes chipPulse {
  50% {
    opacity: 0.35;
  }
}

/* 加载 / 错误整页状态 */
.chat-state {
  flex: 1;
  min-height: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background-color: #faf8f0;
  background-image: radial-gradient(rgba(98, 120, 88, 0.05) 1px, transparent 1.3px);
  background-size: 22px 22px;
}
.state-loading {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 20px;
  background: #faf8f0;
  border: 1px solid #e9ebe1;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(98, 120, 88, 0.08);
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.02em;
  color: #6f7069;
}
.state-loading .el-icon {
  font-size: 17px;
  color: #627858;
}
.state-card {
  max-width: 420px;
  padding: 28px 34px;
  text-align: center;
  background: #faf8f0;
  border: 1px solid #ecede2;
  border-radius: 18px;
  box-shadow: 0 10px 26px rgba(98, 120, 88, 0.08);
}
.state-card.inline {
  margin: 44px auto;
}
.state-icon {
  font-size: 30px;
  color: #a3b49c;
}
.state-card h3 {
  margin: 10px 0 6px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.02em;
  color: #3a3a34;
}
.state-card p {
  margin: 0 0 18px;
  font-size: 13px;
  line-height: 1.85;
  color: #7a7973;
  word-break: break-word;
}
.sticker-btn {
  height: 36px;
  padding: 0 20px;
  border-radius: 10px;
  border: 1px solid #e3e7dc;
  background: #faf8f0;
  color: #5f6058;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.02em;
  cursor: pointer;
  transition: all 0.18s ease;
}
.sticker-btn.primary {
  background: #627858;
  border-color: #627858;
  color: #faf8f0;
  box-shadow: 0 4px 10px rgba(98, 120, 88, 0.2);
}
.sticker-btn.primary:hover {
  background: #566b4e;
  transform: translateY(-1px);
  box-shadow: 0 6px 14px rgba(98, 120, 88, 0.25);
}

/* 消息列表 */
.message-list {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 22px;
  padding: 24px 24px 14px;
  background-color: #faf8f0;
  background-image: radial-gradient(rgba(98, 120, 88, 0.035) 1px, transparent 1.3px);
  background-size: 24px 24px;
}
.messages-loading {
  margin: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  color: #9a9c92;
  font-size: 12.5px;
  letter-spacing: 0.02em;
}
.messages-loading em {
  font-style: normal;
}
.chat-empty {
  margin: auto;
  max-width: 580px;
  padding: 12px 16px 18px;
  text-align: center;
}
.town-illustration {
  width: 280px;
  max-width: 78%;
  margin: 0 auto 2px;
}
.town-illustration svg {
  display: block;
  width: 100%;
  height: auto;
  animation: townFloat 6.5s ease-in-out infinite;
}
@keyframes townFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-4px);
  }
}
.empty-note {
  margin-top: 4px;
  font-family: "STKaiti", "KaiTi", "Microsoft YaHei", serif;
  font-size: 13px;
  letter-spacing: 0.14em;
  color: #96a58f;
}
.chat-empty h3 {
  margin: 12px 0 8px;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: #3a3a34;
}
.chat-empty p {
  margin: 0;
  font-size: 13px;
  line-height: 2;
  color: #7a7973;
}
.suggestions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 10px;
  margin-top: 22px;
}
.suggestions button {
  padding: 10px 16px;
  background: #fffdf8;
  color: #5f6058;
  border: 1px solid #e4e7dc;
  border-radius: 12px;
  box-shadow: 0 2px 6px rgba(98, 120, 88, 0.05);
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 500;
  letter-spacing: 0.01em;
  cursor: pointer;
  transition: all 0.18s ease;
}
.suggestions button:hover {
  background: #f3e9d2;
  border-color: #e8d9b8;
  color: #6e6045;
  transform: translateY(-2px);
  box-shadow: 0 5px 12px rgba(198, 172, 120, 0.16);
}
.empty-hint {
  display: block;
  margin-top: 22px;
  font-size: 12px;
  letter-spacing: 0.02em;
  color: #a6a79e;
}

.message-row {
  display: flex;
  max-width: 84%;
}
.message-row.user {
  align-self: flex-end;
  justify-content: flex-end;
}
.message-row.assistant {
  align-self: flex-start;
}
.msg-body {
  min-width: 0;
  max-width: 100%;
}
.msg-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 6px;
  font-size: 11px;
  letter-spacing: 0.02em;
  color: #a6a79e;
}
.message-row.user .msg-meta {
  justify-content: flex-end;
}
.msg-author {
  font-weight: 600;
}
.message-row.assistant .msg-author {
  color: #627858;
}
.message-row.user .msg-author {
  color: #8a8b83;
}
.msg-time {
  color: #b3b5ac;
  letter-spacing: 0.01em;
}
.msg-tag {
  padding: 1px 8px;
  line-height: 16px;
  font-size: 10px;
  font-weight: 500;
  letter-spacing: 0.02em;
  color: #8a7b5c;
  background: #f3e9d2;
  border: none;
  border-radius: 999px;
}
.msg-tag.live {
  color: #5a7251;
  background: #e7f0e3;
}
.msg-bubble {
  position: relative;
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 13.5px;
  line-height: 1.85;
  letter-spacing: 0.01em;
  word-break: break-word;
}
.message-row.user .msg-bubble {
  background: #627858;
  color: #faf8f0;
  border: none;
  border-bottom-right-radius: 4px;
  box-shadow: 0 4px 12px rgba(98, 120, 88, 0.16);
}
.message-row.assistant .msg-bubble {
  background: #fffdf8;
  color: #3a3a34;
  border: 1px solid #eceade;
  border-top-left-radius: 4px;
  box-shadow: 0 4px 14px rgba(58, 58, 52, 0.05);
}
.message-row.assistant.status-error .msg-bubble {
  background: #fdf6f3;
  border-color: #e2bdb2;
}
.message-row.user .msg-text {
  white-space: pre-wrap;
  font-weight: 400;
  line-height: 1.8;
}
.markdown :deep(.md-p) {
  margin: 0 0 10px;
}
.markdown :deep(.md-p:last-child) {
  margin-bottom: 0;
}
.markdown :deep(.md-heading) {
  margin: 12px 0 6px;
  font-weight: 700;
  color: #3a3a34;
  letter-spacing: 0.02em;
  line-height: 1.6;
}
.markdown :deep(.md-heading:first-child) {
  margin-top: 0;
}
.markdown :deep(.md-h2) {
  font-size: 15px;
}
.markdown :deep(.md-h3) {
  font-size: 14px;
}
.markdown :deep(.md-h4),
.markdown :deep(.md-h5) {
  font-size: 13.5px;
}
.markdown :deep(.md-list) {
  margin: 4px 0 10px;
  padding-left: 20px;
}
.markdown :deep(.md-list li) {
  margin: 4px 0;
}
.markdown :deep(.md-list li::marker) {
  color: #8fae84;
  font-weight: 600;
}
.markdown :deep(strong) {
  color: #3a3a34;
  font-weight: 700;
}
.markdown :deep(.md-inline-code) {
  padding: 2px 6px;
  background: #f3e9d2;
  border: none;
  border-radius: 6px;
  color: #6c5f45;
  font-family: Consolas, "Courier New", monospace;
  font-size: 12px;
}
.markdown :deep(.md-code) {
  position: relative;
  margin: 10px 0;
  padding: 12px 14px;
  background: #f4f2e9;
  border: none;
  border-left: 3px solid #afc2a9;
  border-radius: 10px;
  overflow-x: auto;
  font-family: Consolas, "Courier New", monospace;
  font-size: 12px;
  line-height: 1.75;
  color: #5c5d54;
  white-space: pre;
}
.markdown :deep(.md-code code) {
  background: none;
  border: none;
  padding: 0;
  color: inherit;
  font-family: inherit;
}
.markdown :deep(.md-code-lang) {
  position: absolute;
  top: 6px;
  right: 10px;
  font-size: 9px;
  letter-spacing: 0.08em;
  color: #9aab94;
  text-transform: uppercase;
}
.markdown :deep(.md-hr) {
  margin: 12px 0;
  border: none;
  border-top: 1px dashed #e4e2d6;
}
.stream-cursor {
  display: inline-block;
  width: 6px;
  height: 14px;
  margin-left: 3px;
  vertical-align: -2px;
  border-radius: 3px;
  background: #afc2a9;
  animation: cursorBlink 1.1s ease-in-out infinite;
}
@keyframes cursorBlink {
  50% {
    opacity: 0.25;
  }
}
.typing-dots {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 22px;
}
.typing-dots span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #afc2a9;
  animation: dotBounce 1.3s ease-in-out infinite;
}
.typing-dots span:nth-child(2) {
  animation-delay: 0.16s;
}
.typing-dots span:nth-child(3) {
  animation-delay: 0.32s;
}
.typing-dots em {
  margin-left: 6px;
  font-style: normal;
  font-size: 12px;
  letter-spacing: 0.02em;
  color: #a6a79e;
}
@keyframes dotBounce {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.45;
  }
  30% {
    transform: translateY(-4px);
    opacity: 1;
  }
}
.msg-error {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #e8d8d2;
  color: #a45e50;
  font-size: 12.5px;
  font-weight: 500;
  line-height: 1.6;
}
.msg-error .el-icon {
  font-size: 14px;
  color: #c98f7e;
}
.retry-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
  padding: 4px 12px;
  background: #faf8f0;
  color: #627858;
  border: 1px solid #cfd9c9;
  border-radius: 999px;
  font-family: inherit;
  font-size: 11.5px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.18s ease;
}
.retry-btn .el-icon {
  font-size: 12px;
  color: inherit;
}
.retry-btn:hover:not(:disabled) {
  background: #eef3ee;
  border-color: #afc2a9;
}
.retry-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.msg-error .retry-btn {
  color: #a45e50;
  border-color: #e2bdb2;
  background: #fdf6f3;
  margin-left: 4px;
}
.msg-error .retry-btn:hover:not(:disabled) {
  background: #b96a5c;
  color: #faf8f0;
  border-color: #b96a5c;
}
.trailing-reply {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 7px;
  font-size: 11.5px;
  color: #a6a79e;
}
.trailing-reply .retry-btn {
  margin-left: 0;
}

.scroll-bottom {
  position: absolute;
  right: 22px;
  bottom: 112px;
  z-index: 5;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  background: #faf8f0;
  color: #627858;
  border: 1px solid #e4e7dc;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(98, 120, 88, 0.14);
  cursor: pointer;
  transition: all 0.18s ease;
}
.scroll-bottom:hover {
  background: #eef3ee;
  border-color: #cfd9c9;
  transform: translateY(-2px);
}

/* 输入区 */
.composer {
  flex: 0 0 auto;
  padding: 12px 20px 12px;
  background: #f7f6ef;
  border-top: 1px dashed #e8e4d5;
}
.composer-box {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  padding: 10px 12px 10px 14px;
  background: #fffdf8;
  border: 1.5px solid #e4e7dc;
  border-radius: 14px;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}
.composer-box:focus-within {
  border-color: #afc2a9;
  box-shadow: 0 0 0 4px rgba(98, 120, 88, 0.08);
}
.composer-box.disabled {
  opacity: 0.55;
}
.composer-input {
  flex: 1;
  min-width: 0;
  min-height: 26px;
  max-height: 132px;
  padding: 3px 0;
  resize: none;
  overflow-y: auto;
  background: transparent;
  border: none;
  outline: none;
  color: #3a3a34;
  font-family: inherit;
  font-size: 13.5px;
  line-height: 1.8;
  letter-spacing: 0.01em;
  scrollbar-width: thin;
}
.composer-input::placeholder {
  color: #a6a79e;
}
.composer-input:disabled {
  cursor: not-allowed;
}
.composer-actions {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 8px;
}
.composer-count {
  font-size: 11px;
  color: #b3b5ac;
  white-space: nowrap;
}
.composer-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 36px;
  padding: 0 14px;
  background: #faf8f0;
  color: #5f6058;
  border: 1px solid #e3e7dc;
  border-radius: 10px;
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 600;
  letter-spacing: 0.02em;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.18s ease;
}
.composer-btn .el-icon {
  font-size: 14px;
}
.composer-btn.send {
  background: #627858;
  color: #faf8f0;
  border-color: #627858;
  box-shadow: 0 3px 8px rgba(98, 120, 88, 0.2);
}
.composer-btn.send:hover:not(:disabled) {
  background: #566b4e;
  border-color: #566b4e;
  transform: translateY(-1px);
  box-shadow: 0 5px 12px rgba(98, 120, 88, 0.25);
}
.composer-btn.stop {
  background: #f3e9d2;
  color: #6e6045;
  border-color: #e8d9b8;
}
.composer-btn.stop:hover {
  background: #f7efdd;
  border-color: #dcc89e;
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(198, 172, 120, 0.18);
}
.composer-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}
.composer-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 8px;
  font-size: 10.5px;
  letter-spacing: 0.02em;
  color: #b0b3aa;
}
.sidebar-mask {
  display: none;
}

/* ---------------- 响应式 ---------------- */
@media (max-width: 960px) {
  .assistant-page {
    gap: 0;
  }
  .session-side {
    position: absolute;
    top: 0;
    bottom: 0;
    left: 0;
    z-index: 40;
    width: 280px;
    max-width: 84%;
    transform: translateX(-112%);
    transition: transform 0.22s ease;
    box-shadow: 10px 0 26px rgba(58, 58, 52, 0.16);
  }
  .assistant-page.sidebar-open .session-side {
    transform: translateX(0);
  }
  .assistant-page.sidebar-open .sidebar-mask {
    display: block;
    position: absolute;
    inset: 0;
    z-index: 35;
    background: rgba(58, 58, 52, 0.32);
  }
  .mobile-menu,
  .mobile-close {
    display: inline-flex;
  }
  .chat-panel {
    width: 100%;
  }
  .message-row {
    max-width: 93%;
  }
  .scroll-bottom {
    right: 16px;
    bottom: 108px;
  }
}
@media (max-width: 600px) {
  .chat-head {
    padding: 12px 12px 11px;
    gap: 8px;
  }
  .chat-title-line h2 {
    font-size: 14.5px;
  }
  .chat-sub {
    font-size: 10px;
    gap: 5px;
  }
  .status-chip {
    padding: 4px 9px;
    font-size: 10px;
    letter-spacing: 0.03em;
  }
  .message-list {
    padding: 16px 12px 10px;
    gap: 16px;
  }
  .msg-bubble {
    padding: 10px 12px;
    font-size: 13px;
  }
  .composer {
    padding: 10px 10px 10px;
  }
  .composer-box {
    padding: 8px 9px 8px 11px;
    gap: 6px;
  }
  .composer-count {
    display: none;
  }
  .composer-btn {
    padding: 0 10px;
    height: 34px;
  }
  .composer-foot span:last-child {
    display: none;
  }
  .chat-empty {
    padding: 10px 8px;
  }
  .town-illustration {
    width: 220px;
  }
  .chat-empty h3 {
    font-size: 18px;
  }
  .suggestions {
    gap: 8px;
  }
  .suggestions button {
    font-size: 12px;
    padding: 8px 12px;
  }
}
@media (prefers-reduced-motion: reduce) {
  .town-illustration svg,
  .status-chip.busy i,
  .stream-cursor,
  .typing-dots span {
    animation: none;
  }
}
</style>
