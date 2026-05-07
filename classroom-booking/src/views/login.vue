<template>
  <div class="login-wrap">
    <div class="login-left">
      <div class="brand">
        <div class="brand-mark">
          <svg width="36" height="36" viewBox="0 0 36 36" fill="none">
            <rect width="36" height="36" rx="8" fill="#0F2554"/>
            <rect x="8" y="8" width="9" height="9" fill="#D97706"/>
            <rect x="19" y="8" width="9" height="9" fill="white" opacity="0.6"/>
            <rect x="8" y="19" width="9" height="9" fill="white" opacity="0.3"/>
            <rect x="19" y="19" width="9" height="9" fill="white"/>
          </svg>
        </div>
        <div>
          <div class="brand-name">智汇教室</div>
          <div class="brand-sub">教室预约管理系统</div>
        </div>
      </div>

      <div class="login-headline">
        <div class="headline-num num">01</div>
        <h1>校园教室<br>智能预约平台</h1>
        <p>数字化管理教室资源，让每一间教室都被善用</p>
      </div>

      <div class="login-stats">
        <div class="stat-item">
          <div class="stat-num num">500+</div>
          <div class="stat-label">在线用户</div>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <div class="stat-num num">99%</div>
          <div class="stat-label">系统可用率</div>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <div class="stat-num num">3s</div>
          <div class="stat-label">响应时间</div>
        </div>
      </div>
    </div>

    <div class="login-right">
      <div class="login-card">
        <div class="card-header">
          <h2>登录账户</h2>
          <p>请选择您的身份后登录</p>
        </div>

        <div class="role-group">
          <button
            v-for="role in roles" :key="role.value"
            class="role-btn"
            :class="{ active: selectedRole === role.value }"
            @click="selectedRole = role.value; form.username=''; form.password=''"
          >
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none" v-html="role.svgPath"></svg>
            {{ role.label }}
          </button>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="field" :class="{ error: errors.username }">
            <label>{{ currentRole.usernamePlaceholder }}</label>
            <input
              v-model="form.username"
              :placeholder="'请输入' + currentRole.usernamePlaceholder"
              autocomplete="username"
              @input="errors.username = ''"
            />
            <span class="field-error" v-if="errors.username">{{ errors.username }}</span>
          </div>

          <div class="field" :class="{ error: errors.password }">
            <label>密码</label>
            <div class="input-wrap">
              <input
                v-model="form.password"
                :type="showPwd ? 'text' : 'password'"
                placeholder="请输入密码"
                autocomplete="current-password"
                @input="errors.password = ''"
              />
              <button type="button" class="pwd-toggle" @click="showPwd = !showPwd">
                <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
                  <template v-if="showPwd">
                    <path d="M1 8C1 8 3.5 3 8 3s7 5 7 5-2.5 5-7 5S1 8 1 8z" stroke="currentColor" stroke-width="1.2"/>
                    <circle cx="8" cy="8" r="2" stroke="currentColor" stroke-width="1.2"/>
                  </template>
                  <template v-else>
                    <path d="M1 8C1 8 3.5 3 8 3s7 5 7 5-2.5 5-7 5S1 8 1 8z" stroke="currentColor" stroke-width="1.2"/>
                    <circle cx="8" cy="8" r="2" stroke="currentColor" stroke-width="1.2"/>
                    <line x1="2" y1="2" x2="14" y2="14" stroke="currentColor" stroke-width="1.2"/>
                  </template>
                </svg>
              </button>
            </div>
            <span class="field-error" v-if="errors.password">{{ errors.password }}</span>
          </div>

          <button type="submit" class="submit-btn" :disabled="loading">
            <span v-if="!loading">登录</span>
            <span v-else class="spinner"></span>
          </button>
        </form>

        <div class="hint-box">
          <div class="hint-title">测试账号</div>
          <div class="hint-accounts">
            <span v-for="a in currentRole.demoAccounts" :key="a.username"
              class="hint-chip" @click="fillAccount(a)">
              {{ a.username }} / {{ a.password }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const showPwd = ref(false)
const selectedRole = ref('STUDENT')
const errors = reactive({ username: '', password: '' })

const roles = [
  {
    value: 'STUDENT', label: '学生',
    usernamePlaceholder: '学号',
    svgPath: `<path d="M8 2L14 5v3c0 3.3-2.5 6.4-6 7C2.5 14.4 0 11.3 0 8V5l6-3z" fill="none" stroke="currentColor" stroke-width="1.2"/>`,
    demoAccounts: [
      { username: 'student001', password: '123456', name: '张三' },
      { username: 'student002', password: '123456', name: '李四' },
    ]
  },
  {
    value: 'TEACHER', label: '教师',
    usernamePlaceholder: '工号',
    svgPath: `<circle cx="8" cy="5" r="3" stroke="currentColor" stroke-width="1.2" fill="none"/><path d="M2 14c0-3.3 2.7-6 6-6s6 2.7 6 6" stroke="currentColor" stroke-width="1.2" fill="none"/>`,
    demoAccounts: [
      { username: 'teacher001', password: '123456', name: '王老师' },
    ]
  },
  {
    value: 'ADMIN', label: '管理员',
    usernamePlaceholder: '管理员账号',
    svgPath: `<rect x="1" y="1" width="6" height="6" rx="1" stroke="currentColor" stroke-width="1.2" fill="none"/><rect x="9" y="1" width="6" height="6" rx="1" stroke="currentColor" stroke-width="1.2" fill="none"/><rect x="1" y="9" width="6" height="6" rx="1" stroke="currentColor" stroke-width="1.2" fill="none"/><rect x="9" y="9" width="6" height="6" rx="1" stroke="currentColor" stroke-width="1.2" fill="none"/>`,
    demoAccounts: [
      { username: 'admin', password: 'admin123', name: '系统管理员' },
    ]
  },
]

const currentRole = computed(() => roles.find(r => r.value === selectedRole.value))
const form = reactive({ username: '', password: '' })

const mockUsers = [
  { username: 'student001', password: '123456', role: 'STUDENT', name: '张三' },
  { username: 'student002', password: '123456', role: 'STUDENT', name: '李四' },
  { username: 'teacher001', password: '123456', role: 'TEACHER', name: '王老师' },
  { username: 'admin', password: 'admin123', role: 'ADMIN', name: '系统管理员' },
]

function fillAccount(account) {
  form.username = account.username
  form.password = account.password
}

async function handleLogin() {
  errors.username = form.username ? '' : '请输入账号'
  errors.password = form.password ? '' : '请输入密码'
  if (errors.username || errors.password) return

  loading.value = true
  await new Promise(r => setTimeout(r, 700))

  const user = mockUsers.find(u => u.username === form.username && u.password === form.password)

  if (!user) {
    ElMessage.error('账号或密码错误')
    loading.value = false
    return
  }
  if (user.role !== selectedRole.value) {
    const map = { STUDENT: '学生', TEACHER: '教师', ADMIN: '管理员' }
    ElMessage.warning(`请切换到【${map[user.role]}】身份登录`)
    loading.value = false
    return
  }

  localStorage.setItem('token', 'mock-' + user.role)
  localStorage.setItem('userInfo', JSON.stringify(user))
  ElMessage.success(`欢迎，${user.name}`)

  if (user.role === 'ADMIN') {
    router.push('/admin/approve')
  } else if (user.role === 'TEACHER') {
    router.push('/teacher/search')
  } else {
    router.push('/student/search')
  }

  loading.value = false
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1fr 1fr;
}

.login-left {
  background: var(--ink);
  padding: 48px 56px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}
.login-left::before {
  content: '';
  position: absolute;
  right: -60px; top: -60px;
  width: 260px; height: 260px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.06);
}
.login-left::after {
  content: '';
  position: absolute;
  left: -40px; bottom: -40px;
  width: 180px; height: 180px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.06);
}

