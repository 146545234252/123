import { createRouter, createWebHistory } from 'vue-router'
import login from '../views/login.vue'
import { getCurrentUser, isAdminUser } from '@/utils/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: login
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue')
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/reg.vue')
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/home.vue'),
      children: [
        {
          path: '/home/user',
          component: () => import('../views/user.vue')
        },
        {
          path: '/home/assistant',
          component: () => import('../views/assistant.vue')
        },
        {
          path: '/home/book',
          component: () => import('../views/book.vue')
        },
        {
          path: '/home/book/:id',
          component: () => import('../views/bookDetail.vue')
        },
        {
          path: '/home/category',
          component: () => import('../views/category.vue')
        },
        {
          path: '/home/borrow',
          component: () => import('../views/borrow.vue')
        },
        {
          // 旧“资源管理”入口统一指向图书管理
          path: '/home/resource',
          redirect: '/home/book'
        }
      ]
    }
  ]
})

// 登录态与页面权限守卫：管理员页面仅 role=1 可进入
router.beforeEach((to) => {
  if (to.path.startsWith('/home')) {
    const user = getCurrentUser()
    if (!user) {
      return { path: '/', query: { redirect: to.fullPath } }
    }
    if ((to.path === '/home/user' || to.path === '/home/category') && !isAdminUser(user)) {
      return { path: '/home/book' }
    }
  }
  return true
})

export default router
