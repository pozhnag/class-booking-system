<template>
  <div>
    <PageHeader title="我的预约" label="预约管理" />

    <!-- 选项卡：增加“已离场” -->
    <div class="tab-bar">
      <button
        v-for="tab in tabs" :key="tab.value"
        class="tab-btn" :class="{ active: activeTab === tab.value }"
        @click="activeTab = tab.value"
      >
        {{ tab.label }}
        <span class="tab-count" v-if="countByStatus[tab.value]">
          {{ countByStatus[tab.value] }}
        </span>
      </button>
    </div>

    <!-- 预约列表 -->
    <div class="booking-list" v-if="filteredBookings.length">
      <div class="booking-card" v-for="item in filteredBookings" :key="item.id">
        <div class="booking-card-left">
          <div class="room-code num">{{ item.roomName }}</div>
          <div class="booking-meta">
            <span>{{ item.date }}</span>
            <span class="dot"></span>
            <span>{{ item.timeSlotLabel }}</span>
            <span class="dot"></span>
            <span>{{ item.purpose }}</span>
            <span class="dot"></span>
            <span>{{ item.headcount }} 人</span>
          </div>
          <div class="booking-remark" v-if="item.approvalComment">
            审批意见：{{ item.approvalComment }}
          </div>
        </div>
        <div class="booking-card-right">
          <span class="status-badge" :class="statusClass(item.status)">
            {{ statusLabel(item.status) }}
          </span>
          <div class="booking-actions">
            <!-- 待审批状态：可以取消[cite: 15] -->
            <button class="btn-sm btn-ghost" v-if="item.status === 'PENDING'"
              @click="cancelBooking(item)">取消申请</button>
            
            <!-- 已通过状态：前往打卡[cite: 15] -->
            <button class="btn-sm btn-primary" v-if="item.status === 'APPROVED'"
              @click="openCheckin(item)">拍照打卡</button>

            <!-- 已打卡状态：前往签退反馈（第九步核心）[cite: 15] -->
            <button class="btn-sm btn-dark" v-if="item.status === 'CHECKED_IN'"
              @click="openCheckout(item)">签退反馈</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态[cite: 15] -->
    <div class="empty-state" v-else>
      <svg width="40" height="40" viewBox="0 0 40 40" fill="none">
        <rect x="6" y="8" width="28" height="26" rx="3" stroke="#C8CEDD" stroke-width="1.5"/>
        <path d="M13 4v8M27 4v8M6 18h28" stroke="#C8CEDD" stroke-width="1.5" stroke-linecap="round"/>
      </svg>
      <p>暂无{{ tabs.find(t=>t.value===activeTab)?.label }}记录</p>
    </div>

    <!-- 打卡弹窗（第八步已有）[cite: 15] -->
    <div class="modal-overlay" v-if="checkinVisible" @click.self="checkinVisible = false">
      <div class="modal">
        <div class="modal-header">
          <h3>拍照打卡</h3>
          <button class="modal-close" @click="checkinVisible = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="info-row"><span>教室</span><strong>{{ currentBooking?.roomName }}</strong></div>
          <div class="upload-area" @click="triggerUpload" :class="{ 'has-file': previewUrl }">
            <img v-if="previewUrl" :src="previewUrl" class="preview-img" />
            <template v-else>
              <p>点击上传教室现场照片</p>
              <span>作为到场凭证</span>
            </template>
          </div>
          <input ref="fileInput" type="file" accept="image/*" style="display:none" @change="handleFileChange" />
        </div>
        <div class="modal-footer">
          <button class="btn-ghost" @click="checkinVisible = false">取消</button>
          <button class="btn-primary" @click="submitCheckin" :disabled="!checkinPhoto || checkinLoading">确认打卡</button>
        </div>
      </div>
    </div>

    <!-- 第九步新增：签退反馈弹窗[cite: 15] -->
    <div class="modal-overlay" v-if="checkoutVisible" @click.self="checkoutVisible = false">
      <div class="modal">
        <div class="modal-header">
          <h3>离场签退反馈</h3>
          <button class="modal-close" @click="checkoutVisible = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="feedback-group">
            <div class="info-row" style="margin-bottom: 15px;">
              <span>正在退出</span><strong>{{ currentBooking?.roomName }}</strong>
            </div>
            <label class="group-label">设备与环境确认</label>
            <div class="check-list">
              <el-checkbox v-model="feedback.lighting">灯光/空调已关闭</el-checkbox>
              <el-checkbox v-model="feedback.sanitation">环境卫生整洁</el-checkbox>
              <el-checkbox v-model="feedback.deviceOk">多媒体设备运行正常</el-checkbox>
            </div>
          </div>
          <div class="feedback-group" style="margin-top:20px">
            <label class="group-label">异常情况说明（选填）</label>
            <el-input type="textarea" :rows="3" v-model="feedback.comment" placeholder="若设备有损坏或无法关闭，请在此描述..." />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-ghost" @click="checkoutVisible = false">取消</button>
          <button class="btn-primary" @click="submitCheckout" :disabled="checkoutLoading">
            {{ checkoutLoading ? '提交中...' : '确认签退' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import PageHeader from '../../components/PageHeader.vue'

const activeTab = ref('PENDING')
const bookings = ref([])
const loading = ref(false)

// 1. 状态定义扩展[cite: 15]
const tabs = [
  { value: 'PENDING',    label: '待审批' },
  { value: 'APPROVED',   label: '已通过' },
  { value: 'CHECKED_IN', label: '已打卡' },
  { value: 'CHECKED_OUT', label: '已离场' },
  { value: 'REJECTED',   label: '已拒绝' },
]

const timeSlotMap = {
  '1-2': '第1-2节 08:00–09:40', '3-4': '第3-4节 10:00–11:40',
  '5-6': '第5-6节 14:00–15:40', '7-8': '第7-8节 16:00–17:40',
  '9-10': '第9-10节 19:00–20:40',
}

const filteredBookings = computed(() =>
  bookings.value.filter(b => b.status === activeTab.value)
)

const countByStatus = computed(() => {
  const map = {}
  bookings.value.forEach(b => { map[b.status] = (map[b.status] || 0) + 1 })
  return map
})

// 2. 状态显示逻辑[cite: 15]
function statusLabel(s) {
  return { PENDING:'待审批', APPROVED:'已通过', REJECTED:'已拒绝', CANCELLED:'已取消', CHECKED_IN:'使用中', CHECKED_OUT:'已签退' }[s] || s
}
function statusClass(s) {
  return { PENDING:'status-warning', APPROVED:'status-green', REJECTED:'status-red', CANCELLED:'status-gray', CHECKED_IN:'status-blue', CHECKED_OUT:'status-gray' }[s]
}

async function fetchBookings() {
  loading.value = true
  try {
    const res = await api.getMyBookings()
    bookings.value = (res.data || []).map(b => ({ ...b, timeSlotLabel: timeSlotMap[b.timeSlot] || b.timeSlot }))
  } catch {
    // 模拟数据更新[cite: 15]
    bookings.value = [
      { id:1, roomName:'A101', date:'2026-05-10', timeSlot:'3-4', timeSlotLabel:'第3-4节 10:00–11:40', purpose:'小组讨论', headcount:6, status:'PENDING' },
      { id:2, roomName:'B305', date:'2026-05-08', timeSlot:'7-8', timeSlotLabel:'第7-8节 16:00–17:40', purpose:'社团活动', headcount:20, status:'APPROVED' },
      { id:4, roomName:'C202', date:'2026-05-04', timeSlot:'5-6', timeSlotLabel:'第5-6节 14:00–15:40', purpose:'授课', headcount:45, status:'CHECKED_IN' },
    ]
  } finally { loading.value = false }
}

// 3. 打卡逻辑[cite: 15]
const checkinVisible = ref(false)
const checkinLoading = ref(false)
const currentBooking = ref(null)
const checkinPhoto = ref(null)
const previewUrl = ref('')
const fileInput = ref(null)

function openCheckin(item) {
  currentBooking.value = item
  checkinPhoto.value = null
  previewUrl.value = ''
  checkinVisible.value = true
}
function triggerUpload() { fileInput.value?.click() }
function handleFileChange(e) {
  const file = e.target.files[0]
  if (!file) return
  checkinPhoto.value = file
  previewUrl.value = URL.createObjectURL(file)
}
async function submitCheckin() {
  checkinLoading.value = true
  try {
    await api.checkin(currentBooking.value.id, new FormData())
    ElMessage.success('打卡成功！')
    checkinVisible.value = false
    fetchBookings()
  } catch {
    const item = bookings.value.find(b => b.id === currentBooking.value.id)
    if (item) item.status = 'CHECKED_IN'
    ElMessage.success('打卡成功（演示）')
    checkinVisible.value = false
  } finally { checkinLoading.value = false }
}

// 4. 第九步核心：签退逻辑[cite: 15]
const checkoutVisible = ref(false)
const checkoutLoading = ref(false)
const feedback = ref({
  lighting: true,
  sanitation: true,
  deviceOk: true,
  comment: ''
})

function openCheckout(item) {
  currentBooking.value = item
  feedback.value = { lighting: true, sanitation: true, deviceOk: true, comment: '' }
  checkoutVisible.value = true
}

async function submitCheckout() {
  checkoutLoading.value = true
  try {
    // 调用第九步新接口[cite: 16]
    await api.checkoutWithFeedback(currentBooking.value.id, feedback.value)
    ElMessage.success('签退成功，反馈已记录')
    checkoutVisible.value = false
    fetchBookings()
  } catch {
    // 模拟签退成功[cite: 15]
    const item = bookings.value.find(b => b.id === currentBooking.value.id)
    if (item) item.status = 'CHECKED_OUT'
    ElMessage.success('签退成功（演示）')
    checkoutVisible.value = false
  } finally { checkoutLoading.value = false }
}

async function cancelBooking(item) {
  if (!confirm(`确定取消 ${item.roomName} 的预约吗？`)) return
  try {
    await api.cancelBooking(item.id)
    fetchBookings()
  } catch {
    item.status = 'CANCELLED'
    ElMessage.success('已取消')
  }
}

onMounted(fetchBookings)
</script>

<style scoped>
/* 引用全局变量和原有样式[cite: 15] */
.tab-bar { display: flex; gap: 0; border-bottom: 1px solid var(--border); margin-bottom: 24px; }
.tab-btn { display: flex; align-items: center; gap: 6px; padding: 10px 18px; background: none; border: none; font-size: 14px; color: var(--ink-muted); cursor: pointer; border-bottom: 2px solid transparent; margin-bottom: -1px; transition: all 0.15s; }
.tab-btn.active { color: var(--ink); border-bottom-color: var(--ink); font-weight: 500; }
.tab-count { font-size: 11px; font-weight: 600; background: var(--amber-bg); color: var(--amber); border-radius: 10px; padding: 1px 6px; }

.booking-list { display: flex; flex-direction: column; gap: 12px; }
.booking-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 20px 24px; display: flex; align-items: center; justify-content: space-between; gap: 24px; }
.room-code { font-size: 20px; font-weight: 700; color: var(--ink); }
.booking-meta { display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--ink-muted); }
.dot { width: 3px; height: 3px; border-radius: 50%; background: var(--ink-faint); }

