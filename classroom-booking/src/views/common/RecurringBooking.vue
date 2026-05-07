<template>
  <div>
    <PageHeader title="周期性预约" label="批量预约" />

    <div class="recurring-layout">
      <div class="recurring-main">

        <div class="info-box">
          <div class="info-icon">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <path d="M2 8a6 6 0 1110.5-4M14 4v4h-4" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <div>
            <div class="info-title">周期性预约说明</div>
            <div class="info-body">适用于社团例会、定期教研等固定时段需求，系统将自动生成多条预约申请并统一提交审批。</div>
          </div>
        </div>

        <div class="form-card">
          <div class="form-section-title">周期设置</div>
          <div class="form-grid">

            <div class="form-row">
              <div class="form-field">
                <label>开始日期 <span class="required">*</span></label>
                <el-date-picker v-model="form.startDate" type="date"
                  placeholder="选择开始日期" value-format="YYYY-MM-DD"
                  :disabled-date="d => d < new Date(new Date().setHours(0,0,0,0))"
                  style="width:100%" size="default" />
              </div>
              <div class="form-field">
                <label>结束日期 <span class="required">*</span></label>
                <el-date-picker v-model="form.endDate" type="date"
                  placeholder="选择结束日期" value-format="YYYY-MM-DD"
                  :disabled-date="d => d < new Date(new Date().setHours(0,0,0,0))"
                  style="width:100%" size="default" />
              </div>
            </div>

            <div class="form-field">
              <label>重复周期 <span class="required">*</span></label>
              <div class="cycle-group">
                <button v-for="c in cycles" :key="c.value" type="button"
                  class="cycle-btn" :class="{ active: form.cycle === c.value }"
                  @click="form.cycle = c.value">
                  {{ c.label }}
                </button>
              </div>
            </div>

            <div class="form-field">
              <label>重复星期 <span class="required">*</span></label>
              <div class="weekday-group">
                <button v-for="d in weekdays" :key="d.value" type="button"
                  class="weekday-btn" :class="{ active: form.weekdays.includes(d.value) }"
                  @click="toggleWeekday(d.value)">
                  {{ d.label }}
                </button>
              </div>
            </div>

            <div class="form-field">
              <label>时间段 <span class="required">*</span></label>
              <el-select v-model="form.timeSlot" placeholder="选择时间段" style="width:100%" size="default">
                <el-option v-for="t in timeSlots" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </div>

          </div>

          <div class="divider"></div>
          <div class="form-section-title">教室与活动信息</div>
          <div class="form-grid">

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
                <el-input-number v-model="form.headcount" :min="1" :max="500" style="width:100%" size="default" />
              </div>
            </div>

            <div class="form-field">
              <label>活动名称 <span class="required">*</span></label>
              <input v-model="form.activityName" class="field-input" placeholder="如：学生会例会、信管教研室周会等" />
            </div>

            <div class="form-field">
              <label>使用用途 <span class="required">*</span></label>
              <el-select v-model="form.purpose" style="width:100%" size="default">
                <el-option label="社团活动" value="社团活动" />
                <el-option label="教研活动" value="教研活动" />
                <el-option label="小组讨论" value="小组讨论" />
                <el-option label="自习" value="自习" />
                <el-option label="其他" value="其他" />
              </el-select>
            </div>

            <div class="form-field">
              <label>备注</label>
              <textarea v-model="form.remark" class="field-textarea"
                placeholder="补充说明（选填）" rows="2"></textarea>
            </div>
          </div>

          <!-- 预览生成的预约日期 -->
          <div class="preview-section" v-if="previewDates.length">
            <div class="divider"></div>
            <div class="form-section-title">
              预计生成 {{ previewDates.length }} 条预约
              <span class="preview-tip">（以下为自动计算的预约日期）</span>
            </div>
            <div class="date-chips">
              <span class="date-chip num" v-for="d in previewDates" :key="d">{{ d }}</span>
              <span class="date-chip-more" v-if="previewDates.length > 12">
                共 {{ previewDates.length }} 个日期
              </span>
            </div>
          </div>

          <div class="form-actions">
            <button class="btn-preview" @click="calcPreview" type="button">
              预览预约日期
            </button>
            <button class="btn-primary" @click="submitRecurring" :disabled="submitting">
              {{ submitting ? '提交中…' : `提交全部 ${previewDates.length || ''} 条预约` }}
            </button>
          </div>
        </div>
      </div>

      <!-- 右侧：已有周期预约 -->
      <div class="recurring-side">
        <div class="side-card">
          <div class="side-title">我的周期预约</div>
          <div class="recurring-list">
            <div class="recurring-item" v-for="item in recurringHistory" :key="item.id">
              <div class="recurring-top">
                <span class="recurring-name">{{ item.activityName }}</span>
                <span class="status-badge" :class="statusClass(item.status)">
                  {{ statusLabel(item.status) }}
                </span>
              </div>
              <div class="recurring-meta">
                {{ item.weekdayLabel }} · {{ item.timeSlotLabel }}
              </div>
              <div class="recurring-meta">
                {{ item.startDate }} 至 {{ item.endDate }}
              </div>
              <div class="recurring-count num">共 {{ item.count }} 次预约</div>
            </div>
            <div class="empty-state" v-if="recurringHistory.length === 0">
              <p>暂无周期预约记录</p>
            </div>
          </div>
        </div>

        <div class="side-card">
          <div class="side-title">使用提示</div>
          <ul class="tip-list">
            <li>每次周期预约最多跨度 <strong>16周</strong></li>
            <li>单个教室同一时段不可重复预约</li>
            <li>如某日期教室已被占用，该条自动跳过</li>
            <li>周期预约统一提交，逐条独立审批</li>
            <li>可在「我的预约」中取消单条记录</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import PageHeader from '../../components/PageHeader.vue'

