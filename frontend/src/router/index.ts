import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout/Layout.vue'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/Login.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/Register.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/',
      component: Layout,
      redirect: '/login',
      children: [
        // 管理员路由
        {
          path: 'admin/dashboard',
          name: 'admin-dashboard',
          component: () => import('@/views/Admin/Dashboard.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '仪表板' }
        },
        {
          path: 'admin/sports-meets',
          name: 'admin-sports-meets',
          component: () => import('@/views/Admin/SportsMeetManagement.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '运动会管理' }
        },
        {
          path: 'admin/event-types',
          name: 'admin-event-types',
          component: () => import('@/views/Admin/EventTypeManagement.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '赛事类型管理' }
        },
        {
          path: 'admin/events',
          name: 'admin-events',
          component: () => import('@/views/Admin/EventManagement.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '项目管理' }
        },
        {
          path: 'admin/registrations',
          name: 'admin-registrations',
          component: () => import('@/views/Admin/RegistrationManagement.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '报名管理' }
        },
        {
          path: 'admin/results',
          name: 'admin-results',
          component: () => import('@/views/Admin/ResultManagement.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '成绩管理' }
        },
        {
          path: 'admin/users',
          name: 'admin-users',
          component: () => import('@/views/Admin/UserManagement.vue'),
          meta: { requiresAuth: true, role: 'admin', title: '用户管理' }
        },
  
        // 裁判员路由
        {
          path: 'judge/dashboard',
          name: 'judge-dashboard',
          component: () => import('@/views/Judge/Dashboard.vue'),
          meta: { requiresAuth: true, role: 'judge', title: '工作台' }
        },
        {
          path: 'judge/events',
          name: 'judge-events',
          component: () => import('@/views/Judge/EventManagement.vue'),
          meta: { requiresAuth: true, role: 'judge', title: '负责项目' }
        },
        {
          path: 'judge/registrations',
          name: 'judge-registrations',
          component: () => import('@/views/Judge/RegistrationReview.vue'),
          meta: { requiresAuth: true, role: 'judge', title: '报名审核' }
        },
        {
          path: 'judge/results',
          name: 'judge-results',
          component: () => import('@/views/Judge/ResultEntry.vue'),
          meta: { requiresAuth: true, role: 'judge', title: '成绩录入' }
        },
        {
          path: 'judge/profile',
          name: 'judge-profile',
          component: () => import('@/views/Judge/Profile.vue'),
          meta: { requiresAuth: true, role: 'judge', title: '个人信息' }
        },

        // 运动员路由
        {
          path: 'athlete/dashboard',
          name: 'athlete-dashboard',
          component: () => import('@/views/Athlete/Dashboard.vue'),
          meta: { requiresAuth: true, role: 'athlete', title: '个人中心' }
        },
        {
          path: 'athlete/sports-meets',
          name: 'athlete-sports-meets',
          component: () => import('@/views/Athlete/SportsMeetList.vue'),
          meta: { requiresAuth: true, role: 'athlete', title: '运动会列表' }
        },
        {
          path: 'athlete/registrations',
          name: 'athlete-registrations',
          component: () => import('@/views/Athlete/RegistrationManagement.vue'),
          meta: { requiresAuth: true, role: 'athlete', title: '我的报名' }
        },
        {
          path: 'athlete/results',
          name: 'athlete-results',
          component: () => import('@/views/Athlete/MyResults.vue'),
          meta: { requiresAuth: true, role: 'athlete', title: '我的成绩' }
        },
        {
          path: 'athlete/profile',
          name: 'athlete-profile',
          component: () => import('@/views/Athlete/Profile.vue'),
          meta: { requiresAuth: true, role: 'athlete', title: '个人信息' }
        },

        // 用户路由
        {
          path: 'user/registrations',
          name: 'user-registrations',
          component: () => import('@/views/User/EventRegistration.vue'),
          meta: { requiresAuth: true, title: '赛事报名' }
        },
        {
          path: 'user/results',
          name: 'user-results',
          component: () => import('@/views/User/MyResults.vue'),
          meta: { requiresAuth: true, title: '我的成绩' }
        },

        // AI助手路由
        {
          path: 'ai-chat',
          name: 'ai-chat',
          component: () => import('@/views/AIChat.vue'),
          meta: { requiresAuth: true, title: 'AI助手' }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
    return
  }

  // 检查角色权限
  if (to.meta.role && userStore.user?.role !== to.meta.role) {
    // 如果没有特定角色要求或者用户角色不匹配，则重定向到对应角色的仪表板
    switch (userStore.user?.role) {
      case 'admin':
        next('/admin/dashboard')
        break
      case 'judge':
        next('/judge/dashboard')
        break
      case 'athlete':
        next('/athlete/dashboard')
        break
      default:
        // 默认跳转到登录页
        next('/login')
    }
    return
  }

  if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn) {
    switch (userStore.user?.role) {
      case 'admin':
        next('/admin/dashboard')
        break
      case 'judge':
        next('/judge/dashboard')
        break
      case 'athlete':
        next('/athlete/dashboard')
        break
      default:
        // 默认跳转到登录页
        next('/login')
    }
    return
  }

  next()
})

export default router
