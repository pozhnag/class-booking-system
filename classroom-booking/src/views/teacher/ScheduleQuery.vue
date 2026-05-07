<template>
  <div>
    <!-- 顶部组件 -->
    <PageHeader title="课表关联查询" label="教学管理" />

    <div class="schedule-layout">
      <div class="schedule-main">
        <!-- 我的课表卡片 -->
        <div class="section-card">
          <div class="card-title-row">
            <div class="card-title">我的授课课表</div>
            <!-- 下拉选择学期 -->
            <el-select v-model="selectedTerm" style="width:140px" size="small">
              <el-option label="2026年春季学期" value="2026春" />
              <el-option label="2025年秋季学期" value="2025秋" />
            </el-select>
          </div>

          <div class="timetable-wrap">
            <table class="timetable">
              <thead>
                <tr>
                  <th class="th-slot">节次</th>
                  <th v-for="d in weekLabels" :key="d">{{ d }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="slot in timeSlots" :key="slot.value">
                  <td class="td-slot">
                    <div class="slot-label">{{ slot.shortLabel }}</div>
                    <div class="slot-time">{{ slot.time }}</div>
                  </td>
                  <!-- 点击格子触发选择逻辑 -->
                  <td v-for="(d, i) in weekLabels" :key="d" class="td-cell"
                    @click="selectSlot(i+1, slot)">
                    
                    <!-- 渲染课程块[cite: 11] -->
                    <div class="course-block" v-if="getCourse(i+1, slot.value)"
                      :class="getCourse(i+1, slot.value).color">
                      <div class="course-name">{{ getCourse(i+1, slot.value).name }}</div>
                      <div class="course-room num">{{ getCourse(i+1, slot.value).room }}</div>
                    </div>
                    
                    <!-- 渲染空闲状态[cite: 11] -->
                    <div class="free-slot" v-else :class="{ 'is-active': isSelected(i+1, slot.value) }">
                      <span>{{ isSelected(i+1, slot.value) ? '已选中' : '空闲' }}</span>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- 联动查询结果：空闲时段匹配教室[cite: 11] -->
        <div class="section-card" v-if="selectedFreeSlot">
          <div class="card-title-row">
            <div class="card-title">
              {{ selectedFreeSlot.weekLabel }} {{ selectedFreeSlot.slotLabel }} 可用教室
            </div>
            <button class="btn-clear" @click="selectedFreeSlot = null">清除选择</button>
          </div>
          <div class="match-tip">
            <!-- 提示图标[cite: 11] -->
            <svg width="13" height="13" viewBox="0 0 16 16" fill="none">
              <circle cx="8" cy="8" r="6.5" stroke="currentColor" stroke-width="1.3" fill="none"/>
              <path d="M8 7v5M8 4v1" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/>
            </svg>
            系统已自动为您筛选该时段无课的教室
          </div>
          
          <div class="room-grid">
            <div class="match-room-card" v-for="room in matchedRooms" :key="room.id">
              <div class="match-room-top">
                <span class="match-room-name num">{{ room.name }}</span>
                <span class="tag-free">空闲</span>
              </div>
              <div class="match-room-meta">{{ room.building }} · {{ room.floor }}楼</div>
              <div class="match-room-meta">容量 {{ room.capacity }} 人 · {{ room.equipment }}</div>
              <!-- 预约按钮，携带参数跳转[cite: 11] -->
              <button class="btn-book-sm" @click="goBook(room)">预约此教室</button>
            </div>
          </div>
        </div>

        <!-- 未选择时的提示占位[cite: 11] -->
        <div class="hint-card" v-else>
          <svg width="32" height="32" viewBox="0 0 32 32" fill="none">
            <rect x="4" y="4" width="24" height="24" rx="3" stroke="#C8CEDD" stroke-width="1.5"/>
            <path d="M4 12h24M11 4v8M21 4v8" stroke="#C8CEDD" stroke-width="1.5" stroke-linecap="round"/>
            <path d="M10 19h4M10 23h8" stroke="#C8CEDD" stroke-width="1.3" stroke-linecap="round"/>
          </svg>
          <p>点击课表中的<strong>空闲节次</strong>，查看该时段可预约的教室</p>
        </div>
      </div>

      <!-- 右侧统计侧边栏[cite: 11] -->
      <div class="schedule-side">
        <div class="side-card">
          <div class="side-title">本周课表概览</div>
          <div class="stat-row">
            <div class="stat-item-sm">
              <div class="stat-val num">{{ mySchedule.length }}</div>
              <div class="stat-lbl">授课节次</div>
            </div>
            <div class="stat-item-sm">
              <div class="stat-val num">{{ 35 - mySchedule.length }}</div>
              <div class="stat-lbl">空闲节次</div>
            </div>
          </div>
        </div>

        <div class="side-card">
          <div class="side-title">我的课程列表</div>
          <div class="course-list">
            <div class="course-list-item" v-for="(c, i) in uniqueCourses" :key="i">
              <div class="course-dot" :class="c.color"></div>
              <div>
                <div class="course-list-name">{{ c.name }}</div>
                <div class="course-list-meta">{{ c.room }} · 每{{ c.weekLabel }}</div>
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
const selectedTerm = ref('2026春')
const selectedFreeSlot = ref(null)

const weekLabels = ['周一','周二','周三','周四','周五','周六','周日']
const timeSlots = [
  { value: '1-2',  shortLabel: '第1-2节',  time: '08:00–09:40' },
  { value: '3-4',  shortLabel: '第3-4节',  time: '10:00–11:40' },
  { value: '5-6',  shortLabel: '第5-6节',  time: '14:00–15:40' },
  { value: '7-8',  shortLabel: '第7-8节',  time: '16:00–17:40' },
  { value: '9-10', shortLabel: '第9-10节', time: '19:00–20:40' },
]

// 模拟课表数据[cite: 11]
const mySchedule = ref([
  { weekday:1, slot:'1-2',  name:'数据库原理', room:'A101', color:'course-blue' },
  { weekday:1, slot:'3-4',  name:'数据库原理', room:'A101', color:'course-blue' },
  { weekday:2, slot:'5-6',  name:'软件工程',   room:'B305', color:'course-green' },
  { weekday:3, slot:'1-2',  name:'数据结构',   room:'C401', color:'course-amber' },
  { weekday:3, slot:'3-4',  name:'数据结构',   room:'C401', color:'course-amber' },
  { weekday:4, slot:'7-8',  name:'软件工程',   room:'B305', color:'course-green' },
  { weekday:5, slot:'1-2',  name:'数据库原理', room:'A101', color:'course-blue' },
])

function getCourse(weekday, slot) {
  return mySchedule.value.find(c => c.weekday === weekday && c.slot === slot) || null
}

// 检查某个格子是否被选中
function isSelected(weekday, slotValue) {
  return selectedFreeSlot.value?.weekday === weekday && selectedFreeSlot.value?.slot === slotValue
}

function selectSlot(weekday, slot) {
  if (getCourse(weekday, slot)) return 
  selectedFreeSlot.value = {
    weekday,
    weekLabel: weekLabels[weekday - 1],
    slotLabel: slot.shortLabel,
    slot: slot.value,
  }
}

// 模拟匹配逻辑：不同的星期推荐不同的教室，演示联动效果[cite: 11]
const matchedRooms = computed(() => {
  const baseRooms = [
    { id:1, name:'A203', building:'教学楼A', floor:2, capacity:40, equipment:'投影仪、空调' },
    { id:2, name:'B201', building:'教学楼B', floor:2, capacity:50, equipment:'多媒体、空调' },
    { id:3, name:'C302', building:'教学楼C', floor:3, capacity:80, equipment:'投影仪、麦克风' },
  ]
  // 简单模拟：周一显示前2个，其他日子显示全部
  return selectedFreeSlot.value?.weekday === 1 ? baseRooms.slice(0, 2) : baseRooms
})

const uniqueCourses = computed(() => {
  const map = {}
  mySchedule.value.forEach(c => {
    if (!map[c.name]) {
      map[c.name] = { ...c, weekLabel: weekLabels[c.weekday - 1] }
    }
  })
  return Object.values(map)
})

// 核心功能：跳转到预约页并携带当前选中的时间参数
function goBook(room) {
  router.push({
    path: '/teacher/search',
    query: {
      room: room.name,
      weekday: selectedFreeSlot.value.weekday,
      slot: selectedFreeSlot.value.slot
    }
  })
}
</script>

<style scoped>
/* 保持原有样式，仅增加选中状态样式[cite: 11, 13] */
.schedule-layout { display: grid; grid-template-columns: 1fr 240px; gap: 20px; align-items: start; }
.schedule-main { display: flex; flex-direction: column; gap: 16px; }
.section-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 24px; }
.card-title-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
.card-title { font-size: 13px; font-weight: 600; color: var(--ink); text-transform: uppercase; letter-spacing: 0.06em; }
.btn-clear { background: none; border: none; font-size: 12px; color: var(--ink-muted); cursor: pointer; }
.btn-clear:hover { color: var(--red); }

