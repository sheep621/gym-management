import { chromium } from 'file:///C:/Users/24267/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/.pnpm/playwright@1.61.1/node_modules/playwright/index.mjs'
import path from 'node:path'

const browser = await chromium.launch({
  executablePath: 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
  headless: true,
})
const page = await browser.newPage({ viewport: { width: 1440, height: 1000 } })

try {
  await page.goto(process.env.GYM_UI_URL || 'http://127.0.0.1:4173', { waitUntil: 'networkidle' })
  await page.locator('.login-card input').nth(0).fill('admin')
  await page.locator('.login-card input').nth(1).fill('password')
  await page.getByRole('button', { name: '登录系统' }).click()
  await page.locator('.app-shell').waitFor()

  const schedulesResponse = page.waitForResponse(response =>
    response.url().includes('/api/courses/schedules') && response.request().method() === 'GET'
  )
  await page.getByRole('button', { name: '课程与排课' }).click()
  const response = await schedulesResponse
  if (!response.ok()) throw new Error(`Schedules API returned ${response.status()}`)

  const cards = page.locator('.course-card')
  if (await cards.count() < 1) throw new Error('No schedule cards rendered')
  await cards.first().getByRole('button', { name: '排课详情' }).click()

  const dialog = page.locator('.schedule-dialog')
  await dialog.waitFor()
  await page.waitForTimeout(500)
  const content = await dialog.innerText()
  for (const required of ['教练', '训练场地', '开始时间', '结束时间', '课程容量', '排课编号']) {
    if (!content.includes(required)) throw new Error(`Missing detail field: ${required}`)
  }
  if (/undefined|null/.test(content)) throw new Error('Schedule detail contains an empty value')

  const logo = page.locator('.side-brand .brand-mark img')
  const logoLoaded = await logo.evaluate(image => image.complete && image.naturalWidth > 0)
  if (!logoLoaded) throw new Error('Sidebar logo did not load')

  await page.screenshot({ path: path.resolve('ui-test-artifacts/schedule-detail-fixed.png'), fullPage: true })
  console.log(`PASS schedules=${await cards.count()} detail=complete logo=loaded`)
} finally {
  await browser.close()
}
