<template>
  <div>
    <PageHeader title="教室占用日历" label="教室查询" />

    <!-- 顶部控制栏 -->
    <div class="calendar-toolbar">
      <div class="toolbar-left">
        <button class="btn-nav" @click="prevWeek">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M10 3L5 8l5 5" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <div class="week-label">
          {{ weekRangeLabel }}
        </div>
        <button class="btn-nav" @click="nextWeek">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M6 3l5 5-5 5" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <button class="btn-today" @click="goToday">今天</button>
      </div>
      <div class="toolbar-right">
        <div class="legend">
          <span class="legend-item">
            <span class="legend-dot dot-free"></span>空闲
          </span>
          <span class="legend-item">
            <span class="legend-dot dot-class"></span>教学占用
          </span>
          <span class="legend-item">
            <span class="legend-dot dot-booked"></span>已预约
          </span>
        </div>
        <el-select v-model="selectedBuilding" placeholder="全部楼栋"
          clearable style="width:130px" size="small" @change="fetchData">
          <el-option label="教学楼A" value="A" />
          <el-option label="教学楼B" value="B" />
          <el-option label="教学楼C" value="C" />
        </el-select>
      </div>
    </div>

    <!-- 日历表格 -->
    <div class="calendar-wrap">
      <table class="calendar-table">
        <thead>
          <tr>
            <th class="th-slot">节次</th>
            <th v-for="day in weekDays" :key="day.date"
              class="th-day" :class="{ today: day.isToday }">
              <div class="day-name">{{ day.weekLabel }}</div>
              <div class="day-date num" :class="{ today: day.isToday }">{{ day.dateLabel }}</div>
            </th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="slot in timeSlots" :key="slot.value">
            <td class="td-slot">
              <div class="slot-name">{{ slot.shortLabel }}</div>
              <div class="slot-time">{{ slot.time }}</div>
            </td>
            <td v-for="day in weekDays" :key="day.date"
              class="td-cell"
              @click="openRoomList(day, slot)">
              <div class="cell-inner">
                <template v-if="getCellData(day.date, slot.value).length">
                  <div class="cell-tag"
                    v-for="room in getCellData(day.date, slot.value).slice(0,2)"
                    :key="room.id"
                    :class="roomStatusClass(room.status)">
                    <span class="num">{{ room.name }}</span>
                    <span class="tag-status">{{ roomStatusLabel(room.status) }}</span>
                  </div>
                  <div class="cell-more"
                    v-if="getCellData(day.date, slot.value).length > 2">
                    +{{ getCellData(day.date, slot.value).length - 2 }} 间
                  </div>
                </template>
                <div class="cell-free" v-else>
                  <svg width="12" height="12" viewBox="0 0 16 16" fill="none">
                    <path d="M3 8.5l3 3 7-7" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                  空闲
                </div>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 教室详情弹窗 -->
    <div class="modal-overlay" v-if="detailVisible" @click.self="detailVisible = false">
      <div class="modal">
        <div class="modal-header">
          <div>
            <h3>{{ selectedDay?.weekLabel }} {{ selectedDay?.dateLabel }} · {{ selectedSlot?.shortLabel }}</h3>
            <p>{{ selectedSlot?.time }}</p>
          </div>
          <button class="modal-close" @click="detailVisible = false">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <path d="M3 3l10 10M13 3L3 13" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="room-detail-list">
            <div class="room-detail-item" v-for="room in detailRooms" :key="room.id">
              <div class="room-detail-left">
                <div class="room-detail-name num">{{ room.name }}</div>
                <div class="room-detail-meta">{{ room.building }} · {{ room.floor }}楼 · {{ room.capacity }}人</div>
                <div class="room-detail-note" v-if="room.note">{{ room.note }}</div>
              </div>
              <div class="room-detail-right">
                <span class="status-badge" :class="roomStatusClass(room.status)">
                  {{ roomStatusLabel(room.status) }}
                </span>
                <button class="btn-book"
                  v-if="room.status === 'FREE'"
                  @click="goBook(room)">
                  立即预约
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import PageHeader from '../../components/PageHeader.vue'

const router = useRouter()
const selectedBuilding = ref('')
const detailVisible = ref(false)
const selectedDay = ref(null)
const selectedSlot = ref(null)
const detailRooms = ref([])

const timeSlots = [
  { value: '1-2',  shortLabel: '第1-2节',  time: '08:00–09:40' },
  { value: '3-4',  shortLabel: '第3-4节',  time: '10:00–11:40' },
  { value: '5-6',  shortLabel: '第5-6节',  time: '14:00–15:40' },
  { value: '7-8',  shortLabel: '第7-8节',  time: '16:00–17:40' },
  { value: '9-10', shortLabel: '第9-10节', time: '19:00–20:40' },
]

// 当前周的起始日期（周一）
const currentWeekStart = ref(getMonday(new Date()))

