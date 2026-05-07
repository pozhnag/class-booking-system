<template>
  <div>
    <PageHeader title="教室管理" label="管理后台">
      <button class="btn-primary" @click="openAdd">+ 新增教室</button>
    </PageHeader>

    <div class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>教室编号</th>
            <th>楼栋</th>
            <th>楼层</th>
            <th>容量</th>
            <th>设备</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="room in rooms" :key="room.id">
            <td class="num td-name">{{ room.name }}</td>
            <td>{{ room.building }}</td>
            <td class="num">{{ room.floor }} 楼</td>
            <td class="num">{{ room.capacity }} 人</td>
            <td class="td-equipment">{{ room.equipment }}</td>
            <td>
              <span class="status-badge" :class="room.available ? 'status-green' : 'status-gray'">
                {{ room.available ? '可用' : '禁用' }}
              </span>
            </td>
            <td>
              <div class="action-btns">
                <button class="btn-text" @click="openEdit(room)">编辑</button>
                <button class="btn-text btn-text-red" @click="deleteRoom(room)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div class="modal-overlay" v-if="modalVisible" @click.self="modalVisible = false">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑教室' : '新增教室' }}</h3>
          <button class="modal-close" @click="modalVisible = false">
            <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
              <path d="M3 3l10 10M13 3L3 13" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-grid">
            <div class="form-field">
              <label>教室编号 *</label>
              <input v-model="form.name" placeholder="如：A101" class="field-input" />
            </div>
            <div class="form-field">
              <label>楼栋 *</label>
              <select v-model="form.building" class="field-input">
                <option value="">请选择</option>
                <option value="教学楼A">教学楼A</option>
                <option value="教学楼B">教学楼B</option>
                <option value="教学楼C">教学楼C</option>
              </select>
            </div>
            <div class="form-field">
              <label>楼层 *</label>
              <input v-model.number="form.floor" type="number" min="1" max="20" placeholder="1" class="field-input" />
            </div>
            <div class="form-field">
              <label>容量（人）*</label>
              <input v-model.number="form.capacity" type="number" min="1" max="500" placeholder="60" class="field-input" />
            </div>
            <div class="form-field form-field-full">
              <label>设备</label>
              <input v-model="form.equipment" placeholder="如：投影仪、空调、麦克风" class="field-input" />
            </div>
            <div class="form-field form-field-full">
              <label>状态</label>
              <div class="toggle-row">
                <label class="toggle">
                  <input type="checkbox" v-model="form.available" />
                  <span class="toggle-track"></span>
                </label>
                <span class="toggle-label">{{ form.available ? '正常可用' : '已禁用' }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-ghost" @click="modalVisible = false">取消</button>
          <button class="btn-primary" @click="submitForm" :disabled="submitting">
            {{ submitting ? '保存中…' : '保存' }}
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

const rooms = ref([])
const loading = ref(false)
const modalVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const form = reactive({ id: null, name: '', building: '', floor: 1, capacity: 60, equipment: '', available: true })

async function fetchRooms() {
  loading.value = true
  try {
    const res = await api.getRoomList()
    rooms.value = res.data || []
  } catch {
    rooms.value = [
      { id:1, name:'A101', building:'教学楼A', floor:1, capacity:60, equipment:'投影仪、空调', available:true },
      { id:2, name:'A203', building:'教学楼A', floor:2, capacity:40, equipment:'黑板、空调', available:true },
      { id:3, name:'B305', building:'教学楼B', floor:3, capacity:80, equipment:'多媒体、空调', available:false },
      { id:4, name:'C401', building:'教学楼C', floor:4, capacity:120, equipment:'多媒体、空调、麦克风', available:true },
    ]
  } finally { loading.value = false }
}

function openAdd() {
  isEdit.value = false
  Object.assign(form, { id:null, name:'', building:'', floor:1, capacity:60, equipment:'', available:true })
  modalVisible.value = true
}
function openEdit(room) {
  isEdit.value = true
  Object.assign(form, { ...room })
  modalVisible.value = true
}
async function submitForm() {
  if (!form.name || !form.building) { ElMessage.warning('请填写必填项'); return }
  submitting.value = true
  try {
    if (isEdit.value) { await api.updateRoom(form.id, form) }
    else { await api.addRoom(form) }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    modalVisible.value = false; fetchRooms()
  } catch {
    if (isEdit.value) {
      const idx = rooms.value.findIndex(r => r.id === form.id)
      if (idx !== -1) rooms.value[idx] = { ...form }
    } else {
      rooms.value.push({ ...form, id: Date.now() })
    }
    ElMessage.success(isEdit.value ? '修改成功（模拟）' : '新增成功（模拟）')
    modalVisible.value = false
  } finally { submitting.value = false }
}
async function deleteRoom(room) {
  if (!confirm(`确定删除教室 ${room.name} 吗？此操作不可撤销。`)) return
  try {
    await api.deleteRoom(room.id)
    ElMessage.success('已删除')
    fetchRooms()
  } catch {
    rooms.value = rooms.value.filter(r => r.id !== room.id)
    ElMessage.success('已删除（模拟）')
  }
}

onMounted(fetchRooms)
</script>

<style scoped>
.table-wrap { background: var(--white); border: 1px solid var(--border); border-radius: var(--radius-md); overflow: hidden; }
.data-table { width: 100%; border-collapse: collapse; }
.data-table th { padding: 12px 16px; text-align: left; font-size: 12px; font-weight: 500; color: var(--ink-muted); background: var(--surface); border-bottom: 1px solid var(--border); }
.data-table td { padding: 14px 16px; font-size: 13px; color: var(--ink); border-bottom: 1px solid var(--border); }
.data-table tr:last-child td { border-bottom: none; }
.data-table tr:hover td { background: var(--surface); }
.td-name { font-weight: 600; }
.td-equipment { color: var(--ink-muted); max-width: 200px; }

.status-badge { font-size: 12px; font-weight: 500; padding: 3px 10px; border-radius: 4px; }
.status-green { background: var(--green-bg); color: var(--green); }
.status-gray  { background: var(--surface); color: var(--ink-muted); border: 1px solid var(--border); }

.action-btns { display: flex; gap: 12px; }
.btn-text { background: none; border: none; font-size: 13px; cursor: pointer; padding: 0; color: var(--ink-mid); transition: color 0.15s; }
.btn-text:hover { color: var(--ink); }
.btn-text-red:hover { color: var(--red); }

.modal-overlay { position: fixed; inset: 0; background: rgba(15,37,84,0.45); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { background: var(--white); border-radius: var(--radius-lg); width: 520px; max-width: 90vw; border: 1px solid var(--border); }
.modal-header { display: flex; align-items: center; justify-content: space-between; padding: 20px 24px 16px; border-bottom: 1px solid var(--border); }
.modal-header h3 { font-size: 16px; font-weight: 600; color: var(--ink); }
.modal-close { background: none; border: none; cursor: pointer; color: var(--ink-muted); display: flex; }
.modal-close:hover { color: var(--ink); }
.modal-body { padding: 20px 24px; }
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-field-full { grid-column: 1 / -1; }
.form-field label { font-size: 12px; font-weight: 500; color: var(--ink-muted); }
.field-input { height: 38px; padding: 0 12px; border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; color: var(--ink); background: var(--white); outline: none; width: 100%; }
.field-input:focus { border-color: var(--ink); }
select.field-input { cursor: pointer; }

.toggle-row { display: flex; align-items: center; gap: 10px; }
.toggle { position: relative; display: inline-block; width: 36px; height: 20px; }
.toggle input { opacity: 0; width: 0; height: 0; }
.toggle-track { position: absolute; inset: 0; background: var(--border); border-radius: 10px; cursor: pointer; transition: background 0.2s; }
.toggle input:checked + .toggle-track { background: var(--green); }
.toggle-track::after { content: ''; position: absolute; width: 14px; height: 14px; border-radius: 50%; background: white; top: 3px; left: 3px; transition: transform 0.2s; }
.toggle input:checked + .toggle-track::after { transform: translateX(16px); }
.toggle-label { font-size: 13px; color: var(--ink-mid); }

.modal-footer { display: flex; justify-content: flex-end; gap: 10px; padding: 16px 24px; border-top: 1px solid var(--border); }
.btn-primary { height: 38px; padding: 0 20px; background: var(--ink); color: white; border: none; border-radius: var(--radius-sm); font-size: 14px; font-weight: 500; cursor: pointer; transition: opacity 0.15s; }
.btn-primary:hover { opacity: 0.85; }
.btn-primary:disabled { opacity: 0.5; cursor: not-allowed; }
.btn-ghost { height: 38px; padding: 0 20px; background: transparent; color: var(--ink-mid); border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; cursor: pointer; }
.btn-ghost:hover { border-color: var(--ink-faint); }
</style>