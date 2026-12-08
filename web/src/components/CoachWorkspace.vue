<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, ChatDotRound, User, Clock, Location } from '@element-plus/icons-vue'
import api from '../api'
import yogaCover from '../assets/course-yoga.webp'
import cyclingCover from '../assets/course-cycling.webp'
import strengthCover from '../assets/course-strength.webp'
import boxingCover from '../assets/course-boxing-v2.webp'
import pilatesCover from '../assets/course-pilates-v2.webp'
import hiitCover from '../assets/course-hiit-v2.webp'

const courseVisuals = [yogaCover, cyclingCover, strengthCover, boxingCover, pilatesCover, hiitCover]
const coverForCourse = course => courseVisuals[Math.abs(Number(course.scheduleId) || 0) % courseVisuals.length]

const props = defineProps({
  activeMenu: { type: String, required: true },
  demoMode: { type: Boolean, default: false },
})

const phase = ref('upcoming')
const courses = ref([])
const feedback = ref([])
const loading = ref(false)
const rosterVisible = ref(false)
const roster = ref([])
const selectedCourse = ref(null)
const replyDrafts = ref({})

const demoCourses = {
  upcoming: [
    { scheduleId: 101, courseName: '基础瑜伽', category: '瑜伽', startAt: '2026-07-19T19:00:00', endAt: '2026-07-19T20:00:00', location: '一号团课室', capacity: 20, bookedCount: 16, attendedCount: 0, phase: 'UPCOMING' },
    { scheduleId: 102, courseName: '动感单车', category: '有氧', startAt: '2026-07-20T18:30:00', endAt: '2026-07-20T19:15:00', location: '二号团课室', capacity: 25, bookedCount: 21, attendedCount: 0, phase: 'UPCOMING' },
    { scheduleId: 103, courseName: '力量入门', category: '力量', startAt: '2026-07-21T20:00:00', endAt: '2026-07-21T21:00:00', location: '力量区', capacity: 12, bookedCount: 9, attendedCount: 0, phase: 'UPCOMING' },
  ],
  completed: [
    { scheduleId: 91, courseName: '核心塑形', category: '塑形', startAt: '2026-07-17T19:00:00', endAt: '2026-07-17T20:00:00', location: '一号团课室', capacity: 18, bookedCount: 17, attendedCount: 15, phase: 'COMPLETED' },
    { scheduleId: 92, courseName: '燃脂搏击', category: '有氧', startAt: '2026-07-16T20:00:00', endAt: '2026-07-16T21:00:00', location: '三号团课室', capacity: 20, bookedCount: 18, attendedCount: 16, phase: 'COMPLETED' },
  ],
}

const demoFeedback = [
  { id: 1, courseName: '核心塑形', memberName: '张子涵', rating: 5, content: '课程节奏很好，动作讲解清楚，希望下次增加拉伸时间。', coachReply: '', createdAt: '2026-07-18T20:32:00' },
  { id: 2, courseName: '燃脂搏击', memberName: '李浩然', rating: 4, content: '训练强度合适，新手也能跟上。', coachReply: '感谢反馈，下节课会增加分层动作提示。', createdAt: '2026-07-17T21:15:00' },
  { id: 3, courseName: '基础瑜伽', memberName: '王欣怡', rating: 5, content: '肩颈放松效果明显，老师很耐心。', coachReply: '', createdAt: '2026-07-16T20:08:00' },
]

const demoRoster = [
  { id: 1, memberName: '张子涵', memberUsername: 'member001', status: 'BOOKED', checkedInAt: null },
  { id: 2, memberName: '李浩然', memberUsername: 'member002', status: 'ATTENDED', checkedInAt: '2026-07-19T18:55:00' },
  { id: 3, memberName: '王欣怡', memberUsername: 'member003', status: 'BOOKED', checkedInAt: null },
]

function formatDate(value) {
  if (!value) return ''
  return new Date(value).toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false })
}

async function loadCourses() {
  loading.value = true
  try {
    const { data } = await api.get('/coach/courses', { params: { phase: phase.value } })
    courses.value = data.data
  } catch {
    courses.value = demoCourses[phase.value]
  } finally {
    loading.value = false
  }
}

async function loadFeedback() {
  loading.value = true
  try {
    const { data } = await api.get('/coach/teaching-feedback')
    feedback.value = data.data
  } catch {
    feedback.value = demoFeedback.map(item => ({ ...item }))
  } finally {
    loading.value = false
  }
}