function getMonday(date) {
  const d = new Date(date)
  const day = d.getDay()
  const diff = d.getDate() - day + (day === 0 ? -6 : 1)
  d.setDate(diff)
  d.setHours(0, 0, 0, 0)
  return d
}

function prevWeek() {
  const d = new Date(currentWeekStart.value)
  d.setDate(d.getDate() - 7)
  currentWeekStart.value = d
}
function nextWeek() {
  const d = new Date(currentWeekStart.value)
  d.setDate(d.getDate() + 7)
  currentWeekStart.value = d
}
function goToday() {
  currentWeekStart.value = getMonday(new Date())
}

const weekDays = computed(() => {
  const days = []
  const weekLabels = ['周一','周二','周三','周四','周五','周六','周日']
  const today = new Date()
  today.setHours(0,0,0,0)
  for (let i = 0; i < 7; i++) {
    const d = new Date(currentWeekStart.value)
    d.setDate(d.getDate() + i)
    const mm = String(d.getMonth() + 1).padStart(2, '0')
    const dd = String(d.getDate()).padStart(2, '0')
    days.push({
      date: d.toISOString().slice(0, 10),
      weekLabel: weekLabels[i],
      dateLabel: `${mm}/${dd}`,
      isToday: d.getTime() === today.getTime(),
    })
  }
  return days
})

const weekRangeLabel = computed(() => {
  const start = weekDays.value[0]
  const end   = weekDays.value[6]
  return `${start.dateLabel} – ${end.dateLabel}`
})

// 模拟教室占用数据
const mockData = {
  'A101': { FREE: [], CLASS: ['1-2','3-4'], BOOKED: ['7-8'] },
  'A203': { FREE: [], CLASS: ['5-6'], BOOKED: ['1-2'] },
  'B305': { FREE: [], CLASS: ['3-4','9-10'], BOOKED: [] },
  'C401': { FREE: [], CLASS: ['1-2'], BOOKED: ['3-4','5-6'] },
}

const allRooms = [
  { id:1, name:'A101', building:'教学楼A', floor:1, capacity:60 },
  { id:2, name:'A203', building:'教学楼A', floor:2, capacity:40 },
  { id:3, name:'B305', building:'教学楼B', floor:3, capacity:80 },
  { id:4, name:'C401', building:'教学楼C', floor:4, capacity:120 },
  { id:5, name:'B201', building:'教学楼B', floor:2, capacity:50 },
]

function getRoomStatus(roomName, slot) {
  const info = mockData[roomName]
  if (!info) return 'FREE'
  if (info.CLASS.includes(slot)) return 'CLASS'
  if (info.BOOKED.includes(slot)) return 'BOOKED'
  return 'FREE'
}

function getCellData(date, slot) {
  const rooms = allRooms.filter(r =>
    !selectedBuilding.value || r.building.includes(selectedBuilding.value)
  )
  return rooms
    .map(r => ({ ...r, status: getRoomStatus(r.name, slot) }))
    .filter(r => r.status !== 'FREE')
    .slice(0, 3)
}

function roomStatusClass(status) {
  return { FREE:'tag-free', CLASS:'tag-class', BOOKED:'tag-booked' }[status]
}
function roomStatusLabel(status) {
  return { FREE:'空闲', CLASS:'教学占用', BOOKED:'已预约' }[status]
}

function openRoomList(day, slot) {
  selectedDay.value = day
  selectedSlot.value = slot
  const rooms = allRooms.filter(r =>
    !selectedBuilding.value || r.building.includes(selectedBuilding.value)
  )
  detailRooms.value = rooms.map(r => ({
    ...r,
    status: getRoomStatus(r.name, slot.value),
    note: getRoomStatus(r.name, slot.value) === 'CLASS' ? '教学课程占用中' :
          getRoomStatus(r.name, slot.value) === 'BOOKED' ? '已被预约' : '',
  }))
  detailVisible.value = true
}

function goBook(room) {
  detailVisible.value = false
  const path = router.currentRoute.value.path.startsWith('/teacher')
    ? '/teacher/search' : '/student/search'
  router.push(path)
}

function fetchData() {}
</script>

<style scoped>
.calendar-toolbar {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 16px; flex-wrap: wrap; gap: 12px;
}
.toolbar-left { display: flex; align-items: center; gap: 8px; }
.toolbar-right { display: flex; align-items: center; gap: 12px; }

.btn-nav {
  width: 32px; height: 32px; border-radius: var(--radius-sm);
  border: 1px solid var(--border); background: var(--white);
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; color: var(--ink-mid); transition: all 0.15s;
}
.btn-nav:hover { border-color: var(--ink); color: var(--ink); }
.week-label { font-size: 15px; font-weight: 600; color: var(--ink); min-width: 120px; text-align: center; font-variant-numeric: tabular-nums; }
.btn-today {
  height: 32px; padding: 0 14px;
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  background: var(--white); font-size: 13px; color: var(--ink-mid);
  cursor: pointer; transition: all 0.15s;
}
.btn-today:hover { border-color: var(--ink); color: var(--ink); }