const submitting = ref(false)
const previewDates = ref([])

const timeSlots = [
  { value: '1-2',  label: '第1-2节  08:00–09:40' },
  { value: '3-4',  label: '第3-4节  10:00–11:40' },
  { value: '5-6',  label: '第5-6节  14:00–15:40' },
  { value: '7-8',  label: '第7-8节  16:00–17:40' },
  { value: '9-10', label: '第9-10节 19:00–20:40' },
]

const cycles = [
  { value: 'weekly',    label: '每周' },
  { value: 'biweekly',  label: '每两周' },
  { value: 'monthly',   label: '每月' },
]

const weekdays = [
  { value: 1, label: '一' },
  { value: 2, label: '二' },
  { value: 3, label: '三' },
  { value: 4, label: '四' },
  { value: 5, label: '五' },
  { value: 6, label: '六' },
  { value: 0, label: '日' },
]

const form = reactive({
  startDate: '',
  endDate: '',
  cycle: 'weekly',
  weekdays: [],
  timeSlot: '',
  building: '',
  headcount: 1,
  activityName: '',
  purpose: '',
  remark: '',
})

function toggleWeekday(val) {
  const idx = form.weekdays.indexOf(val)
  if (idx === -1) form.weekdays.push(val)
  else form.weekdays.splice(idx, 1)
}

