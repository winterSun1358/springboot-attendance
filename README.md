# 企业员工考勤管理系统

> 基于 Spring Boot 3 + Vue 3 的前后端分离考勤管理系统，支持员工签到签退、请假审批、考勤统计与 Excel 报表导出。

GitHub 仓库：https://github.com/winterSun1358/springboot-attendance

---

## 目录

- [项目概述](#项目概述)
- [技术栈](#技术栈)
- [功能特性](#功能特性)
- [项目结构](#项目结构)
- [快速启动（本地）](#快速启动本地)
- [快速启动（Docker 一键部署）](#快速启动-docker-一键部署)
- [API 文档 (Swagger)](#api-文档-swagger)
- [测试](#测试)
- [API 接口一览](#api-接口一览)
- [常见问题](#常见问题)

---

## 项目概述

本系统是一个面向中小企业的员工考勤管理解决方案，提供从打卡签到到请假审批再到数据统计的全流程功能。

**适用场景：**
- 企业日常员工考勤管理
- 请假流程电子化审批
- 月度/季度/年度考勤数据统计与导出

**系统角色：**

| 角色 | 权限 |
|------|------|
| **普通员工（USER）** | 打卡签到/签退、请假申请、查看个人考勤记录、导出个人报表、修改密码 |
| **管理员（ADMIN）** | 审批请假申请、查看全体员工考勤统计、导出全员报表、管理员工列表 |

---

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.5.8 | 应用基础框架 |
| Spring Security | — | 认证与授权（JWT 无状态） |
| Spring Data JPA | — | ORM 数据持久化 |
| MySQL | 8.x | 关系型数据库 |
| jjwt | 0.11.5 | JSON Web Token 生成与校验 |
| Apache POI | 5.4.0 | Excel 报表导出 |
| SpringDoc OpenAPI | 2.8.6 | API 文档（Swagger UI） |
| Lombok | — | 简化代码 |
| Java | 21 | 运行环境 |
| Maven | — | 构建工具 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.x | 渐进式前端框架 |
| Vite | 7.x | 前端构建工具（含开发代理） |
| Vue Router | 4.x | 前端路由 |
| Pinia | 3.x | 状态管理 |
| Element Plus | 2.x | UI 组件库 |
| Axios | — | HTTP 请求封装 |

### 部署

| 技术 | 用途 |
|------|------|
| Docker | 容器化部署 |
| Docker Compose | 多容器编排（MySQL + 后端 + 前端） |
| Nginx | 前端静态文件服务 + API 反向代理 |

---

## 功能特性

### 员工端

- **📌 签到签退**
  - 上班打卡（WORK_IN）
  - 下班打卡（WORK_OUT）
  - 防重复打卡校验
  - 需先完成上班打卡才能下班打卡
  - 历史打卡记录查询与日期筛选

- **📋 请假申请**
  - 选择请假类型（事假/病假/年假/其他）
  - 选择起止日期（含日期校验）
  - 填写理由与备注
  - 查看申请记录与审批状态

- **📊 考勤报表**
  - 选择日期范围查看考勤明细
  - 导出个人考勤 Excel

- **👤 个人中心**
  - 查看基本信息
  - 本月考勤摘要（出勤天数/请假次数/总工时）
  - 修改密码

### 管理端

- **✅ 请假审批**
  - 查看待审批列表（含申请人姓名）
  - 通过/拒绝操作（拒绝时必填原因）
  - 实时刷新

- **📈 考勤统计**
  - 按月度查看全员出勤统计
  - 出勤天数、总工时、日均工时排序

- **📤 报表导出**
  - 月度/季度/年度全员考勤 Excel
  - 每个员工独立 Sheet + 汇总 Sheet

- **👥 员工管理**
  - 查看所有员工列表
  - 查看指定员工的打卡明细

---

## 项目结构

```
attendance-system/
├── attendance/                      # 后端 Spring Boot 项目
│   ├── Dockerfile                   # 后端容器化构建
│   ├── pom.xml                      # Maven 构建配置
│   └── src/
│       ├── main/java/.../
│       │   ├── config/
│       │   │   ├── SecurityConfig.java    # Spring Security 配置
│       │   │   └── OpenApiConfig.java     # Swagger/OpenAPI 配置
│       │   ├── controller/               # REST 控制器层
│       │   ├── dto/                      # 数据传输对象
│       │   ├── entity/                   # JPA 实体
│       │   ├── enums/                    # 枚举
│       │   ├── exception/               # 全局异常处理
│       │   ├── repository/              # 数据访问层
│       │   ├── service/                 # 业务逻辑层
│       │   └── util/                    # 工具类（JWT）
│       ├── main/resources/
│       │   ├── application.properties   # 应用配置
│       │   ├── init.sql                 # 数据库初始化脚本
│       │   └── logback-spring.xml       # 日志配置
│       └── test/java/.../              # 单元测试 & 集成测试
│           ├── service/
│           ├── controller/
│           └── util/
│
├── attendance-vue/                   # 前端 Vue 3 项目
│   ├── Dockerfile                    # 前端容器化构建
│   ├── nginx.conf                    # Nginx 反向代理配置
│   ├── vite.config.js                # Vite 配置（含开发代理）
│   └── src/
│       ├── App.vue                   # 根组件
│       ├── main.js                   # 应用入口
│       ├── router/                   # 路由
│       ├── store/                    # Pinia 状态管理
│       ├── utils/request.js          # Axios 请求封装
│       └── views/                    # 页面组件
│
├── docker-compose.yml               # Docker 编排（一键启动）
├── .gitignore
└── README.md
```

---

## 快速启动（本地）

### 环境要求

| 软件 | 版本 |
|------|------|
| JDK | ≥ 21 |
| Maven | ≥ 3.9 |
| MySQL | ≥ 8.0 |
| Node.js | ≥ 18 |

### 1. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS attendance
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
```

### 2. 修改数据库配置

编辑 `attendance/src/main/resources/application.properties`，修改为你的数据库密码。

### 3. 启动后端

```bash
cd attendance
./mvnw spring-boot:run
```

### 4. 启动前端

```bash
cd attendance-vue
npm install
npm run dev
```

### 5. 访问系统

浏览器打开 `http://localhost:5173`

---

## 快速启动（Docker 一键部署）

无需安装 JDK、Node.js、MySQL，只需 Docker 即可一键启动。

### 前置要求

- Docker Engine ≥ 24.0
- Docker Compose ≥ 2.20

### 启动

```bash
# 在项目根目录执行
docker compose up -d
```

等待镜像构建完成（首次约 3-5 分钟），然后访问：

- **前端页面：** http://localhost
- **Swagger API 文档：** http://localhost:8080/swagger-ui.html

### 停止

```bash
docker compose down
```

### 清空数据（重置数据库）

```bash
docker compose down -v
```

---

## API 文档 (Swagger)

项目集成了 **SpringDoc OpenAPI**，启动后可通过以下地址查看在线 API 文档：

| 地址 | 说明 |
|------|------|
| `http://localhost:8080/swagger-ui.html` | Swagger UI 交互式文档 |
| `http://localhost:8080/v3/api-docs` | OpenAPI JSON 格式 |

Swagger UI 中可以直接测试每个接口的请求与响应。

---

## 测试

### 运行测试

```bash
cd attendance
mvn test
```

测试使用 **H2 内存数据库**，无需连接 MySQL，可在无网络环境下运行。

### 测试覆盖

| 测试类 | 类型 | 测试内容 |
|--------|------|---------|
| `UserServiceTest` | 单元测试 | 用户查询、注册、密码编码 |
| `CheckInServiceTest` | 单元测试 | 上班打卡、防重复、下班前置校验 |
| `LeaveServiceTest` | 单元测试 | 请假提交、审批通过/拒绝、待审批列表用户名关联 |
| `JwtUtilTest` | 单元测试 | Token 生成、验证、解析、完整流程 |
| `AuthControllerTest` | 集成测试 | 登录认证、参数校验 |
| `AttendanceApplicationTests` | 集成测试 | 上下文加载、用户 CRUD |

---

## API 接口一览

| 请求方式 | 路径 | 说明 | 权限 |
|---------|------|------|------|
| POST | `/api/auth/register` | 用户注册 | 公开 |
| POST | `/api/auth/login` | 用户登录 | 公开 |
| GET | `/api/auth/getUserInfo` | 获取用户信息 | 公开 |
| POST | `/api/checkin` | 打卡（上班/下班） | USER |
| GET | `/api/checkin` | 查询打卡记录 | USER |
| GET | `/api/user/info` | 获取当前用户信息 | USER |
| PUT | `/api/user/password` | 修改密码 | USER |
| POST | `/api/leave` | 提交请假申请 | USER |
| GET | `/api/leave` | 查询个人请假记录 | USER |
| GET | `/api/report/checkin/excel` | 导出个人考勤 Excel | USER |
| GET | `/api/admin/employees` | 获取员工列表 | ADMIN |
| GET | `/api/admin/employees/{id}/checkins` | 查看员工打卡记录 | ADMIN |
| GET | `/api/admin/attendance/stats` | 月度考勤统计 | ADMIN |
| GET | `/api/admin/attendance/export` | 导出全员考勤 Excel | ADMIN |
| GET | `/api/leave/pending` | 待审批列表 | ADMIN |
| PUT | `/api/leave/{id}/approve` | 审批请假 | ADMIN |

> 受保护的接口需要在请求头携带 `Authorization: Bearer <token>`。

---

## 常见问题

### Q1: 启动后端报 "数据库连接失败"

**原因：** MySQL 未启动或配置不正确。

**解决：** 检查 MySQL 服务是否运行，确认 `application.properties` 中的用户名和密码，确认 `attendance` 数据库已创建。

### Q2: 前端请求接口报 401

**原因：** Token 无效/过期，或未正确携带。

**解决：** 重新登录获取新 Token，确认请求头携带 `Authorization: Bearer <token>`。

### Q3: Docker 构建失败

**原因：** 端口冲突或权限不足。

**解决：** 确保 80、3307、8080 端口未被占用，或在 `docker-compose.yml` 中修改端口映射。

### Q4: Docker 如何查看日志？

```bash
docker compose logs -f backend    # 后端日志
docker compose logs -f frontend   # 前端日志
docker compose logs -f mysql      # 数据库日志
```
