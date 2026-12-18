# 智慧校园运动会一体化管理系统

> 演示路线 · 运动员报名 → 管理员审核 → 裁判录分。新版需要独立初始化数据库。

**全栈开发** · Java 21 · Spring Boot 3.2.5 · Spring Data JPA · MySQL 8 · Vue 3 · TypeScript · ECharts

一场运动会涉及三个视角。运动员想知道能报什么、是否通过，裁判需要处理名单和成绩，管理员则关心项目报名分布。系统用一条报名记录串起三种操作，保留从项目到成绩的查询路径。

[角色演示](#角色演示) · [数据设计](#数据设计) · [本地启动](#本地启动) · [接口速查](#接口速查)

![管理员仪表盘展示用户、项目、报名总数和项目分布](docs/dashboard.png)

*原项目演示数据。柱状图用于比较不同项目的报名量，右侧列出近期运动会。*

## 角色演示

| 顺序 | 登录账号 | 建议操作 | 观察点 |
| --- | --- | --- | --- |
| 1 | `admin` | 创建一场当前可报名的运动会，添加个人项目 | 记录项目名和报名人数 |
| 2 | `athlete1` | 选择符合条件的项目，提交一次报名 | 查看待审核状态，尝试重复报名 |
| 3 | `admin` | 在报名管理中按项目筛选并审核 | 查看审核结果与报名名单 |
| 4 | `judge1` | 查看裁判工作台，进入负责的项目 | 区分待审核名单与成绩录入页面 |
| 5 | `athlete1` | 重新登录查看报名状态和已有成绩 | 核对运动会、项目和运动员是否匹配 |

![裁判工作台展示分配项目和待审核人数](docs/judge.png)

原始样例赛事日期为 2024 年，适合查看历史数据。演示新报名时请设置有效的报名时间。裁判项目页按已通过的报名记录统计人数。报名审核列表请求失败时会清空列表，请恢复连接后重新查询。

## 数据设计

```mermaid
erDiagram
 SPORTS_MEETS ||--o{ EVENTS : includes
 EVENT_TYPES ||--o{ EVENTS : categorizes
 USERS ||--o{ REGISTRATIONS : submits
 EVENTS ||--o{ REGISTRATIONS : receives
 REGISTRATIONS ||--o{ RESULTS : records
```

**如何避免重复报名** [报名控制器](backend/src/main/java/com/sports/meet/backend/controller/RegistrationController.java)先检查用户和项目，再判断是否已经报名。[初始化脚本](database/new_init.sql)还为 `event_id` 与 `user_id` 设置联合唯一约束。两次请求即使通过了前置查询，数据库也会阻止同一组合重复写入。

**如何追踪一条成绩** 成绩通过 `registration_id` 关联报名记录。先从报名定位参赛者和具体项目，再由项目找到运动会。不同届次即使都有百米赛，也能按项目 ID 区分。

**如何查看审核队列** [报名服务](backend/src/main/java/com/sports/meet/backend/service/RegistrationService.java)支持按运动会、项目和状态筛选，分页返回列表。界面分别位于[管理端](frontend/src/views/Admin)、[运动员端](frontend/src/views/Athlete)和[裁判端](frontend/src/views/Judge)。

## 本地启动

准备 JDK 21、Maven、MySQL 8 和 Node.js 22.12+。以下命令适用于 Windows PowerShell，两个终端都从仓库根目录开始。

### 1. 初始化独立演示库

在 MySQL 客户端打开并执行 [database/new_init.sql](database/new_init.sql)。脚本会创建 `sports_meet`、数据表和演示记录。请使用没有同名库的独立实例。若同名库已存在，请停止导入，避免混入旧数据。

### 2. 启动后端

[数据库连接配置](backend/src/main/resources/application.yml)默认连接 localhost 的 3306 端口。在当前终端输入拥有演示库访问权限的 MySQL 用户和密码。

```powershell
$env:DB_USER = Read-Host "MySQL user"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
Set-Location backend
mvn spring-boot:run
```

后端启动后监听 5298 端口。数据库凭据仅在当前会话中使用，和下方演示账号分开。

### 前端启动

另开一个 PowerShell 终端，从仓库根目录执行以下命令。

```powershell
Set-Location frontend
npm ci
npm run dev
```

打开 Vite 输出的本地地址，通常为 http://localhost:5173/ 。

三个角色的演示密码均为 `DemoOnly-2026`。演示库使用独立随机盐的 PBKDF2-HMAC-SHA256 摘要，请在空白实例中导入新版脚本。旧版明文库不兼容，请保留原库。请勿录入真实学生信息或使用常用密码。

## 登录与权限边界

登录成功后返回有效期一小时的签名 JWT。前端在当前标签页保存凭证，并通过 Vite 代理发送 Bearer 请求。服务每次启动生成新的签名密钥，重启后需要重新登录。登出只清除当前会话，已签发的令牌会在过期时失效。

| 身份 | 操作范围 |
| --- | --- |
| 运动员 | 报名、取消本人待审报名、查询自己的成绩 |
| 裁判 | 审核报名和录入成绩，当前权限按角色划分，未细分到单个项目 |
| 管理员 | 维护用户、赛事、项目和审批数据 |

[访问控制](backend/src/main/java/com/sports/meet/backend/config/AccessConfig.java)与[密码校验](backend/src/main/java/com/sports/meet/backend/service/UserService.java)在后端执行。演示账号公开，服务仅用于本地展示。

## 接口速查

| 请求 | 作用 |
| --- | --- |
| `POST /api/auth/login` | 用户登录 |
| `GET /api/registrations/check/{userId}/{eventId}` | 查询是否已报名 |
| `POST /api/registrations` | 创建报名记录 |
| `PUT /api/admin/registrations/{id}/approve` | 通过指定报名 |
| `PUT /api/admin/registrations/{id}/reject` | 拒绝指定报名 |
| `GET /api/admin/stats` | 获取管理端统计 |

**排查提示** 若页面可以打开但列表无法更新，请先核对 [Vite 代理](frontend/vite.config.ts)与后端端口，再检查 MySQL 连接。可用下方只读查询对照最近的报名记录。

```sql
SELECT id, event_id, user_id, status
FROM sports_meet.registrations
ORDER BY id DESC
LIMIT 10;
```

**功能边界** [AIService](backend/src/main/java/com/sports/meet/backend/service/AIService.java)使用预设问答与固定回复。演示重点是报名、审核、成绩和统计，智能问答展示交互流程。