.status-badge { font-size: 12px; font-weight: 500; padding: 3px 10px; border-radius: 4px; }
.status-warning { background: var(--amber-bg); color: var(--amber); }
.status-green   { background: var(--green-bg);  color: var(--green); }
.status-blue    { background: #EFF6FF;            color: #1D4ED8; }
.status-gray    { background: var(--surface);    color: var(--ink-muted); border: 1px solid var(--border); }

.booking-actions { display: flex; gap: 8px; }
.btn-sm { height: 32px; padding: 0 14px; font-size: 13px; border-radius: var(--radius-sm); cursor: pointer; border: 1px solid transparent; }
.btn-primary { background: var(--ink); color: white; }
.btn-ghost { background: transparent; color: var(--ink-mid); border-color: var(--border); }
/* 签退按钮样式[cite: 15] */
.btn-dark { background: #374151; color: white; border: none; }
.btn-dark:hover { opacity: 0.9; }

/* 弹窗样式[cite: 15] */
.modal-overlay { position: fixed; inset: 0; background: rgba(15,37,84,0.45); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: var(--white); border-radius: var(--radius-lg); width: 460px; max-width: 90vw; }
.modal-header { display: flex; align-items: center; justify-content: space-between; padding: 20px 24px; border-bottom: 1px solid var(--border); }
.modal-body { padding: 24px; }
.modal-footer { padding: 16px 24px; border-top: 1px solid var(--border); display: flex; justify-content: flex-end; gap: 10px; }

/* 反馈表单专属样式[cite: 15] */
.feedback-group { display: flex; flex-direction: column; }
.group-label { font-size: 13px; font-weight: 600; color: var(--ink); margin-bottom: 10px; display: block; }
.check-list { display: flex; flex-direction: column; gap: 8px; }
.info-row { display: flex; justify-content: space-between; font-size: 14px; }
.upload-area { border: 1.5px dashed var(--border); border-radius: var(--radius-md); padding: 30px; text-align: center; cursor: pointer; }
.preview-img { width: 100%; height: 180px; object-fit: cover; border-radius: 4px; }
</style>