# 企业员工考勤管理系统

> 基于 Spring Boot 3 + Vue 3 的前后端分离考勤管理系统，支持员工签到签退、请假审批、考勤统计与 Excel 报表导出。

---

## 目录

- [项目概述](#项目概述)
- [项目版本](#项目版本)
- [技术栈](#技术栈)
- [功能特性](#功能特性)
- [项目结构](#项目结构)
- [运行前准备](#运行前准备)
- [快速启动](#快速启动)
- [运行项目](#运行项目)
- [访问系统](#访问系统)
- [接口文档](#接口文档)
- [常见问题](#常见问题)
- [许可证](#许可证)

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

## 项目版本

| 组件 | 版本 |
|------|------|
| 后端 (attendance) | `v1.0.0` |
| 前端 (attendance-vue) | `v1.0.0` |
| Spring Boot | `3.5.8` |
| Java | `21` |
| Vue | `3.x` |
| Vite | `6.x` |
| MySQL | `8.x` |
| Node.js | `≥ 18.x` |

---

## 技术栈

### 后端

| 技术 | 用途 |
|------|------|
| **Spring Boot 3.5.8** | 应用基础框架 |
| **Spring Security** | 认证与授权（JWT 无状态） |
| **Spring Data JPA** | ORM 数据持久化 |
| **MySQL 8.x** | 关系型数据库 |
| **jjwt (0.11.5)** | JSON Web Token 生成与校验 |
| **Apache POI (5.4.0)** | Excel 报表导出 |
| **Lombok** | 简化实体类代码 |
| **Maven** | 构建与依赖管理 |

### 前端

| 技术 | 用途 |
|------|------|
| **Vue 3** | 渐进式前端框架 |
| **Vite** | 前端构建工具 |
| **Vue Router** | 前端路由管理 |
| **Pinia** | 状态管理 |
| **Element Plus** | UI 组件库 |
| **Axios** | HTTP 请求封装 |

---

## 功能特性

### 员工端

- **📌 签到签退**
  - 上班打卡（WORK_IN）
  - 下班打卡（WORK_OUT）
  - 防重复打卡校验
  - 历史打卡记录查询与筛选

- **📋 请假申请**
  - 选择请假类型（事假/病假/年假/其他）
  - 选择起止日期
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
  - 通过/拒绝操作
  - 填写审批备注

- **📈 考勤统计**
  - 按月度查看全员出勤统计
  - 出勤天数、总工时、日均工时排名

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
│   ├── src/main/java/.../
│   │   ├── config/
│   │   │   └── SecurityConfig.java      # Spring Security 安全配置
│   │   ├── controller/
│   │   │   ├── AuthController.java      # 认证接口（登录/注册）
│   │   │   ├── CheckInController.java   # 打卡接口
│   │   │   ├── LeaveController.java     # 请假接口
│   │   │   ├── ReportController.java    # 个人报表导出接口
│   │   │   ├── UserController.java      # 用户信息接口
│   │   │   └── AdminController.java     # 管理员接口
│   │   ├── dto/
│   │   │   ├── LoginDto.java            # 登录请求 DTO
│   │   │   ├── LeaveAskDto.java         # 请假请求 DTO
│   │   │   ├── CheckInExcelDTO.java     # Excel 导出 DTO
│   │   │   └── EmployeeStatsDTO.java    # 员工统计 DTO
│   │   ├── entity/
│   │   │   ├── User.java                # 用户实体
│   │   │   ├── CheckIn.java             # 打卡记录实体
│   │   │   ├── CheckInType.java         # 打卡类型枚举
│   │   │   └── Leave.java              # 请假记录实体
│   │   ├── enums/
│   │   │   └── LeaveStatus.java         # 请假状态枚举
│   │   ├── exception/
│   │   │   ├── BusinessException.java   # 业务异常类
│   │   │   └── GlobalExceptionHandler.java # 全局异常处理
│   │   ├── repository/                  # 数据访问层（JPA Repository）
│   │   ├── service/                     # 业务逻辑层
│   │   └── util/
│   │       ├── JwtUtil.java            # JWT 工具类
│   │       └── JwtFilter.java          # JWT 请求过滤器
│   ├── src/main/resources/
│   │   └── application.properties       # 应用配置文件
│   └── pom.xml                          # Maven 构建文件
│
├── attendance-vue/                    # 前端 Vue 3 项目
│   ├── src/
│   │   ├── App.vue                       # 根组件
│   │   ├── main.js                       # 应用入口
│   │   ├── router/index.js               # 路由配置
│   │   ├── store/user.js                 # 用户状态管理（Pinia）
│   │   ├── utils/request.js              # Axios 请求封装
│   │   └── views/
│   │       ├── Login.vue                 # 登录页
│   │       ├── Register.vue              # 注册页
│   │       ├── Layout.vue                # 员工端布局
│   │       ├── CheckIn.vue               # 打卡页面
│   │       ├── LeaveApply.vue            # 请假申请页
│   │       ├── AttendanceReport.vue      # 考勤报表页
│   │       ├── Profile.vue               # 个人中心页
│   │       ├── AdminLayout.vue           # 管理端布局
│   │       ├── EmployeeList.vue          # 员工管理页
│   │       ├── AttendanceStats.vue       # 考勤统计页
│   │       ├── AdminApproval.vue         # 审批管理页
│   │       └── ReportExport.vue          # 报表导出页
│   └── package.json                      # 依赖配置文件
│
├── .gitignore                         # Git 忽略规则
└── README.md                          # 项目文档（本文件）
```

---

## 运行前准备

### 1. 环境要求

确保本地已安装以下软件：

| 软件 | 版本要求 | 验证命令 |
|------|---------|---------|
| JDK | ≥ 21 | `java -version` |
| Maven | ≥ 3.9 | `mvn -version` |
| MySQL | ≥ 8.0 | `mysql --version` |
| Node.js | ≥ 18 | `node --version` |
| npm 或 yarn | ≥ 9 | `npm --version` |

### 2. 创建数据库

登录 MySQL 并执行：

```sql
CREATE DATABASE IF NOT EXISTS attendance
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
```

> ⚠️ **注意：** 数据库字符集必须使用 `utf8mb4`，否则部分功能可能出现乱码。

### 3. 修改数据库配置

编辑 `attendance/src/main/resources/application.properties`，根据你的 MySQL 配置修改：

```properties
spring.datasource.username=root          # 你的 MySQL 用户名
spring.datasource.password=123456        # 你的 MySQL 密码
```

### 4. 安装前端依赖

```bash
cd attendance-vue
npm install
```

> 如果安装速度慢，可以换国内镜像源：`npm config set registry https://registry.npmmirror.com`

### 5. 确认后端端口未被占用

```bash
# 查看 8080 端口是否被占用（Windows）
netstat -ano | findstr :8080
# 查看 8080 端口是否被占用（macOS/Linux）
lsof -i :8080
```

如需修改端口，编辑 `application.properties` 中的 `server.port`。

---

## 快速启动

### 一键启动（需要两个终端）

#### 终端 1 — 启动后端

```bash
# 方法一：使用 Maven Wrapper（推荐）
cd attendance
./mvnw spring-boot:run

# 方法二：编译打包后运行
cd attendance
mvn clean package -DskipTests
java -jar target/attendance-0.0.1-SNAPSHOT.jar
```

**启动成功标志：**
```
Tomcat started on port(s): 8080 (http)
Started AttendanceApplication in X.XX seconds
```

#### 终端 2 — 启动前端

```bash
cd attendance-vue
npm run dev
```

**启动成功标志：**
```
VITE v6.x  ready in xxx ms
  ➜  Local:   http://localhost:5173/
```

---

## 访问系统

启动成功后，打开浏览器访问：

| 页面 | 地址 | 说明 |
|------|------|------|
| 登录页 | `http://localhost:5173/login` | 默认入口 |
| 注册页 | `http://localhost:5173/register` | 首次使用需注册 |

### 快速体验流程

1. **注册账号** — 打开注册页，创建账号（可选角色：普通员工 / 管理员）
2. **登录系统** — 使用注册的账号登录
3. **打卡测试** — 在打卡页面进行上班/下班打卡
4. **请假测试** — 提交请假申请
5. **管理员审批** — 使用管理员账号登录，在审批中心处理请假申请
6. **查看报表** — 查看考勤统计并导出 Excel

---

## API 接口一览

| 请求方式 | 路径 | 说明 | 权限 |
|---------|------|------|------|
| POST | `/api/auth/register` | 用户注册 | 无需登录 |
| POST | `/api/auth/login` | 用户登录 | 无需登录 |
| GET | `/api/auth/getUserInfo` | 获取用户信息 | 无需登录 |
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

> 所有受保护的接口需要在请求头携带 `Authorization: Bearer <token>`。

---

## 常见问题

### Q1: 启动后端报 "数据库连接失败"

**原因：** MySQL 未启动或配置不正确。

**解决：**
1. 确认 MySQL 服务已启动
2. 检查 `application.properties` 中的用户名和密码是否正确
3. 确认 `attendance` 数据库已创建
4. 检查 MySQL 端口是否为 3306，或被防火墙拦截

### Q2: 前端打不开，页面空白

**原因：** 前端开发服务器未启动或启动失败。

**解决：**
1. 确认在 `attendance-vue` 目录下执行了 `npm install`
2. 确认 Node.js 版本 ≥ 18
3. 尝试删除 `node_modules` 后重新 `npm install`

### Q3: 接口返回 401 未授权

**原因：** Token 无效或过期（默认有效期 1 天），或请求头未携带 Token。

**解决：**
1. 重新登录获取新 Token
2. 检查请求头是否携带了 `Authorization: Bearer <token>`

### Q4: 打卡提示 "重复打卡"

**原因：** 今日已经打过该类型的卡（上班/下班各限一次）。

**解决：** 每人每天只能打一次上班卡和一次下班卡，不可重复。

### Q5: 请假日期无法选择当天

**说明：** 系统允许选择当天作为开始日期，禁选的仅限过去的日期。

### Q6: 端口被占用

**解决：**
- 后端默认 8080 端口被占用：修改 `application.properties` 中 `server.port`
- 前端默认 5173 端口被占用：Vite 会自动尝试下一个可用端口，或在 `vite.config.js` 中设置 `server.port`

### Q7: 前端请求后端报跨域错误

**原因：** 前端地址不在后端 CORS 白名单中。

**解决：**
编辑 `SecurityConfig.java` 中的 `corsConfigurationSource()` 方法，将前端地址添加到 `setAllowedOrigins` 列表中。

---

## 许可证

本项目仅供学习交流使用。
