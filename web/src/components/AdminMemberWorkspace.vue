<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Search, Ticket } from '@element-plus/icons-vue'
import api from '../api'

const loading = ref(false)
const members = ref([])
const cardTypes = ref([])
const search = ref('')
const registerVisible = ref(false)
const cardVisible = ref(false)
const selected = ref(null)
const registerForm = ref({ username: '', password: '', confirmPassword: '', realName: '', phone: '', address: '' })
const issueTypeId = ref(null)
const rechargeAmounts = ref({})
const renewDays = ref({})

const filteredMembers = computed(() => members.value.filter(item => !search.value || `${item.realName || ''}${item.username}${item.phone || ''}${item.address || ''}`.includes(search.value)))

async function loadMembers() {
  loading.value = true
  try { members.value = (await api.get('/admin/members')).data.data }
  catch (error) { ElMessage.error(error.response?.data?.message || '会员数据加载失败') }
  finally { loading.value = false }
}

async function loadCardTypes() {
  try { cardTypes.value = (await api.get('/admin/members/card-types')).data.data }
  catch { cardTypes.value = [] }
}

async function createMember() {
  if (!/^[A-Za-z0-9_]{4,20}$/.test(registerForm.value.username)) return ElMessage.warning('账号应为4至20位字母、数字或下划线')
  if (registerForm.value.password.length < 8) return ElMessage.warning('密码至少8位')
  if (registerForm.value.password !== registerForm.value.confirmPassword) return ElMessage.warning('两次输入的密码不一致')
  if (registerForm.value.realName.trim().length < 2) return ElMessage.warning('请填写真实姓名')
  if (!/^1[3-9]\d{9}$/.test(registerForm.value.phone)) return ElMessage.warning('请输入正确的手机号码')
  if (!registerForm.value.address.trim()) return ElMessage.warning('请填写住址')
  try {
    await api.post('/auth/register', {
      username: registerForm.value.username,
      password: registerForm.value.password,
      realName: registerForm.value.realName.trim(),
      phone: registerForm.value.phone,
      address: registerForm.value.address.trim(),
    })
    ElMessage.success('会员账号创建成功')
    registerVisible.value = false
    registerForm.value = { username: '', password: '', confirmPassword: '', realName: '', phone: '', address: '' }
    await loadMembers()
  } catch (error) { ElMessage.error(error.response?.data?.message || '创建会员失败') }
}

async function openCards(member) {
  selected.value = (await api.get(`/admin/members/${member.username}`)).data.data
  cardVisible.value = true
}

async function refreshSelected() {
  selected.value = (await api.get(`/admin/members/${selected.value.username}`)).data.data
  await loadMembers()
}

async function issueCard() {
  if (!issueTypeId.value) return ElMessage.warning('请选择会员卡类型')
  try {
    await api.post(`/admin/members/${selected.value.username}/cards`, { cardTypeId: issueTypeId.value })
    ElMessage.success('会员卡开通成功')
    issueTypeId.value = null
    await refreshSelected()
  } catch (error) { ElMessage.error(error.response?.data?.message || '开卡失败') }
}

async function recharge(card) {
  const amount = Number(rechargeAmounts.value[card.id])
  if (!amount || amount < 1) return ElMessage.warning('请输入正确的充值金额')
  try {
    await api.post(`/admin/members/${selected.value.username}/cards/${card.id}/recharge`, { amount })
    ElMessage.success(`充值 ¥${amount.toFixed(2)} 成功`)
    rechargeAmounts.value[card.id] = ''
    await refreshSelected()
  } catch (error) { ElMessage.error(error.response?.data?.message || '充值失败') }
}

async function renew(card) {
  const days = Number(renewDays.value[card.id])
  if (!Number.isInteger(days) || days < 1) return ElMessage.warning('请输入正确的续费天数')
  try {
    await api.post(`/admin/members/${selected.value.username}/cards/${card.id}/renew`, { days })
    ElMessage.success(`续费 ${days} 天成功`)
    renewDays.value[card.id] = ''
    await refreshSelected()
  } catch (error) { ElMessage.error(error.response?.data?.message || '续费失败') }
}

async function toggleFreeze(card) {
  const status = card.status === 'FROZEN' ? 'ACTIVE' : 'FROZEN'
  try {
    await api.patch(`/admin/members/${selected.value.username}/cards/${card.id}/status`, { status })
    ElMessage.success(status === 'FROZEN' ? '会员卡已冻结' : '会员卡已恢复')
    await refreshSelected()
  } catch (error) { ElMessage.error(error.response?.data?.message || '状态修改失败') }
}

onMounted(async () => { await Promise.all([loadMembers(), loadCardTypes()]) })
</script>

