<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { init, use } from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { ElMessage } from 'element-plus'
import { DataAnalysis, UserFilled, Avatar, Calendar, Ticket, Setting, SwitchButton, Refresh, Plus, List, Bell, Reading, ChatDotRound } from '@element-plus/icons-vue'
import api from './api'
import CoachWorkspace from './components/CoachWorkspace.vue'
import MemberWorkspace from './components/MemberWorkspace.vue'
import AdminMemberWorkspace from './components/AdminMemberWorkspace.vue'
import AdminBookingWorkspace from './components/AdminBookingWorkspace.vue'
import gymHero from './assets/gym-hero.webp'
import gymLogo from './assets/gym-flow-logo-v4.png'
import courseYoga from './assets/course-yoga.webp'
import courseCycling from './assets/course-cycling.webp'
import courseStrength from './assets/course-strength.webp'
import courseBoxing from './assets/course-boxing-v2.webp'
import coursePilates from './assets/course-pilates-v2.webp'
import courseHiit from './assets/course-hiit-v2.webp'
import facilityStrength from './assets/facility-strength-v2.webp'
import facilityCardio from './assets/facility-cardio-v2.webp'
import facilityYoga from './assets/facility-yoga-v2.webp'

use([BarChart, LineChart, GridComponent, TooltipComponent, CanvasRenderer])

const loggedIn = ref(Boolean(localStorage.getItem('gym_token')))
const currentRole = ref(localStorage.getItem('gym_role') || 'ADMIN')
const loginForm = ref({ username: 'admin', password: 'password' })
const authMode = ref('login')
const registerForm = ref({ username: '', password: '', confirmPassword: '', realName: '', phone: '', address: '' })
const loading = ref(false)
const demoMode = ref(false)
const dashboard = ref(null)
const homeForRole = role => role === 'ADMIN' ? 'dashboard' : role === 'COACH' ? 'coach-courses' : 'member-home'
const activeMenu = ref(homeForRole(currentRole.value))
const menuLabels = {
  dashboard: '数据总览',
  members: '会员管理',
  courses: '课程与排课',
  bookings: '预约与签到',
  'teaching-feedback': '教学反馈',
  settings: '系统设置',
  'coach-courses': '课程管理',
  'member-home': '会员首页',
  'member-courses': '课程预约',
  'member-bookings': '我的预约',
}
const activeMenuLabel = computed(() => menuLabels[activeMenu.value] || activeMenu.value)
const chartRef = ref(null)
const bookingChartRef = ref(null)
const schedules = ref([])
const schedulesLoading = ref(false)
const scheduleDetailVisible = ref(false)
const selectedSchedule = ref(null)
const createCourseVisible = ref(false)
const creatingCourse = ref(false)
const coaches = ref([])
const courseForm = ref({ name: '', category: '', description: '', durationMinutes: 60, capacity: 20, coachUsername: '', startAt: '', endAt: '', location: '' })
const courseCategories = ['瑜伽', '力量训练', '有氧训练', '搏击训练', '普拉提', '综合体能', '康复拉伸']
const currentDate = new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
const courseCovers = [courseYoga, courseCycling, courseStrength, courseBoxing, coursePilates, courseHiit]
const facilityGallery = [
  { name: '力量训练区', eyebrow: 'STRENGTH ZONE', image: facilityStrength, detail: '自由力量与智能器械' },
  { name: '有氧训练区', eyebrow: 'CARDIO FLOOR', image: facilityCardio, detail: '城市景观与专业设备' },
  { name: '瑜伽伸展室', eyebrow: 'MIND & BODY', image: facilityYoga, detail: '安静舒适的身心空间' },
]

const cards = computed(() => {
  const d = dashboard.value || {}
  return [
    { label: '会员总数', value: d.totalMembers ?? 0, icon: UserFilled, tone: 'blue' },
    { label: '教练总数', value: d.totalCoaches ?? 0, icon: Avatar, tone: 'violet' },
    { label: '有效会员卡', value: d.activeMemberCards ?? 0, icon: Ticket, tone: 'orange' },
    { label: '今日预约', value: d.todayBookings ?? 0, icon: Calendar, tone: 'green' },
  ]
})

