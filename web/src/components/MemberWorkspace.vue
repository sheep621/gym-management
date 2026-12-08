<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Clock, Location, Ticket, User } from '@element-plus/icons-vue'
import api from '../api'
import yogaCover from '../assets/course-yoga.webp'
import cyclingCover from '../assets/course-cycling.webp'
import strengthCover from '../assets/course-strength.webp'
import boxingCover from '../assets/course-boxing-v2.webp'
import pilatesCover from '../assets/course-pilates-v2.webp'
import hiitCover from '../assets/course-hiit-v2.webp'

const props = defineProps({ activeMenu: { type: String, required: true } })
const loading = ref(false)
const profile = ref(null)
const cards = ref([])
const schedules = ref([])
const visibleScheduleCount = ref(12)
const bookings = ref([])
const feedback = ref([])
const profileVisible = ref(false)
const profileSaving = ref(false)
const profileForm = ref({ realName: '', phone: '', address: '', gender: 'UNKNOWN', birthday: '', height: '', weight: '' })
const feedbackVisible = ref(false)
const feedbackSaving = ref(false)
const selectedBooking = ref(null)
const feedbackForm = ref({ rating: 5, content: '' })
const covers = [yogaCover, cyclingCover, strengthCover, boxingCover, pilatesCover, hiitCover]

const activeCard = computed(() => cards.value.find(card => card.status === 'ACTIVE') || cards.value[0])
const visibleSchedules = computed(() => schedules.value.slice(0, visibleScheduleCount.value))
const feedbackByBooking = computed(() => new Map(feedback.value.map(item => [item.bookingId, item])))
const coverFor = item => covers[Math.abs(Number(item.id || item.scheduleId) || 0) % covers.length]
const formatDate = value => value ? new Date(value).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : ''
const bookingStatusName = status => ({ BOOKED: '已预约', ATTENDED: '已签到', ABSENT: '缺席', CANCELLED: '已取消' }[status] || status)

async function loadOverview() {
  loading.value = true
  try {
    const [profileResult, cardResult, bookingResult] = await Promise.all([
      api.get('/member/profile'), api.get('/member/cards'), api.get('/member/bookings'),
    ])
    profile.value = profileResult.data.data
    cards.value = cardResult.data.data
    bookings.value = bookingResult.data.data
  } catch {
    profile.value = { username: localStorage.getItem('gym_username') || 'member001', realName: '健身会员', phone: '13800000001' }
    cards.value = [{ id: 1, cardTypeName: '年度尊享卡', endDate: '2027-07-20', status: 'ACTIVE', balance: 1280 }]
    bookings.value = []
  } finally { loading.value = false }
}

async function loadSchedules() {
  loading.value = true
  try { schedules.value = (await api.get('/courses/schedules')).data.data }
  catch {
    schedules.value = [
      { id: 101, courseName: '基础瑜伽', coachName: '李教练', startAt: '2026-07-23T19:00:00', location: '一号团课室', capacity: 20 },
      { id: 102, courseName: '燃脂搏击', coachName: '赵教练', startAt: '2026-07-24T19:30:00', location: '三号团课室', capacity: 20 },
      { id: 103, courseName: '普拉提塑形', coachName: '孙教练', startAt: '2026-07-25T10:00:00', location: '普拉提室', capacity: 12 },
    ]
  } finally {
    visibleScheduleCount.value = 12
    loading.value = false
  }
}

async function loadBookings() {
  loading.value = true
  try {
    const [bookingResult, feedbackResult] = await Promise.all([
      api.get('/member/bookings'), api.get('/member/teaching-feedback'),
    ])
    bookings.value = bookingResult.data.data
    feedback.value = feedbackResult.data.data
  }
  catch { bookings.value = []; feedback.value = [] }
  finally { loading.value = false }
}

function editProfile() {
  profileForm.value = {
    realName: profile.value?.realName || '',
    phone: profile.value?.phone || '',
    address: profile.value?.address || '',
    gender: profile.value?.gender || 'UNKNOWN',
    birthday: profile.value?.birthday || '',
    height: profile.value?.height || '',
    weight: profile.value?.weight || '',
  }
  profileVisible.value = true
}

