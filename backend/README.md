# 后端服务（Spring Boot）

健身房会员管理系统的服务端，提供 REST API、JWT 鉴权和数据库迁移。完整项目说明见[根目录 README](../README.md)。

## 运行要求

- JDK 25
- MySQL 8.x

## 启动

中间件可用仓库根目录的 `docker compose up -d` 拉起，也可指向已有的 MySQL。

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

启动成功后：`GET http://localhost:8080/api/system/ping`。

## 配置

`src/main/resources/application.yml` 中的每一项都支持环境变量覆盖，默认值对应仓库自带的 compose 文件，仅供本地开发。

```bash
GYM_DB_URL=jdbc:mysql://localhost:3306/gym_management
GYM_DB_USERNAME=root
GYM_DB_PASSWORD=123456
GYM_SERVER_PORT=8080
GYM_JWT_SECRET=<生产环境请注入随机值>
GYM_JWT_EXPIRATION=7200
```

`spring.jpa.hibernate.ddl-auto` 为 `validate`，表结构只由 Flyway 迁移脚本决定，JPA 不会自动改表。

## 数据库迁移

`src/main/resources/db/migration/` 下按版本顺序执行：

| 版本 | 内容 |
|---|---|
| V1 | 系统用户表 |
| V2 | 会员档案与会员卡表 |
| V3 | 教练、课程、排课表 |
| V4 | 课程预约表 |
| V5 | 课程评价表 |
| V6 | 会员卡余额字段 |
| V7 | 会员住址字段 |

新增字段请追加 `V8__xxx.sql`，不要修改已执行过的版本。

## 演示数据

```bash
mysql -uroot -p gym_management < scripts/seed-demo.sql
```

包含 80 名会员、10 名教练、5 种会员卡、12 门课程、60 节排课与约 240 条预约/签到记录，脚本使用 `INSERT IGNORE`，可重复执行。

`scripts/generate-seed.mjs` 是这批数据的生成脚本，改完参数重跑即可产出新的 SQL。

## 接口速查

认证

```
POST /api/auth/register     {"username":"member01","password":"Password123"}
POST /api/auth/login        返回 data.token
GET  /api/profile           当前登录用户
```

带 Token 访问：`Authorization: Bearer <token>`。注册接口只会创建 `MEMBER` 角色，教练与管理员账号由管理端创建。

会员

```
GET  /api/member/profile
GET  /api/member/cards
GET  /api/courses/schedules
POST /api/member/bookings/schedules/{scheduleId}
DELETE /api/member/bookings/{bookingId}
```

教练

```
GET  /api/coach/courses
GET  /api/coach/schedules/{scheduleId}/bookings
POST /api/coach/bookings/{bookingId}/attendance
```

管理端

```
/api/admin/members          会员管理
/api/admin/coaches          教练管理
/api/admin/courses          课程与排课
/api/admin/membership       卡种与发卡
/api/admin/bookings         预约总览
/api/admin/dashboard        经营看板
```

权限规则：`/api/auth/**` 与 `/api/system/ping` 匿名放行，`/api/admin/**` 需 `ADMIN`，`/api/coach/**` 需 `COACH` 或 `ADMIN`，其余接口需登录。

## 构建

```bash
./mvnw clean package           # 产出 target/gym-management-system-0.0.1-SNAPSHOT.jar
java -jar target/gym-management-system-0.0.1-SNAPSHOT.jar
```
