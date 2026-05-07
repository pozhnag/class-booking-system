<template>
  <div>
    <PageHeader title="个人中心" label="账户管理" />

    <div class="profile-layout">
      <!-- 左侧：基本信息 + 信誉中心 -->
      <div class="profile-left">

        <!-- 基本信息卡片 -->
        <div class="section-card">
          <div class="card-title">基本信息</div>
          <div class="user-banner">
            <div class="user-avatar-lg">{{ userInfo.name?.[0] || '用' }}</div>
            <div>
              <div class="user-name-lg">{{ userInfo.name }}</div>
              <div class="user-role-tag" :class="roleClass">{{ roleLabel }}</div>
            </div>
          </div>
          <div class="info-list">
            <div class="info-item" v-for="item in infoFields" :key="item.label">
              <span class="info-label">{{ item.label }}</span>
              <span class="info-value">{{ item.value }}</span>
            </div>
          </div>
        </div>

        <!-- 信誉中心卡片 -->
        <div class="section-card">
          <div class="card-title">信誉中心</div>
          <div class="credit-score-wrap">
            <div class="credit-score-main">
              <div class="credit-num num">{{ creditData.score }}</div>
              <div class="credit-total">/ 100</div>
            </div>
            <div class="credit-level-badge" :class="creditData.levelClass">
              {{ creditData.level }}
            </div>
          </div>

          <div class="credit-bar-wrap">
            <div class="credit-bar">
              <div class="credit-bar-fill" :style="{ width: creditData.score + '%' }"
                :class="creditData.levelClass"></div>
            </div>
          </div>

          <div class="credit-metrics">
            <div class="metric-item" v-for="m in creditMetrics" :key="m.label">
              <div class="metric-value num" :class="m.valueClass">{{ m.value }}</div>
              <div class="metric-label">{{ m.label }}</div>
            </div>
          </div>

          <div class="credit-desc">
            <div class="credit-desc-title">当前等级权限说明</div>
            <p>{{ creditData.desc }}</p>
          </div>

          <div class="credit-levels">
            <div class="level-item" v-for="lv in creditLevels" :key="lv.name"
              :class="{ 'level-active': lv.name === creditData.level }">
              <span class="level-dot" :class="lv.class"></span>
              <span class="level-name">{{ lv.name }}</span>
              <span class="level-range num">{{ lv.range }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：消息通知 -->
      <div class="profile-right">
        <div class="section-card">
          <div class="card-title-row">
            <div class="card-title">消息通知</div>
            <button class="btn-text" @click="markAllRead">全部已读</button>
          </div>

          <div class="msg-tabs">
            <button v-for="tab in msgTabs" :key="tab.value"
              class="msg-tab" :class="{ active: msgTab === tab.value }"
              @click="msgTab = tab.value">
              {{ tab.label }}
              <span class="msg-badge" v-if="unreadCount(tab.value)">
                {{ unreadCount(tab.value) }}
              </span>
            </button>
          </div>

          <div class="msg-list">
            <div class="msg-item" v-for="msg in filteredMsgs" :key="msg.id"
              :class="{ unread: !msg.read }" @click="readMsg(msg)">
              <div class="msg-dot" v-if="!msg.read"></div>
              <div class="msg-icon" :class="msg.iconClass">
                <svg width="14" height="14" viewBox="0 0 16 16" fill="none" v-html="msg.iconPath"></svg>
              </div>
              <div class="msg-content">
                <div class="msg-title">{{ msg.title }}</div>
                <div class="msg-body">{{ msg.body }}</div>
                <div class="msg-time">{{ msg.time }}</div>
              </div>
            </div>
            <div class="empty-state" v-if="filteredMsgs.length === 0">
              <svg width="32" height="32" viewBox="0 0 32 32" fill="none">
                <path d="M16 4C10.477 4 6 8.477 6 14v8l-2 2h24l-2-2v-8c0-5.523-4.477-10-10-10z" stroke="#C8CEDD" stroke-width="1.5" fill="none"/>
                <path d="M13 26a3 3 0 006 0" stroke="#C8CEDD" stroke-width="1.5"/>
              </svg>
              <p>暂无{{ msgTabs.find(t=>t.value===msgTab)?.label }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import PageHeader from '../../components/PageHeader.vue'

const userInfo = computed(() => {
  try { return JSON.parse(localStorage.getItem('userInfo') || '{}') } catch { return {} }
})

const roleLabel = computed(() => ({ STUDENT:'学生', TEACHER:'教师', ADMIN:'管理员' })[userInfo.value.role] || '用户')
const roleClass = computed(() => ({ STUDENT:'role-blue', TEACHER:'role-amber', ADMIN:'role-ink' })[userInfo.value.role])

const infoFields = computed(() => {
  const role = userInfo.value.role
  const base = [
    { label: role === 'STUDENT' ? '学号' : '工号', value: role === 'STUDENT' ? '2023010001' : role === 'TEACHER' ? 'T20230023' : 'ADMIN001' },
    { label: '姓名', value: userInfo.value.name || '—' },
    { label: '所属院系', value: '信息工程学院' },
    { label: '联系方式', value: '138****8888' },
    { label: '邮箱', value: 'user@school.edu.cn' },
  ]
  if (role === 'STUDENT') base.push({ label: '班级', value: '信管2301班' })
  if (role === 'TEACHER') base.push({ label: '职称', value: '副教授' })
  return base
})

// 信誉数据（模拟）
const creditData = ref({
  score: 88,
  level: '良好',
  levelClass: 'level-good',
  desc: '您的信誉状态良好，可正常使用所有预约功能，包括常规预约和紧急预约通道。'
})

const creditMetrics = [
  { label: '履约率', value: '92%', valueClass: 'metric-green' },
  { label: '违规次数', value: '1次', valueClass: 'metric-normal' },
  { label: '取消率', value: '8%', valueClass: 'metric-normal' },
  { label: '本月预约', value: '6次', valueClass: 'metric-normal' },
]

const creditLevels = [
  { name: '优秀', range: '90–100', class: 'dot-green' },
  { name: '良好', range: '75–89', class: 'dot-blue' },
  { name: '一般', range: '60–74', class: 'dot-amber' },
  { name: '受限', range: '0–59',  class: 'dot-red' },
]

// 消息通知
const msgTab = ref('all')
const msgTabs = [
  { value: 'all',      label: '全部' },
  { value: 'booking',  label: '预约通知' },
  { value: 'schedule', label: '课表预警' },
]

const messages = ref([
  { id:1, type:'booking', title:'预约申请已通过', body:'您申请的 A101 教室（5月10日 第3-4节）已审批通过', time:'2小时前', read:false, iconClass:'icon-green', iconPath:'<path d="M3 8l4 4 6-6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>' },
  { id:2, type:'booking', title:'预约申请已拒绝', body:'您申请的 B305 教室（5月8日 第7-8节）已被拒绝：该时段已被占用', time:'1天前', read:false, iconClass:'icon-red', iconPath:'<path d="M4 4l8 8M12 4l-8 8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>' },
  { id:3, type:'booking', title:'打卡提醒', body:'您预约的 A203 教室（今日 第5-6节）将在30分钟后开始，请准时到场打卡', time:'3天前', read:true, iconClass:'icon-amber', iconPath:'<circle cx="8" cy="8" r="6" stroke="currentColor" stroke-width="1.3" fill="none"/><path d="M8 5v4l2 2" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>' },
  { id:4, type:'schedule', title:'课表变更预警', body:'您预约的 A101 教室在5月15日第3-4节新增了教学安排，该预约可能受到影响', time:'5天前', read:true, iconClass:'icon-amber', iconPath:'<path d="M8 3v6M8 11v2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/><circle cx="8" cy="8" r="6.5" stroke="currentColor" stroke-width="1.3" fill="none"/>' },
])

const filteredMsgs = computed(() =>
  msgTab.value === 'all' ? messages.value : messages.value.filter(m => m.type === msgTab.value)
)
function unreadCount(type) {
  const list = type === 'all' ? messages.value : messages.value.filter(m => m.type === type)
  return list.filter(m => !m.read).length || 0
}
function readMsg(msg) { msg.read = true }
function markAllRead() { messages.value.forEach(m => m.read = true) }
</script>

<style scoped>
.profile-layout { display: grid; grid-template-columns: 380px 1fr; gap: 20px; align-items: start; }

.profile-left { display: flex; flex-direction: column; gap: 20px; }

.section-card {
  background: var(--white); border: 1px solid var(--border);
  border-radius: var(--radius-md); padding: 24px;
}
.card-title { font-size: 13px; font-weight: 600; color: var(--ink); margin-bottom: 16px; text-transform: uppercase; letter-spacing: 0.06em; }
.card-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.btn-text { background: none; border: none; font-size: 12px; color: var(--ink-muted); cursor: pointer; padding: 0; }
.btn-text:hover { color: var(--ink); }

/* 用户横幅 */
.user-banner { display: flex; align-items: center; gap: 14px; margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid var(--border); }
.user-avatar-lg { width: 52px; height: 52px; border-radius: 50%; background: var(--amber); color: white; display: flex; align-items: center; justify-content: center; font-size: 20px; font-weight: 700; flex-shrink: 0; }
.user-name-lg { font-size: 18px; font-weight: 700; color: var(--ink); margin-bottom: 6px; }
.user-role-tag { display: inline-block; font-size: 11px; font-weight: 500; padding: 2px 8px; border-radius: 4px; }
.role-blue { background: #EFF6FF; color: #1D4ED8; }
.role-amber { background: var(--amber-bg); color: var(--amber); }
.role-ink { background: var(--ink); color: white; }

/* 信息列表 */
.info-list { display: flex; flex-direction: column; gap: 12px; }
.info-item { display: flex; justify-content: space-between; align-items: center; font-size: 13px; }
.info-label { color: var(--ink-muted); }
.info-value { color: var(--ink); font-weight: 500; }

/* 信誉 */
.credit-score-wrap { display: flex; align-items: flex-end; justify-content: space-between; margin-bottom: 12px; }
.credit-score-main { display: flex; align-items: baseline; gap: 4px; }
.credit-num { font-size: 48px; font-weight: 700; color: var(--ink); line-height: 1; }
.credit-total { font-size: 16px; color: var(--ink-muted); }
.credit-level-badge { font-size: 12px; font-weight: 600; padding: 4px 12px; border-radius: 20px; }
.level-good    { background: #EFF6FF; color: #1D4ED8; }
.level-great   { background: var(--green-bg); color: var(--green); }
.level-normal  { background: var(--amber-bg); color: var(--amber); }
.level-limited { background: var(--red-bg); color: var(--red); }

.credit-bar-wrap { margin-bottom: 20px; }
.credit-bar { height: 6px; background: var(--surface); border-radius: 3px; overflow: hidden; }
.credit-bar-fill { height: 100%; border-radius: 3px; transition: width 0.8s ease; }
.credit-bar-fill.level-great   { background: var(--green); }
.credit-bar-fill.level-good    { background: #1D4ED8; }
.credit-bar-fill.level-normal  { background: var(--amber); }
.credit-bar-fill.level-limited { background: var(--red); }

.credit-metrics { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; margin-bottom: 16px; }
.metric-item { background: var(--surface); border-radius: var(--radius-sm); padding: 10px; text-align: center; }
.metric-value { font-size: 16px; font-weight: 700; color: var(--ink); margin-bottom: 2px; }
.metric-green { color: var(--green); }
.metric-label { font-size: 11px; color: var(--ink-muted); }

.credit-desc { background: var(--surface); border-radius: var(--radius-sm); padding: 12px; margin-bottom: 16px; }
.credit-desc-title { font-size: 11px; font-weight: 600; color: var(--ink-muted); margin-bottom: 4px; text-transform: uppercase; letter-spacing: 0.06em; }
.credit-desc p { font-size: 13px; color: var(--ink-mid); line-height: 1.6; margin: 0; }

.credit-levels { display: flex; flex-direction: column; gap: 8px; }
.level-item { display: flex; align-items: center; gap: 8px; padding: 8px 10px; border-radius: var(--radius-sm); font-size: 13px; transition: background 0.15s; }
.level-item.level-active { background: var(--surface); }
.level-dot { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.dot-green { background: var(--green); }
.dot-blue  { background: #1D4ED8; }
.dot-amber { background: var(--amber); }
.dot-red   { background: var(--red); }
.level-name { flex: 1; color: var(--ink-mid); }
.level-range { font-size: 12px; color: var(--ink-muted); }

/* 消息 */
.msg-tabs { display: flex; gap: 0; border-bottom: 1px solid var(--border); margin-bottom: 16px; }
.msg-tab { display: flex; align-items: center; gap: 6px; padding: 8px 14px; background: none; border: none; font-size: 13px; color: var(--ink-muted); cursor: pointer; border-bottom: 2px solid transparent; margin-bottom: -1px; transition: all 0.15s; }
.msg-tab:hover { color: var(--ink); }
.msg-tab.active { color: var(--ink); border-bottom-color: var(--ink); font-weight: 500; }
.msg-badge { font-size: 10px; font-weight: 700; background: var(--red); color: white; border-radius: 10px; padding: 1px 5px; }

.msg-list { display: flex; flex-direction: column; gap: 2px; }
.msg-item { display: flex; align-items: flex-start; gap: 12px; padding: 12px; border-radius: var(--radius-sm); cursor: pointer; transition: background 0.15s; position: relative; }
.msg-item:hover { background: var(--surface); }
.msg-item.unread { background: #FAFBFF; }
.msg-dot { position: absolute; top: 16px; left: 4px; width: 6px; height: 6px; border-radius: 50%; background: var(--red); }
.msg-icon { width: 28px; height: 28px; border-radius: 50%; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.icon-green { background: var(--green-bg); color: var(--green); }
.icon-red   { background: var(--red-bg); color: var(--red); }
.icon-amber { background: var(--amber-bg); color: var(--amber); }
.msg-content { flex: 1; min-width: 0; }
.msg-title { font-size: 13px; font-weight: 500; color: var(--ink); margin-bottom: 3px; }
.msg-body  { font-size: 12px; color: var(--ink-muted); line-height: 1.5; margin-bottom: 4px; }
.msg-time  { font-size: 11px; color: var(--ink-faint); }

.empty-state { display: flex; flex-direction: column; align-items: center; gap: 10px; padding: 40px 0; color: var(--ink-muted); font-size: 13px; }

@media (max-width: 900px) {
  .profile-layout { grid-template-columns: 1fr; }
}
</style>