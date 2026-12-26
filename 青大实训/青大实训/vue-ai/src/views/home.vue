<template>
  <div class="layout">
    <div class="header">
        <div class="header-c">
            <svg class="header-wind" viewBox="0 0 180 70" fill="none" aria-hidden="true">
                <path d="M10 24c20-11 38 7 58-2 16-7 32-4 44 6" stroke="#AFC2A9" stroke-width="1.6" stroke-linecap="round" />
                <path d="M26 42c14-7 26 4 40-1 12-4 22-2 32 4" stroke="#C9D8CE" stroke-width="1.5" stroke-linecap="round" />
                <path d="M118 52c10-5 20 1 30-3" stroke="#DCCFAE" stroke-width="1.5" stroke-linecap="round" />
                <circle cx="150" cy="22" r="7" fill="#F3E9D2" />
            </svg>
            <div class="header-left">
                <div class="logo-frame">
                    <img src="../assets/logo.png" alt="" class="logo">
                </div>
                <div class="brand">
                    <h1>图书<span class="brand-accent">管理系统</span></h1>
                    <span class="brand-sub">Client Operations · Service Hub</span>
                </div>
            </div>
            <div class="header-right">
                <div class="sys-state">
                    <i class="dot"></i>
                    <span>系统在线</span>
                    <em>// 运行正常</em>
                </div>
                <div class="user-chip">
                    <span class="user-id">{{ userLabel }}</span>
                    <button type="button" class="logout-btn" @click="handleLogout">退出登录</button>
                    <img src="../assets/tx.jpg" alt="" class="avatar">
                </div>
            </div>
        </div>
    </div>
    <div class="section">
        <div class="left">
            <div class="left-c">
                <div class="panel-label">
                    <span>MODULES</span>
                    <em>功能模块</em>
                </div>
                <el-menu
                  :default-active="activeMenu"
                  router
                  class="el-menu-vertical-demo"
                >
                <el-menu-item v-for="(m, i) in menus" :key="m.path" :index="m.path">
                  <span class="menu-idx">{{ String(i + 1).padStart(2, '0') }}</span>
                  <el-icon><component :is="m.icon" /></el-icon>
                  <span>{{ m.label }}</span>
                </el-menu-item>
                </el-menu>
                <div class="town-scene" aria-hidden="true">
                    <svg viewBox="0 0 200 130" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <circle cx="158" cy="30" r="16" fill="#F3E9D2" />
                        <circle cx="158" cy="30" r="10" fill="#F8F0DE" />
                        <path d="M40 26c3-7 13-8 17-2 5-3 12 0 12 6H36c-3 0-3-4 0-4z" fill="#FFFFFF" opacity=".8" />
                        <path d="M96 16c2-5 9-6 12-1 4-2 8 0 8 4H92c-2 0-2-3 0-3z" fill="#FFFFFF" opacity=".7" />
                        <path d="M0 106c28-17 52-19 78-7 22-12 58-14 84 2 14 8 26 10 38 8v21H0v-24z" fill="#DCE7DE" />
                        <path d="M0 117c36-10 70-10 104-2 36 8 66 6 96-4v19H0v-13z" fill="#C9D8CE" opacity=".8" />
                        <path d="M56 88l17-14 17 14v22H56V88z" fill="#FAF8F0" stroke="#627858" stroke-width="1.6" stroke-linejoin="round" />
                        <path d="M52 89l21-17 21 17" stroke="#627858" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
                        <rect x="69" y="94" width="8" height="10" rx="2" fill="#F3E9D2" stroke="#627858" stroke-width="1.2" />
                        <path d="M100 96l14-12 14 12v14h-28V96z" fill="#F3E9D2" stroke="#627858" stroke-width="1.5" stroke-linejoin="round" />
                        <path d="M97 97l17-14 17 14" stroke="#627858" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
                        <rect x="111" y="99" width="6" height="7" rx="1.5" fill="#FAF8F0" stroke="#627858" stroke-width="1.1" />
                        <path d="M142 110v-16" stroke="#627858" stroke-width="1.5" stroke-linecap="round" />
                        <path d="M142 96c-9 0-12-10-6-14 1-7 11-9 14-3 7 1 8 11 2 14-1 3-5 4-10 3z" fill="#AFC2A9" opacity=".9" />
                        <path d="M18 58c14-6 26 4 40-2s22-2 30 4" stroke="#8FA592" stroke-width="1.5" stroke-linecap="round" opacity=".7" />
                        <path d="M28 70c10-4 18 2 28-2" stroke="#8FA592" stroke-width="1.3" stroke-linecap="round" opacity=".5" />
                        <path d="M128 56c8-4 16 0 22-3" stroke="#8FA592" stroke-width="1.3" stroke-linecap="round" opacity=".5" />
                    </svg>
                </div>
                <div class="left-foot">
                    <span>NCT-127 / CORE</span>
                    <span>V1.0.0</span>
                </div>
            </div>
        </div>
        <div class="main">
            <div class="main-c">
                <RouterView />
            </div>
        </div>
    </div>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { FolderOpened, MagicStick, Reading, Tickets, User } from '@element-plus/icons-vue'
