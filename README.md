# Diary Circle（日记圈）

个人日记与邀请制群组微信小程序 Monorepo，采用 **uni-app (`unibest`) + Spring Boot 3.5** 全栈架构。

## 技术栈

### 小程序端 (`miniapp/`)
- **框架**：`unibest` (`uni-app` + Vue 3 + Vite + TypeScript + Pinia + UnoCSS)
- **组件库**：`wot-design-uni` (Wot UI) + `z-paging`
- **目标端**：微信小程序 (`mp-weixin`) + H5 调试

### 后端 (`backend/`)
- **运行时**：JDK 21（开启虚拟线程） + Spring Boot 3.5
- **持久层**：MyBatis-Plus 3.5 + MySQL 8 + Flyway 自动迁移
- **认证鉴权**：Sa-Token + Redis
- **微信能力**：WxJava (`wx-java-miniapp-spring-boot-starter`)
- **接口文档**：Knife4j / OpenAPI 3（本地启动后访问 `http://localhost:8080/doc.html`）

---

## 快速启动

### 1. 启动本地基础依赖（MySQL / Redis / MinIO）

```bash
cd deploy
docker compose up -d
```

### 2. 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

- 健康检查：`GET http://127.0.0.1:8080/api/v1/health`
- 接口文档：`http://127.0.0.1:8080/doc.html`
- `dev` 环境已开启快捷登录 `POST /api/v1/auth/dev-login`，方便在无微信真机凭证时联调。

### 3. 启动小程序端

```bash
cd miniapp
pnpm install
# 微信小程序开发模式（编译输出到 miniapp/dist/dev/mp-weixin，用微信开发者工具导入）
pnpm dev:mp-weixin
# 或 H5 浏览器快速预览
pnpm dev:h5
```

---

## 核心目录

- `backend/` — Spring Boot 后端工程
- `miniapp/` — uni-app 小程序工程
- `deploy/` — `docker-compose.yml` 与环境变量模板
- `docs/` — 架构说明与业务设计文档（详见 [ARCHITECTURE.md](./docs/ARCHITECTURE.md)）
