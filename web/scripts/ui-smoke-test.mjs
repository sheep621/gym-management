import { chromium } from 'file:///C:/Users/24267/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/.pnpm/playwright@1.61.1/node_modules/playwright/index.mjs'
import { mkdir, writeFile } from 'node:fs/promises'
import path from 'node:path'

const baseURL = process.env.GYM_UI_URL || 'http://127.0.0.1:4173'
const outputDir = path.resolve('ui-test-artifacts')
const newMember = `member${String(Date.now()).slice(-8)}`
const newPassword = 'Password123'
const newRealName = '自动化测试会员'
const newPhone = `139${String(Date.now()).slice(-8)}`
const newAddress = '北京市朝阳区健身路 88 号'
const newCourseName = `自动化验证课程${String(Date.now()).slice(-6)}`
const startAt = new Date(Date.now() + 365 * 24 * 60 * 60 * 1000)
const endAt = new Date(startAt.getTime() + 60 * 60 * 1000)
const localDateTime = value => new Date(value.getTime() - value.getTimezoneOffset() * 60000).toISOString().slice(0, 16)
await mkdir(outputDir, { recursive: true })

const browser = await chromium.launch({ executablePath: 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe', headless: true })
const context = await browser.newContext({ viewport: { width: 1440, height: 1000 }, locale: 'zh-CN' })
const page = await context.newPage()
page.setDefaultTimeout(12000)
const report = { baseURL, testMember: newMember, testCourse: newCourseName, startedAt: new Date().toISOString(), steps: [], pageErrors: [], consoleErrors: [], failedRequests: [], httpErrors: [] }

page.on('pageerror', error => report.pageErrors.push(error.message))
page.on('console', message => { if (message.type() === 'error') report.consoleErrors.push(message.text()) })
page.on('requestfailed', request => {
  const failure = request.failure()?.errorText || 'unknown'
  if (failure !== 'net::ERR_ABORTED') report.failedRequests.push({ url: request.url(), failure })
})
page.on('response', response => {
  if (response.status() >= 400) report.httpErrors.push({ status: response.status(), url: response.url() })
})

async function step(name, action) {
  const started = Date.now()
  try {
    await action()
    report.steps.push({ name, status: 'PASS', durationMs: Date.now() - started })
  } catch (error) {
    report.steps.push({ name, status: 'FAIL', durationMs: Date.now() - started, error: error.message })
    await page.screenshot({ path: path.join(outputDir, `failed-${report.steps.length}.png`), fullPage: true })
    if (await page.locator('.el-dialog:visible').count()) await page.keyboard.press('Escape')
  }
}

async function login(username, password = 'password') {
  await page.locator('.login-card input').nth(0).fill(username)
  await page.locator('.login-card input').nth(1).fill(password)
  await page.getByRole('button', { name: '登录系统' }).click()
  await page.locator('.app-shell').waitFor({ state: 'visible', timeout: 15000 })
}

async function logout() {
  await page.locator('.nav-item.logout').click()
  await page.getByRole('heading', { name: '欢迎回来' }).waitFor()
}

async function menu(name, heading) {
  await page.locator('.nav-item').filter({ hasText: name }).click()
  await page.getByRole('heading', { name: heading, exact: true }).first().waitFor({ state: 'visible' })
}

async function assertImages(selector, minimum) {
  const images = page.locator(selector)
  await images.first().waitFor({ state: 'attached', timeout: 12000 })
  const count = await images.count()
  if (count < minimum) throw new Error(`图片数量不足：${count}/${minimum}`)
  for (let index = 0; index < minimum; index += 1) await images.nth(index).scrollIntoViewIfNeeded()
  await page.waitForTimeout(650)
  const states = await images.evaluateAll((items, limit) => items.slice(0, limit).map(image => ({ complete: image.complete, width: image.naturalWidth })), minimum)
  const broken = states.filter(item => !item.complete || item.width === 0)
  if (broken.length) throw new Error(`存在 ${broken.length} 张未成功加载的图片`)
}

await step('打开登录页与主视觉', async () => {
  await page.goto(baseURL, { waitUntil: 'networkidle' })
  await page.getByRole('heading', { name: '欢迎回来' }).waitFor()
  await assertImages('.login-photo', 1)
})
await step('打开会员注册页面', async () => {
  await page.getByRole('button', { name: '还没有账号？立即注册' }).click()
  await page.getByRole('heading', { name: '注册会员账号' }).waitFor()
})
await step('注册新会员账号', async () => {
  const inputs = page.locator('.login-card input')
  await inputs.nth(0).fill(newMember)
  await inputs.nth(1).fill(newRealName)
  await inputs.nth(2).fill(newPhone)
  await inputs.nth(3).fill(newAddress)
  await inputs.nth(4).fill(newPassword)
  await inputs.nth(5).fill(newPassword)
  await page.getByRole('button', { name: '立即注册' }).click()
  await page.getByRole('heading', { name: '欢迎回来' }).waitFor()
})
await step('新注册会员可以登录', async () => {
  await login(newMember, newPassword)
  await page.getByRole('heading', { name: /欢迎回来/ }).waitFor()
  await page.getByText('暂未开通会员卡').waitFor()
  await logout()
})

await step('管理员登录', async () => login('admin'))
await step('管理员仪表盘图片加载', async () => {
  await page.getByRole('heading', { name: '经营概览' }).waitFor()
  await assertImages('.visual-banner img, .facility-card img', 4)
  await page.locator('.facility-card').first().click()
  await page.screenshot({ path: path.join(outputDir, 'admin-dashboard.png'), fullPage: true })
})
await step('会员管理搜索新账号', async () => {
  await menu('会员管理', '会员管理')
  await page.getByPlaceholder('搜索姓名、手机号或会员账号').fill(newMember)
  await page.getByText(newMember, { exact: true }).waitFor()
})
await step('打开会员卡业务', async () => {
  await page.getByRole('button', { name: /会员卡业务/ }).first().click()
  await page.locator('.el-dialog').waitFor({ state: 'visible' })
})
await step('为新会员开卡', async () => {
  await page.locator('.issue-row .el-select').click()
  await page.getByRole('option').first().click()
  await page.getByRole('button', { name: '开通新卡' }).click()
  await page.locator('.business-card').first().waitFor()
})
await step('会员卡充值', async () => {
  await page.getByPlaceholder('充值金额').first().fill('100')
  await page.getByRole('button', { name: '充值', exact: true }).first().click()
  await page.getByText('¥ 100.00', { exact: true }).waitFor()
})
await step('会员卡续费', async () => {
  await page.getByPlaceholder('续费天数').first().fill('30')
  await page.getByRole('button', { name: '续费', exact: true }).first().click()
  await page.waitForTimeout(400)
})
await step('会员卡冻结与恢复', async () => {
  await page.getByRole('button', { name: '冻结', exact: true }).first().click()
  await page.getByText('FROZEN', { exact: true }).waitFor()
  await page.getByRole('button', { name: '恢复', exact: true }).first().click()
  await page.getByText('ACTIVE', { exact: true }).first().waitFor()
  await page.locator('.el-dialog__headerbtn').click()
})
await step('课程页面六张封面', async () => {
  await menu('课程与排课', '课程与排课')
  await assertImages('.course-card img', 6)
  await page.screenshot({ path: path.join(outputDir, 'admin-courses.png'), fullPage: true })
})
await step('管理员创建并发布课程', async () => {
  await page.getByRole('button', { name: '创建并发布课程', exact: true }).click()
  const dialog = page.locator('.el-dialog').filter({ hasText: '创建并发布课程' })
  await dialog.getByPlaceholder('例如：壶铃燃脂训练').fill(newCourseName)
  await dialog.locator('.el-select').nth(0).click()
  await page.keyboard.press('ArrowDown')
  await page.keyboard.press('Enter')
  await dialog.locator('.el-form-item').nth(2).locator('input').fill('50')
  await dialog.locator('.el-form-item').nth(3).locator('input').fill('18')
  await dialog.locator('.el-select').nth(1).click()
  await page.keyboard.press('ArrowDown')
  await page.keyboard.press('Enter')
  await dialog.getByPlaceholder('例如：一号团课室').fill('自动化训练室')
  await dialog.locator('input[type="datetime-local"]').nth(0).fill(localDateTime(startAt))
  await dialog.locator('input[type="datetime-local"]').nth(1).fill(localDateTime(endAt))
  await dialog.getByPlaceholder('填写训练目标、适合人群和课程内容').fill('综合提升心肺、力量与协调能力。')
  const created = page.waitForResponse(response => response.url().endsWith('/api/admin/courses/publish') && response.request().method() === 'POST')
  await dialog.getByRole('button', { name: '创建并同步三端' }).click()
  const response = await created
  if (!response.ok()) throw new Error(`创建课程接口返回 ${response.status()}`)
  await page.getByText(`课程“${newCourseName}”已发布，三端数据已同步`).waitFor()
  await page.getByText(newCourseName, { exact: true }).waitFor()
})
await step('管理员查看真实排课详情', async () => {
  await page.getByRole('button', { name: '排课详情' }).first().click()
  const dialog = page.locator('.schedule-dialog')
  await dialog.waitFor()
  const detail = await dialog.innerText()
  for (const label of ['教练', '训练场地', '开始时间', '结束时间', '课程容量', '排课编号']) {
    if (!detail.includes(label)) throw new Error(`排课详情缺少：${label}`)
  }
  await dialog.getByRole('button', { name: '关闭' }).click()
})
await step('管理员其他菜单可用', async () => {
  await menu('预约与签到', '预约与签到')
  await page.locator('.booking-summary .summary-card').first().waitFor()
  await page.locator('.booking-panel .el-table__body-wrapper tbody tr').first().waitFor()
  const bookingSearch = page.getByPlaceholder('搜索会员、手机号、课程、教练或场地')
  await bookingSearch.fill('member001')
  await page.locator('.booking-panel .member-cell').filter({ hasText: 'member001' }).first().waitFor()
  await page.getByRole('button', { name: '详情' }).first().click()
  const bookingDialog = page.locator('.el-dialog').filter({ hasText: '预约详情' })
  for (const label of ['会员姓名', '会员账号', '手机号码', '授课教练', '训练场地', '上课时间', '预约时间']) {
    await bookingDialog.getByText(label, { exact: true }).waitFor()
  }
  await bookingDialog.getByRole('button', { name: '关闭' }).click()
  await bookingSearch.clear()
  await page.getByRole('button', { name: /刷新/ }).click()
  await menu('系统设置', '系统设置')
  await page.getByRole('button', { name: '保存设置' }).click()
})
await step('管理员教学反馈页面可用', async () => {
  await menu('教学反馈', '教学反馈')
  await page.locator('.feedback-card, .el-empty').first().waitFor()
})
await step('管理员退出', logout)

await step('新会员再次登录并读取充值余额', async () => {
  await login(newMember, newPassword)
  await page.getByText('¥ 100.00', { exact: true }).waitFor()
  await page.screenshot({ path: path.join(outputDir, 'member-home.png'), fullPage: true })
})
await step('会员完善个人资料并同步', async () => {
  await page.locator('.member-info').filter({ hasText: '个人资料' }).getByRole('button', { name: '编辑' }).click()
  const dialog = page.locator('.el-dialog').filter({ hasText: '完善学员资料' })
  await dialog.locator('.el-form-item').filter({ hasText: '身高（cm）' }).locator('input').fill('172')
  await dialog.locator('.el-form-item').filter({ hasText: '体重（kg）' }).locator('input').fill('65')
  const saved = page.waitForResponse(response => response.url().endsWith('/api/member/profile') && response.request().method() === 'PUT')
  await dialog.getByRole('button', { name: '保存资料' }).click()
  if (!(await saved).ok()) throw new Error('学员资料保存接口失败')
  await page.getByText('172 cm').waitFor()
})
await step('会员课程图片与预约', async () => {
  await menu('课程预约', '课程预约')
  await assertImages('.member-course-card img', 3)
  for (let attempt = 0; attempt < 20 && !(await page.getByText(newCourseName, { exact: true }).count()); attempt += 1) {
    const more = page.getByRole('button', { name: /加载更多课程/ })
    if (!(await more.count()) || !(await more.isVisible())) break
    await more.click()
    await page.waitForTimeout(50)
  }
  await page.getByText(newCourseName, { exact: true }).waitFor()
  await page.getByRole('button', { name: '立即预约' }).first().click()
  await page.waitForTimeout(500)
})
await step('会员查看并取消预约', async () => {
  await menu('我的预约', '我的预约')
  const cancelButton = page.getByRole('button', { name: '取消预约' })
  if (await cancelButton.count()) await cancelButton.first().click()
  await page.screenshot({ path: path.join(outputDir, 'member-bookings.png'), fullPage: true })
})
await step('会员退出', logout)

await step('教练登录', async () => login('coach01'))
await step('教练课程图片和名单', async () => {
  await page.getByRole('heading', { name: '课程管理' }).waitFor()
  const courseRow = page.locator('.coach-course-row').first()
  await courseRow.waitFor()
  await assertImages('.coach-course-row img', 1)
  await courseRow.getByRole('button', { name: '学员名单' }).click()
  await page.locator('.el-dialog').waitFor({ state: 'visible' })
  const rosterRows = await page.locator('.el-dialog .el-table__body-wrapper tbody tr').count()
  const displayedCount = Number((await courseRow.locator('.course-count b').innerText()).split('/')[0].trim())
  if (displayedCount !== rosterRows) throw new Error(`预约数量 ${displayedCount} 与名单人数 ${rosterRows} 不一致`)
  await page.locator('.el-dialog__headerbtn').click()
})
await step('教练教学反馈', async () => {
  await menu('教学反馈', '教学反馈')
  await page.getByRole('button', { name: '刷新反馈' }).click()
  await page.locator('.feedback-card, .el-empty').first().waitFor()
  await page.screenshot({ path: path.join(outputDir, 'coach-feedback.png'), fullPage: true })
})
await step('教练退出', logout)

report.finishedAt = new Date().toISOString()
report.summary = { passed: report.steps.filter(item => item.status === 'PASS').length, failed: report.steps.filter(item => item.status === 'FAIL').length, total: report.steps.length }
await writeFile(path.join(outputDir, 'report.json'), JSON.stringify(report, null, 2), 'utf8')
await browser.close()

console.log(JSON.stringify(report.summary))
for (const item of report.steps) console.log(`${item.status} ${item.name}${item.error ? `: ${item.error}` : ''}`)
