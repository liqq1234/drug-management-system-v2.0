# 智慧药店管理系统 (Drug Management System)

这是一个基于 **Spring Boot 3** 和 **Vue 3** 开发的智慧药店管理系统。系统分为**管理后台**和**移动端商城**两部分，涵盖了药品档案管理、多库位库存管理、库存调拨、线下收银以及线上商城购药等核心业务流程。

---

## 🚀 核心功能展示

### 1. 管理后台 (Admin Dashboard)

- **首页概览**：统计药店经营数据、库存偏低预警、近 7 日销售趋势。
- **药品档案**：维护药品基本信息、分类（中药、西药、器械等）、规格、价格等。
- **库存管理**：支持多库位（主库房、中心药房）实时库存统计，查看特定批次的保质期及数量。
- **库存调拨**：支持在不同库位间进行药品调拨（例如从“主库房”调配至“中心药房”）。
- **收银结算 (POS)**：线下窗口扫码/拼音搜药，快速完成销售与库存实时扣减。
- **商城订单管理**：处理来自移动端用户下的订单，流转状态（确认、配药完成/扣库、取消）。

### 2. 移动端商城 (Mobile Shop)

- **药品搜索**：按分类或名称快速寻找所需药品。
- **购物车**：支持添加、修改数量及选中结算。
- **订单系统**：在线下单，支持选择送货上门或到店自取，实时查看订单进度。

---

## 🛠 技术栈

### 后端 (drug-core-server)

- **核心框架**：Spring Boot 3.2+
- **持久层**：MyBatis-Plus
- **数据库**：MySQL 8.0+
- **安全认证**：Spring Security + JWT (无状态认证)
- **文档工具**：Knife4j (Swagger)
- **构建工具**：Maven 3.8+

### 前端 (drug-management-ui)

- **核心框架**：Vue 3 (Composition API)
- **UI 组件库**：Element Plus
- **路由/状态**：Vue Router + Vite
- **图标库**：Element Plus Icons
- **网络请求**：Axios

---

## 📦 环境准备

在开始部署前，请确保您的开发电脑已安装以下软件：

1. **JDK 17+** (推荐 17 或 21)
2. **Node.js 18+** (推荐 20)
3. **MySQL 8.0+**
4. **Maven 3.8+**
5. **IDE**：推荐 IntelliJ IDEA + VS Code

---

## 📖 部署步骤

### 1. 数据库准备

1. 登录 MySQL 数据库：
   ```sql
   CREATE DATABASE IF NOT EXISTS drug_v2 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. 运行初始化脚本：执行 `drug-core-server/db/init.sql`。
   > 该脚本包含完整的表结构、初始化角色、库位信息以及 15 种常用的演示药品及库存数据。
   >

### 2. 后端启动 (Spring Boot)

1. 进入后端目录：`cd drug-core-server`
2. 修改配置文件：打开 `src/main/resources/application.yml`，修改 `spring.datasource` 下的数据库连接地址、用户名和密码。
3. 编译并运行：
   - 使用 IDEA 直接运行 `DrugApplication` 主类。
   - 或者使用命令行：`mvn clean install -DskipTests && java -jar target/*.jar`
   - **监听端口**：`8088`

### 3. 前端启动 (Vue 3)

1. 进入前端目录：`cd drug-management-ui`
2. 安装依赖：
   ```bash
   npm install
   ```
3. 运行项目：
   ```bash
   npm run dev
   ```
4. **访问地址**：`http://localhost:3000`

---

## 🔐 演示账号

| 账号类型             | 用户名    | 密码       | 对应功能                            |
| :------------------- | :-------- | :--------- | :---------------------------------- |
| **系统管理员** | `admin` | `123456` | 访问管理端后台，进行数据维护        |
| **普通用户**   | `user3` | `123456` | 访问 `/shop` 移动端商城，下单购药 |

---

## 📂 项目结构

```text
├── drug-core-server         # 后端 Spring Boot 源码
│   ├── db                   # 数据库初始化脚本 init.sql
│   └── src/main/java/com/drug
│       ├── config           # 安全/JWT/MyBatis 配置
│       ├── controller       # API 接口层
│       ├── entity           # 数据库实体
│       ├── mapper           # 数据持久层
│       ├── service          # 核心业务逻辑实现
│       └── utils            # 工具类 (Jwt/Crypto)
└── drug-management-ui       # 前端 Vue 3 源码
    ├── src/views            # 页面组件
    │   ├── shop             # 移动端商城页面
    │   └── order            # 订单管理页面
    ├── src/layout           # 整体布局 (Admin/Shop)
    └── vite.config.js       # 反向代理配置 (解决跨域)
```

---

## 📝 备注

- **Swagger 文档接入**：后端运行后可访问 `http://localhost:8088/doc.html` 查看自动化接口文档。
- **安全性说明**：系统中用户密码均采用了 `BCrypt` 加密存储，Token 采用 `Expiring JWT`。