.legend { display: flex; align-items: center; gap: 12px; }
.legend-item { display: flex; align-items: center; gap: 5px; font-size: 12px; color: var(--ink-muted); }
.legend-dot { width: 8px; height: 8px; border-radius: 2px; }
.dot-free   { background: var(--green); }
.dot-class  { background: #1D4ED8; }
.dot-booked { background: var(--amber); }

.calendar-wrap { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); overflow: auto; }
.calendar-table { width: 100%; border-collapse: collapse; min-width: 700px; }

.th-slot { width: 90px; padding: 12px 10px; background: var(--surface); border-bottom: 1px solid var(--border); border-right: 1px solid var(--border); }
.th-day {
  padding: 12px 8px; text-align: center;
  background: var(--surface); border-bottom: 1px solid var(--border);
  border-right: 1px solid var(--border); min-width: 120px;
}
.th-day:last-child { border-right: none; }
.th-day.today { background: #EFF6FF; }
.day-name { font-size: 12px; color: var(--ink-muted); margin-bottom: 4px; }
.day-date { font-size: 16px; font-weight: 600; color: var(--ink); }
.day-date.today {
  background: var(--ink); color: white;
  width: 30px; height: 30px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto; font-size: 14px;
}

.td-slot {
  padding: 10px; background: var(--surface);
  border-bottom: 1px solid var(--border); border-right: 1px solid var(--border);
  vertical-align: middle;
}
.slot-name { font-size: 12px; font-weight: 500; color: var(--ink); }
.slot-time { font-size: 11px; color: var(--ink-muted); margin-top: 2px; font-variant-numeric: tabular-nums; }

.td-cell {
  padding: 6px; border-bottom: 1px solid var(--border);
  border-right: 1px solid var(--border); vertical-align: top;
  cursor: pointer; transition: background 0.12s; min-height: 64px;
}
.td-cell:last-child { border-right: none; }
.td-cell:hover { background: var(--surface); }
.cell-inner { display: flex; flex-direction: column; gap: 3px; min-height: 52px; }

.cell-tag {
  display: flex; align-items: center; justify-content: space-between;
  padding: 3px 6px; border-radius: 3px; font-size: 11px;
}
.tag-class  { background: #EFF6FF; color: #1D4ED8; }
.tag-booked { background: var(--amber-bg); color: var(--amber); }
.tag-free   { background: var(--green-bg); color: var(--green); }
.tag-status { font-size: 10px; opacity: 0.8; }
.cell-more { font-size: 10px; color: var(--ink-faint); padding: 0 4px; }
.cell-free {
  display: flex; align-items: center; gap: 4px;
  font-size: 11px; color: var(--green);
  padding: 4px; height: 100%; justify-content: center;
  opacity: 0.6;
}

/* 弹窗 */
.modal-overlay { position: fixed; inset: 0; background: rgba(15,37,84,0.45); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: var(--white); border-radius: var(--radius-lg); width: 520px; max-width: 90vw; border: 1px solid var(--border); max-height: 80vh; display: flex; flex-direction: column; }
.modal-header { display: flex; align-items: flex-start; justify-content: space-between; padding: 20px 24px 16px; border-bottom: 1px solid var(--border); }
.modal-header h3 { font-size: 15px; font-weight: 600; color: var(--ink); margin: 0 0 4px; }
.modal-header p { font-size: 12px; color: var(--ink-muted); margin: 0; }
.modal-close { background: none; border: none; cursor: pointer; color: var(--ink-muted); display: flex; flex-shrink: 0; }
.modal-close:hover { color: var(--ink); }
.modal-body { padding: 16px 24px; overflow-y: auto; }

.room-detail-list { display: flex; flex-direction: column; gap: 12px; }
.room-detail-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px; border: 1px solid var(--border); border-radius: var(--radius-sm);
  transition: border-color 0.15s;
}
.room-detail-item:hover { border-color: var(--ink-faint); }
.room-detail-left { display: flex; flex-direction: column; gap: 3px; }
.room-detail-name { font-size: 18px; font-weight: 700; color: var(--ink); }
.room-detail-meta { font-size: 12px; color: var(--ink-muted); }
.room-detail-note { font-size: 11px; color: var(--ink-faint); }
.room-detail-right { display: flex; flex-direction: column; align-items: flex-end; gap: 8px; }

.status-badge { font-size: 12px; font-weight: 500; padding: 3px 10px; border-radius: 4px; }
.tag-free   { background: var(--green-bg); color: var(--green); }
.tag-class  { background: #EFF6FF; color: #1D4ED8; }
.tag-booked { background: var(--amber-bg); color: var(--amber); }

.btn-book {
  height: 30px; padding: 0 14px;
  background: var(--ink); color: white; border: none;
  border-radius: var(--radius-sm); font-size: 12px; font-weight: 500;
  cursor: pointer; transition: opacity 0.15s;
}
.btn-book:hover { opacity: 0.85; }
</style>