import '@/assets/nct-theme.css'
import { clearCurrentUser, getCurrentUser, isAdminUser } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)

// 当前登录用户与角色（仅 role=1 展示管理员菜单）
const currentUser = getCurrentUser()
const admin = isAdminUser(currentUser)

// 按当前用户角色过滤后的可见菜单，序号随可见项动态生成
const menus = computed(() =>
  [
    { path: '/home/user', label: '用户管理', icon: User, admin: true },
    { path: '/home/assistant', label: '智慧助手', icon: MagicStick, admin: false },
    { path: '/home/book', label: '图书管理', icon: Reading, admin: false },
    { path: '/home/category', label: '分类管理', icon: FolderOpened, admin: true },
    { path: '/home/borrow', label: '借阅记录', icon: Tickets, admin: false },
  ].filter((m) => !m.admin || admin)
)

const userLabel = computed(() => {
  if (!currentUser) {
    return '未登录'
  }
  const roleText = currentUser.roleName || (admin ? '管理员' : '普通用户')
  return `${roleText} · ${currentUser.realname || currentUser.username}`
})

const handleLogout = () => {
  clearCurrentUser()
  router.replace('/')
}

// 主题作用域：仅在控制台路由下为 body 挂载主题类，避免影响登录/注册页
onMounted(() => {
  document.body.classList.add('nct-theme')
})

