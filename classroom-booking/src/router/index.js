import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('../views/Login.vue') },

  // 学生端
  {
    path: '/student',
    component: () => import('../views/StudentLayout.vue'),
    children: [
      { path: 'search',      component: () => import('../views/user/SearchRoom.vue') },
      { path: 'my-bookings', component: () => import('../views/user/MyBookings.vue') },
      { path: 'profile',     component: () => import('../views/common/Profile.vue') },
      { path: 'recurring',   component: () => import('../views/common/RecurringBooking.vue') },
      { path: 'urgent',      component: () => import('../views/common/UrgentBooking.vue') },
      { path: 'calendar',    component: () => import('../views/user/CalendarView.vue') },
      { path: 'visual',      component: () => import('../views/common/VisualDashboard.vue') },
    ]
  },

  // 教师端
  {
    path: '/teacher',
    component: () => import('../views/TeacherLayout.vue'),
    children: [
      { path: 'search',      component: () => import('../views/user/SearchRoom.vue') },
      { path: 'my-bookings', component: () => import('../views/user/MyBookings.vue') },
      { path: 'profile',     component: () => import('../views/common/Profile.vue') },
      { path: 'recurring',   component: () => import('../views/common/RecurringBooking.vue') },
      { path: 'urgent',      component: () => import('../views/common/UrgentBooking.vue') },
      { path: 'schedule',    component: () => import('../views/teacher/ScheduleQuery.vue') },
      { path: 'calendar',    component: () => import('../views/user/CalendarView.vue') },
      { path: 'visual',      component: () => import('../views/common/VisualDashboard.vue') },
    ]
  },

  // 管理员端
  {
    path: '/admin',
    component: () => import('../views/AdminLayout.vue'),
    children: [
      { path: 'approve',  component: () => import('../views/admin/Approve.vue') },
      { path: 'rooms',    component: () => import('../views/admin/RoomManage.vue') },
      { path: 'schedule', component: () => import('../views/admin/ScheduleImport.vue') },
      { path: 'stats',    component: () => import('../views/admin/Statistics.vue') },
      { path: 'profile',  component: () => import('../views/common/Profile.vue') },
      { path: 'visual',   component: () => import('../views/common/VisualDashboard.vue') },
      // 【第10步新增：注册信誉管理路由】
      { path: 'credit',   component: () => import('../views/admin/CreditRule.vue') },
    ]
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 建议增加一个简单的全局守卫，防止未登录访问后台
router.beforeEach((to, from, next) => {
  const userInfo = localStorage.getItem('userInfo')
  if (to.path.startsWith('/admin') || to.path.startsWith('/student') || to.path.startsWith('/teacher')) {
    if (!userInfo) {
      next('/login')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router