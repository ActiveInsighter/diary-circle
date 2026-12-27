# Diary Circle（日记圈）架构与设计说明

## 1. Monorepo 目录规划

```text
diary-circle/
├── backend/                     # Spring Boot 3.5 + JDK 21 后端服务
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/com/diarycircle/
│       │   ├── common/          # 统一响应 R<T>、分页、异常、常量、BaseEntity
│       │   ├── config/          # MyBatis-Plus、Sa-Token、OpenAPI、配置属性
│       │   └── module/
│       │       ├── auth/        # 微信登录、开发登录、健康检查
│       │       ├── user/        # 用户资料
│       │       ├── diary/       # 日记 CRUD、私密/群组可见性校验
│       │       ├── group/       # 群组管理、短邀请码生成/预览/入群
│       │       └── wx/          # 微信内容安全（msgSecCheck / mediaCheckAsync）
│       └── resources/
│           ├── application*.yml
│           └── db/migration/V1__init_schema.sql
├── miniapp/                     # uni-app (unibest + Vue 3 + Vite + TS + Wot UI)
│   ├── env/                     # 多环境变量配置
│   ├── pages.config.ts          # 页面与 easycom 配置（含 wot-design-uni / z-paging）
│   └── src/
│       ├── api/                 # 与后端对齐的强类型接口层
│       ├── http/                # 请求与 Token 拦截器
│       ├── pages/               # 日记首页、写日记、群组、邀请落地页、我的
│       ├── store/               # Pinia Token / User Store
│       └── tabbar/              # 底部导航（日记 / 群组 / 我的）
├── deploy/                      # Docker Compose 本地基础服务（MySQL / Redis / MinIO）
└── docs/                        # 架构、接口与迭代文档
```

## 2. 核心数据建模原则

1. **日记与群组解耦（`diary_group_rel`）**
   * `diary` 表不直接写死 `group_id`，而是通过 `diary_group_rel` 做多对多关联。
   * 一条日记可以仅自己可见（`PRIVATE`），也可以同步分享至多个群组（`GROUP`）；退出或解散群组不会破坏个人原日记。
2. **强服务端权限校验**
   * 查询日记详情、群组流、评论与删除均由后端校验「是作者本人」或「属于关联群组成员」。
   * 私密图片建议存放在私有 Bucket（MinIO / OSS / COS），通过后端签发短期可读 URL 防止外链泄漏。
3. **短邀请码适配小程序码 32 字节限制**
   * `group_invite.invite_code` 为 10 位大写字母数字码，既可直接作为转发卡片 `?code=XXXX`，也可直接写入 `wxacode.getUnlimited` 的 `scene` 字段。
4. **微信合规与内容安全闭环**
   * 文本通过 `WxSecurityService.assertTextSafe` 调用微信 `msgSecCheck`（`dev` 默认关闭，`prod` 默认开启）。
   * 媒体上传预留 `media_file` 表与 `wx_trace_id`，用于承接微信 `mediaCheckAsync` 异步回调。