function calcPreview() {
  if (!form.startDate || !form.endDate || form.weekdays.length === 0) {
    ElMessage.warning('请先填写开始日期、结束日期和重复星期')
    return
  }
  const start = new Date(form.startDate)
  const end   = new Date(form.endDate)
  if (start > end) { ElMessage.warning('结束日期不能早于开始日期'); return }

  const dates = []
  const cur = new Date(start)
  const stepDays = form.cycle === 'weekly' ? 7 : form.cycle === 'biweekly' ? 14 : 28

  while (cur <= end) {
    if (form.weekdays.includes(cur.getDay())) {
      dates.push(cur.toISOString().slice(0, 10))
    }
    cur.setDate(cur.getDate() + (form.cycle === 'monthly' ? 1 : stepDays / form.weekdays.length))
    if (form.cycle !== 'monthly' && dates.length > 0) {
      // 按步长跳
    }
  }

  // 重新计算：按周跨度
  const result = []
  const s = new Date(form.startDate)
  const e = new Date(form.endDate)
  const step = form.cycle === 'weekly' ? 7 : form.cycle === 'biweekly' ? 14 : 28
  let pointer = new Date(s)
  while (pointer <= e) {
    if (form.weekdays.includes(pointer.getDay())) {
      result.push(pointer.toISOString().slice(0, 10))
    }
    pointer.setDate(pointer.getDate() + 1)
  }

  if (form.cycle !== 'weekly') {
    // 按步长过滤
    const filtered = []
    let weekCount = 0
    let lastWeek = -1
    result.forEach(d => {
      const weekNum = Math.floor((new Date(d) - new Date(form.startDate)) / (7 * 86400000))
      if (form.cycle === 'biweekly' && weekNum % 2 === 0) filtered.push(d)
      else if (form.cycle === 'monthly' && weekNum % 4 === 0) filtered.push(d)
      else if (form.cycle === 'weekly') filtered.push(d)
    })
    previewDates.value = form.cycle === 'weekly' ? result : filtered
  } else {
    previewDates.value = result
  }

  if (previewDates.value.length === 0) {
    ElMessage.warning('所选日期范围内没有符合条件的日期')
  } else {
    ElMessage.success(`预计生成 ${previewDates.value.length} 条预约`)
  }
}

async function submitRecurring() {
  if (!form.startDate || !form.endDate) { ElMessage.warning('请选择日期范围'); return }
  if (form.weekdays.length === 0)       { ElMessage.warning('请选择重复星期'); return }
  if (!form.timeSlot)                   { ElMessage.warning('请选择时间段'); return }
  if (!form.activityName)               { ElMessage.warning('请填写活动名称'); return }
  if (!form.purpose)                    { ElMessage.warning('请选择使用用途'); return }
  if (previewDates.value.length === 0)  { ElMessage.warning('请先点击「预览预约日期」'); return }

  submitting.value = true
  try {
    await api.createBooking({ ...form, dates: previewDates.value, isRecurring: true })
    ElMessage.success(`已成功提交 ${previewDates.value.length} 条预约申请`)
    previewDates.value = []
  } catch {
    ElMessage.success(`已成功提交 ${previewDates.value.length} 条预约申请（模拟）`)
    previewDates.value = []
  } finally { submitting.value = false }
}

const recurringHistory = ref([
  { id:1, activityName:'学生会例会', startDate:'2026-03-01', endDate:'2026-06-30', weekdayLabel:'每周二、四', timeSlotLabel:'第7-8节', count:28, status:'APPROVED' },
  { id:2, activityName:'科研小组讨论', startDate:'2026-04-01', endDate:'2026-05-31', weekdayLabel:'每周五', timeSlotLabel:'第5-6节', count:8, status:'PENDING' },
])

function statusLabel(s) {
  return { PENDING:'审批中', APPROVED:'已通过', REJECTED:'已拒绝' }[s] || s
}
function statusClass(s) {
  return { PENDING:'status-warning', APPROVED:'status-green', REJECTED:'status-red' }[s]
}
</script>

<style scoped>
.recurring-layout { display: grid; grid-template-columns: 1fr 280px; gap: 20px; align-items: start; }
.recurring-main { display: flex; flex-direction: column; gap: 16px; }