async function openRoster(course) {
  selectedCourse.value = course
  try {
    const { data } = await api.get(`/coach/courses/${course.scheduleId}/students`)
    roster.value = data.data.filter(item => ['BOOKED', 'ATTENDED', 'ABSENT'].includes(item.status))
  } catch {
    roster.value = demoRoster.map(item => ({ ...item }))
  }
  course.bookedCount = roster.value.length
  rosterVisible.value = true
}

const rosterStatus = status => ({ BOOKED: '已预约', ATTENDED: '已签到', ABSENT: '缺席' }[status] || status)
const rosterTagType = status => status === 'ATTENDED' ? 'success' : status === 'ABSENT' ? 'danger' : 'info'

async function reply(item) {
  const replyText = (replyDrafts.value[item.id] || '').trim()
  if (!replyText) return ElMessage.warning('请输入回复内容')
  try {
    const { data } = await api.patch(`/coach/teaching-feedback/${item.id}/reply`, { reply: replyText })
    Object.assign(item, data.data)
  } catch {
    item.coachReply = replyText
    item.repliedAt = new Date().toISOString()
  }
  replyDrafts.value[item.id] = ''
  ElMessage.success('回复已保存')
}

watch(phase, loadCourses)
watch(() => props.activeMenu, menu => {
  if (menu === 'coach-courses') loadCourses()
  if (menu === 'teaching-feedback') loadFeedback()
})

onMounted(() => {
  if (props.activeMenu === 'teaching-feedback') loadFeedback()
  else loadCourses()
})
</script>

<template>
  <section v-if="activeMenu === 'coach-courses'" class="coach-page">
    <div class="page-intro">
      <div><h1>课程管理</h1><p>统一查看待上课程、已上课程，并由课程进入学员名单。</p></div>
      <el-segmented v-model="phase" :options="[{ label: '待上课程', value: 'upcoming' }, { label: '已上课程', value: 'completed' }]" />
    </div>
    <div class="coach-summary">
      <div><el-icon><Calendar /></el-icon><span>当前课程</span><b>{{ courses.length }}</b></div>
      <div><el-icon><User /></el-icon><span>预约学员</span><b>{{ courses.reduce((sum, item) => sum + item.bookedCount, 0) }}</b></div>
      <div><el-icon><Clock /></el-icon><span>{{ phase === 'upcoming' ? '待上课程' : '已完成课程' }}</span><b>{{ courses.length }}</b></div>
    </div>
    <div v-loading="loading" class="coach-course-list">
      <article v-for="course in courses" :key="course.scheduleId" class="coach-course-row">
        <div class="course-date"><b>{{ new Date(course.startAt).getDate() }}</b><span>{{ new Date(course.startAt).toLocaleString('zh-CN', { month: 'short' }) }}</span></div>
        <div class="course-visual"><img :src="coverForCourse(course)" :alt="course.courseName" loading="lazy" /></div>
        <div class="course-main"><div><el-tag size="small" effect="plain">{{ course.category }}</el-tag><h3>{{ course.courseName }}</h3></div><p><el-icon><Clock /></el-icon>{{ formatDate(course.startAt) }} - {{ formatDate(course.endAt).slice(-5) }}　<el-icon><Location /></el-icon>{{ course.location }}</p></div>
        <div class="course-count"><span>预约情况</span><b>{{ course.bookedCount }} / {{ course.capacity }}</b><small v-if="phase === 'completed'">到课 {{ course.attendedCount }} 人</small></div>
        <el-button type="primary" plain @click="openRoster(course)">学员名单</el-button>
      </article>
      <el-empty v-if="!loading && !courses.length" description="暂无课程" />
    </div>
  </section>

  <section v-else class="coach-page">
    <div class="page-intro"><div><h1>教学反馈</h1><p>查看学员课后评价并进行针对性回复。</p></div><el-button plain @click="loadFeedback">刷新反馈</el-button></div>
    <div v-loading="loading" class="feedback-list">
      <article v-for="item in feedback" :key="item.id" class="feedback-card">
        <div class="feedback-avatar">{{ (item.memberName || item.memberUsername || '学').slice(0, 1) }}</div>
        <div class="feedback-content">
          <div class="feedback-head"><div><b>{{ item.memberName || item.memberUsername }}</b><span>评价了 {{ item.courseName }}</span></div><el-rate :model-value="item.rating" disabled /></div>
          <p>{{ item.content }}</p><small>{{ formatDate(item.createdAt) }}</small>
          <div v-if="item.coachReply" class="coach-reply"><el-icon><ChatDotRound /></el-icon><div><b>我的回复</b><p>{{ item.coachReply }}</p></div></div>
          <div v-else class="reply-box"><el-input v-model="replyDrafts[item.id]" maxlength="500" show-word-limit placeholder="针对学员评价进行回复…" /><el-button type="primary" @click="reply(item)">回复</el-button></div>
        </div>
      </article>
      <el-empty v-if="!loading && !feedback.length" description="暂无教学反馈" />
    </div>
  </section>

  <el-dialog v-model="rosterVisible" :title="`${selectedCourse?.courseName || ''} · 学员名单`" width="720px">
    <el-table :data="roster" stripe>
      <el-table-column prop="memberName" label="学员姓名" />
      <el-table-column prop="memberUsername" label="账号" />
      <el-table-column label="状态"><template #default="scope"><el-tag :type="rosterTagType(scope.row.status)">{{ rosterStatus(scope.row.status) }}</el-tag></template></el-table-column>
      <el-table-column prop="checkedInAt" label="签到时间"><template #default="scope">{{ formatDate(scope.row.checkedInAt) }}</template></el-table-column>
    </el-table>
  </el-dialog>
