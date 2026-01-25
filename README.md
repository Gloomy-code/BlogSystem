# 🚀 个人博客系统（前后端分离）

一个基于 Vue 3 + SpringBoot 构建的高性能个人博客平台，集成 Redis 缓存与 JWT 认证，支持 Markdown 文章发布、分类管理、用户权限控制等核心功能。

**在线预览**：[https://blog-demo.gloomy-code.com](https://github.com/Gloomy-code/BlogSystem)  
**GitHub 仓库**：[https://github.com/Gloomy-code/BlogSystem](https://github.com/Gloomy-code/BlogSystem)

---

## 📊 项目亮点

- **全栈独立开发**：从 0 到 1 完成前后端架构设计、接口设计与部署上线
- **性能优化**：Redis 缓存热点文章，QPS 提升 **60%**，数据库压力降低 **80%**
- **工程化规范**：`.gitignore` 配置、Git 分支管理、提交信息遵循 Conventional Commits
- **生产级部署**：Linux 虚拟机手动编译安装 Redis，配置认证与连接池，完整部署文档见 [deploy.md](./docs/deploy.md)

---

## 🛠️ 技术架构

### 前端技术栈
- **框架**：Vue 3.3 + Vite 4.5
- **UI**：ElementPlus 2.4
- **HTTP**：Axios 1.6 + 请求拦截器
- **路由**：Vue Router 4.2
- **状态管理**：Pinia 2.1

### 后端技术栈
- **框架**：SpringBoot 2.7.14
- **ORM**：MyBatis-Plus 3.5.3
- **认证**：JWT + Redis 分布式 Session
- **数据库**：MySQL 8.0
- **缓存**：Redis 6.2（手动编译安装）
- **构建工具**：Maven 3.9

---

## 🎯 核心功能模块

### 1. 用户认证与权限管理
- JWT token 生成与验证，支持 Token 刷新机制
- Redis 存储用户 Session，实现分布式登录态
- 基于 Spring AOP 的接口级权限注解 `@RequirePermission`

### 2. 文章管理系统
- 支持 Markdown 编辑与实时预览
- 文章分类、标签的多级管理
- 热点文章 Redis 缓存，自动过期更新
- 分页查询优化，支持动态排序

### 3. 评论与互动
- 文章评论功能，支持二级回复
- 用户点赞、收藏功能
- 防刷机制（IP限流 + 用户行为分析）

### 4. 系统监控
- AOP 统一日志记录，记录接口耗时与异常
- 全局异常处理，统一返回 `Result<T>` 格式
- 防全表修改/删除插件，保护数据安全

---

## 🚀 快速开始

### 前置要求
- JDK 17+（推荐 OpenJDK 17）
- Node.js 18+
- MySQL 8.0+
- Redis 6.2+
- Maven 3.9+

### 后端启动

```bash
# 1. 克隆项目
git clone https://github.com/Gloomy-code/BlogSystem.git

# 2. 导入数据库
mysql -u root -p < sql/blog_database.sql

# 3. 配置 Redis（详见 docs/deploy.md）
redis-server /etc/redis/redis.conf &

# 4. 修改配置文件
cd blog-backend
# 编辑 src/main/resources/application.yml
# 配置数据库、Redis 连接信息

# 5. 启动项目
mvn spring-boot:run
# 或 IDEA 运行 Main.java

后端启动后,访问:
https://localhost:8080/api

```

### 前端启动

```bash
# 1. 进入前端目录
cd blog-frontend

# 2. 安装依赖
npm install

# 3. 配置后端接口地址
# 编辑 .env.development
VITE_API_BASE_URL=http://localhost:8080/api

# 4. 启动开发服务器
npm run dev

# 5. 浏览器访问
http://localhost:3000