.timetable-wrap { overflow-x: auto; }
.timetable { width: 100%; border-collapse: collapse; min-width: 600px; }
.timetable th { padding: 10px 8px; text-align: center; font-size: 12px; font-weight: 500; color: var(--ink-muted); background: var(--surface); border-bottom: 1px solid var(--border); border-right: 1px solid var(--border); }
.th-slot { width: 80px; text-align: left; padding-left: 12px; }
.td-slot { padding: 8px 12px; background: var(--surface); border-bottom: 1px solid var(--border); border-right: 1px solid var(--border); }
.slot-label { font-size: 12px; font-weight: 500; color: var(--ink); }
.slot-time { font-size: 10px; color: var(--ink-muted); }
.td-cell { padding: 4px; border-bottom: 1px solid var(--border); border-right: 1px solid var(--border); vertical-align: top; cursor: pointer; transition: background 0.12s; min-width: 100px; }
.td-cell:hover { background: #F0F4FF; }

.course-block { padding: 6px 8px; border-radius: 4px; min-height: 50px; display: flex; flex-direction: column; justify-content: center; }
.course-blue  { background: #EFF6FF; border-left: 3px solid #1D4ED8; }
.course-green { background: var(--green-bg); border-left: 3px solid var(--green); }
.course-amber { background: var(--amber-bg); border-left: 3px solid var(--amber); }
.course-name { font-size: 11px; font-weight: 600; color: var(--ink); }
.course-room { font-size: 10px; color: var(--ink-muted); }

.free-slot { display: flex; align-items: center; justify-content: center; min-height: 50px; border-radius: 4px; border: 1px dashed transparent; }
.free-slot span { font-size: 11px; color: var(--ink-faint); }
.free-slot.is-active { background: #E0E7FF; border-color: #6366F1; }
.free-slot.is-active span { color: #4338CA; font-weight: 600; }

.room-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 12px; }
.match-room-card { border: 1px solid var(--border); border-radius: var(--radius-sm); padding: 14px; background: var(--white); }
.btn-book-sm { width: 100%; margin-top: 10px; height: 32px; background: var(--ink); color: white; border: none; border-radius: 4px; cursor: pointer; }

.schedule-side { display: flex; flex-direction: column; gap: 16px; }
.side-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 16px; }
.stat-row { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.stat-item-sm { background: var(--surface); padding: 10px; text-align: center; border-radius: 6px; }
</style>