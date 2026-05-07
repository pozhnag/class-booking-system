<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="sidebar-brand">
        <svg width="28" height="28" viewBox="0 0 36 36" fill="none">
          <rect width="36" height="36" rx="8" fill="#0F2554"/>
          <rect x="8" y="8" width="9" height="9" fill="#D97706"/>
          <rect x="19" y="8" width="9" height="9" fill="white" opacity="0.6"/>
          <rect x="8" y="19" width="9" height="9" fill="white" opacity="0.3"/>
          <rect x="19" y="19" width="9" height="9" fill="white"/>
        </svg>
        <span>智汇教室</span>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-group-label">预约</div>
        <router-link to="/teacher/search" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <circle cx="7" cy="7" r="4.5" stroke="currentColor" stroke-width="1.3"/>
            <path d="M10.5 10.5L14 14" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
          </svg>
          查询&amp;预约教室
        </router-link>
        <router-link to="/teacher/recurring" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M2 8a6 6 0 1110.5-4M14 4v4h-4" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          周期性预约
        </router-link>
        <router-link to="/teacher/urgent" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <circle cx="8" cy="8" r="6.5" stroke="currentColor" stroke-width="1.3" fill="none"/>
            <path d="M8 4v5M8 11v1" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
          紧急预约
          <span class="nav-badge">急</span>
        </router-link>

        <div class="nav-group-label">管理</div>
        <router-link to="/teacher/my-bookings" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <rect x="2" y="3" width="12" height="11" rx="1.5" stroke="currentColor" stroke-width="1.3"/>
            <path d="M5 1.5V4M11 1.5V4" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
            <path d="M2 7h12" stroke="currentColor" stroke-width="1.3"/>
          </svg>
          我的预约
        </router-link>
        <router-link to="/teacher/schedule" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <rect x="1" y="2" width="14" height="12" rx="1.5" stroke="currentColor" stroke-width="1.3"/>
            <path d="M1 6h14M5 2v4M11 2v4" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
            <path d="M4 9h2M7 9h2M10 9h2M4 11.5h2M7 11.5h2" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
          </svg>
          课表关联查询
        </router-link>
        <router-link to="/teacher/calendar" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <rect x="1" y="2" width="14" height="12" rx="1.5" stroke="currentColor" stroke-width="1.3"/>
            <path d="M1 6h14M5 2v4M11 2v4" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
          </svg>
          教室日历
        </router-link>
        <!-- 第6步：新增 教室看板[cite: 6] -->
        <router-link to="/teacher/visual" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <rect x="2" y="2" width="5" height="5" rx="1" stroke="currentColor" stroke-width="1.3"/>
            <rect x="9" y="2" width="5" height="5" rx="1" stroke="currentColor" stroke-width="1.3"/>
            <rect x="2" y="9" width="5" height="5" rx="1" stroke="currentColor" stroke-width="1.3"/>
            <rect x="9" y="9" width="5" height="5" rx="1" stroke="currentColor" stroke-width="1.3"/>
          </svg>
          教室看板
        </router-link>
        <router-link to="/teacher/profile" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <circle cx="8" cy="5" r="3" stroke="currentColor" stroke-width="1.3" fill="none"/>
            <path d="M2 14c0-3.3 2.7-6 6-6s6 2.7 6 6" stroke="currentColor" stroke-width="1.3" fill="none"/>
          </svg>
          个人中心
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <div class="user-avatar">{{ userInfo.name?.[0] || '师' }}</div>
          <div>
            <div class="user-name">{{ userInfo.name }}</div>
            <div class="user-role">教师</div>
          </div>
        </div>
        <button class="logout-btn" @click="logout">
          <svg width="14" height="14" viewBox="0 0 16 16" fill="none">
            <path d="M6 2H3a1 1 0 00-1 1v10a1 1 0 001 1h3M10 11l4-3-4-3M14 8H6" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          退出
        </button>
      </div>
    </aside>

    <div class="main-area">
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userInfo = computed(() => {
  try { return JSON.parse(localStorage.getItem('userInfo') || '{}') } catch { return {} }
})
function logout() {
  localStorage.clear()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
/* 样式保持不变，已包含在 [source: 6] 中 */
.layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 220px; flex-shrink: 0; background: var(--ink);
  display: flex; flex-direction: column;
  position: fixed; left: 0; top: 0; bottom: 0; z-index: 100;
}
.sidebar-brand {
  display: flex; align-items: center; gap: 10px;
  padding: 24px 20px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.07);
  color: white; font-size: 15px; font-weight: 600;
}
.sidebar-nav { flex: 1; padding: 12px 10px; display: flex; flex-direction: column; gap: 2px; overflow-y: auto; }
.nav-group-label {
  font-size: 10px; font-weight: 600; letter-spacing: 0.1em;
  color: rgba(255,255,255,0.25); padding: 10px 12px 4px;
  text-transform: uppercase;
}
.nav-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 12px; border-radius: var(--radius-sm);
  color: rgba(255,255,255,0.55); text-decoration: none; font-size: 14px;
  transition: all 0.15s; position: relative;
}
.nav-item:hover { background: rgba(255,255,255,0.07); color: rgba(255,255,255,0.85); }
.nav-item.active { background: rgba(255,255,255,0.12); color: white; }
.nav-badge {
  margin-left: auto; font-size: 10px; font-weight: 700;
  background: var(--amber); color: white;
  border-radius: 4px; padding: 1px 5px;
}
.sidebar-footer {
  padding: 16px 14px; border-top: 1px solid rgba(255,255,255,0.07);
  display: flex; align-items: center; justify-content: space-between; gap: 8px;
}
.user-info { display: flex; align-items: center; gap: 10px; min-width: 0; }
.user-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  background: var(--amber); color: white;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 600; flex-shrink: 0;
}
.user-name { font-size: 13px; color: white; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.user-role { font-size: 11px; color: rgba(255,255,255,0.4); }
.logout-btn {
  display: flex; align-items: center; gap: 4px;
  padding: 6px 10px; border-radius: var(--radius-sm);
  background: rgba(255,255,255,0.07); border: none;
  color: rgba(255,255,255,0.5); font-size: 12px; cursor: pointer;
  white-space: nowrap; flex-shrink: 0; transition: all 0.15s;
}
.logout-btn:hover { background: rgba(220,38,38,0.2); color: #fca5a5; }
.main-area { margin-left: 220px; flex: 1; min-height: 100vh; }
.main-content { padding: 32px 36px; }
</style>