.brand { display: flex; align-items: center; gap: 12px; }
.brand-name { color: white; font-size: 16px; font-weight: 600; line-height: 1.2; }
.brand-sub { color: rgba(255,255,255,0.45); font-size: 12px; }

.login-headline { position: relative; z-index: 1; }
.headline-num { font-size: 72px; font-weight: 700; color: rgba(255,255,255,0.07); line-height: 1; margin-bottom: -16px; }
.login-headline h1 { font-size: 36px; font-weight: 700; color: white; line-height: 1.25; margin-bottom: 16px; }
.login-headline p { color: rgba(255,255,255,0.5); font-size: 14px; line-height: 1.7; }

.login-stats { display: flex; align-items: center; gap: 24px; position: relative; z-index: 1; }
.stat-item { text-align: left; }
.stat-num { font-size: 28px; font-weight: 700; color: white; }
.stat-label { font-size: 12px; color: rgba(255,255,255,0.4); margin-top: 2px; }
.stat-divider { width: 1px; height: 36px; background: rgba(255,255,255,0.12); }

.login-right {
  background: var(--surface);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: var(--white);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 36px 32px;
}

.card-header { margin-bottom: 28px; }
.card-header h2 { font-size: 22px; font-weight: 700; color: var(--ink); }
.card-header p { font-size: 13px; color: var(--ink-muted); margin-top: 4px; }

