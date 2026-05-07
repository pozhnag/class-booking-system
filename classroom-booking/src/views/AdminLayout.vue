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
        <span>管理后台</span>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/admin/approve" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M3 8.5l3 3 7-7" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          预约审批
        </router-link>
        <router-link to="/admin/rooms" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <rect x="1.5" y="4" width="13" height="10" rx="1" stroke="currentColor" stroke-width="1.3"/>
            <path d="M5 14V8h6v6M8 4V2" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
          </svg>
          教室管理
        </router-link>
        <router-link to="/admin/schedule" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M8 1v10M4 7l4 4 4-4" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 13h12" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
          </svg>
          课表导入
        </router-link>
        <!-- 第十步新增：信誉管理入口[cite: 11] -->
        <router-link to="/admin/credit" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M8 1L2 4v7c0 3 6 4 6 4s6-1 6-4V4L8 1z" stroke="currentColor" stroke-width="1.3" fill="none"/>
          </svg>
          信誉管理
        </router-link>
        <router-link to="/admin/stats" class="nav-item" active-class="active">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M2 12l3.5-4 3 2.5L12 5l2 2" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          统计分析
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <div class="user-avatar">管</div>
          <div>
            <div class="user-name">{{ userInfo.name }}</div>
            <div class="user-role">系统管理员</div>
          </div>
        </div>
        <button class="logout-btn" @click="logout">退出</button>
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
/* 保持原有 CSS 逻辑[cite: 11] */
.layout { display: flex; min-height: 100vh; }
.sidebar { width: 220px; flex-shrink: 0; background: var(--ink); display: flex; flex-direction: column; position: fixed; left: 0; top: 0; bottom: 0; z-index: 100; }
.sidebar-brand { display: flex; align-items: center; gap: 10px; padding: 24px 20px 20px; border-bottom: 1px solid rgba(255,255,255,0.07); color: white; font-size: 15px; font-weight: 600; }
.sidebar-nav { flex: 1; padding: 12px 10px; display: flex; flex-direction: column; gap: 2px; }
.nav-item { display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: var(--radius-sm); color: rgba(255,255,255,0.55); text-decoration: none; font-size: 14px; transition: all 0.15s; }
.nav-item:hover { background: rgba(255,255,255,0.07); color: rgba(255,255,255,0.85); }
.nav-item.active { background: rgba(255,255,255,0.12); color: white; }
.sidebar-footer { padding: 16px 14px; border-top: 1px solid rgba(255,255,255,0.07); display: flex; align-items: center; justify-content: space-between; }
.user-avatar { width: 32px; height: 32px; border-radius: 50%; background: var(--amber); color: white; display: flex; align-items: center; justify-content: center; font-size: 13px; flex-shrink: 0; }
.user-name { font-size: 13px; color: white; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.logout-btn { padding: 6px 10px; border-radius: var(--radius-sm); background: rgba(255,255,255,0.07); border: none; color: rgba(255,255,255,0.5); font-size: 12px; cursor: pointer; }
.main-area { margin-left: 220px; flex: 1; }
.main-content { padding: 32px 36px; }
</style>