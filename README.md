# 健康管理系统 (Health Check-up)

基于 Spring Boot 3 + Dubbo 3 微服务架构的健康体检预约管理系统，支持 Web 管理后台、移动端 H5 预约、AI 智能问答。

## 技术栈

| 层级 | 技术 |
|---|---|
| 后端框架 | Spring Boot 3.5.5 |
| 微服务 | Apache Dubbo 3.x + Zookeeper |
| 持久层 | MyBatis + MySQL 8.0 + Druid |
| 缓存 | Redis (Spring Data Redis) |
| 前端 | Vue.js + Element UI + ECharts |
| 安全 | Spring Security (后台管理) / 手机号+验证码登录 (移动端) |
| 短信 | 阿里云 SMS / 腾讯云 SMS |
| 模板引擎 | FreeMarker |
| AI 对话 | Spring AI Alibaba (DashScope + DeepSeek-V3) + Ollama 嵌入 + Milvus 向量库 |
| 对象存储 | 七牛云 Kodo |
| 构建工具 | Maven |

## 项目结构

```
health_parent/
├── health_common/          # 公共模块：实体类、工具类、常量
├── health_interface/       # Dubbo 接口定义
├── health_service_provider/# 核心业务实现层 (Dubbo 服务提供者)
├── health_backend/         # 后台管理 Web 端 (端口 82)
├── health_mobile/          # 移动端 H5 (端口 80)
├── health_ai/              # AI 智能问答模块 (端口 8088)
├── health_jobs/            # 定时任务模块
├── freemarker_demo/        # FreeMarker 示例
├── quartzdemo/             # Quartz 定时任务示例
├── spring_security_demo/   # Spring Security 示例
└── .env.example            # 环境变量配置模板
```

## 功能模块

### 后台管理端 (`health_backend`)

- 检查项管理 (CRUD)
- 检查组管理
- 套餐管理
- 预约设置
- 用户/权限管理
- 数据统计分析 (ECharts 可视化)
  - 会员数量分析
  - 套餐预约占比分析
  - 运营数据报表
- AI 智能问答助手

### 移动端 H5 (`health_mobile`)

- 手机号 + 短信验证码登录
- 体检套餐浏览与详情
- 在线预约 (选择日期、提交预约)
- 预约成功短信通知
- 报告查询
- 健康评估与干预

### AI 问答 (`health_ai`)

- RAG 检索增强生成
- Milvus 向量数据库存储知识库
- Ollama 本地嵌入模型 (`qwen3-embedding:8b`)
- DeepSeek-V3 大模型对话
- SSE 流式输出
- 多轮对话记忆 (Redis)
- 数据变更自动同步向量库

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0
- Redis
- Zookeeper
- Ollama (可选，用于 AI 嵌入)
- Milvus (可选，用于向量检索)
- Maven 3.6+

### 1. 克隆项目

```bash
git clone git@github.com:qingj508-debug/Health-check-up.git
cd Health-check-up
```

### 2. 配置环境变量

```bash
cp .env.example .env
# 编辑 .env 填入真实配置
```

必填环境变量：

| 变量 | 说明 |
|---|---|
| `DB_USERNAME` / `DB_PASSWORD` | MySQL 数据库账号密码 |
| `REDIS_PASSWORD` | Redis 密码（本地开发可留空） |
| `SMS_ACCESS_KEY_ID` / `SMS_ACCESS_KEY_SECRET` | 阿里云短信 AK |
| `aliQwen-api` | DashScope API Key（用于 AI 对话） |

### 3. 初始化数据库

```bash
mysql -u root -p < sql/health_db.sql
```

### 4. 启动中间件

```bash
# Zookeeper
docker run -d --name zookeeper -p 2181:2181 zookeeper:3.8

# Redis
docker run -d --name redis -p 6379:6379 redis

# Ollama (可选)
ollama pull qwen3-embedding:8b
ollama serve
```

### 5. 编译并启动

按依赖顺序启动各模块：

```bash
mvn clean compile -DskipTests

# 1. 服务提供者 (必须最先启动)
mvn spring-boot:run -pl health_service_provider

# 2. 移动端 (端口 80)
mvn spring-boot:run -pl health_mobile

# 3. 后台管理 (端口 82)
mvn spring-boot:run -pl health_backend

# 4. AI 问答 (端口 8088，可选)
mvn spring-boot:run -pl health_ai
```

### 6. 访问

| 端 | 地址 | 说明 |
|---|---|---|
| 移动端 | http://localhost:80/pages/login.html | 手机号验证码登录 |
| 后台管理 | http://localhost:82/login.html | 管理员账号密码登录 |
| AI 问答 | 后台管理 → AI助手 | SSE 流式对话 |

## 微信端部署

项目已为微信 H5 部署做好准备，完整部署方案见 [微信端部署方案讨论](https://github.com/qingj508-debug/Health-check-up/issues)。

关键步骤：
1. 部署到公网服务器并配置 HTTPS
2. 在微信公众平台配置 JS 接口安全域名
3. 配置自定义菜单跳转到移动端 H5 页面
4. 设置环境变量中的短信服务密钥

## 许可证

仅供学习交流使用。