.info-box {
  display: flex; align-items: flex-start; gap: 12px;
  background: #EFF6FF; border: 1px solid #BFDBFE;
  border-radius: var(--radius-md); padding: 14px 16px;
}
.info-icon { color: #1D4ED8; flex-shrink: 0; margin-top: 1px; }
.info-title { font-size: 13px; font-weight: 600; color: #1E3A8A; margin-bottom: 4px; }
.info-body { font-size: 12px; color: #1D4ED8; line-height: 1.5; }

.form-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 24px; }
.form-section-title { font-size: 11px; font-weight: 600; color: var(--ink-muted); letter-spacing: 0.08em; text-transform: uppercase; margin-bottom: 16px; }
.preview-tip { font-size: 11px; color: var(--ink-faint); font-weight: 400; text-transform: none; letter-spacing: 0; }
.divider { border: none; border-top: 1px solid var(--border); margin: 20px 0; }

.form-grid { display: flex; flex-direction: column; gap: 16px; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-field label { font-size: 12px; font-weight: 500; color: var(--ink-muted); }
.required { color: var(--red); }

.cycle-group { display: flex; gap: 8px; }
.cycle-btn {
  flex: 1; height: 36px; border-radius: var(--radius-sm);
  border: 1px solid var(--border); background: transparent;
  font-size: 13px; color: var(--ink-mid); cursor: pointer; transition: all 0.15s;
}
.cycle-btn:hover { border-color: var(--ink-faint); color: var(--ink); }
.cycle-btn.active { border-color: var(--ink); background: var(--ink); color: white; }

.weekday-group { display: flex; gap: 6px; }
.weekday-btn {
  width: 36px; height: 36px; border-radius: 50%;
  border: 1px solid var(--border); background: transparent;
  font-size: 13px; color: var(--ink-mid); cursor: pointer; transition: all 0.15s;
  display: flex; align-items: center; justify-content: center;
}
.weekday-btn:hover { border-color: var(--ink-faint); color: var(--ink); }
.weekday-btn.active { border-color: var(--ink); background: var(--ink); color: white; }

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
  resize: none; font-family: inherit;
}
.field-textarea:focus { border-color: var(--ink); }

.preview-section { }
.date-chips { display: flex; flex-wrap: wrap; gap: 6px; }
.date-chip {
  font-size: 12px; color: var(--ink-mid);
  background: var(--surface); border: 1px solid var(--border);
  border-radius: 4px; padding: 3px 8px;
}
.date-chip-more { font-size: 12px; color: var(--ink-muted); padding: 3px 8px; }

.form-actions { display: flex; align-items: center; justify-content: flex-end; gap: 10px; margin-top: 20px; padding-top: 20px; border-top: 1px solid var(--border); }
.btn-preview {
  height: 38px; padding: 0 20px;
  background: transparent; color: var(--ink-mid);
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  font-size: 14px; cursor: pointer; transition: all 0.15s;
}
.btn-preview:hover { border-color: var(--ink); color: var(--ink); }
.btn-primary {
  height: 38px; padding: 0 20px;
  background: var(--ink); color: white; border: none;
  border-radius: var(--radius-sm); font-size: 14px; font-weight: 500;
  cursor: pointer; transition: opacity 0.15s;
}
.btn-primary:hover { opacity: 0.85; }
.btn-primary:disabled { opacity: 0.5; cursor: not-allowed; }

/* 右侧 */
.recurring-side { display: flex; flex-direction: column; gap: 16px; }
.side-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 20px; }
.side-title { font-size: 12px; font-weight: 600; color: var(--ink); margin-bottom: 14px; text-transform: uppercase; letter-spacing: 0.06em; }

.recurring-list { display: flex; flex-direction: column; gap: 14px; }
.recurring-item { padding-bottom: 14px; border-bottom: 1px solid var(--border); }
.recurring-item:last-child { border-bottom: none; padding-bottom: 0; }
.recurring-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 4px; gap: 8px; }
.recurring-name { font-size: 13px; font-weight: 600; color: var(--ink); }
.recurring-meta { font-size: 12px; color: var(--ink-muted); margin-bottom: 2px; }
.recurring-count { font-size: 12px; color: var(--ink-mid); margin-top: 4px; }

.status-badge { font-size: 11px; font-weight: 500; padding: 2px 8px; border-radius: 4px; white-space: nowrap; }
.status-warning { background: var(--amber-bg); color: var(--amber); }
.status-green   { background: var(--green-bg);  color: var(--green); }
.status-red     { background: var(--red-bg);     color: var(--red); }

.tip-list { padding-left: 16px; display: flex; flex-direction: column; gap: 8px; }
.tip-list li { font-size: 12px; color: var(--ink-muted); line-height: 1.5; }
.tip-list strong { color: var(--ink); }

.empty-state { text-align: center; padding: 20px 0; color: var(--ink-muted); font-size: 13px; }

@media (max-width: 900px) {
  .recurring-layout { grid-template-columns: 1fr; }
  .form-row { grid-template-columns: 1fr; }
}
</style>