async function saveProfile() {
  if (profileForm.value.realName.trim().length < 2) return ElMessage.warning('请填写真实姓名')
  if (!/^1[3-9]\d{9}$/.test(profileForm.value.phone)) return ElMessage.warning('请输入正确的手机号码')
  if (!profileForm.value.address.trim()) return ElMessage.warning('请填写住址')
  profileSaving.value = true
  try {
    const payload = {
      ...profileForm.value,
      realName: profileForm.value.realName.trim(),
      address: profileForm.value.address.trim(),
      birthday: profileForm.value.birthday || null,
      height: profileForm.value.height === '' ? null : Number(profileForm.value.height),
      weight: profileForm.value.weight === '' ? null : Number(profileForm.value.weight),
    }
    profile.value = (await api.put('/member/profile', payload)).data.data
    profileVisible.value = false
    ElMessage.success('学员资料已更新，管理员端已同步')
  } catch (error) { ElMessage.error(error.response?.data?.message || '资料保存失败') }
  finally { profileSaving.value = false }
}

function openFeedback(booking) {
  selectedBooking.value = booking
  feedbackForm.value = { rating: 5, content: '' }
  feedbackVisible.value = true
}

async function submitFeedback() {
  if (!feedbackForm.value.content.trim()) return ElMessage.warning('请填写课程评价')
  feedbackSaving.value = true
  try {
    const { data } = await api.post(`/member/bookings/${selectedBooking.value.id}/feedback`, {
      rating: feedbackForm.value.rating,
      content: feedbackForm.value.content.trim(),
    })
    feedback.value.unshift(data.data)
    feedbackVisible.value = false
    ElMessage.success('评价已提交，并同步到教练端')
  } catch (error) { ElMessage.error(error.response?.data?.message || '评价提交失败') }
  finally { feedbackSaving.value = false }
}

async function book(schedule) {
  try {
    await api.post(`/member/bookings/schedules/${schedule.id}`)
    ElMessage.success('课程预约成功')
    await loadBookings()
  } catch (error) { ElMessage.error(error.response?.data?.message || '预约失败，请检查会员卡或预约状态') }
}

async function cancel(booking) {
  try {
    await api.delete(`/member/bookings/${booking.id}`)
    ElMessage.success('预约已取消')
    await loadBookings()
  } catch (error) { ElMessage.error(error.response?.data?.message || '当前预约无法取消') }
}

async function loadCurrent() {
  if (props.activeMenu === 'member-courses') await loadSchedules()
  else if (props.activeMenu === 'member-bookings') await loadBookings()
  else await loadOverview()
}

watch(() => props.activeMenu, loadCurrent)
onMounted(loadCurrent)
</script>

