import { chromium } from 'file:///C:/Users/24267/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/.pnpm/playwright@1.61.1/node_modules/playwright/index.mjs'
import path from 'node:path'

const browser = await chromium.launch({ executablePath: 'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe', headless: true })
const page = await browser.newPage({ viewport: { width: 1440, height: 1000 } })
try {
  await page.goto(process.env.GYM_UI_URL || 'http://127.0.0.1:4173', { waitUntil: 'networkidle' })
  const logo = page.locator('.brand-mark img').first()
  await logo.waitFor()
  const loaded = await logo.evaluate(image => image.complete && image.naturalWidth > 0)
  if (!loaded) throw new Error('Logo image did not load')
  const faviconStatus = await page.request.get(new URL('/favicon.png', page.url()).href)
  if (!faviconStatus.ok()) throw new Error(`Favicon returned ${faviconStatus.status()}`)
  await page.screenshot({ path: path.resolve('ui-test-artifacts/login-with-logo.png'), fullPage: true })
  console.log('PASS logo and favicon loaded')
} finally {
  await browser.close()
}