const courses = [
  { name: '基础瑜伽', category: '瑜伽', coach: '李教练', time: '今天 19:00', place: '一号团课室', booked: '16 / 20', status: '已发布' },
  { name: '动感单车', category: '有氧', coach: '王教练', time: '明天 18:30', place: '二号团课室', booked: '21 / 25', status: '已发布' },
  { name: '力量入门', category: '力量', coach: '陈教练', time: '明天 20:00', place: '力量区', booked: '9 / 12', status: '已发布' },
  { name: '燃脂搏击', category: '搏击', coach: '赵教练', time: '周三 19:30', place: '三号团课室', booked: '18 / 20', status: '已发布' },
  { name: '普拉提塑形', category: '普拉提', coach: '孙教练', time: '周四 10:00', place: '普拉提室', booked: '10 / 12', status: '已发布' },
  { name: 'HIIT 挑战', category: '综合体能', coach: '周教练', time: '周五 20:00', place: '功能训练区', booked: '14 / 16', status: '已发布' },
]
const categoryForCourse = (name = '') => {
  if (/瑜伽|拉伸/.test(name)) return '身心训练'
  if (/单车|有氧|燃脂|HIIT/.test(name)) return '有氧燃脂'
  if (/力量|核心/.test(name)) return '力量塑形'
  if (/搏击/.test(name)) return '搏击训练'
  if (/普拉提/.test(name)) return '普拉提'
  return '团体课程'
}
const formatDateTime = value => value
  ? new Intl.DateTimeFormat('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false }).format(new Date(value))
  : ''
const formatFullDateTime = value => value
  ? new Intl.DateTimeFormat('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'short', hour: '2-digit', minute: '2-digit', hour12: false }).format(new Date(value))
  : ''
const scheduleCards = computed(() => {
  if (!schedules.value.length) {
    return courses.map((course, index) => ({
      ...course,
      id: `demo-${index + 1}`,
      capacity: Number(course.booked.split('/')[1]?.trim()) || 20,
      startAt: null,
      endAt: null,
      source: 'demo',
    }))
  }
  return schedules.value.map(schedule => ({
    ...schedule,
    name: schedule.courseName,
    category: categoryForCourse(schedule.courseName),
    coach: schedule.coachName || schedule.coachUsername,
    time: formatDateTime(schedule.startAt),
    place: schedule.location,
    status: schedule.status === 'PUBLISHED' ? '已发布' : schedule.status,
    source: 'api',
  }))
})
function selectMenu(menu) {
  activeMenu.value = menu
  if (menu === 'courses' && currentRole.value === 'ADMIN') loadSchedules()
}
function action(message) {
  ElMessage.closeAll()
  ElMessage.success({ message, duration: 1600 })
}

async function loadSchedules() {
  schedulesLoading.value = true
  try {
    const { data } = await api.get('/courses/schedules')
    schedules.value = Array.isArray(data.data) ? data.data : []
    if (!schedules.value.length) ElMessage.info('当前没有待上的排课记录')
  } catch {
    schedules.value = []
    demoMode.value = true
    ElMessage.warning('排课接口暂不可用，当前显示演示数据')
  } finally {
    schedulesLoading.value = false
  }
}

function openScheduleDetail(course) {
  selectedSchedule.value = course
  scheduleDetailVisible.value = true
}

async function openCreateCourse() {
  try {
    coaches.value = (await api.get('/admin/coaches')).data.data
    createCourseVisible.value = true
  } catch (error) { ElMessage.error(error.response?.data?.message || '教练数据加载失败') }
}

async function createCourse() {
  const payload = {
    name: courseForm.value.name.trim(),
    category: courseForm.value.category,
    description: courseForm.value.description.trim(),
    durationMinutes: Number(courseForm.value.durationMinutes),
    capacity: Number(courseForm.value.capacity),
    coachUsername: courseForm.value.coachUsername,
    startAt: courseForm.value.startAt,
    endAt: courseForm.value.endAt,
    location: courseForm.value.location.trim(),
  }
  if (!payload.name || !payload.category) return ElMessage.warning('请填写课程名称和分类')
  if (!Number.isInteger(payload.durationMinutes) || payload.durationMinutes < 10) return ElMessage.warning('课程时长至少为 10 分钟')
  if (!Number.isInteger(payload.capacity) || payload.capacity < 1) return ElMessage.warning('课程容量至少为 1 人')
  if (!payload.coachUsername || !payload.startAt || !payload.endAt || !payload.location) return ElMessage.warning('请完整填写教练、上课时间和场地')
  if (new Date(payload.endAt) <= new Date(payload.startAt)) return ElMessage.warning('结束时间必须晚于开始时间')
  creatingCourse.value = true
  try {
    const { data } = await api.post('/admin/courses/publish', payload)
    createCourseVisible.value = false
    courseForm.value = { name: '', category: '', description: '', durationMinutes: 60, capacity: 20, coachUsername: '', startAt: '', endAt: '', location: '' }
    await loadSchedules()
    ElMessage.success(`课程“${data.data.course.name}”已发布，三端数据已同步`)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '课程创建失败')
  } finally {
    creatingCourse.value = false
  }
}

const demoDashboard = {
  totalMembers: 86,
  totalCoaches: 12,
  activeMemberCards: 64,
  activeCourses: 18,
  upcomingSchedules: 24,
  todayBookings: 47,
  todayAttendances: 31,
  memberTrend: [1, 3, 5, 4, 8, 9, 12].map((value, i) => ({ date: `2026-07-${13 + i}`, value })),
  bookingTrend: [12, 18, 16, 27, 25, 34, 47].map((value, i) => ({ date: `2026-07-${13 + i}`, value })),
}

async function login() {
  loading.value = true
  demoMode.value = false
  try {
    const { data } = await api.post('/auth/login', loginForm.value)
    localStorage.setItem('gym_token', data.data.token)
    currentRole.value = data.data.role
    localStorage.setItem('gym_role', currentRole.value)
    localStorage.setItem('gym_username', loginForm.value.username)
    loggedIn.value = true
    activeMenu.value = homeForRole(currentRole.value)
    if (currentRole.value === 'ADMIN') await Promise.all([loadDashboard(), loadSchedules()])
  } catch (error) {
    if (error.response) {
      ElMessage.error(error.response?.data?.message || '账号或密码错误')
      return
    }
    // The local demo screen remains usable before MySQL/API is started.
    demoMode.value = true
    loggedIn.value = true
    localStorage.setItem('gym_token', 'demo-token')
    currentRole.value = loginForm.value.username.toLowerCase().startsWith('coach') ? 'COACH' : loginForm.value.username.toLowerCase().startsWith('member') ? 'MEMBER' : 'ADMIN'
    localStorage.setItem('gym_role', currentRole.value)
    localStorage.setItem('gym_username', loginForm.value.username)
    activeMenu.value = homeForRole(currentRole.value)
    if (currentRole.value === 'ADMIN') {
      dashboard.value = demoDashboard
      await nextTick()
      renderCharts()
    }
    ElMessage.info('后端尚未连接，当前显示演示数据')
  } finally {
    loading.value = false
  }
}

async function register() {
  if (!/^[A-Za-z0-9_]{4,20}$/.test(registerForm.value.username)) return ElMessage.warning('账号应为4至20位字母、数字或下划线')
  if (registerForm.value.password.length < 8) return ElMessage.warning('密码长度至少8位')
  if (registerForm.value.password !== registerForm.value.confirmPassword) return ElMessage.warning('两次输入的密码不一致')
  if (registerForm.value.realName.trim().length < 2) return ElMessage.warning('请填写真实姓名')
  if (!/^1[3-9]\d{9}$/.test(registerForm.value.phone)) return ElMessage.warning('请输入正确的手机号码')
  if (!registerForm.value.address.trim()) return ElMessage.warning('请填写住址')
  loading.value = true
  try {
    await api.post('/auth/register', {
      username: registerForm.value.username,
      password: registerForm.value.password,
      realName: registerForm.value.realName.trim(),
      phone: registerForm.value.phone,
      address: registerForm.value.address.trim(),
    })
    ElMessage.success('注册成功，请使用新账号登录')
    loginForm.value = { username: registerForm.value.username, password: registerForm.value.password }
    registerForm.value = { username: '', password: '', confirmPassword: '', realName: '', phone: '', address: '' }
    authMode.value = 'login'
  } catch (error) { ElMessage.error(error.response?.data?.message || '注册失败，请稍后重试') }
  finally { loading.value = false }
}

async function loadDashboard() {
  try {
    const { data } = await api.get('/admin/dashboard/overview')
    dashboard.value = data.data
  } catch {
    dashboard.value = demoDashboard
    demoMode.value = true
  }
  await nextTick()
  renderCharts()
}

function renderCharts() {
  if (!chartRef.value || !bookingChartRef.value) return
  const memberChart = init(chartRef.value)
  const bookingChart = init(bookingChartRef.value)
  const memberTrend = dashboard.value?.memberTrend || []
  const bookingTrend = dashboard.value?.bookingTrend || []
  memberChart.setOption({
    color: ['#5b8def'],
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 18, top: 20, bottom: 28 },
    xAxis: { type: 'category', data: memberTrend.map(x => x.date.slice(5)) },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf1f7' } } },
    series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.12 }, data: memberTrend.map(x => x.value) }],
  })
  bookingChart.setOption({
    color: ['#37b98b'],
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 18, top: 20, bottom: 28 },
    xAxis: { type: 'category', data: bookingTrend.map(x => x.date.slice(5)) },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf1f7' } } },
    series: [{ type: 'bar', barWidth: 22, data: bookingTrend.map(x => x.value), itemStyle: { borderRadius: [5, 5, 0, 0] } }],
  })
}

