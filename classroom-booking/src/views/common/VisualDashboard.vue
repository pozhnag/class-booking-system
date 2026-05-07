<template>
  <div class="visual-container">
    <PageHeader title="教室可视化看板" label="实时监控" />

    <!-- 顶部过滤工具栏 -->
    <div class="dashboard-toolbar">
      <div class="toolbar-left">
        <el-select v-model="filterBuilding" placeholder="选择楼栋" size="default" style="width: 160px">
          <el-option label="教学楼A" value="教学楼A" />
          <el-option label="教学楼B" value="教学楼B" />
          <el-option label="教学楼C" value="教学楼C" />
        </el-select>
        <div class="stat-group">
          <div class="stat-item">
            <span class="stat-num">{{ stats.total }}</span>
            <span class="stat-label">总教室</span>
          </div>
          <div class="stat-item text-free">
            <span class="stat-num">{{ stats.free }}</span>
            <span class="stat-label">空闲中</span>
          </div>
        </div>
      </div>

      <div class="toolbar-right">
        <div class="legend">
          <span class="legend-item"><i class="dot dot-free"></i>空闲</span>
          <span class="legend-item"><i class="dot dot-class"></i>教学占用</span>
          <span class="legend-item"><i class="dot dot-booked"></i>已预约</span>
        </div>
      </div>
    </div>

    <!-- 楼层可视化主体 -->
    <div class="floor-list">
      <div v-for="floor in sortedFloors" :key="floor" class="floor-row">
        <div class="floor-aside">
          <div class="floor-num num">{{ floor }}F</div>
          <div class="floor-label">楼层</div>
        </div>
        
        <div class="room-grid">
          <div 
            v-for="room in getRoomsByFloor(floor)" 
            :key="room.id"
            class="room-card"
            :class="roomStatusClass(room.status)"
            @click="handleRoomClick(room)"
          >
            <div class="room-card-main">
              <div class="room-name num">{{ room.name }}</div>
              <div class="room-capacity">
                <svg width="10" height="10" viewBox="0 0 16 16" fill="currentColor">
                  <path d="M8 8a3 3 0 100-6 3 3 0 000 6zm2-3a2 2 0 11-4 0 2 2 0 014 0zm4 11H2v-1a3 3 0 013-3h6a3 3 0 013 3v1z"/>
                </svg>
                {{ room.capacity }}
              </div>
            </div>
            <div class="room-card-footer">
              {{ roomStatusLabel(room.status) }}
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
const filterBuilding = ref('教学楼A')

// 模拟教室数据（实际应从 API 获取）
const allRooms = ref([
  { id: 1, name: 'A101', building: '教学楼A', floor: 1, capacity: 60, status: 'CLASS' },
  { id: 2, name: 'A102', building: '教学楼A', floor: 1, capacity: 40, status: 'FREE' },
  { id: 3, name: 'A103', building: '教学楼A', floor: 1, capacity: 80, status: 'BOOKED' },
  { id: 4, name: 'A201', building: '教学楼A', floor: 2, capacity: 120, status: 'FREE' },
  { id: 5, name: 'A202', building: '教学楼A', floor: 2, capacity: 50, status: 'FREE' },
  { id: 6, name: 'A301', building: '教学楼A', floor: 3, capacity: 60, status: 'CLASS' },
])

// 统计逻辑
const stats = computed(() => {
  const filtered = allRooms.value.filter(r => r.building === filterBuilding.value)
  return {
    total: filtered.length,
    free: filtered.filter(r => r.status === 'FREE').length
  }
})

// 楼层排序
const sortedFloors = computed(() => {
  const floors = allRooms.value
    .filter(r => r.building === filterBuilding.value)
    .map(r => r.floor)
  return [...new Set(floors)].sort((a, b) => b - a) // 顶层在上
})

const getRoomsByFloor = (floor) => {
  return allRooms.value.filter(r => r.building === filterBuilding.value && r.floor === floor)
}

// 复用你提供的状态工具函数
function roomStatusClass(status) {
  return { FREE: 'is-free', CLASS: 'is-class', BOOKED: 'is-booked' }[status]
}
function roomStatusLabel(status) {
  return { FREE: '空闲', CLASS: '教学中', BOOKED: '已预约' }[status]
}

const handleRoomClick = (room) => {
  if (room.status === 'FREE') {
    // 这里的路由跳转逻辑需根据你的 router/index.js 调整
    const prefix = router.currentRoute.value.path.includes('teacher') ? '/teacher' : '/student'
    router.push(`${prefix}/search`)
  }
}
</script>

<style scoped>
.visual-container { padding: 0 0 20px; }

/* 工具栏样式 */
.dashboard-toolbar {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 24px; background: var(--white);
  padding: 16px 20px; border-radius: var(--radius-md);
  border: 1px solid var(--border);
}
.toolbar-left { display: flex; align-items: center; gap: 24px; }
.stat-group { display: flex; gap: 20px; }
.stat-item { display: flex; flex-direction: column; }
.stat-num { font-size: 20px; font-weight: 700; color: var(--ink); line-height: 1; }
.stat-label { font-size: 12px; color: var(--ink-muted); margin-top: 4px; }
.text-free .stat-num { color: var(--green); }

.legend { display: flex; gap: 16px; }
.legend-item { display: flex; align-items: center; gap: 6px; font-size: 13px; color: var(--ink-mid); }
.dot { width: 8px; height: 8px; border-radius: 2px; }
.dot-free { background: var(--green); }
.dot-class { background: #1D4ED8; }
.dot-booked { background: var(--amber); }

/* 楼层行样式 */
.floor-row {
  display: flex; gap: 20px; margin-bottom: 20px;
}
.floor-aside {
  width: 60px; height: 80px; display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  background: var(--surface); border-radius: var(--radius-sm);
  border: 1px solid var(--border);
}
.floor-num { font-size: 20px; font-weight: 800; color: var(--ink-mid); }
.floor-label { font-size: 11px; color: var(--ink-faint); text-transform: uppercase; }

/* 教室卡片网格 */
.room-grid {
  flex: 1; display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 12px;
}

.room-card {
  background: var(--white); border: 1px solid var(--border);
  border-radius: var(--radius-sm); cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex; flex-direction: column; overflow: hidden;
}

.room-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  border-color: var(--ink-faint);
}

.room-card-main {
  padding: 12px; flex: 1;
  display: flex; justify-content: space-between; align-items: flex-start;
}
.room-name { font-size: 16px; font-weight: 700; color: var(--ink); }
.room-capacity {
  font-size: 11px; color: var(--ink-muted);
  display: flex; align-items: center; gap: 3px;
}

.room-card-footer {
  padding: 6px 12px; font-size: 11px; font-weight: 600;
  border-top: 1px solid rgba(0,0,0,0.04);
}

/* 状态颜色：复用你的变量 */
.is-free { border-left: 4px solid var(--green); }
.is-free .room-card-footer { background: var(--green-bg); color: var(--green); }

.is-class { border-left: 4px solid #1D4ED8; }
.is-class .room-card-footer { background: #EFF6FF; color: #1D4ED8; }

.is-booked { border-left: 4px solid var(--amber); }
.is-booked .room-card-footer { background: var(--amber-bg); color: var(--amber); }

/* 数字字体增强（假设你定义了 .num 类使用 Tabular-Nums 或特殊字体） */
.num { font-variant-numeric: tabular-nums; }
</style>