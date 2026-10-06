# BlogFlow

BlogFlow 是一个前后端分离的个人博客系统，包含公开博客、内容管理后台和 Spring Boot 后端服务。

## 功能

- 文章、分类、标签和评论管理
- Markdown / 富文本编辑与渲染
- 草稿、发布、置顶和文章可见性控制
- JWT 登录认证与管理员、编辑、普通用户角色
- 响应式页面及明暗主题
- 七牛云对象存储（可选）
- 访问、点赞和后台数据统计

## 技术栈

- 后端：Java 17、Spring Boot 3、Spring Security、MyBatis、MySQL、Redis、JWT
- 管理后台：Vue 3、Vite、Element Plus、Pinia、WangEditor、ECharts
- 博客前台：Vue 3、Vite、Tailwind CSS、Pinia、Marked、DOMPurify

## 项目结构

```text
blog/
├── blog-server/  # Spring Boot 后端
├── blog-admin/   # Vue 3 管理后台
├── blog-web/     # Vue 3 博客前台
└── sql/          # 数据库结构、示例内容与迁移脚本
```

## 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 18+
- MySQL 8.0+
- Redis 6+

## 本地运行

### 1. 初始化数据库

`schema.sql` 会创建名为 `blog` 的数据库和基础角色，但不会写入使用公开默认密码的管理员账号。

```bash
mysql -u root -p < sql/schema.sql
```

`sql/articles.sql` 是可选的示例文章数据。升级已有数据库时，请按日期顺序执行 `sql/migration_*.sql`。

### 2. 配置后端

复制不含密钥的配置模板：

```bash
cp blog-server/src/main/resources/application.example.yml \
  blog-server/src/main/resources/application.yml
```

至少设置数据库密码和 JWT 密钥：

```bash
export DB_USERNAME='root'
export DB_PASSWORD='your-database-password'
export JWT_SECRET='replace-with-a-long-random-secret'
```

本地 `application.yml` 已被 `.gitignore` 排除。不要把真实密钥写入示例配置或提交到仓库。

### 3. 创建首个管理员

首次启动前临时设置以下变量。管理员密码至少需要 12 个字符：

```bash
export BOOTSTRAP_ADMIN_ENABLED='true'
export BOOTSTRAP_ADMIN_USERNAME='admin'
export BOOTSTRAP_ADMIN_PASSWORD='replace-with-a-strong-password'
export BOOTSTRAP_ADMIN_NICKNAME='Administrator'
```

启动成功并确认管理员可以登录后，立即删除这些变量或将 `BOOTSTRAP_ADMIN_ENABLED` 改为 `false`。后续管理员和编辑账号可在管理后台维护。

### 4. 启动服务

后端默认运行在 `http://localhost:8888`：

```bash
cd blog-server
mvn spring-boot:run
```

管理后台默认运行在 `http://localhost:3000/admin/`：

```bash
cd blog-admin
npm ci
npm run dev
```

博客前台默认运行在 `http://localhost:3001`：

```bash
cd blog-web
npm ci
npm run dev
```

两个 Vite 开发服务器都会把 `/api` 请求代理到 `http://localhost:8888`。

## 主要环境变量

| 变量 | 必需 | 说明 |
| --- | --- | --- |
| `DB_URL` | 否 | JDBC 地址，默认连接本机 `blog` 数据库 |
| `DB_USERNAME` | 是 | MySQL 用户名 |
| `DB_PASSWORD` | 是 | MySQL 密码 |
| `REDIS_URL` | 否 | Redis URL，默认 `redis://localhost:6379` |
| `JWT_SECRET` | 是 | JWT 签名密钥，生产环境应使用随机长密钥 |
| `BOOTSTRAP_ADMIN_ENABLED` | 否 | 是否在启动时创建首个管理员，默认 `false` |
| `BOOTSTRAP_ADMIN_USERNAME` | 首次启动 | 首个管理员用户名 |
| `BOOTSTRAP_ADMIN_PASSWORD` | 首次启动 | 首个管理员密码，至少 12 个字符 |
| `QINIU_ENABLED` | 否 | 是否启用七牛云对象存储，默认 `false` |
| `QINIU_ACCESS_KEY` | 启用七牛云时 | 七牛云 Access Key |
| `QINIU_SECRET_KEY` | 启用七牛云时 | 七牛云 Secret Key |
| `QINIU_BUCKET` | 启用七牛云时 | 存储空间名称 |
| `QINIU_DOMAIN` | 启用七牛云时 | 访问域名 |

完整选项及默认值见 [`application.example.yml`](blog-server/src/main/resources/application.example.yml)。

## 安全说明

- 不要提交数据库、Redis、JWT 或对象存储凭据。
- 生产环境使用 HTTPS，并限制管理后台的访问范围。
- 首次管理员创建成功后关闭管理员引导开关。
- 提交前检查 `git diff --cached`，并建议使用 secret scanner。
- 安全问题请按照 [SECURITY.md](SECURITY.md) 私下报告。

## License

本项目采用 [MIT License](LICENSE)。
