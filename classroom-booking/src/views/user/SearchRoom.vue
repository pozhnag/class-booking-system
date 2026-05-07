<template>
  <div>
    <PageHeader title="查询空闲教室" label="教室预约" />

    <div class="search-bar">
      <div class="search-field">
        <label>日期</label>
        <el-date-picker v-model="searchForm.date" type="date" placeholder="选择日期"
          value-format="YYYY-MM-DD" :disabled-date="d => d < new Date(new Date().setHours(0,0,0,0))"
          style="width:160px" size="default" />
      </div>
      <div class="search-field">
        <label>时间段</label>
        <el-select v-model="searchForm.timeSlot" placeholder="选择时间段" style="width:180px" size="default">
          <el-option v-for="t in timeSlots" :key="t.value" :label="t.label" :value="t.value" />
        </el-select>
      </div>
      <div class="search-field">
        <label>楼栋</label>
        <el-select v-model="searchForm.building" placeholder="不限" clearable style="width:130px" size="default">
          <el-option label="教学楼A" value="教学楼A" />
          <el-option label="教学楼B" value="教学楼B" />
          <el-option label="教学楼C" value="教学楼C" />
        </el-select>
      </div>
      <div class="search-field">
        <label>最小容量</label>
        <el-input-number v-model="searchForm.minCapacity" :min="1" :max="500" size="default" style="width:120px" />
      </div>
      <button class="btn-primary" @click="searchRooms" :disabled="loading">
        {{ loading ? '搜索中…' : '搜索' }}
      </button>
    </div>

    <!-- 结果展示区 -->
    <div class="results-grid" v-if="rooms.length">
      <div 
        class="room-card" 
        v-for="(room, index) in rooms" 
        :key="room.id"
        :class="{ 'recommend-border': index === 0 && room.score > 0 }"
      >
        <div class="room-card-top">
          <div class="room-name-wrapper">
            <span class="room-name num">{{ room.name }}</span>
            <!-- 智能推荐标签：仅显示在得分最高的第一个卡片上 -->
            <span v-if="index === 0 && room.score > 0" class="recommend-badge">
              ✨ 智能推荐
            </span>
          </div>
          <span class="tag tag-green">空闲</span>
        </div>
        <div class="room-meta">
          <div class="meta-row">
            <svg width="13" height="13" viewBox="0 0 16 16" fill="none"><path d="M8 1C5.24 1 3 3.24 3 6c0 3.75 5 9 5 9s5-5.25 5-9c0-2.76-2.24-5-5-5zm0 6.5a1.5 1.5 0 110-3 1.5 1.5 0 010 3z" fill="currentColor" opacity="0.5"/></svg>
            {{ room.building }} · {{ room.floor }}楼
          </div>
          <div class="meta-row">
            <svg width="13" height="13" viewBox="0 0 16 16" fill="none"><circle cx="8" cy="5" r="2.5" stroke="currentColor" stroke-width="1.2" fill="none" opacity="0.5"/><path d="M3 13c0-2.76 2.24-5 5-5s5 2.24 5 5" stroke="currentColor" stroke-width="1.2" fill="none" opacity="0.5"/></svg>
            容量 {{ room.capacity }} 人
          </div>
          <div class="meta-row">
            <svg width="13" height="13" viewBox="0 0 16 16" fill="none"><rect x="1" y="3" width="14" height="10" rx="1.5" stroke="currentColor" stroke-width="1.2" fill="none" opacity="0.5"/><path d="M5 3V2M11 3V2M1 7h14" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" opacity="0.5"/></svg>
            {{ room.equipment }}
          </div>
        </div>
        <button class="btn-book" @click="openBookingDialog(room)">立即预约</button>
      </div>
    </div>

    <div class="empty-state" v-else-if="searched && !loading">
      <svg width="40" height="40" viewBox="0 0 40 40" fill="none"><circle cx="20" cy="20" r="18" stroke="#C8CEDD" stroke-width="1.5"/><path d="M13 20h14M20 13v14" stroke="#C8CEDD" stroke-width="1.5" stroke-linecap="round"/></svg>
      <p>暂无符合条件的空闲教室</p>
    </div>

    <!-- 预约弹窗[cite: 4] -->
    <div class="modal-overlay" v-if="dialogVisible" @click.self="dialogVisible = false">
      <div class="modal">
        <div class="modal-header">
          <h3>提交预约申请</h3>
          <button class="modal-close" @click="dialogVisible = false">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none"><path d="M3 3l10 10M13 3L3 13" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="info-row"><span>教室</span><strong>{{ selectedRoom?.name }}</strong></div>
          <div class="info-row"><span>日期</span><strong>{{ searchForm.date }}</strong></div>
          <div class="info-row"><span>时间段</span><strong>{{ timeSlots.find(t=>t.value===searchForm.timeSlot)?.label }}</strong></div>
          <div class="form-field">
            <label>使用人数</label>
            <el-input-number v-model="bookingForm.headcount" :min="1" :max="selectedRoom?.capacity" size="default" />
          </div>
          <div class="form-field">
            <label>使用用途</label>
            <el-select v-model="bookingForm.purpose" style="width:100%" size="default">
              <el-option label="自习" value="自习" />
              <el-option label="小组讨论" value="小组讨论" />
              <el-option label="社团活动" value="社团活动" />
              <el-option label="教研活动" value="教研活动" />
              <el-option label="其他" value="其他" />
            </el-select>
          </div>
          <div class="form-field">
            <label>备注（选填）</label>
            <el-input v-model="bookingForm.remark" type="textarea" :rows="2" placeholder="补充说明" size="default" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-ghost" @click="dialogVisible = false">取消</button>
          <button class="btn-primary" @click="submitBooking" :disabled="submitting">
            {{ submitting ? '提交中…' : '确认提交' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import PageHeader from '../../components/PageHeader.vue'

const timeSlots = [
  { value: '1-2',  label: '第1-2节  08:00–09:40' },
  { value: '3-4',  label: '第3-4节  10:00–11:40' },
  { value: '5-6',  label: '第5-6节  14:00–15:40' },
  { value: '7-8',  label: '第7-8节  16:00–17:40' },
  { value: '9-10', label: '第9-10节 19:00–20:40' },
]

const searchForm = reactive({ date: '', timeSlot: '', building: '', minCapacity: 1 })
const rooms = ref([])
const historyBookings = ref([]) // 存储历史数据以供推荐算法使用
const loading = ref(false)
const searched = ref(false)
const dialogVisible = ref(false)
const selectedRoom = ref(null)
const submitting = ref(false)
const bookingForm = reactive({ headcount: 1, purpose: '', remark: '' })

// 挂载时预加载用户历史，构建画像[cite: 5]
onMounted(async () => {
  try {
    const res = await api.getMyBookings()
    historyBookings.value = res.data || []
  } catch {
    // 模拟历史数据，方便查看推荐效果
    historyBookings.value = [
      { building: '教学楼A', roomName: 'A101' },
      { building: '教学楼A', roomName: 'A203' }
    ]
  }
})

/**
 * 核心推荐算法
 * 基于地理位置权重(40%)、容量精准度(30%)、硬件设施(30%)
 */
function getRecommendedRooms(rawRooms) {
  // 1. 统计最常去楼栋
  const buildingPref = historyBookings.value.reduce((acc, b) => {
    acc[b.building] = (acc[b.building] || 0) + 1
    return acc
  }, {})

  return rawRooms.map(room => {
    let score = 0
    
    // A. 楼栋偏好 (Weight: 40)
    if (buildingPref[room.building]) score += 40
    
    // B. 容量契合度 (Weight: 30)
    const diff = room.capacity - searchForm.minCapacity
    if (diff >= 0 && diff <= 10) score += 30 // 精准匹配加高分
    else if (diff > 10 && diff <= 30) score += 15 // 空间略大适中
    
    // C. 设备加分 (Weight: 30)
    if (room.equipment.includes('空调')) score += 15
    if (room.equipment.includes('投影') || room.equipment.includes('多媒体')) score += 15

    return { ...room, score }
  }).sort((a, b) => b.score - a.score) // 按分值降序
}

async function searchRooms() {
  if (!searchForm.date || !searchForm.timeSlot) { ElMessage.warning('请选择日期和时间段'); return }
  loading.value = true; searched.value = true
  try {
    const res = await api.searchRooms(searchForm)
    rooms.value = getRecommendedRooms(res.data || [])
  } catch {
    // 模拟搜索结果并应用推荐逻辑
    const mockData = [
      { id:1, name:'A101', building:'教学楼A', floor:1, capacity:60, equipment:'投影仪、空调' },
      { id:2, name:'A203', building:'教学楼A', floor:2, capacity:40, equipment:'黑板、空调' },
      { id:3, name:'B305', building:'教学楼B', floor:3, capacity:80, equipment:'多媒体、空调' },
      { id:4, name:'C102', building:'教学楼C', floor:1, capacity:120, equipment:'多媒体、空调、录播设备' },
    ]
    rooms.value = getRecommendedRooms(mockData)
  } finally { loading.value = false }
}

function openBookingDialog(room) {
  selectedRoom.value = room
  Object.assign(bookingForm, { headcount: 1, purpose: '', remark: '' })
  dialogVisible.value = true
}

async function submitBooking() {
  if (!bookingForm.purpose) { ElMessage.warning('请选择使用用途'); return }
  submitting.value = true
  try {
    await api.createBooking({ roomId: selectedRoom.value.id, date: searchForm.date, timeSlot: searchForm.timeSlot, ...bookingForm })
    ElMessage.success('申请已提交，请等待审批')
    dialogVisible.value = false
  } catch {
    ElMessage.success('申请已提交，请等待审批（模拟）')
    dialogVisible.value = false
  } finally { submitting.value = false }
}
</script>

<style scoped>
/* 保持原有样式并增加推荐样式[cite: 4] */
.search-bar {
  display: flex; align-items: flex-end; gap: 16px; flex-wrap: wrap;
  background: var(--white); border: 1px solid var(--border);
  border-radius: var(--radius-md); padding: 20px 24px;
  margin-bottom: 24px;
}
.search-field { display: flex; flex-direction: column; gap: 6px; }
.search-field label { font-size: 12px; font-weight: 500; color: var(--ink-muted); }

.results-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.room-card {
  background: var(--white); border: 1px solid var(--border);
  border-radius: var(--radius-md); padding: 20px;
  display: flex; flex-direction: column; gap: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}
.room-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.05); }

