<template>
  <div>
    <PageHeader title="紧急预约" label="快速申报" />

    <div class="urgent-layout">
      <div class="urgent-main">

        <!-- 警示说明 -->
        <div class="alert-box">
          <div class="alert-icon">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <circle cx="8" cy="8" r="6.5" stroke="currentColor" stroke-width="1.3" fill="none"/>
              <path d="M8 4v5M8 11v1" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </div>
          <div>
            <div class="alert-title">紧急预约通道说明</div>
            <div class="alert-body">本通道仅限突发性、临时性紧急需求使用，需填写紧急原因。滥用紧急通道将影响个人信誉积分，请谨慎使用。</div>
          </div>
        </div>

        <!-- 表单 -->
        <div class="form-card">
          <div class="form-section-title">申请信息</div>

          <div class="form-grid">
            <div class="form-field">
              <label>紧急级别 <span class="required">*</span></label>
              <div class="level-group">
                <button v-for="lv in urgentLevels" :key="lv.value"
                  type="button" class="level-btn"
                  :class="[{ active: form.level === lv.value }, lv.class]"
                  @click="form.level = lv.value">
                  {{ lv.label }}
                  <span class="level-desc">{{ lv.desc }}</span>
                </button>
              </div>
            </div>

            <div class="form-field">
              <label>紧急原因 <span class="required">*</span></label>
              <textarea v-model="form.reason" class="field-textarea"
                placeholder="请详细说明紧急使用原因，审批人将据此优先处理…" rows="3"></textarea>
              <span class="field-hint">{{ form.reason.length }}/200 字</span>
            </div>
          </div>

          <div class="divider"></div>
          <div class="form-section-title">教室需求</div>

          <div class="form-grid">
            <div class="form-row">
              <div class="form-field">
                <label>日期 <span class="required">*</span></label>
                <el-date-picker v-model="form.date" type="date"
                  placeholder="选择日期" value-format="YYYY-MM-DD"
                  :disabled-date="d => d < new Date(new Date().setHours(0,0,0,0))"
                  style="width:100%" size="default" />
              </div>
              <div class="form-field">
                <label>时间段 <span class="required">*</span></label>
                <el-select v-model="form.timeSlot" placeholder="选择时间段" style="width:100%" size="default">
                  <el-option v-for="t in timeSlots" :key="t.value" :label="t.label" :value="t.value" />
                </el-select>
              </div>
            </div>

            <div class="form-row">
              <div class="form-field">
                <label>楼栋偏好</label>
                <el-select v-model="form.building" placeholder="不限" clearable style="width:100%" size="default">
                  <el-option label="教学楼A" value="A" />
                  <el-option label="教学楼B" value="B" />
                  <el-option label="教学楼C" value="C" />
                </el-select>
              </div>
              <div class="form-field">
                <label>预计人数 <span class="required">*</span></label>
                <el-input-number v-model="form.headcount" :min="1" :max="500"
                  style="width:100%" size="default" />
              </div>
            </div>

            <div class="form-field">
              <label>活动名称 <span class="required">*</span></label>
              <input v-model="form.activityName" class="field-input"
                placeholder="如：临时学术讲座、紧急答辩补场等" />
            </div>

            <div class="form-field">
              <label>设备需求</label>
              <div class="checkbox-group">
                <label v-for="eq in equipmentOptions" :key="eq.value" class="checkbox-item">
                  <input type="checkbox" :value="eq.value" v-model="form.equipment" />
                  <span>{{ eq.label }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="form-actions">
            <div class="form-tip">
              <svg width="13" height="13" viewBox="0 0 16 16" fill="none">
                <circle cx="8" cy="8" r="6.5" stroke="currentColor" stroke-width="1.3" fill="none"/>
                <path d="M8 7v5M8 4v1" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
              </svg>
              提交后管理员将在30分钟内优先处理
            </div>
            <button class="btn-urgent" @click="submitUrgent" :disabled="submitting">
              <svg width="14" height="14" viewBox="0 0 16 16" fill="none">
                <path d="M8 2v8M4 6l4-4 4 4" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M2 13h12" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
              </svg>
              {{ submitting ? '提交中…' : '立即提交紧急申请' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 右侧：历史记录 -->
      <div class="urgent-side">
        <div class="side-card">
          <div class="side-title">我的紧急申请记录</div>
          <div class="history-list">
            <div class="history-item" v-for="item in urgentHistory" :key="item.id">
              <div class="history-top">
                <span class="history-room num">{{ item.roomName }}</span>
                <span class="status-badge" :class="statusClass(item.status)">
                  {{ statusLabel(item.status) }}
                </span>
              </div>
              <div class="history-meta">{{ item.date }} · {{ item.timeSlotLabel }}</div>
              <div class="history-reason">{{ item.reason }}</div>
              <div class="level-tag" :class="item.levelClass">{{ item.levelLabel }}</div>
            </div>
            <div class="empty-state" v-if="urgentHistory.length === 0">
              <p>暂无紧急申请记录</p>
            </div>
          </div>
        </div>

        <div class="side-card">
          <div class="side-title">信誉影响说明</div>
          <div class="credit-rules">
            <div class="rule-item rule-positive">
              <span class="rule-sign">+</span>
              <span>申请通过并按时履约</span>
              <span class="rule-score">+2 分</span>
            </div>
            <div class="rule-item rule-negative">
              <span class="rule-sign">-</span>
              <span>申请通过但未到场</span>
              <span class="rule-score">-10 分</span>
            </div>
            <div class="rule-item rule-negative">
              <span class="rule-sign">-</span>
              <span>滥用紧急通道（查实）</span>
              <span class="rule-score">-15 分</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import PageHeader from '../../components/PageHeader.vue'

const submitting = ref(false)

const timeSlots = [
  { value: '1-2',  label: '第1-2节  08:00–09:40' },
  { value: '3-4',  label: '第3-4节  10:00–11:40' },
  { value: '5-6',  label: '第5-6节  14:00–15:40' },
  { value: '7-8',  label: '第7-8节  16:00–17:40' },
  { value: '9-10', label: '第9-10节 19:00–20:40' },
]

const urgentLevels = [
  { value: 'HIGH',   label: '高级紧急', desc: '1小时内需要', class: 'level-high' },
  { value: 'MEDIUM', label: '中级紧急', desc: '3小时内需要', class: 'level-medium' },
  { value: 'LOW',    label: '低级紧急', desc: '今日内需要',  class: 'level-low' },
]

const equipmentOptions = [
  { value: 'projector', label: '投影仪' },
  { value: 'mic',       label: '麦克风' },
  { value: 'ac',        label: '空调' },
  { value: 'multimedia',label: '多媒体' },
]

const form = reactive({
  level: 'MEDIUM',
  reason: '',
  date: '',
  timeSlot: '',
  building: '',
  headcount: 1,
  activityName: '',
  equipment: [],
})

const urgentHistory = ref([
  { id:1, roomName:'A101', date:'2026-05-01', timeSlotLabel:'第3-4节', reason:'临时答辩补场', status:'APPROVED', levelLabel:'中级紧急', levelClass:'level-medium' },
  { id:2, roomName:'B205', date:'2026-04-20', timeSlotLabel:'第7-8节', reason:'学术讲座场地临时变更', status:'REJECTED', levelLabel:'高级紧急', levelClass:'level-high' },
])

function statusLabel(s) {
  return { PENDING:'审批中', APPROVED:'已通过', REJECTED:'已拒绝' }[s] || s
}
function statusClass(s) {
  return { PENDING:'status-warning', APPROVED:'status-green', REJECTED:'status-red' }[s]
}

async function submitUrgent() {
  if (!form.level)        { ElMessage.warning('请选择紧急级别'); return }
  if (!form.reason.trim()){ ElMessage.warning('请填写紧急原因'); return }
  if (!form.date)         { ElMessage.warning('请选择日期'); return }
  if (!form.timeSlot)     { ElMessage.warning('请选择时间段'); return }
  if (!form.activityName) { ElMessage.warning('请填写活动名称'); return }

  submitting.value = true
  try {
    await api.createBooking({ ...form, isUrgent: true })
    ElMessage.success('紧急申请已提交，管理员将优先处理')
    Object.assign(form, { reason:'', date:'', timeSlot:'', building:'', headcount:1, activityName:'', equipment:[] })
  } catch {
    ElMessage.success('紧急申请已提交（模拟）')
  } finally { submitting.value = false }
}
</script>

<style scoped>
.urgent-layout { display: grid; grid-template-columns: 1fr 300px; gap: 20px; align-items: start; }
.urgent-main { display: flex; flex-direction: column; gap: 16px; }

.alert-box {
  display: flex; align-items: flex-start; gap: 12px;
  background: var(--amber-bg); border: 1px solid #FCD34D;
  border-radius: var(--radius-md); padding: 14px 16px;
}
.alert-icon { color: var(--amber); flex-shrink: 0; margin-top: 1px; }
.alert-title { font-size: 13px; font-weight: 600; color: #92400E; margin-bottom: 4px; }
.alert-body { font-size: 12px; color: #B45309; line-height: 1.5; }

.form-card {
  background: var(--white); border: 1px solid var(--border);
  border-radius: var(--radius-md); padding: 24px;
}
.form-section-title {
  font-size: 11px; font-weight: 600; color: var(--ink-muted);
  letter-spacing: 0.08em; text-transform: uppercase; margin-bottom: 16px;
}
.divider { border: none; border-top: 1px solid var(--border); margin: 20px 0; }

.form-grid { display: flex; flex-direction: column; gap: 16px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-field label { font-size: 12px; font-weight: 500; color: var(--ink-muted); }
.required { color: var(--red); }

.level-group { display: flex; gap: 8px; }
.level-btn {
  flex: 1; display: flex; flex-direction: column; align-items: center; gap: 3px;
  padding: 10px 8px; border-radius: var(--radius-sm);
  border: 1px solid var(--border); background: transparent;
  cursor: pointer; transition: all 0.15s;
  font-size: 13px; font-weight: 500; color: var(--ink-mid);
}
.level-btn:hover { border-color: var(--ink-faint); }
.level-desc { font-size: 10px; color: var(--ink-muted); font-weight: 400; }
.level-btn.active.level-high   { border-color: var(--red);   background: var(--red-bg);   color: var(--red); }
.level-btn.active.level-medium { border-color: var(--amber); background: var(--amber-bg); color: var(--amber); }
.level-btn.active.level-low    { border-color: #1D4ED8;      background: #EFF6FF;         color: #1D4ED8; }

.field-input {
  height: 38px; padding: 0 12px;
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  font-size: 14px; color: var(--ink); background: var(--white);
  outline: none; width: 100%;
}
.field-input:focus { border-color: var(--ink); }
.field-textarea {
  padding: 10px 12px; border: 1px solid var(--border);
  border-radius: var(--radius-sm); font-size: 14px; color: var(--ink);
  background: var(--white); outline: none; width: 100%;
  resize: none; font-family: inherit; line-height: 1.5;
}
.field-textarea:focus { border-color: var(--ink); }
.field-hint { font-size: 11px; color: var(--ink-faint); text-align: right; }

.checkbox-group { display: flex; flex-wrap: wrap; gap: 8px; }
.checkbox-item {
  display: flex; align-items: center; gap: 6px;
  font-size: 13px; color: var(--ink-mid); cursor: pointer;
  background: var(--surface); border: 1px solid var(--border);
  border-radius: var(--radius-sm); padding: 6px 12px;
  transition: all 0.15s;
}
.checkbox-item:hover { border-color: var(--ink-faint); }
.checkbox-item input { accent-color: var(--ink); }

.form-actions {
  display: flex; align-items: center; justify-content: space-between;
  margin-top: 20px; padding-top: 20px; border-top: 1px solid var(--border);
}
.form-tip { display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--ink-muted); }
.btn-urgent {
  display: flex; align-items: center; gap: 8px;
  height: 42px; padding: 0 24px;
  background: var(--red); color: white;
  border: none; border-radius: var(--radius-sm);
  font-size: 14px; font-weight: 600; cursor: pointer;
  transition: opacity 0.15s;
}
.btn-urgent:hover { opacity: 0.88; }
.btn-urgent:disabled { opacity: 0.5; cursor: not-allowed; }

/* 右侧 */
.urgent-side { display: flex; flex-direction: column; gap: 16px; }
.side-card {
  background: var(--white); border: 1px solid var(--border);
  border-radius: var(--radius-md); padding: 20px;
}
.side-title { font-size: 12px; font-weight: 600; color: var(--ink); margin-bottom: 14px; text-transform: uppercase; letter-spacing: 0.06em; }

.history-list { display: flex; flex-direction: column; gap: 12px; }
.history-item { padding-bottom: 12px; border-bottom: 1px solid var(--border); }
.history-item:last-child { border-bottom: none; padding-bottom: 0; }
.history-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 4px; }
.history-room { font-size: 15px; font-weight: 700; color: var(--ink); }
.history-meta { font-size: 12px; color: var(--ink-muted); margin-bottom: 4px; }
.history-reason { font-size: 12px; color: var(--ink-mid); margin-bottom: 6px; line-height: 1.4; }
.level-tag { display: inline-block; font-size: 10px; font-weight: 500; padding: 2px 6px; border-radius: 3px; }
.level-high   { background: var(--red-bg);   color: var(--red); }
.level-medium { background: var(--amber-bg); color: var(--amber); }
.level-low    { background: #EFF6FF;          color: #1D4ED8; }

.status-badge { font-size: 11px; font-weight: 500; padding: 2px 8px; border-radius: 4px; }
.status-warning { background: var(--amber-bg); color: var(--amber); }
.status-green   { background: var(--green-bg); color: var(--green); }
.status-red     { background: var(--red-bg);   color: var(--red); }

.credit-rules { display: flex; flex-direction: column; gap: 10px; }
.rule-item { display: flex; align-items: center; gap: 8px; font-size: 12px; }
.rule-sign { width: 18px; height: 18px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 13px; flex-shrink: 0; }
.rule-positive .rule-sign { background: var(--green-bg); color: var(--green); }
.rule-negative .rule-sign { background: var(--red-bg);   color: var(--red); }
.rule-item span:nth-child(2) { flex: 1; color: var(--ink-mid); }
.rule-score { font-weight: 600; color: var(--ink); }
.rule-positive .rule-score { color: var(--green); }
.rule-negative .rule-score { color: var(--red); }

.empty-state { text-align: center; padding: 20px 0; color: var(--ink-muted); font-size: 13px; }

@media (max-width: 900px) {
  .urgent-layout { grid-template-columns: 1fr; }
  .form-row { grid-template-columns: 1fr; }
}
</style>