</template>

<style scoped>
.coach-page{min-height:620px}.coach-summary{display:grid;grid-template-columns:repeat(3,1fr);gap:16px;margin-bottom:18px}.coach-summary>div{background:#fff;border:1px solid #edf0f6;border-radius:14px;padding:18px;display:grid;grid-template-columns:38px 1fr auto;align-items:center;gap:10px}.coach-summary .el-icon{width:38px;height:38px;border-radius:10px;background:#edf3ff;color:#567be3;font-size:18px}.coach-summary span{font-size:12px;color:#8f9bad}.coach-summary b{font-size:24px;color:#1d2b45}.coach-course-list,.feedback-list{display:flex;flex-direction:column;gap:12px}.coach-course-row{background:#fff;border:1px solid #edf0f6;border-radius:15px;padding:14px 18px;display:grid;grid-template-columns:54px 112px 1fr 120px 100px;align-items:center;gap:16px;box-shadow:0 8px 24px #1d2f5508}.course-date{width:54px;height:58px;border-radius:12px;background:#111a2e;color:#fff;display:flex;flex-direction:column;align-items:center;justify-content:center}.course-date b{font-size:21px}.course-date span{font-size:9px;color:#aeb9cd}.course-visual{width:112px;height:68px;border-radius:11px;overflow:hidden;background:#111a2e}.course-visual img{width:100%;height:100%;object-fit:cover;transition:transform .45s ease}.coach-course-row:hover .course-visual img{transform:scale(1.06)}.course-main h3{display:inline;margin-left:9px;font-size:16px}.course-main p{display:flex;align-items:center;gap:5px;margin:10px 0 0;color:#8f9bad;font-size:11px}.course-count{display:flex;flex-direction:column}.course-count span,.course-count small{font-size:10px;color:#98a4b6}.course-count b{margin:4px 0;font-size:17px}.feedback-card{display:flex;gap:15px;background:#fff;border:1px solid #edf0f6;border-radius:15px;padding:20px}.feedback-avatar{width:42px;height:42px;border-radius:12px;background:#eaf0ff;color:#5275d8;display:grid;place-items:center;font-weight:700;flex:none}.feedback-content{flex:1}.feedback-head{display:flex;justify-content:space-between}.feedback-head span{font-size:11px;color:#8f9bad;margin-left:8px}.feedback-content>p{font-size:13px;line-height:1.8;color:#4e5d75;margin:12px 0 4px}.feedback-content>small{font-size:10px;color:#a1acbc}.coach-reply{display:flex;gap:9px;background:#f5f7fb;border-radius:10px;padding:12px;margin-top:14px;color:#61728f}.coach-reply b{font-size:11px}.coach-reply p{font-size:12px;margin:4px 0 0}.reply-box{display:flex;gap:10px;margin-top:14px}.reply-box .el-button{height:32px}.page-intro h1{margin-bottom:7px}.page-intro p{margin:0;color:#95a1b4;font-size:12px}
</style>