<template>
  <section class="page-view member-admin-page">
    <div class="page-intro"><div><h1>会员管理</h1><p>统一管理会员账号、开卡、充值、续费与冻结状态。</p></div><el-button type="primary" @click="registerVisible = true"><el-icon><Plus /></el-icon>新建会员</el-button></div>
    <div class="toolbar"><el-input v-model="search" placeholder="搜索姓名、手机号或会员账号" clearable><template #prefix><el-icon><Search /></el-icon></template></el-input><el-button @click="loadMembers"><el-icon><Refresh /></el-icon>刷新</el-button></div>
    <section class="panel table-panel" v-loading="loading"><el-table :data="filteredMembers" stripe><el-table-column prop="username" label="会员账号" width="140"/><el-table-column prop="realName" label="姓名" width="90"/><el-table-column prop="phone" label="手机号" width="125"/><el-table-column prop="address" label="住址" min-width="150" show-overflow-tooltip/><el-table-column label="会员卡"><template #default="scope"><el-tag v-if="scope.row.cards?.length" effect="light">{{ scope.row.cards[0].cardTypeName }}</el-tag><span v-else class="muted-cell">未开卡</span></template></el-table-column><el-table-column label="余额"><template #default="scope">¥ {{ Number(scope.row.cards?.[0]?.balance || 0).toFixed(2) }}</template></el-table-column><el-table-column label="状态"><template #default="scope"><el-tag :type="scope.row.cards?.[0]?.status === 'ACTIVE' ? 'success' : 'warning'">{{ scope.row.cards?.[0]?.status || '未开卡' }}</el-tag></template></el-table-column><el-table-column label="操作" width="130"><template #default="scope"><el-button link type="primary" @click="openCards(scope.row)"><el-icon><Ticket /></el-icon>会员卡业务</el-button></template></el-table-column></el-table></section>

    <el-dialog v-model="registerVisible" title="创建会员账号" width="560px"><el-form label-position="top"><div class="register-grid"><el-form-item label="登录账号"><el-input v-model="registerForm.username" placeholder="4-20位字母、数字或下划线" /></el-form-item><el-form-item label="真实姓名"><el-input v-model="registerForm.realName" maxlength="20" /></el-form-item><el-form-item label="手机号码"><el-input v-model="registerForm.phone" maxlength="11" /></el-form-item><el-form-item label="居住地址"><el-input v-model="registerForm.address" maxlength="200" /></el-form-item><el-form-item label="登录密码"><el-input v-model="registerForm.password" type="password" show-password placeholder="至少8位" /></el-form-item><el-form-item label="确认密码"><el-input v-model="registerForm.confirmPassword" type="password" show-password /></el-form-item></div></el-form><template #footer><el-button @click="registerVisible=false">取消</el-button><el-button type="primary" @click="createMember">创建会员</el-button></template></el-dialog>

    <el-dialog v-model="cardVisible" :title="`${selected?.realName || selected?.username || ''} · 会员卡业务`" width="780px">
      <div class="issue-row"><el-select v-model="issueTypeId" placeholder="选择会员卡类型"><el-option v-for="type in cardTypes" :key="type.id" :label="`${type.name} · ¥${type.price} · ${type.durationDays}天`" :value="type.id" /></el-select><el-button type="primary" @click="issueCard">开通新卡</el-button></div>
      <div v-if="selected?.cards?.length" class="card-business-list">
        <article v-for="card in selected.cards" :key="card.id" class="business-card">
          <div class="business-card-head"><div><span>{{ card.cardTypeName }}</span><h3>¥ {{ Number(card.balance || 0).toFixed(2) }}</h3><p>{{ card.startDate }} 至 {{ card.endDate }}</p></div><el-tag :type="card.status === 'ACTIVE' ? 'success' : 'warning'">{{ card.status }}</el-tag></div>
          <div class="business-actions"><el-input v-model="rechargeAmounts[card.id]" type="number" placeholder="充值金额" /><el-button type="primary" plain @click="recharge(card)">充值</el-button><el-input v-model="renewDays[card.id]" type="number" placeholder="续费天数" /><el-button type="primary" plain @click="renew(card)">续费</el-button><el-button :type="card.status === 'FROZEN' ? 'success' : 'warning'" plain @click="toggleFreeze(card)">{{ card.status === 'FROZEN' ? '恢复' : '冻结' }}</el-button></div>
        </article>
      </div>
      <el-empty v-else description="该会员尚未开卡，请在上方选择卡类型" />
    </el-dialog>
  </section>
</template>

<style scoped>
.muted-cell{color:#a0aabc}.register-grid{display:grid;grid-template-columns:1fr 1fr;gap:0 14px}.issue-row{display:flex;gap:10px;margin-bottom:18px}.issue-row .el-select{flex:1}.card-business-list{display:flex;flex-direction:column;gap:13px;max-height:480px;overflow:auto}.business-card{padding:18px;border:1px solid #e8edf5;border-radius:15px;background:#f9fbff}.business-card-head{display:flex;justify-content:space-between}.business-card-head span{font-size:11px;color:#6d78e6}.business-card-head h3{font-size:23px;margin:6px 0}.business-card-head p{font-size:10px;color:#909caf}.business-actions{display:grid;grid-template-columns:1fr 72px 1fr 72px 72px;gap:8px;margin-top:15px}.business-actions .el-button{margin:0}@media(max-width:760px){.business-actions,.register-grid{grid-template-columns:1fr}.issue-row{flex-direction:column}}
</style>
