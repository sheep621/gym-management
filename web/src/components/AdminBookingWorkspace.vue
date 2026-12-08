<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Close, Refresh, Search, View } from '@element-plus/icons-vue'
import api from '../api'

const loading = ref(false)
const operatingId = ref(null)
const bookings = ref([])
const keyword = ref('')
const statusFilter = ref('ALL')
const page = ref(1)
const pageSize = 12
const detailVisible = ref(false)
const selected = ref(null)

const statusMeta = {
  BOOKED: { label: '待签到', type: 'warning' },
  ATTENDED: { label: '已签到', type: 'success' },
  ABSENT: { label: '未到场', type: 'danger' },
  CANCELLED: { label: '已取消', type: 'info' },
}

const summary = computed(() => [
  { label: '全部预约', value: bookings.value.length, tone: 'violet' },
  { label: '待签到', value: bookings.value.filter(item => item.status === 'BOOKED').length, tone: 'amber' },
  { label: '已签到', value: bookings.value.filter(item => item.status === 'ATTENDED').length, tone: 'green' },
  { label: '未到场 / 取消', value: bookings.value.filter(item => ['ABSENT', 'CANCELLED'].includes(item.status)).length, tone: 'slate' },
])

const filtered = computed(() => {
  const term = keyword.value.trim().toLowerCase()
  return bookings.value.filter(item => {
    const matchesStatus = statusFilter.value === 'ALL' || item.status === statusFilter.value
    const haystack = `${item.memberName || ''} ${item.memberUsername || ''} ${item.memberPhone || ''} ${item.courseName || ''} ${item.coachName || ''} ${item.location || ''}`.toLowerCase()
    return matchesStatus && (!term || haystack.includes(term))
  })
})

const pageRows = computed(() => filtered.value.slice((page.value - 1) * pageSize, page.value * pageSize))

watch([keyword, statusFilter], () => { page.value = 1 })

function formatDate(value) {
  if (!value) return '—'
  return new Date(value).toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false })
}

function formatFullDate(value) {
  if (!value) return '—'
  return new Date(value).toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false })
}

async function loadBookings(showMessage = false) {
  loading.value = true
  try {
    bookings.value = (await api.get('/admin/bookings')).data.data || []
    if (showMessage) ElMessage.success('预约与签到数据已刷新')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '预约数据加载失败')
  } finally { loading.value = false }
}

async function updateAttendance(row, attended) {
  const action = attended ? '确认签到' : '标记未到场'
  try {
    await ElMessageBox.confirm(`确定为“${row.memberName || row.memberUsername}”${action}吗？`, action, { type: attended ? 'success' : 'warning' })
    operatingId.value = row.id
    const response = await api.patch(`/coach/bookings/${row.id}/attendance`, { attended })
    const index = bookings.value.findIndex(item => item.id === row.id)
    if (index >= 0) bookings.value[index] = response.data.data
    if (selected.value?.id === row.id) selected.value = response.data.data
    ElMessage.success(attended ? '签到成功' : '已标记为未到场')
  } catch (error) {
    if (error !== 'cancel') ElMessage.error(error.response?.data?.message || `${action}失败`)
  } finally { operatingId.value = null }
}

function openDetail(row) {
  selected.value = row
  detailVisible.value = true
}

onMounted(loadBookings)
</script>