onUnmounted(() => {
  document.body.classList.remove('nct-theme')
})
</script>
<style scoped>
   .layout{
    position: relative;
    height: 100%;
    width: 100%;
    display: flex;
    flex-direction: column;
    gap: 18px;
    padding: 20px 24px 24px 26px;
    box-sizing: border-box;
    background-color: #f6f7f2;
    background-image:
      radial-gradient(560px 340px at 6% 0%, #edf2ec 0%, rgba(237, 242, 236, 0) 70%),
      radial-gradient(600px 380px at 98% 100%, #f4eee0 0%, rgba(244, 238, 224, 0) 70%),
      radial-gradient(rgba(98, 120, 88, 0.05) 1px, transparent 1.3px);
    background-size: auto, auto, 22px 22px;
    overflow: hidden;
   }

   /* ---------- 顶栏 ---------- */
   .header{
    height: 76px;
    flex: 0 0 76px;
   }
   .header-c{
    position: relative;
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 22px;
    background: #faf8f0;
    border: 1px solid #f0f1e7;
    border-radius: 18px;
    box-shadow: 0 8px 22px rgba(98, 120, 88, 0.08);
    overflow: hidden;
   }
   .header-c::before{
    content: "";
    position: absolute;
    right: -36px;
    top: -58px;
    width: 220px;
    height: 150px;
    border-radius: 50%;
    background: #f3e9d2;
    opacity: 0.5;
    pointer-events: none;
   }
   .header-wind{
    position: absolute;
    right: 132px;
    top: 8px;
    width: 170px;
    height: auto;
    opacity: 0.75;
    pointer-events: none;
   }
   .header-left{
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    gap: 14px;
   }
   .logo-frame{
    width: 48px;
    height: 48px;
    flex: 0 0 48px;
    padding: 4px;
    box-sizing: border-box;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f3e9d2;
    border: 2px solid #fbf7ec;
    border-radius: 14px;
    transform: rotate(-3deg);
    box-shadow: 0 4px 10px rgba(182, 160, 112, 0.18);
   }
   .logo{
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
    border-radius: 10px;
    filter: grayscale(1) brightness(0.95);
    opacity: 0.85;
   }
   .brand{
    display: flex;
    flex-direction: column;
    gap: 4px;
    line-height: 1;
   }
   .brand h1{
    margin: 0;
    font-family: "STKaiti", "KaiTi", Georgia, "Times New Roman", serif;
    font-size: 32px;
    font-weight: 700;
    letter-spacing: 0.04em;
    line-height: 1;
    color: #3a3a34;
   }
   .brand-accent{
    color: #627858;
   }
   .brand-sub{
    font-family: Georgia, "Times New Roman", serif;
    font-style: italic;
    font-size: 11px;
    letter-spacing: 0.08em;
    color: #8f9488;
   }
   .header-right{
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    gap: 14px;
   }
   .sys-state{
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 14px;
    background: #f3e9d2;
    color: #6e6045;
    border: 1px solid #eadfc6;
    border-radius: 999px;
    box-shadow: 0 2px 6px rgba(198, 172, 120, 0.12);
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 0.03em;
    white-space: nowrap;
   }
   .sys-state .dot{
    width: 7px;
    height: 7px;
    flex: 0 0 7px;
    display: inline-block;
    border-radius: 50%;
    background: #8fae84;
    box-shadow: 0 0 0 3px rgba(143, 174, 132, 0.2);
   }
   .sys-state em{
    font-style: normal;
    font-weight: 400;
    color: #8a7b5c;
    letter-spacing: 0.02em;
   }
   .user-chip{
    display: flex;
    align-items: center;
    gap: 10px;
   }
   .user-id{
    padding: 4px 10px;
    background: #f3e9d2;
    border: 1px solid #eadfc6;
    border-radius: 999px;
    font-family: Georgia, "Times New Roman", serif;
    font-style: italic;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.04em;
    color: #6e6045;
    white-space: nowrap;
   }
   .logout-btn{
    padding: 4px 10px;
    background: transparent;
    border: 1px solid #e2d6bd;
    border-radius: 999px;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.02em;
    color: #8a7b5c;
    cursor: pointer;
    transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease;
    white-space: nowrap;
   }
   .logout-btn:hover{
    background: #f7ece7;
    border-color: #e2bdb2;
    color: #a45e50;
   }
   .avatar{
    width: 38px;
    height: 38px;
    display: block;
    object-fit: cover;
    border-radius: 12px;
    border: 2px solid #f3e9d2;
    padding: 2px;
    box-sizing: border-box;
    background: #faf8f0;
    filter: grayscale(0.45) sepia(0.12);
    box-shadow: 0 4px 10px rgba(98, 120, 88, 0.14);
   }

   /* ---------- 主体 ---------- */
   .section{
    flex: 1;
    min-height: 0;
    display: flex;
    gap: 18px;
   }
   .left{
    width: 236px;
    flex: 0 0 236px;
    height: 100%;
   }
   .left-c{
    position: relative;
    height: 100%;
    box-sizing: border-box;
    padding: 18px 14px 14px;
    display: flex;
    flex-direction: column;
    gap: 12px;
    background: #faf8f0;
    border: 1px solid #f0f1e7;
    border-radius: 18px;
    box-shadow: 0 8px 22px rgba(98, 120, 88, 0.07);
    overflow: hidden;
   }
   .left-c::before{
    content: "";
    position: absolute;
    right: -46px;
    top: -46px;
    width: 150px;
    height: 150px;
    border-radius: 50%;
    background: radial-gradient(circle, #f3e9d2 0%, rgba(243, 233, 210, 0) 70%);
    opacity: 0.8;
    pointer-events: none;
   }
   .panel-label{
    position: relative;
    z-index: 1;
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    padding: 2px 8px 12px;
    border-bottom: 1px dashed #e8e4d5;
   }
   .panel-label span{
    display: flex;
    align-items: center;
    gap: 8px;
    font-family: Georgia, "Times New Roman", serif;
    font-size: 13px;
    font-weight: 600;
    letter-spacing: 0.12em;
    color: #627858;
   }
   .panel-label span::before{
    content: "";
    width: 9px;
    height: 9px;
    display: inline-block;
    background: #afc2a9;
    border-radius: 50% 0 50% 50%;
    transform: rotate(-45deg);
   }
   .panel-label em{
    font-style: normal;
    font-size: 11px;
    font-weight: 400;
    letter-spacing: 0.04em;
    color: #a6a79e;
   }
   .el-menu-vertical-demo {
    background: transparent;
    border-right: none;
    padding: 0;
   }
   .left-c :deep(.el-menu){
    position: relative;
    z-index: 1;
    background: transparent;
    border-right: none;
    padding: 0;
   }
   .left-c :deep(.el-menu-item){
    position: relative;
    height: 46px;
    line-height: 46px;
    padding: 0 14px !important;
    margin-bottom: 6px;
    background: transparent;
    border: 1px solid transparent;
    border-radius: 12px;
    color: #6f7069;
    font-size: 13.5px;
    font-weight: 600;
    letter-spacing: 0.02em;
    transition: background-color 0.18s ease, color 0.18s ease, border-color 0.18s ease,
      box-shadow 0.18s ease;
   }
   .left-c :deep(.el-menu-item .menu-idx){
    display: inline-block;
    width: 22px;
    margin-right: 6px;
    font-family: Georgia, "Times New Roman", serif;
    font-style: italic;
    font-size: 11px;
    font-weight: 400;
    letter-spacing: 0.02em;
    color: #b9c5b4;
   }
   .left-c :deep(.el-menu-item .el-icon){
    width: 16px;
    margin-right: 8px;
    font-size: 15px;
    color: #9dae97;
   }
   .left-c :deep(.el-menu-item:hover){
    background: #f3f4ec;
    color: #3a3a34;
   }
   .left-c :deep(.el-menu-item:hover .el-icon){
    color: #627858;
   }
   .left-c :deep(.el-menu-item.is-active){
    background: #e7efe3;
    border-color: #d6e2d0;
    color: #4f6447;
    font-weight: 700;
    box-shadow: inset 3px 0 0 #8fae84;
   }
   .left-c :deep(.el-menu-item.is-active .el-icon),
   .left-c :deep(.el-menu-item.is-active .menu-idx){
    color: #627858;
   }
   .left-c :deep(.el-menu-item.is-active:hover){
    background: #e2ecdd;
    border-color: #c9dac2;
   }
   .town-scene{
    position: relative;
    z-index: 1;
    margin-top: auto;
    padding: 0 6px 2px;
    pointer-events: none;
    opacity: 0.95;
   }
   .town-scene svg{
    display: block;
    width: 100%;
    height: auto;
    animation: townBreeze 7s ease-in-out infinite;
   }
   @keyframes townBreeze{
    0%, 100% { transform: translateY(0); }
    50% { transform: translateY(-3px); }
   }
   .left-foot{
    position: relative;
    z-index: 1;
    display: flex;
    justify-content: space-between;
    padding: 12px 6px 2px;
    font-family: Georgia, "Times New Roman", serif;
    font-style: italic;
    font-size: 10px;
    letter-spacing: 0.08em;
    color: #b0b3aa;
   }
   .main{
    flex: 1;
    min-width: 0;
    height: 100%;
   }
   .main-c{
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    padding: 20px;
    position: relative;
    overflow: auto;
    background-color: #faf8f0;
    background-image:
      radial-gradient(460px 260px at 100% 0%, rgba(243, 233, 210, 0.42) 0%, rgba(243, 233, 210, 0) 70%),
      radial-gradient(420px 260px at 0% 100%, rgba(221, 231, 223, 0.48) 0%, rgba(221, 231, 223, 0) 70%);
    border: 1px solid #f0f1e7;
    border-radius: 18px;
    box-shadow: 0 8px 24px rgba(98, 120, 88, 0.07);
   }

   /* ---------- 移动端适配：导航转为横向小纸条 ---------- */
   @media (max-width: 960px) {
    .layout{
      padding: 12px;
      gap: 12px;
    }
    .header{
      height: 62px;
      flex: 0 0 62px;
    }
    .header-c{
      padding: 0 14px;
      border-radius: 16px;
    }
    .header-c::before{
      display: none;
    }
    .header-wind{
      display: none;
    }
    .header-left{
      gap: 10px;
    }
    .logo-frame{
      width: 38px;
      height: 38px;
      flex: 0 0 38px;
      padding: 3px;
      border-radius: 12px;
    }
    .brand h1{
      font-size: 24px;
    }
    .brand-sub{
      font-size: 9px;
      letter-spacing: 0.04em;
    }
    .sys-state{
      display: none;
    }
    .user-chip{
      gap: 8px;
    }
    .avatar{
      width: 32px;
      height: 32px;
      border-radius: 10px;
    }
    .section{
      flex-direction: column;
      gap: 12px;
    }
    .left{
      width: 100%;
      flex: 0 0 auto;
      height: auto;
    }
    .left-c{
      flex-direction: row;
      align-items: center;
      padding: 8px 10px;
      gap: 8px;
      border-radius: 16px;
      overflow-x: auto;
      scrollbar-width: none;
    }
    .left-c::-webkit-scrollbar{
      display: none;
    }
    .left-c::before,
    .panel-label,
    .town-scene,
    .left-foot{
      display: none;
    }
    .left-c :deep(.el-menu){
      display: flex;
      align-items: center;
      gap: 6px;
      width: 100%;
    }
    .left-c :deep(.el-menu-item){
      flex: 0 0 auto;
      height: 38px;
      line-height: 38px;
      margin-bottom: 0;
      padding: 0 13px !important;
      font-size: 12px;
      border-radius: 10px;
    }
    .left-c :deep(.el-menu-item .menu-idx){
      display: none;
    }
    .left-c :deep(.el-menu-item .el-icon){
      margin-right: 5px;
      font-size: 14px;
    }
    .main{
      flex: 1;
      min-height: 0;
      width: 100%;
      height: auto;
      display: flex;
      flex-direction: column;
    }
    .main-c{
      flex: 1;
      min-height: 0;
      height: auto;
      padding: 12px;
      border-radius: 16px;
    }
   }
   @media (max-width: 480px) {
    .brand h1{
      font-size: 22px;
    }
    .brand-sub{
      display: none;
    }
    .user-id{
      display: none;
    }
   }
   @media (prefers-reduced-motion: reduce) {
    .town-scene svg{
      animation: none;
    }
   }
</style>