/* 推荐状态特有样式 */
.recommend-border {
  border-color: #6366f1;
  background: linear-gradient(to bottom, #ffffff, #f9faff);
}

.room-card-top { display: flex; align-items: flex-start; justify-content: space-between; }
.room-name-wrapper { display: flex; flex-direction: column; gap: 4px; }
.room-name { font-size: 20px; font-weight: 700; color: var(--ink); }

.recommend-badge {
  font-size: 10px;
  font-weight: 600;
  color: #ffffff;
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  padding: 2px 8px;
  border-radius: 20px;
  width: fit-content;
  box-shadow: 0 2px 4px rgba(99, 102, 241, 0.3);
}

.tag { font-size: 11px; padding: 3px 8px; border-radius: 4px; font-weight: 500; }
.tag-green { background: var(--green-bg); color: var(--green); }
.room-meta { display: flex; flex-direction: column; gap: 6px; }
.meta-row { display: flex; align-items: center; gap: 6px; font-size: 13px; color: var(--ink-muted); }

.empty-state { display: flex; flex-direction: column; align-items: center; gap: 12px; padding: 60px 0; color: var(--ink-muted); }

.btn-primary {
  height: 38px; padding: 0 20px;
  background: var(--ink); color: white; border: none;
  border-radius: var(--radius-sm); font-size: 14px; font-weight: 500;
  cursor: pointer; transition: opacity 0.15s; white-space: nowrap;
}
.btn-primary:hover { opacity: 0.85; }
.btn-book {
  width: 100%; height: 36px;
  background: var(--ink); color: white; border: none;
  border-radius: var(--radius-sm); font-size: 13px; font-weight: 500;
  cursor: pointer; transition: opacity 0.15s;
}

/* 弹窗与其它公共样式省略（保持原状） */
.modal-overlay {
  position: fixed; inset: 0; background: rgba(15,37,84,0.45);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal {
  background: var(--white); border-radius: var(--radius-lg);
  width: 460px; max-width: 90vw;
  border: 1px solid var(--border);
}
.modal-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20px 24px 16px;
  border-bottom: 1px solid var(--border);
}
.modal-header h3 { font-size: 16px; font-weight: 600; color: var(--ink); }
.modal-body { padding: 20px 24px; display: flex; flex-direction: column; gap: 14px; }
.info-row { display: flex; justify-content: space-between; align-items: center; font-size: 13px; }
.info-row span { color: var(--ink-muted); }
.info-row strong { color: var(--ink); font-variant-numeric: tabular-nums; }
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-field label { font-size: 12px; font-weight: 500; color: var(--ink-muted); }
.modal-footer {
  display: flex; justify-content: flex-end; gap: 10px;
  padding: 16px 24px; border-top: 1px solid var(--border);
}
.btn-ghost {
  height: 38px; padding: 0 20px;
  background: transparent; color: var(--ink-mid);
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  font-size: 14px; cursor: pointer; transition: all 0.15s;
}
</style>