<template>
  <section class="booking-workspace page-view">
    <div class="page-intro">
      <div><h1>预约与签到</h1><p>统一查看全部预约，处理会员到场状态并追踪课程履约情况。</p></div>
      <el-button plain :loading="loading" @click="loadBookings(true)"><el-icon><Refresh /></el-icon> 刷新数据</el-button>
    </div>

    <div class="booking-summary">
      <article v-for="item in summary" :key="item.label" :class="['summary-card', item.tone]">
        <span>{{ item.label }}</span><strong>{{ item.value }}</strong><small>条记录</small>
      </article>
    </div>

    <section class="panel booking-panel">
      <div class="booking-toolbar">
        <el-input v-model="keyword" clearable placeholder="搜索会员、手机号、课程、教练或场地" class="booking-search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="statusFilter" class="status-select">
          <el-option label="全部状态" value="ALL" />
          <el-option label="待签到" value="BOOKED" />
          <el-option label="已签到" value="ATTENDED" />
          <el-option label="未到场" value="ABSENT" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        <span class="result-count">共 {{ filtered.length }} 条</span>
      </div>

      <el-table v-loading="loading" :data="pageRows" stripe row-key="id" empty-text="暂无符合条件的预约记录">
        <el-table-column label="会员" min-width="160">
          <template #default="{ row }"><div class="member-cell"><b>{{ row.memberName || '未填写姓名' }}</b><span>{{ row.memberUsername }} · {{ row.memberPhone || '无手机号' }}</span></div></template>
        </el-table-column>
        <el-table-column label="课程与教练" min-width="180">
          <template #default="{ row }"><div class="course-cell"><b>{{ row.courseName }}</b><span>{{ row.coachName || row.coachUsername }}</span></div></template>
        </el-table-column>
        <el-table-column label="上课时间" min-width="145"><template #default="{ row }">{{ formatDate(row.startAt) }}</template></el-table-column>
        <el-table-column prop="location" label="场地" min-width="125" show-overflow-tooltip />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag :type="statusMeta[row.status]?.type || 'info'" effect="light">{{ statusMeta[row.status]?.label || row.status }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="225" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)"><el-icon><View /></el-icon> 详情</el-button>
            <el-button v-if="row.status !== 'CANCELLED' && row.status !== 'ATTENDED'" link type="success" :loading="operatingId === row.id" @click="updateAttendance(row, true)"><el-icon><Check /></el-icon> 签到</el-button>
            <el-button v-if="row.status !== 'CANCELLED' && row.status !== 'ABSENT'" link type="danger" :loading="operatingId === row.id" @click="updateAttendance(row, false)"><el-icon><Close /></el-icon> 未到场</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="filtered.length > pageSize" class="pagination-row">
        <el-pagination v-model:current-page="page" :page-size="pageSize" :total="filtered.length" layout="prev, pager, next" background />
      </div>
    </section>

    <el-dialog v-model="detailVisible" title="预约详情" width="580px">
      <div v-if="selected" class="booking-detail">
        <div class="detail-hero"><span>预约编号 #{{ selected.id }}</span><h3>{{ selected.courseName }}</h3><el-tag :type="statusMeta[selected.status]?.type || 'info'">{{ statusMeta[selected.status]?.label || selected.status }}</el-tag></div>
        <dl>
          <div><dt>会员姓名</dt><dd>{{ selected.memberName || '未填写' }}</dd></div>
          <div><dt>会员账号</dt><dd>{{ selected.memberUsername }}</dd></div>
          <div><dt>手机号码</dt><dd>{{ selected.memberPhone || '未填写' }}</dd></div>
          <div><dt>授课教练</dt><dd>{{ selected.coachName || selected.coachUsername }}</dd></div>
          <div><dt>训练场地</dt><dd>{{ selected.location }}</dd></div>
          <div><dt>上课时间</dt><dd>{{ formatFullDate(selected.startAt) }}</dd></div>
          <div><dt>预约时间</dt><dd>{{ formatFullDate(selected.bookedAt) }}</dd></div>
          <div><dt>签到时间</dt><dd>{{ formatFullDate(selected.checkedInAt) }}</dd></div>
        </dl>
      </div>
      <template #footer><el-button @click="detailVisible = false">关闭</el-button></template>
    </el-dialog>
  </section>
</template>

<style scoped>
.booking-summary{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:16px;margin-bottom:20px}.summary-card{position:relative;overflow:hidden;padding:20px 22px;border:1px solid rgba(126,108,156,.14);border-radius:18px;background:#fff;box-shadow:0 10px 28px rgba(42,35,57,.055)}.summary-card:after{content:"";position:absolute;right:-20px;bottom:-30px;width:92px;height:92px;border-radius:50%;background:currentColor;opacity:.08}.summary-card span{display:block;color:#777083;font-size:13px}.summary-card strong{display:inline-block;margin-top:8px;color:#292331;font-size:32px;line-height:1}.summary-card small{margin-left:6px;color:#aaa3b1}.summary-card.violet{color:#826fa4}.summary-card.amber{color:#cf9338}.summary-card.green{color:#4f9a78}.summary-card.slate{color:#7d7a86}.booking-panel{padding:0;overflow:hidden}.booking-toolbar{display:flex;align-items:center;gap:12px;padding:18px 20px;border-bottom:1px solid #eeeaf1}.booking-search{width:min(420px,55%)}.status-select{width:140px}.result-count{margin-left:auto;color:#948d9c;font-size:13px}.member-cell,.course-cell{display:flex;flex-direction:column;gap:4px}.member-cell b,.course-cell b{color:#332c3c;font-size:14px}.member-cell span,.course-cell span{color:#928b99;font-size:12px}.pagination-row{display:flex;justify-content:flex-end;padding:18px 20px;border-top:1px solid #f0edf2}.detail-hero{display:flex;align-items:center;gap:12px;padding:18px;border-radius:16px;background:linear-gradient(135deg,#f5f1f8,#fbfafc)}.detail-hero span{color:#877c91;font-size:12px}.detail-hero h3{flex:1;margin:0;color:#30283a}.booking-detail dl{display:grid;grid-template-columns:1fr 1fr;gap:0;margin:18px 0 0}.booking-detail dl div{padding:13px 8px;border-bottom:1px solid #eeeaf1}.booking-detail dt{margin-bottom:5px;color:#9a929f;font-size:12px}.booking-detail dd{margin:0;color:#3b3442;font-weight:600}@media(max-width:1000px){.booking-summary{grid-template-columns:repeat(2,1fr)}}
</style>
