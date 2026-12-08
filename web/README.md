# 前端（Vue 3 + Vite）

健身房会员管理系统的单页应用，按角色切换工作台。完整项目说明见[根目录 README](../README.md)。

## 运行要求

- Node.js 20+
- 后端服务运行在 `http://localhost:8080`

## 启动

```bash
npm install
npm run dev        # 默认 http://localhost:5173
npm run build      # 产物在 dist/
npm run preview
```

接口地址默认 `http://localhost:8080/api`，可通过环境变量覆盖：

```bash
VITE_API_BASE_URL=http://127.0.0.1:8080/api
```

## 结构

```
src/
├── main.js                    入口，挂载 Element Plus 与 ECharts
├── api.js                     axios 实例，注入 JWT、统一错误处理
├── App.vue                    布局、登录态、路由视图、经营看板图表
├── style.css                  全局样式与主题变量
├── image-enhancements.css     图片裁切与装饰
└── components/
    ├── AdminMemberWorkspace.vue   会员检索、冻结、详情
    ├── AdminBookingWorkspace.vue  预约总览与异常处理
    ├── CoachWorkspace.vue         教练课表、学员名单、签到
    └── MemberWorkspace.vue        会员档案、会员卡、课程预约
```

## 图表

ECharts 按需引入（`echarts/core` + `BarChart` / `LineChart` + `CanvasRenderer`），只打包实际用到的图表与组件，用于会员增长与预约量的 7 日趋势。

## 登录与调试

后端未启动时，用 `admin / password` 登录会进入演示模式，页面展示一组静态统计；后端启动后刷新即读取真实接口。

演示账号见根目录 README。

## 冒烟脚本

`scripts/` 下有三个基于浏览器自动化的检查脚本，需要前端已运行：

```bash
node scripts/ui-smoke-test.mjs
node scripts/logo-smoke-test.mjs
node scripts/schedule-detail-smoke-test.mjs
```
