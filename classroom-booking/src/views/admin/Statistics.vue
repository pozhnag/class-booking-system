<template>
  <div>
    <div class="header-flex">
      <PageHeader title="统计分析" label="管理后台" />
      <!-- 第十步新增：导出按钮[cite: 12] -->
      <button class="btn-export" @click="exportToExcel">
        <svg width="14" height="14" viewBox="0 0 16 16" fill="none">
          <path d="M3 13h10M8 3v7M5 7l3 3 3-3" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        导出月度报表
      </button>
    </div>

    <div class="stat-cards">
      <div class="stat-card" v-for="card in statCards" :key="card.label">
        <div class="stat-card-label">{{ card.label }}</div>
        <div class="stat-card-value num">{{ card.value }}</div>
        <div class="stat-card-sub" :class="card.trend > 0 ? 'trend-up' : 'trend-down'">
          {{ card.trend > 0 ? '↑' : '↓' }} 较上月 {{ Math.abs(card.trend) }}%
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="chart-card chart-card-wide">
        <div class="chart-header"><h3>近 7 天预约趋势</h3></div>
        <div class="chart-area"><canvas ref="lineRef" height="80"></canvas></div>
      </div>
      <div class="chart-card">
        <div class="chart-header"><h3>预约用途分布</h3></div>
        <div class="chart-area chart-area-sm"><canvas ref="pieRef"></canvas></div>
      </div>
      <div class="chart-card">
        <div class="chart-header"><h3>教室使用率排行</h3></div>
        <div class="rank-list">
          <div class="rank-item" v-for="(item, i) in roomRank" :key="item.name">
            <span class="rank-num num" :class="i < 3 ? 'rank-top' : ''">{{ String(i+1).padStart(2,'0') }}</span>
            <span class="rank-name num">{{ item.name }}</span>
            <div class="rank-bar-wrap"><div class="rank-bar" :style="{ width: item.rate + '%' }"></div></div>
            <span class="rank-rate num">{{ item.rate }}%</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '../../components/PageHeader.vue'

const lineRef = ref(null)
const pieRef  = ref(null)

const statCards = [
  { label: '本月预约总数', value: '128', trend: 12 },
  { label: '教室平均使用率', value: '73%', trend: 5 },
  { label: '待审批申请', value: '12', trend: -3 },
  { label: '本月违规次数', value: '3', trend: -1 },
]

const roomRank = [
  { name: 'B305', rate: 92 }, { name: 'A203', rate: 85 },
  { name: 'A101', rate: 78 }, { name: 'C401', rate: 65 },
]

// 第十步核心：数据导出逻辑[cite: 12]
function exportToExcel() {
  const data = [
    ['预约编号', '教室', '预约人', '日期', '用途', '状态'],
    ['BK001', 'A101', '张三', '2026-05-01', '小组讨论', '已完成'],
    ['BK002', 'B305', '李四', '2026-05-02', '社团活动', '违规未签退']
  ]
  const csvContent = "\ufeff" + data.map(e => e.join(",")).join("\n")
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement("a")
  link.href = URL.createObjectURL(blob)
  link.download = `教室使用报表_${new Date().toLocaleDateString()}.csv`
  link.click()
  ElMessage.success('报表已生成并开始下载')
}

onMounted(async () => {
  const { Chart, registerables } = await import('https://cdn.jsdelivr.net/npm/chart.js@4/+esm')
  Chart.register(...registerables)
  // ... 线图和饼图代码保持一致[cite: 12]
})
</script>

<style scoped>
/* 原有样式[cite: 12] */
.header-flex { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 24px; }
.btn-export { display: flex; align-items: center; gap: 6px; padding: 8px 16px; background: white; border: 1px solid var(--border); border-radius: 6px; font-size: 13px; font-weight: 500; cursor: pointer; transition: all 0.2s; }
.btn-export:hover { background: var(--surface); border-color: var(--ink-mid); }
.stat-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 24px; }
.stat-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 20px; }
.stat-card-value { font-size: 28px; font-weight: 700; color: var(--ink); }
.chart-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.chart-card-wide { grid-column: 1 / -1; }
.chart-card { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); padding: 20px; }
.rank-bar-wrap { flex: 1; height: 6px; background: var(--surface); border-radius: 3px; overflow: hidden; }
.rank-bar { height: 100%; background: var(--ink); transition: width 0.6s ease; }
</style>