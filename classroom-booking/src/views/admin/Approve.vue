<template>
  <div>
    <PageHeader title="预约审批" label="管理后台" />

    <div class="tab-bar">
      <button v-for="tab in tabs" :key="tab.value"
        class="tab-btn" :class="{ active: activeTab === tab.value }"
        @click="activeTab = tab.value; fetchList()">
        {{ tab.label }}
        <span class="tab-count" v-if="tab.value==='PENDING' && list.length && activeTab==='PENDING'">
          {{ list.length }}
        </span>
      </button>
    </div>

    <div class="table-wrap" v-if="list.length">
      <table class="data-table">
        <thead>
          <tr>
            <th>申请人</th>
            <th>信誉分</th> <!-- 新增：信誉分展示 -->
            <th>角色</th>
            <th>教室</th>
            <th>日期</th>
            <th>时间段</th>
            <th>用途</th>
            <th>人数</th>
            <th v-if="activeTab==='PENDING'">操作</th>
            <th v-else>结果</th>
          </tr>
        </thead>
        <tbody>
          <!-- 为紧急预约 row-urgent 添加特殊背景样式 -->
          <tr v-for="row in list" :key="row.id" :class="{ 'row-urgent': row.isUrgent && activeTab==='PENDING' }">
            <td class="td-name">
              <div class="applicant-info">
                {{ row.applicantName }}
                <!-- 紧急标识 -->
                <span v-if="row.isUrgent" class="urgent-badge">急</span>
              </div>
            </td>
            <td>
              <!-- 复用 Profile.vue 的信誉等级逻辑 -->
              <div class="credit-tag" :class="getCreditClass(row.creditScore)">
                <span class="dot"></span>
                <span class="num">{{ row.creditScore }}</span>
              </div>
            </td>
            <td>
              <span class="role-tag" :class="row.applicantRole==='TEACHER'?'tag-amber':'tag-blue'">
                {{ row.applicantRole==='TEACHER' ? '教师' : '学生' }}
              </span>
            </td>
            <td class="num">{{ row.roomName }}</td>
            <td class="num">{{ row.date }}</td>
            <td>{{ row.timeSlotLabel }}</td>
            <td>{{ row.purpose }}</td>
            <td class="num">{{ row.headcount }}</td>
            <td v-if="activeTab==='PENDING'">
              <div class="action-btns">
                <button class="btn-approve" @click="handleApprove(row)">通过</button>
                <button class="btn-reject"  @click="handleReject(row)">拒绝</button>
              </div>
            </td>
            <td v-else>
              <span class="status-badge" :class="row.status==='APPROVED'?'status-green':'status-red'">
                {{ row.status==='APPROVED' ? '已通过' : '已拒绝' }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="empty-state" v-else-if="!loading">
      <svg width="40" height="40" viewBox="0 0 40 40" fill="none">
        <path d="M8 10h24M8 20h16M8 30h10" stroke="#C8CEDD" stroke-width="1.5" stroke-linecap="round"/>
      </svg>
      <p>暂无{{ activeTab==='PENDING' ? '待审批' : '已审批' }}记录</p>
    </div>

    <!-- 审批意见弹窗 -->
    <div class="modal-overlay" v-if="modalVisible" @click.self="modalVisible = false">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ modalType === 'approve' ? '通过申请' : '拒绝申请' }}</h3>
          <button class="modal-close" @click="modalVisible = false">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <path d="M3 3l10 10M13 3L3 13" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="info-row"><span>申请人</span><strong>{{ currentRow?.applicantName }}</strong></div>
          <div class="info-row"><span>教室</span><strong class="num">{{ currentRow?.roomName }}</strong></div>
          <div class="info-row"><span>时间</span><strong>{{ currentRow?.date }} {{ currentRow?.timeSlotLabel }}</strong></div>
          <div class="form-field">
            <label>{{ modalType === 'approve' ? '审批意见（选填）' : '拒绝理由（必填）' }}</label>
            <textarea v-model="comment" class="comment-input"
              :placeholder="modalType==='approve' ? '同意使用' : '请说明拒绝原因…'"
              rows="3"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-ghost" @click="modalVisible = false">取消</button>
          <button
            :class="modalType==='approve' ? 'btn-primary' : 'btn-danger'"
            @click="submitDecision" :disabled="submitting">
            {{ submitting ? '提交中…' : (modalType==='approve' ? '确认通过' : '确认拒绝') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import PageHeader from '../../components/PageHeader.vue'

const activeTab = ref('PENDING')
const list = ref([])
const loading = ref(false)
const modalVisible = ref(false)
const modalType = ref('approve')
const currentRow = ref(null)
const comment = ref('')
const submitting = ref(false)

const tabs = [{ value:'PENDING', label:'待审批' }, { value:'DONE', label:'已审批' }]

const timeSlotMap = {
  '1-2':'第1-2节 08:00–09:40', '3-4':'第3-4节 10:00–11:40',
  '5-6':'第5-6节 14:00–15:40', '7-8':'第7-8节 16:00–17:40', '9-10':'第9-10节 19:00–20:40'
}

// 信誉分颜色逻辑[cite: 8]
function getCreditClass(score) {
  if (score >= 90) return 'credit-great'
  if (score >= 75) return 'credit-good'
  if (score >= 60) return 'credit-normal'
  return 'credit-limited'
}

async function fetchList() {
  loading.value = true
  try {
    const res = await api.getPendingApprovals()
    list.value = (res.data || []).map(b => ({ ...b, timeSlotLabel: timeSlotMap[b.timeSlot] || b.timeSlot }))
  } catch {
    // 模拟数据：增加了 creditScore(信誉分) 和 isUrgent(紧急标识)[cite: 7, 8]
    list.value = activeTab.value === 'PENDING' ? [
      { id:1, applicantName:'张三', applicantRole:'STUDENT', creditScore: 95, isUrgent: false, roomName:'A101', date:'2026-05-10', timeSlot:'3-4', timeSlotLabel:'第3-4节 10:00–11:40', purpose:'小组讨论', headcount:6, remark:'期末复习小组', status:'PENDING' },
      { id:2, applicantName:'李四', applicantRole:'STUDENT', creditScore: 82, isUrgent: true, roomName:'B205', date:'2026-05-11', timeSlot:'7-8', timeSlotLabel:'第7-8节 16:00–17:40', purpose:'社团活动', headcount:15, remark:'', status:'PENDING' },
      { id:3, applicantName:'王老师', applicantRole:'TEACHER', creditScore: 100, isUrgent: false, roomName:'C301', date:'2026-05-12', timeSlot:'1-2', timeSlotLabel:'第1-2节 08:00–09:40', purpose:'教研活动', headcount:10, remark:'教研室例会', status:'PENDING' },
      { id:5, applicantName:'小赵', applicantRole:'STUDENT', creditScore: 58, isUrgent: true, roomName:'D404', date:'2026-05-11', timeSlot:'5-6', timeSlotLabel:'第5-6节 14:00–15:40', purpose:'紧急面试', headcount:2, remark:'研究生面试', status:'PENDING' },
    ] : [
      { id:4, applicantName:'赵六', applicantRole:'STUDENT', creditScore: 88, isUrgent: false, roomName:'A203', date:'2026-05-06', timeSlot:'1-2', timeSlotLabel:'第1-2节 08:00–09:40', purpose:'自习', headcount:4, remark:'', status:'APPROVED' },
    ]
  } finally { loading.value = false }
}

function handleApprove(row) {
  currentRow.value = row; modalType.value = 'approve'; comment.value = ''; modalVisible.value = true
}
function handleReject(row) {
  currentRow.value = row; modalType.value = 'reject'; comment.value = ''; modalVisible.value = true
}

async function submitDecision() {
  if (modalType.value === 'reject' && !comment.value.trim()) {
    ElMessage.warning('请填写拒绝理由'); return
  }
  submitting.value = true
  try {
    if (modalType.value === 'approve') {
      await api.approve(currentRow.value.id, { comment: comment.value || '同意使用' })
    } else {
      await api.reject(currentRow.value.id, { comment: comment.value })
    }
    ElMessage.success(modalType.value === 'approve' ? '已通过' : '已拒绝')
    modalVisible.value = false
    fetchList()
  } catch {
    list.value = list.value.filter(item => item.id !== currentRow.value.id)
    ElMessage.success(modalType.value === 'approve' ? '已通过（模拟）' : '已拒绝（模拟）')
    modalVisible.value = false
  } finally { submitting.value = false }
}

onMounted(fetchList)
</script>

<style scoped>
/* 选项卡样式保持不变 */
.tab-bar { display: flex; border-bottom: 1px solid var(--border); margin-bottom: 24px; }
.tab-btn { display: flex; align-items: center; gap: 6px; padding: 10px 18px; background: none; border: none; font-size: 14px; color: var(--ink-muted); cursor: pointer; border-bottom: 2px solid transparent; margin-bottom: -1px; transition: all 0.15s; }
.tab-btn:hover { color: var(--ink); }
.tab-btn.active { color: var(--ink); border-bottom-color: var(--ink); font-weight: 500; }
.tab-count { font-size: 11px; font-weight: 600; background: var(--amber-bg); color: var(--amber); border-radius: 10px; padding: 1px 6px; }

/* 表格增强 */
.table-wrap { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); overflow: hidden; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th { padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 500; color: var(--ink-muted); background: var(--surface); border-bottom: 1px solid var(--border); white-space: nowrap; }
.data-table td { padding: 14px 16px; font-size: 13px; color: var(--ink); border-bottom: 1px solid var(--border); vertical-align: middle; }
.data-table tr:last-child td { border-bottom: none; }
.data-table tr:hover td { background: var(--surface); }

/* 紧急行样式：淡橙色背景背景 */
.row-urgent td { background: #FFFBEB; }
.row-urgent:hover td { background: #FEF3C7; }

.applicant-info { display: flex; align-items: center; gap: 8px; font-weight: 500; }

/* 紧急标识气泡 */
.urgent-badge {
  background: var(--amber); color: white; font-size: 10px; font-weight: 700;
  padding: 1px 4px; border-radius: 4px; line-height: 1.2;
  animation: pulse 2s infinite;
}
@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
  100% { transform: scale(1); opacity: 1; }
}

/* 信誉分标签[cite: 8] */
.credit-tag {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 2px 10px; border-radius: 12px; font-size: 12px; font-weight: 600;
}
.credit-tag .dot { width: 6px; height: 6px; border-radius: 50%; }

.credit-great   { background: #ECFDF5; color: #059669; }
.credit-great .dot { background: #10B981; }
.credit-good    { background: #EFF6FF; color: #1D4ED8; }
.credit-good .dot  { background: #3B82F6; }
.credit-normal  { background: #FFFBEB; color: #D97706; }
.credit-normal .dot { background: #F59E0B; }
.credit-limited { background: #FEF2F2; color: #DC2626; }
.credit-limited .dot { background: #EF4444; }

/* 角色标签与操作按钮[cite: 7] */
.role-tag { font-size: 11px; font-weight: 500; padding: 2px 8px; border-radius: 4px; }
.tag-blue  { background: #EFF6FF; color: #1D4ED8; }
.tag-amber { background: var(--amber-bg); color: var(--amber); }

.action-btns { display: flex; gap: 8px; }
.btn-approve { height: 30px; padding: 0 14px; background: var(--green-bg); color: var(--green); border: 1px solid #A7F3D0; border-radius: var(--radius-sm); font-size: 12px; font-weight: 500; cursor: pointer; }
.btn-approve:hover { background: var(--green); color: white; }
.btn-reject  { height: 30px; padding: 0 14px; background: var(--red-bg); color: var(--red); border: 1px solid #FECACA; border-radius: var(--radius-sm); font-size: 12px; font-weight: 500; cursor: pointer; }
.btn-reject:hover  { background: var(--red); color: white; }

/* 状态与弹窗保持不变[cite: 7] */
.status-badge { font-size: 12px; font-weight: 500; padding: 3px 10px; border-radius: 4px; }
.status-green { background: var(--green-bg); color: var(--green); }
.status-red   { background: var(--red-bg); color: var(--red); }
.empty-state { display: flex; flex-direction: column; align-items: center; gap: 12px; padding: 60px 0; color: var(--ink-muted); font-size: 14px; }
.modal-overlay { position: fixed; inset: 0; background: rgba(15,37,84,0.45); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: var(--white); border-radius: var(--radius-lg); width: 460px; border: 1px solid var(--border); }
.modal-header { display: flex; align-items: center; justify-content: space-between; padding: 20px 24px 16px; border-bottom: 1px solid var(--border); }
.modal-header h3 { font-size: 16px; font-weight: 600; }
.modal-close { background: none; border: none; cursor: pointer; color: var(--ink-muted); }
.modal-body { padding: 20px 24px; display: flex; flex-direction: column; gap: 14px; }
.info-row { display: flex; justify-content: space-between; font-size: 13px; }
.info-row span { color: var(--ink-muted); }
.form-field { display: flex; flex-direction: column; gap: 6px; }
.comment-input { width: 100%; padding: 10px 12px; border: 1px solid var(--border); border-radius: var(--radius-sm); resize: none; outline: none; }
.modal-footer { display: flex; justify-content: flex-end; gap: 10px; padding: 16px 24px; border-top: 1px solid var(--border); }
.btn-primary { height: 38px; padding: 0 20px; background: var(--ink); color: white; border: none; border-radius: var(--radius-sm); font-weight: 500; cursor: pointer; }
.btn-danger  { height: 38px; padding: 0 20px; background: var(--red); color: white; border: none; border-radius: var(--radius-sm); font-weight: 500; cursor: pointer; }
.btn-ghost { height: 38px; padding: 0 20px; background: transparent; color: var(--ink-mid); border: 1px solid var(--border); border-radius: var(--radius-sm); cursor: pointer; }
</style>