.role-group { display: flex; gap: 8px; margin-bottom: 24px; }
.role-btn {
  flex: 1;
  display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 9px 6px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--ink-muted);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.15s;
}
.role-btn:hover { border-color: var(--ink-faint); color: var(--ink); }
.role-btn.active { border-color: var(--ink); background: var(--ink); color: white; }

.login-form { display: flex; flex-direction: column; gap: 16px; }
.field { display: flex; flex-direction: column; gap: 6px; }
.field label { font-size: 13px; font-weight: 500; color: var(--ink-mid); }
.field input {
  width: 100%; height: 42px; padding: 0 12px;
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  font-size: 14px; color: var(--ink); background: var(--white);
  outline: none; transition: border-color 0.15s;
}
.field input:focus { border-color: var(--ink); }
.field.error input { border-color: var(--red); }
.field-error { font-size: 12px; color: var(--red); }

.input-wrap { position: relative; }
.input-wrap input { padding-right: 40px; width: 100%; }
.pwd-toggle {
  position: absolute; right: 10px; top: 50%; transform: translateY(-50%);
  background: none; border: none; cursor: pointer;
  color: var(--ink-muted); display: flex; align-items: center; padding: 4px;
}
.pwd-toggle:hover { color: var(--ink); }

.submit-btn {
  height: 44px; width: 100%;
  background: var(--ink); color: white;
  border: none; border-radius: var(--radius-sm);
  font-size: 15px; font-weight: 600;
  cursor: pointer; margin-top: 4px;
  transition: opacity 0.15s;
  display: flex; align-items: center; justify-content: center;
}
.submit-btn:hover { opacity: 0.88; }
.submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }
.spinner {
  width: 18px; height: 18px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

.hint-box { margin-top: 20px; padding-top: 16px; border-top: 1px solid var(--border); }
.hint-title { font-size: 11px; color: var(--ink-muted); text-transform: uppercase; letter-spacing: 0.08em; margin-bottom: 8px; }
.hint-accounts { display: flex; flex-wrap: wrap; gap: 6px; }
.hint-chip {
  font-size: 12px; color: var(--ink-mid);
  background: var(--surface); border: 1px solid var(--border);
  border-radius: 4px; padding: 3px 8px;
  cursor: pointer; transition: all 0.15s;
  font-family: 'SF Mono', 'Consolas', monospace;
}
.hint-chip:hover { border-color: var(--ink); color: var(--ink); background: white; }

@media (max-width: 768px) {
  .login-wrap { grid-template-columns: 1fr; }
  .login-left { display: none; }
}
</style>