<template>
  <section v-loading="loading" class="member-page">
    <template v-if="activeMenu === 'member-home'">
      <div class="member-welcome">
        <div><span>MEMBER EXPERIENCE</span><h1>欢迎回来，{{ profile?.realName || profile?.username || '会员' }}</h1><p>从预约课程到会员卡状态，你的训练安排一目了然。</p></div>
        <div class="member-badge"><el-icon><User /></el-icon><span>活跃会员</span></div>
      </div>
      <div class="member-overview-grid">
        <article class="membership-visual">
          <div class="membership-top"><span>GYM FLOW</span><el-icon><Ticket /></el-icon></div>
          <h3>{{ activeCard?.cardTypeName || '暂未开通会员卡' }}</h3>
        <p v-if="activeCard?.endDate">有效期至 {{ activeCard.endDate }}</p>
          <div><span>储值余额</span><b>¥ {{ Number(activeCard?.balance || 0).toFixed(2) }}</b></div>
        </article>
      <article class="member-info panel"><div class="member-info-head"><h3>个人资料</h3><el-button link type="primary" @click="editProfile">编辑</el-button></div><p v-if="profile?.username"><span>账号</span><b>{{ profile.username }}</b></p><p v-if="profile?.realName"><span>姓名</span><b>{{ profile.realName }}</b></p><p v-if="profile?.phone"><span>手机号</span><b>{{ profile.phone }}</b></p><p v-if="profile?.address"><span>住址</span><b class="address-value">{{ profile.address }}</b></p><p v-if="profile?.height || profile?.weight"><span>体测</span><b>{{ profile.height ? `${profile.height} cm` : '' }} {{ profile.weight ? `· ${profile.weight} kg` : '' }}</b></p></article>
        <article class="member-info panel"><h3>训练概览</h3><p><span>全部预约</span><b>{{ bookings.length }} 节</b></p><p><span>可用会员卡</span><b>{{ cards.filter(c => c.status === 'ACTIVE').length }} 张</b></p><p><span>账号状态</span><b class="green">正常</b></p></article>
      </div>
    </template>

    <template v-else-if="activeMenu === 'member-courses'">
      <div class="page-intro"><div><h1>课程预约</h1><p>浏览近期课程并在线预约。</p></div><el-button plain @click="loadSchedules">刷新课程</el-button></div>
      <div class="member-course-grid">
        <article v-for="course in visibleSchedules" :key="course.id" class="member-course-card">
          <img :src="coverFor(course)" :alt="course.courseName" loading="lazy" />
          <div class="member-course-copy"><span>{{ formatDate(course.startAt) }}</span><h3>{{ course.courseName }}</h3><p><el-icon><User /></el-icon>{{ course.coachName || course.coachUsername }}　<el-icon><Location /></el-icon>{{ course.location }}</p><el-button type="primary" @click="book(course)">立即预约</el-button></div>
        </article>
      </div>
      <div v-if="visibleScheduleCount < schedules.length" class="load-more-row"><el-button plain @click="visibleScheduleCount += 12">加载更多课程（剩余 {{ schedules.length - visibleScheduleCount }}）</el-button></div>
      <el-empty v-if="!loading && !schedules.length" description="暂无可预约课程" />
    </template>

    <template v-else>
      <div class="page-intro"><div><h1>我的预约</h1><p>查看上课时间、地点和签到状态。</p></div><el-button plain @click="loadBookings">刷新预约</el-button></div>
      <div class="member-booking-list">
        <article v-for="booking in bookings" :key="booking.id" class="member-booking-card">
          <img :src="coverFor(booking)" :alt="booking.courseName" loading="lazy" />
          <div><el-tag effect="plain">{{ bookingStatusName(booking.status) }}</el-tag><h3>{{ booking.courseName }}</h3><p><el-icon><Clock /></el-icon>{{ formatDate(booking.startAt) }}　<el-icon><Location /></el-icon>{{ booking.location }}</p><div v-if="feedbackByBooking.get(booking.id)" class="member-feedback-summary"><el-rate :model-value="feedbackByBooking.get(booking.id).rating" disabled /><span>{{ feedbackByBooking.get(booking.id).content }}</span><small v-if="feedbackByBooking.get(booking.id).coachReply">教练回复：{{ feedbackByBooking.get(booking.id).coachReply }}</small></div></div>
          <div class="booking-actions"><el-button v-if="booking.status === 'BOOKED'" plain type="danger" @click="cancel(booking)">取消预约</el-button><el-button v-if="booking.status === 'ATTENDED' && !feedbackByBooking.get(booking.id)" type="primary" plain @click="openFeedback(booking)">评价课程</el-button></div>
        </article>
      </div>
      <el-empty v-if="!loading && !bookings.length" description="暂时没有预约记录" />
    </template>

    <el-dialog v-model="profileVisible" title="完善学员资料" width="600px">
      <el-form label-position="top"><div class="profile-form-grid"><el-form-item label="真实姓名"><el-input v-model="profileForm.realName" maxlength="20" /></el-form-item><el-form-item label="手机号码"><el-input v-model="profileForm.phone" maxlength="11" /></el-form-item><el-form-item label="居住地址" class="wide-field"><el-input v-model="profileForm.address" maxlength="200" /></el-form-item><el-form-item label="性别"><el-select v-model="profileForm.gender"><el-option label="未设置" value="UNKNOWN"/><el-option label="男" value="MALE"/><el-option label="女" value="FEMALE"/></el-select></el-form-item><el-form-item label="生日"><el-input v-model="profileForm.birthday" type="date" /></el-form-item><el-form-item label="身高（cm）"><el-input v-model.number="profileForm.height" type="number" min="50" max="250" /></el-form-item><el-form-item label="体重（kg）"><el-input v-model.number="profileForm.weight" type="number" min="20" max="300" /></el-form-item></div></el-form>
      <template #footer><el-button @click="profileVisible = false">取消</el-button><el-button type="primary" :loading="profileSaving" @click="saveProfile">保存资料</el-button></template>
    </el-dialog>

    <el-dialog v-model="feedbackVisible" :title="`评价课程 · ${selectedBooking?.courseName || ''}`" width="520px">
      <div class="feedback-form"><span>课程评分</span><el-rate v-model="feedbackForm.rating" /><span>评价内容</span><el-input v-model="feedbackForm.content" type="textarea" :rows="5" maxlength="500" show-word-limit placeholder="分享课程体验，评价会同步给授课教练" /></div>
      <template #footer><el-button @click="feedbackVisible = false">取消</el-button><el-button type="primary" :loading="feedbackSaving" @click="submitFeedback">提交评价</el-button></template>
    </el-dialog>
  </section>
