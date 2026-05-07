<template>
  <div>
    <PageHeader title="信誉规则管理" label="管理后台" />

    <div class="rule-container">
      <!-- 左侧：扣分配置[cite: 12] -->
      <div class="rule-card">
        <div class="card-title">扣分准则设置</div>
        <div class="rule-list">
          <div class="rule-item" v-for="rule in rules" :key="rule.id">
            <div class="rule-text">
              <strong>{{ rule.name }}</strong>
              <p>{{ rule.desc }}</p>
            </div>
            <div class="rule-input">
              <el-input-number v-model="rule.score" :min="1" size="small" />
              <span>分/次</span>
            </div>
          </div>
        </div>
        <button class="btn-save" @click="saveRules">更新全局规则</button>
      </div>

      <!-- 右侧：信誉黑名单[cite: 12] -->
      <div class="rule-card">
        <div class="card-title">当前受限用户 (信誉分 < 60)</div>
        <div class="user-table">
          <div class="user-row header">
            <span>用户</span><span>剩余积分</span><span>状态</span><span>操作</span>
          </div>
          <div class="user-row" v-for="user in blackList" :key="user.uid">
            <div class="u-info">
              <span class="u-name">{{ user.name }}</span>
              <span class="u-id">{{ user.uid }}</span>
            </div>
            <span class="u-score" :class="{ critical: user.score < 40 }">{{ user.score }}</span>
            <span class="u-status">已禁止预约</span>
            <button class="btn-action" @click="restoreUser(user)">恢复权限</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '../../components/PageHeader.vue'

const rules = ref([
  { id: 1, name: '预约逾期未打卡', desc: '超过预约开始时间15分钟未签到', score: 10 },
  { id: 2, name: '未进行离场签退', desc: '结束使用后未通过系统反馈', score: 5 },
  { id: 3, name: '卫生/设备违规', desc: '经管理员核实教室环境异常', score: 15 },
])

const blackList = ref([
  { name: '张三', uid: '2023001', score: 35 },
  { name: '李四', uid: '2023042', score: 58 },
])

const saveRules = () => ElMessage.success('信誉分计算规则已更新')
const restoreUser = (u) => {
  ElMessage.success(`已恢复用户 ${u.name} 的信誉额度`)
  blackList.value = blackList.value.filter(item => item.uid !== u.uid)
}
</script>

<style scoped>
.rule-container { display: grid; grid-template-columns: 1fr 1.2fr; gap: 20px; }
.rule-card { background: white; border: 1px solid var(--border); border-radius: 8px; padding: 24px; }
.card-title { font-size: 15px; font-weight: 600; margin-bottom: 20px; color: var(--ink); }

.rule-item { display: flex; justify-content: space-between; align-items: center; padding: 16px 0; border-bottom: 1px solid var(--surface); }
.rule-text p { font-size: 12px; color: var(--ink-muted); margin-top: 4px; }
.rule-input { display: flex; align-items: center; gap: 8px; font-size: 13px; }

.btn-save { width: 100%; margin-top: 20px; height: 36px; background: var(--ink); color: white; border: none; border-radius: 6px; cursor: pointer; }

.user-row { display: grid; grid-template-columns: 1.5fr 1fr 1fr 1fr; align-items: center; padding: 12px 0; border-bottom: 1px solid var(--surface); font-size: 13px; }
.user-row.header { font-weight: 600; color: var(--ink-muted); }
.u-info { display: flex; flex-direction: column; }
.u-id { font-size: 11px; color: var(--ink-muted); }
.u-score { font-weight: 700; color: var(--amber); }
.u-score.critical { color: var(--red); }
.u-status { color: var(--red); font-size: 12px; }
.btn-action { color: var(--ink); background: none; border: 1px solid var(--border); padding: 4px 8px; border-radius: 4px; cursor: pointer; }
</style>