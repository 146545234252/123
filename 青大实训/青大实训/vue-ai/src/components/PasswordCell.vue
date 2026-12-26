<script setup lang="ts">
import { ref } from 'vue'

// 用户管理列表「密码」列：默认掩码显示，点击小眼睛切换为真实密码（MD5 密文）
const props = defineProps<{
  password?: string | null
}>()

const visible = ref(false)

const toggle = () => {
  visible.value = !visible.value
}
</script>

<template>
  <span class="password-cell">
    <span
      class="password-text"
      :class="{ 'is-revealed': visible }"
      :title="visible ? (props.password || '') : ''"
    >{{ visible ? (props.password || '—') : '******' }}</span>
    <button
      type="button"
      class="eye-btn"
      :title="visible ? '隐藏密码' : '显示密码'"
      :aria-label="visible ? '隐藏密码' : '显示密码'"
      :aria-pressed="visible"
      @click.stop="toggle"
    >
      <svg
        v-if="visible"
        viewBox="0 0 24 24"
        width="16"
        height="16"
        fill="none"
        stroke="currentColor"
        stroke-width="1.8"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94" />
        <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19" />
        <path d="M14.12 14.12a3 3 0 1 1-4.24-4.24" />
        <line x1="1" y1="1" x2="23" y2="23" />
      </svg>
      <svg
        v-else
        viewBox="0 0 24 24"
        width="16"
        height="16"
        fill="none"
        stroke="currentColor"
        stroke-width="1.8"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
        <circle cx="12" cy="12" r="3" />
      </svg>
    </button>
  </span>
</template>

<style scoped>
.password-cell{
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  max-width: 100%;
}
.password-text{
  font-family: ui-monospace, SFMono-Regular, Consolas, "Courier New", monospace;
  font-size: 12px;
  letter-spacing: 0.04em;
  color: #74756d;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
}
.password-text.is-revealed{
  color: #3a3a34;
  letter-spacing: 0.01em;
}
.eye-btn{
  flex: 0 0 auto;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  padding: 0;
  border: none;
  border-radius: 6px;
  background: transparent;
  color: #9a9c92;
  cursor: pointer;
  transition: color .18s ease, background-color .18s ease;
}
.eye-btn:hover,
.eye-btn:focus-visible{
  color: #627858;
  background: #eef2ea;
  outline: none;
}
</style>