</template>

<style scoped>
.member-page{min-height:620px}.member-welcome{min-height:190px;border-radius:20px;padding:34px;color:#fff;background:linear-gradient(110deg,#0b162bde,#2437839c),url('../assets/facility-cardio-v2.webp') center/cover;display:flex;justify-content:space-between;align-items:center;margin-bottom:18px}.member-welcome>div>span{font-size:9px;letter-spacing:2px;color:#b8c5ff}.member-welcome h1{font-size:28px;margin:12px 0 7px}.member-welcome p{color:#ced6e8;font-size:12px}.member-badge{display:flex;align-items:center;gap:8px;padding:10px 14px;border:1px solid #ffffff38;border-radius:30px;background:#ffffff17;backdrop-filter:blur(8px)}.member-overview-grid{display:grid;grid-template-columns:1.15fr 1fr 1fr;gap:16px}.membership-visual{min-height:190px;padding:22px;border-radius:18px;color:#fff;background:linear-gradient(135deg,#151e38,#625cd5);box-shadow:0 16px 35px #334a8e2c}.membership-top{display:flex;justify-content:space-between;font-size:10px;letter-spacing:1.7px}.membership-visual h3{font-size:22px;margin:38px 0 5px}.membership-visual>p{color:#c9cff1;font-size:11px}.membership-visual>div:last-child{display:flex;justify-content:space-between;align-items:end;margin-top:20px}.membership-visual>div:last-child span{font-size:10px;color:#c9cff1}.membership-visual>div:last-child b{font-size:20px}.member-info{padding:22px}.member-info-head{display:flex;align-items:center;justify-content:space-between}.member-info h3{margin:0}.member-info p{display:flex;justify-content:space-between;gap:10px;padding:10px 0;border-bottom:1px solid #eff2f7;color:#929daf;font-size:11px}.member-info p b{color:#2b3953;text-align:right}.member-info .address-value{max-width:150px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.member-info .green{color:#27a879}.member-course-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:16px}.member-course-card{overflow:hidden;border-radius:17px;background:#fff;border:1px solid #edf0f6;box-shadow:0 10px 28px #1e31500b}.member-course-card>img{width:100%;height:145px;object-fit:cover}.member-course-copy{padding:16px}.member-course-copy>span{font-size:10px;color:#6a79e6}.member-course-copy h3{margin:6px 0}.member-course-copy p{display:flex;align-items:center;color:#8d99ac;font-size:10px}.member-course-copy .el-button{width:100%;margin-top:8px}.load-more-row{display:flex;justify-content:center;margin:22px 0 4px}.member-booking-list{display:flex;flex-direction:column;gap:13px}.member-booking-card{display:grid;grid-template-columns:150px 1fr auto;align-items:center;gap:18px;background:#fff;border:1px solid #edf0f6;border-radius:16px;padding:12px}.member-booking-card img{width:150px;height:86px;object-fit:cover;border-radius:11px}.member-booking-card h3{margin:8px 0 5px}.member-booking-card p{display:flex;align-items:center;color:#8d99ac;font-size:11px}.booking-actions{display:flex;flex-direction:column;gap:8px}.member-feedback-summary{display:flex;align-items:flex-start;flex-direction:column;gap:5px;margin-top:10px;padding:10px;border-radius:9px;background:#f7f8fc;color:#53627b;font-size:11px}.member-feedback-summary small{color:#6e59cb}.profile-form-grid{display:grid;grid-template-columns:1fr 1fr;gap:0 15px}.profile-form-grid .wide-field{grid-column:1/-1}.profile-form-grid .el-select{width:100%}.feedback-form{display:flex;flex-direction:column;gap:11px}.feedback-form>span{color:#66758f;font-size:11px;font-weight:700}@media(max-width:900px){.member-overview-grid,.member-course-grid{grid-template-columns:1fr}.member-booking-card{grid-template-columns:90px 1fr}.member-booking-card img{width:90px}.member-booking-card>.booking-actions{grid-column:1/-1}.profile-form-grid{grid-template-columns:1fr}}
</style>