function logout() {
  localStorage.removeItem('gym_token')
  localStorage.removeItem('gym_role')
  localStorage.removeItem('gym_username')
  loggedIn.value = false
  dashboard.value = null
}

onMounted(() => {
  if (loggedIn.value && currentRole.value === 'ADMIN') Promise.all([loadDashboard(), loadSchedules()])
})
</script>

<template>
  <div v-if="!loggedIn" class="login-shell">
    <div class="login-story">
      <img class="login-photo" :src="gymHero" alt="专业健身训练场景" />
      <div class="login-brand">
        <div class="brand-mark"><img :src="gymLogo" alt="GYM FLOW 标志" /></div>
        <div><strong>GYM FLOW</strong><span>健身房会员管理系统</span></div>
      </div>
      <div class="story-copy"><span class="story-kicker">SMART FITNESS OPERATIONS</span><h1>让每一次训练，<br><em>都被更好地管理。</em></h1><p>一站式管理会员、课程和教练团队，让数据真正服务于每一次进步。</p></div>
      <div class="story-metrics"><div><b>80</b><span>活跃会员</span></div><div><b>12</b><span>训练课程</span></div><div><b>4.9</b><span>服务评分</span></div></div>
    </div>
    <div class="login-card">
      <div class="card-topline"><div class="eyebrow">{{ authMode === 'login' ? 'SECURE ACCESS' : 'MEMBER SIGN UP' }}</div><span class="status-pill"><i /> 系统正常</span></div>
      <h2>{{ authMode === 'login' ? '欢迎回来' : '注册会员账号' }}</h2>
      <p class="muted">{{ authMode === 'login' ? '登录你的专属工作台，继续今日训练计划。' : '创建会员账号后，即可预约课程并查看会员卡。' }}</p>
      <el-form v-if="authMode === 'login'" :model="loginForm" @submit.prevent="login" size="large">
        <el-form-item><el-input v-model="loginForm.username" placeholder="账号" /></el-form-item>
        <el-form-item><el-input v-model="loginForm.password" type="password" show-password placeholder="密码" /></el-form-item>
        <el-button class="primary-btn" type="primary" :loading="loading" native-type="submit">登录系统</el-button>
      </el-form>
      <el-form v-else :model="registerForm" @submit.prevent="register" size="large">
        <el-form-item><el-input v-model="registerForm.username" placeholder="会员账号（4-20位）" /></el-form-item>
        <el-form-item><el-input v-model="registerForm.realName" maxlength="20" placeholder="真实姓名" /></el-form-item>
        <el-form-item><el-input v-model="registerForm.phone" maxlength="11" placeholder="手机号码" /></el-form-item>
        <el-form-item><el-input v-model="registerForm.address" maxlength="200" placeholder="居住地址" /></el-form-item>
        <el-form-item><el-input v-model="registerForm.password" type="password" show-password placeholder="密码（至少8位）" /></el-form-item>
        <el-form-item><el-input v-model="registerForm.confirmPassword" type="password" show-password placeholder="再次输入密码" /></el-form-item>
        <el-button class="primary-btn" type="primary" :loading="loading" native-type="submit">立即注册</el-button>
      </el-form>
      <button class="auth-switch" @click="authMode = authMode === 'login' ? 'register' : 'login'">{{ authMode === 'login' ? '还没有账号？立即注册' : '已有账号？返回登录' }}</button>
      <div v-if="authMode === 'login'" class="demo-hint">管理员：admin　·　教练：coach01　·　会员：member001　（密码均为 password）</div>
    </div>
  </div>

  <div v-else class="app-shell">
    <aside class="sidebar">
      <div class="side-brand"><div class="brand-mark small"><img :src="gymLogo" alt="GYM FLOW 标志" /></div><div><strong>GYM FLOW</strong><span>运营管理平台</span></div></div>
      <template v-if="currentRole === 'ADMIN'">
        <div class="side-section">WORKSPACE</div>
        <button class="nav-item" :class="{ active: activeMenu === 'dashboard' }" @click="selectMenu('dashboard')"><el-icon><DataAnalysis /></el-icon> 数据总览</button>
        <button class="nav-item" :class="{ active: activeMenu === 'members' }" @click="selectMenu('members')"><el-icon><UserFilled /></el-icon> 会员管理</button>
        <button class="nav-item" :class="{ active: activeMenu === 'courses' }" @click="selectMenu('courses')"><el-icon><Calendar /></el-icon> 课程与排课</button>
        <button class="nav-item" :class="{ active: activeMenu === 'bookings' }" @click="selectMenu('bookings')"><el-icon><List /></el-icon> 预约与签到</button>
        <button class="nav-item" :class="{ active: activeMenu === 'teaching-feedback' }" @click="selectMenu('teaching-feedback')"><el-icon><ChatDotRound /></el-icon> 教学反馈</button>
        <div class="side-section">MANAGEMENT</div>
        <button class="nav-item" :class="{ active: activeMenu === 'settings' }" @click="selectMenu('settings')"><el-icon><Setting /></el-icon> 系统设置</button>
      </template>
      <template v-else-if="currentRole === 'COACH'">
        <div class="side-section">COACH WORKSPACE</div>
        <button class="nav-item" :class="{ active: activeMenu === 'coach-courses' }" @click="selectMenu('coach-courses')"><el-icon><Reading /></el-icon> 课程管理</button>
        <button class="nav-item" :class="{ active: activeMenu === 'teaching-feedback' }" @click="selectMenu('teaching-feedback')"><el-icon><ChatDotRound /></el-icon> 教学反馈</button>
      </template>
      <template v-else>
        <div class="side-section">MEMBER CENTER</div>
        <button class="nav-item" :class="{ active: activeMenu === 'member-home' }" @click="selectMenu('member-home')"><el-icon><DataAnalysis /></el-icon> 会员首页</button>
        <button class="nav-item" :class="{ active: activeMenu === 'member-courses' }" @click="selectMenu('member-courses')"><el-icon><Calendar /></el-icon> 课程预约</button>
        <button class="nav-item" :class="{ active: activeMenu === 'member-bookings' }" @click="selectMenu('member-bookings')"><el-icon><List /></el-icon> 我的预约</button>
      </template>
      <div class="side-spacer" />
      <button class="nav-item logout" @click="logout"><el-icon><SwitchButton /></el-icon> 退出登录</button>
    </aside>
    <main class="main-content">
      <header class="topbar"><div><div class="breadcrumb">工作台 / <b>{{ activeMenuLabel }}</b></div><h2>早上好，{{ currentRole === 'ADMIN' ? '管理员' : currentRole === 'COACH' ? '教练' : '会员' }}</h2></div><div class="top-actions"><span class="live-dot" /> 数据实时同步 <el-icon class="top-bell"><Bell /></el-icon><div class="avatar">{{ currentRole.slice(0, 1) }}</div></div></header>
      <section class="content-wrap">
        <CoachWorkspace v-if="currentRole === 'COACH'" :active-menu="activeMenu" :demo-mode="demoMode" />
        <MemberWorkspace v-else-if="currentRole === 'MEMBER'" :active-menu="activeMenu" />
        <template v-else>
        <div v-if="activeMenu === 'dashboard'" class="page-intro"><div><h1>经营概览</h1><p>掌握健身房今日运营状态与会员活跃趋势 · {{ currentDate }}</p></div><el-button plain @click="loadDashboard"><el-icon><Refresh /></el-icon> 刷新数据</el-button></div>
        <div v-if="demoMode" class="demo-banner">当前为演示模式。启动 Spring Boot、MySQL 和 Redis 后，刷新即可切换为真实数据。</div>
        <template v-if="activeMenu === 'dashboard'">
        <section class="visual-banner">
          <img :src="gymHero" alt="健身房训练环境" />
          <div class="visual-banner-shade" />
          <div class="visual-banner-copy"><span>TRAINING EXPERIENCE</span><h2>专业训练空间，<br>连接每一次进步</h2><p>课程、会员与训练数据在同一个工作台高效协同。</p><button @click="selectMenu('courses')">查看今日课程</button></div>
          <div class="visual-banner-index"><b>01</b><span>/ FEATURED</span></div>
        </section>
        <div class="stat-grid"><div v-for="card in cards" :key="card.label" class="stat-card"><div class="stat-icon" :class="card.tone"><el-icon><component :is="card.icon" /></el-icon></div><div><div class="stat-label">{{ card.label }}</div><div class="stat-value">{{ card.value }}</div><div class="stat-foot">较昨日 <b>+8.6%</b></div></div></div></div>
        <section class="facility-section">
          <div class="facility-heading"><div><span>OUR SPACES</span><h3>专业训练空间</h3></div><p>以高品质环境承载每一种训练目标</p></div>
          <div class="facility-gallery">
            <article v-for="space in facilityGallery" :key="space.name" class="facility-card" @click="action(`已查看${space.name}详情`)">
              <img :src="space.image" :alt="space.name" loading="lazy" />
              <div class="facility-shade" />
              <div class="facility-copy"><span>{{ space.eyebrow }}</span><h4>{{ space.name }}</h4><p>{{ space.detail }}</p></div>
              <button aria-label="查看空间详情">↗</button>
            </article>
          </div>
        </section>
        <div class="chart-grid"><section class="panel"><div class="panel-head"><div><h3>会员增长趋势</h3><span>近七天新增会员</span></div><span class="panel-tag blue">MEMBERS</span></div><div ref="chartRef" class="chart" /></section><section class="panel"><div class="panel-head"><div><h3>课程预约趋势</h3><span>近七天预约量</span></div><span class="panel-tag green">BOOKINGS</span></div><div ref="bookingChartRef" class="chart" /></section></div>
        <div class="bottom-grid"><section class="panel quick-panel"><div class="panel-head"><div><h3>今日运营摘要</h3><span>实时业务数据</span></div></div><div class="summary-row"><span>今日课程</span><b>{{ dashboard?.upcomingSchedules ?? 0 }} <small>场</small></b></div><div class="summary-row"><span>今日已签到</span><b>{{ dashboard?.todayAttendances ?? 0 }} <small>人</small></b></div><div class="summary-row"><span>启用课程</span><b>{{ dashboard?.activeCourses ?? 0 }} <small>门</small></b></div></section><section class="panel notice-panel"><div class="panel-head"><div><h3>运营提醒</h3><span>需要你关注的事项</span></div></div><div class="notice"><i class="notice-dot orange" /><div><b>会员卡到期提醒</b><p>有 8 位会员将在 7 天内到期</p></div><button class="link-btn" @click="selectMenu('members')">查看</button></div><div class="notice"><i class="notice-dot blue" /><div><b>今日课程安排</b><p>晚上 19:00 有 3 节团体课程</p></div><button class="link-btn" @click="selectMenu('courses')">查看</button></div></section></div>
        </template>
        <CoachWorkspace v-else-if="activeMenu === 'teaching-feedback'" :active-menu="activeMenu" :demo-mode="demoMode" />
        <AdminMemberWorkspace v-else-if="activeMenu === 'members'" />
        <section v-else-if="activeMenu === 'courses'" class="page-view"><div class="page-intro"><div><h1>课程与排课</h1><p>创建课程并发布排课后，会员端和对应教练端将实时同步。</p></div><div class="course-actions"><el-button plain :loading="schedulesLoading" @click="loadSchedules"><el-icon><Refresh /></el-icon> 刷新排课</el-button><el-button type="primary" @click="openCreateCourse"><el-icon><Plus /></el-icon> 创建并发布课程</el-button></div></div><div v-loading="schedulesLoading" class="course-grid"><div v-for="(course, index) in scheduleCards" :key="course.id || course.name" class="course-card"><div class="course-cover photo-cover"><img :src="courseCovers[index % courseCovers.length]" :alt="course.name" /><div class="course-cover-shade" /><span>{{ course.category }}</span><b>{{ course.time }}</b></div><div class="course-body"><div class="course-title"><h3>{{ course.name }}</h3><el-tag type="success" effect="light">{{ course.status }}</el-tag></div><p>{{ course.coach }} · {{ course.place }}</p><div class="course-foot"><span>容量 {{ course.capacity }} 人</span><el-button link type="primary" @click="openScheduleDetail(course)">排课详情</el-button></div></div></div></div></section>
        <AdminBookingWorkspace v-else-if="activeMenu === 'bookings'" />
        <section v-else class="page-view"><div class="page-intro"><div><h1>系统设置</h1><p>配置基础信息与管理员偏好</p></div></div><section class="panel settings-panel"><el-form label-position="top"><el-form-item label="健身房名称"><el-input model-value="GYM FLOW 健身中心" /></el-form-item><el-form-item label="预约取消规则"><el-select model-value="30"><el-option label="开课前30分钟不可取消" value="30"/><el-option label="开课前1小时不可取消" value="60"/></el-select></el-form-item><el-button type="primary" @click="action('设置已保存')">保存设置</el-button></el-form></section></section>
        </template>
      </section>
    </main>
    <el-dialog v-model="scheduleDetailVisible" width="560px" class="schedule-dialog" destroy-on-close>
      <template #header><div class="schedule-dialog-title"><span>排课详情</span><small v-if="selectedSchedule?.source === 'api'">实时数据</small><small v-else>演示数据</small></div></template>
      <div v-if="selectedSchedule" class="schedule-detail">
        <div class="schedule-detail-hero"><span>{{ selectedSchedule.category }}</span><h3>{{ selectedSchedule.name }}</h3><p>{{ selectedSchedule.status }}</p></div>
        <dl>
          <div><dt>教练</dt><dd>{{ selectedSchedule.coach }}</dd></div>
          <div><dt>训练场地</dt><dd>{{ selectedSchedule.place }}</dd></div>
          <div><dt>开始时间</dt><dd>{{ selectedSchedule.startAt ? formatFullDateTime(selectedSchedule.startAt) : selectedSchedule.time }}</dd></div>
          <div><dt>结束时间</dt><dd>{{ selectedSchedule.endAt ? formatFullDateTime(selectedSchedule.endAt) : '以现场安排为准' }}</dd></div>
          <div><dt>课程容量</dt><dd>{{ selectedSchedule.capacity }} 人</dd></div>
          <div><dt>排课编号</dt><dd>{{ selectedSchedule.id }}</dd></div>
        </dl>
      </div>
      <template #footer><el-button @click="scheduleDetailVisible = false">关闭</el-button></template>
    </el-dialog>
    <el-dialog v-model="createCourseVisible" title="创建并发布课程" width="680px" destroy-on-close>
      <el-form label-position="top" class="create-course-form">
        <div class="create-course-grid">
          <el-form-item label="课程名称"><el-input v-model="courseForm.name" maxlength="80" placeholder="例如：壶铃燃脂训练" /></el-form-item>
          <el-form-item label="课程分类"><el-select v-model="courseForm.category" placeholder="选择课程分类"><el-option v-for="category in courseCategories" :key="category" :label="category" :value="category" /></el-select></el-form-item>
          <el-form-item label="课程时长（分钟）"><el-input v-model.number="courseForm.durationMinutes" type="number" min="10" max="300" /></el-form-item>
          <el-form-item label="默认容量（人）"><el-input v-model.number="courseForm.capacity" type="number" min="1" max="200" /></el-form-item>
          <el-form-item label="授课教练"><el-select v-model="courseForm.coachUsername" placeholder="选择授课教练"><el-option v-for="coach in coaches" :key="coach.username" :label="`${coach.realName} · ${coach.specialty}`" :value="coach.username" /></el-select></el-form-item>
          <el-form-item label="训练场地"><el-input v-model="courseForm.location" maxlength="100" placeholder="例如：一号团课室" /></el-form-item>
          <el-form-item label="开始时间"><el-input v-model="courseForm.startAt" type="datetime-local" /></el-form-item>
          <el-form-item label="结束时间"><el-input v-model="courseForm.endAt" type="datetime-local" /></el-form-item>
        </div>
        <el-form-item label="课程说明"><el-input v-model="courseForm.description" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="填写训练目标、适合人群和课程内容" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="createCourseVisible = false">取消</el-button><el-button type="primary" :loading="creatingCourse" @click="createCourse">创建并同步三端</el-button></template>
    </el-dialog>
  </div>
</template>
