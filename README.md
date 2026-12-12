# 健身房会员管理系统

一套前后端分离的健身房业务管理系统，覆盖「会员 — 教练 — 管理员」三类角色的完整业务闭环：会员办卡与预约、教练排课与签到、管理员审核与经营看板。

后端 Spring Boot 4.1 单体分模块架构，前端 Vue 3 + Element Plus 单页应用，数据库版本由 Flyway 管理，鉴权走无状态 JWT。

- 后端：Java 25 · Spring Boot 4.1.0 · Spring Security · Spring Data JPA · Flyway · MySQL 8 · JJWT 0.13
- 前端：Vue 3.5 · Vite 8 · Element Plus 2.14 · ECharts 6 · Axios · Vue Router 5
- 规模：后端 93 个 Java 文件 / 3281 行，9 个业务模块，16 个 Controller，7 个 Flyway 迁移脚本

## 功能

### 会员端
- 手机号/用户名注册登录，JWT 续期与强制登出
- 会员档案维护（身高体重、紧急联系人、住址）
- 会员卡查看：卡类型、余额、有效期、状态（正常/冻结/过期）
- 课程浏览与预约、取消预约，查看个人预约记录
- 课后评价提交

### 教练端
- 我的课程与排课表查看
- 学员预约名单、课前签到（出勤记录）
- 授课评价查看

### 管理端
- 会员管理：检索、详情、状态冻结/启用
- 教练管理：账号开通、在职状态、课程分配
- 课程管理：课程增删改、排课（时间、容量、教练、场地）
- 会员卡类型与发卡管理（价格、时长、次数、余额）
- 预约总览与异常处理（超额、爽约）
- 经营看板：会员/教练总数、有效会员卡数、上架课程数、未来已发布排课数、今日预约与签到量，以及会员增长、预约量的 7 日趋势（ECharts 折线与柱状）

## 架构

```mermaid
flowchart LR
    subgraph 前端
        A[Vue 3 + Element Plus]
    end
    subgraph 后端
        B[JWT 鉴权过滤器]
        C[Controller 层<br/>16 个 REST 入口]
        D[Service 业务层<br/>9 个模块]
        E[Repository<br/>Spring Data JPA]
        F[Flyway 迁移]
    end
    G[(MySQL 8)]

    A -- Axios / JSON --> B
    B --> C --> D --> E --> G
    F -. 启动时校验表结构 .-> G
```

后端按业务域拆包，每个模块自带 `controller / service / repository / domain / dto`：

```
com.gym.management
├── common/          # 统一响应体 ApiResponse、全局异常处理
├── config/          # Security 无状态配置、JWT 过滤器
├── security/        # JWT 签发与解析
└── modules/
    ├── auth/        # 注册登录
    ├── member/      # 会员档案、会员卡
    ├── coach/       # 教练档案
    ├── course/      # 课程与排课
    ├── booking/     # 预约与签到
    ├── feedback/    # 课后评价
    ├── dashboard/   # 经营看板聚合查询
    ├── user/        # 系统用户与账号
    └── system/      # 健康检查
```

## 快速开始

### 方式一：Docker 起中间件（推荐）

```bash
docker compose up -d          # MySQL 8
```

### 方式二：本机已有 MySQL

```sql
CREATE DATABASE gym_management
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

### 启动后端

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

首次启动时 Flyway 会按 `V1` ~ `V7` 顺序建表。表结构由 `ddl-auto: validate` 校验，JPA 不会擅自改表。

连接信息全部支持环境变量覆盖，默认值仅用于本地开发：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `GYM_DB_URL` | `jdbc:mysql://localhost:3306/gym_management` | 数据库地址 |
| `GYM_DB_USERNAME` | `root` | 数据库账号 |
| `GYM_DB_PASSWORD` | `123456` | 数据库密码 |
| `GYM_SERVER_PORT` | `8080` | 服务端口 |
| `GYM_JWT_SECRET` | 内置开发密钥 | **生产必须替换** |
| `GYM_JWT_EXPIRATION` | `7200` | Token 有效期（秒） |

### 导入演示数据

`backend/scripts/seed-demo.sql` 提供一套可直接演示的数据：80 名会员、10 名教练、5 种会员卡、12 门课程、60 节排课，以及约 240 条预约与签到记录。脚本可重复执行（`INSERT IGNORE`）。

```bash
mysql -u root -p gym_management < backend/scripts/seed-demo.sql
```

### 启动前端

```bash
cd web
npm install
npm run dev
```

默认请求 `http://localhost:8080/api`，可通过 `VITE_API_BASE_URL` 覆盖。

### 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | `admin` | `password` |
| 会员 | `member001` ~ `member080` | `password` |
| 教练 | `coach01` ~ `coach10` | `password` |

> 演示数据的密码哈希是公开的弱口令，仅用于本地演示，切勿用于任何对外环境。

## 接口约定

统一响应体：

```json
{ "code": 0, "message": "ok", "data": { } }
```

鉴权规则集中在 `config/SecurityConfig`：

| 路径 | 权限 |
|---|---|
| `/api/auth/**`、`/api/system/ping`、`/actuator/health` | 匿名可访问 |
| `/api/admin/**` | `ADMIN` |
| `/api/coach/**` | `COACH` 或 `ADMIN` |
| 其余 `/api/member/**`、`/api/courses` 等 | 已登录 |

主要资源入口：

```
POST   /api/auth/register           注册
POST   /api/auth/login              登录，返回 JWT
GET    /api/member/profile          会员档案
GET    /api/member/cards            我的会员卡
GET    /api/member/bookings         我的预约
POST   /api/member/bookings         预约课程
GET    /api/courses                 可选课程列表
GET    /api/coach/courses           教练的课表
POST   /api/coach/attendance        签到
GET    /api/admin/dashboard         经营看板
GET    /api/admin/members           会员管理
GET    /api/admin/bookings          预约总览
```

## 数据模型

```
sys_user ──1:1── member_profile ──1:N── member_card ──N:1── membership_card_type
    │
    └──1:1── coach_profile ──1:N── course_schedule ──N:1── course
                                        │
                                        ├──1:N── course_booking
                                        └──1:N── course_feedback
```

`course_schedule.capacity` 是排课的容量上限。预约流程分三步：先按「同一会员是否已有非取消记录」去重，再用 `count(status = BOOKED)` 与 `capacity` 比较拦截超员，取消后允许 `rebook()` 重新占用同一节课。开课前 30 分钟内禁止取消。课程结束后由教练签到写入 `ATTENDED / ABSENT`，会员评价落到 `course_feedback`。

## 目录结构

```
gym-management/
├── backend/                 Spring Boot 服务
│   ├── src/main/java/       业务代码
│   ├── src/main/resources/
│   │   ├── application.yml  配置（支持环境变量覆盖）
│   │   └── db/migration/    Flyway V1~V7
│   └── scripts/             演示数据生成与 SQL
├── web/                     Vue 3 前端
│   ├── src/components/      管理员/教练/会员三类工作台
│   └── scripts/             UI 冒烟测试脚本
└── docker-compose.yml       MySQL
```

## 已知限制

- 预约的人数校验是「先 count 再 insert」，没有行锁或唯一约束兜底，多人同时抢同一节课仍可能超员。目前只在单机低并发场景验证过。
- 未做文件上传（教练头像、课程封面走外链）。
- 前端未做路由级懒加载拆分，构建产物为单 chunk。
- 单元测试覆盖集中在鉴权与预约流程，看板聚合查询无测试。

## License

MIT
