# RAG 文档问答系统

基于 **Retrieval-Augmented Generation (RAG)** 技术的智能文档问答系统，专注于法律文档的智能问答场景。支持 PDF/TXT 文件上传、文本向量化存储、智能检索和流式问答功能。

---

## 🎯 项目概述

**核心价值**：
- 📄 用户上传文档后，可通过自然语言提问
- 🔍 系统从文档中检索相关内容，结合LLM生成准确答案
- 📋 提供引用来源，保证回答的可追溯性
- ⚡ 流式输出，逐字显示回答进度

**应用场景**：
- 法律文档智能问答
- 企业知识库查询
- 技术文档助手
- 合同条款解读

---

## 🏗️ 技术架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        前端层 (Vue 3)                           │
│  Vue 3 • Element Plus • Pinia • Vue Router • Vite              │
├─────────────────────────────────────────────────────────────────┤
│                        业务层 (Spring Boot)                      │
│  Spring Security • MyBatis Plus • JWT                          │
├─────────────────────────────────────────────────────────────────┤
│                        AI层 (FastAPI)                           │
│  LangChain • Chroma • Ollama (Qwen 7B) • BGE Embedding         │
├─────────────────────────────────────────────────────────────────┤
│                        数据层                                   │
│  MySQL (用户/文档) • Chroma (向量)                              │
└─────────────────────────────────────────────────────────────────┘
```

**技术栈详情**：

| 层级 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 前端框架 | Vue | 3.4+ | 现代化UI框架 |
| UI组件 | Element Plus | 2.8+ | 企业级组件库 |
| 状态管理 | Pinia | 2.1+ | Vue官方状态管理 |
| 路由 | Vue Router | 4.3+ | 单页应用路由 |
| 构建工具 | Vite | 6.5+ | 快速构建工具 |
| 后端框架 | Spring Boot | 3.2+ | Java企业级框架 |
| 数据库 | MySQL | 8.0+ | 关系型数据库 |
| ORM框架 | MyBatis Plus | 3.5+ | 数据库操作框架 |
| AI框架 | FastAPI | 0.110+ | 快速API开发 |
| 向量库 | Chroma | 0.4+ | 轻量级向量数据库 |
| 大模型 | Ollama | 0.1+ | 本地模型运行时 |
| 嵌入模型 | BGE-small-zh | 1.0+ | 中文文本向量化 |

---

## 🔄 核心流程

### 1. 文档处理流程
```
用户上传文档 → PDF/TXT解析 → 智能分块(500字/块) → 向量化 → Chroma存储
```

### 2. 问答流程
```
用户提问 → 关键词检索 + 向量相似度检索 → 拼接上下文 → LLM生成答案 → 流式返回
```

### 3. 双重检索策略
```
① 关键词检索 → 精确匹配条款号、章节等
② 向量相似度检索 → 语义匹配相关内容
③ 合并去重 → 取TOP-K结果作为LLM上下文
```

---

## ✨ 核心功能

| 功能模块 | 功能点 | 技术实现 |
|----------|--------|----------|
| **用户认证** | 登录/注册 | JWT无状态认证 |
| **文档管理** | 上传/列表/删除 | MultipartFile + 文件系统 |
| **个人中心** | 自定义头像/AI设置 | 图片上传 + 静态资源映射 |
| **智能问答** | 流式输出 | Server-Sent Events (SSE) |
| **对话管理** | 多轮对话历史 | localStorage + 后端会话 |
| **引用来源** | 显示回答依据 | Chroma检索结果处理 |
| **打字机效果** | 逐字显示 | setInterval + DOM操作 |

---

## 📁 项目结构

```
rag-doc-qa-system/
├── README.md                      # 项目说明文档
├── .gitignore                     # Git 忽略文件
├── frontend/                      # Vue3 前端项目 (端口: 8080)
│   ├── src/
│   │   ├── views/                 # 页面组件
│   │   ├── components/            # 公共组件
│   │   ├── store/                 # 状态管理
│   │   ├── utils/                 # 工具函数
│   │   ├── App.vue                # 根组件
│   │   └── main.js                # 应用入口
│   └── vite.config.js             # Vite配置（含代理转发）
├── backend-java/                  # SpringBoot 后端 (端口: 8081)
│   └── src/main/java/com/hnust/rag/
│       ├── user/                  # 用户模块
│       ├── document/              # 文档模块
│       ├── chat/                  # 聊天模块
│       ├── ai/                    # AI代理模块
│       ├── upload/                # 上传模块
│       └── config/                # 配置类
└── backend-python/                # FastAPI AI服务 (端口: 8000)
    └── app/
        ├── api/v1/                # API接口
        ├── services/              # 核心服务
        ├── core/                  # 配置依赖
        └── utils/                 # 工具函数
```

---

## 🖥️ 前端模块详解

### 页面组件 (src/views/)

| 文件 | 功能 | 核心特性 |
|------|------|----------|
| `Login.vue` | 登录页 | 表单验证、密码加密 |
| `Register.vue` | 注册页 | 用户名/邮箱/密码校验 |
| `DocumentList.vue` | 文档列表 | 文件上传进度、文档卡片展示 |
| `ChatPage.vue` | 聊天页面 | 对话历史侧边栏、流式问答 |
| `ProfilePage.vue` | 个人中心 | 用户头像/AI头像自定义设置 |

### 公共组件 (src/components/)

| 文件 | 功能 | 核心特性 |
|------|------|----------|
| `FileUpload.vue` | 文件上传 | 带进度条的上传组件 |
| `DocumentCard.vue` | 文档卡片 | 展示文档信息和状态 |
| `ChatMessage.vue` | 消息组件 | 打字机效果、引用来源展示 |

### 状态管理 (src/store/)

| 文件 | 功能 | 存储内容 |
|------|------|----------|
| `userStore.js` | 用户状态 | 用户信息、token、AI设置 |
| `documentStore.js` | 文档状态 | 用户文档列表 |

---

## 🚀 后端模块详解

### 用户模块 (user/)

| 文件 | 功能 | 说明 |
|------|------|------|
| `entity/User.java` | 实体类 | 用户信息 (id, username, email, avatar) |
| `entity/AiSetting.java` | 实体类 | AI助手设置 (aiName, aiAvatar, aiDescription) |
| `mapper/UserMapper.java` | 数据访问 | 用户CRUD操作 |
| `service/UserService.java` | 服务层 | 用户业务逻辑 |
| `controller/AuthController.java` | 控制器 | 登录/注册接口 |

### 文档模块 (document/)

| 文件 | 功能 | 说明 |
|------|------|------|
| `entity/Document.java` | 实体类 | 文档信息管理 |
| `service/DocumentService.java` | 服务层 | 文档上传/删除/处理 |
| `controller/DocumentController.java` | 控制器 | 文档API接口 |

### AI代理模块 (ai/)

| 文件 | 功能 | 说明 |
|------|------|------|
| `service/AiService.java` | 服务层 | 调用Python AI服务 |
| `controller/AiController.java` | 控制器 | 转发AI请求到Python |

---

## 🧠 AI服务模块详解

### API接口 (app/api/v1/)

| 文件 | 功能 | 说明 |
|------|------|------|
| `document.py` | 文档处理 | 解析、分块、向量化存储 |
| `chat.py` | 问答接口 | 智能问答、流式输出 |

### 核心服务 (app/services/)

| 文件 | 功能 | 关键实现 |
|------|------|----------|
| `document_processor.py` | 文档处理 | PDF/TXT解析、智能分块 |
| `vector_store.py` | 向量存储 | 关键词+向量双重检索 |
| `llm_generator.py` | LLM生成 | Ollama调用、流式输出 |

### 配置项 (app/core/config.py)

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `EMBEDDING_MODEL_NAME` | `BAAI/bge-small-zh` | 嵌入模型 |
| `OLLAMA_MODEL_NAME` | `qwen:7b` | LLM模型 |
| `CHUNK_SIZE` | `500` | 文档分块大小 |
| `CHUNK_OVERLAP` | `100` | 块重叠大小 |
| `TOP_K` | `5` | 检索返回数量 |

---

## 🔧 环境要求与安装

### 依赖清单

| 依赖 | 版本 | 用途 |
|------|------|------|
| Java | 21+ | 运行 Spring Boot |
| Python | 3.10+ | 运行 FastAPI |
| MySQL | 8.0+ | 存储用户/文档数据 |
| Ollama | 最新 | 运行 Qwen 7B 模型 |

### 安装步骤

```bash
# 1. 安装 Ollama (Windows下载安装包，Linux/Mac如下)
curl https://ollama.ai/install.sh | sh

# 2. 拉取 Qwen 7B 模型
ollama pull qwen:7b

# 3. 启动 Ollama 服务
ollama serve
```

---

## 🚀 快速开始

### 1. 数据库配置
```sql
CREATE DATABASE rag_doc_qa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 启动 Java 后端
```bash
cd backend-java
mvn clean compile
mvn spring-boot:run
```
- 服务地址: `http://localhost:8081/api`

### 3. 启动 Python AI 服务
```bash
cd backend-python
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```
- 服务地址: `http://localhost:8000/api/ai/v1`

### 4. 启动前端
```bash
cd frontend
npm install
npm run dev
```
- 服务地址: `http://localhost:8080`

---

## 🔌 API 接口总览

### 用户认证
| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | `/auth/login` | 用户登录 | 否 |
| POST | `/auth/register` | 用户注册 | 否 |

### 用户管理
| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| GET | `/user/profile` | 获取用户信息 | 是 |
| PUT | `/user/profile` | 更新用户信息 | 是 |
| PUT | `/user/ai-setting` | 更新AI设置 | 是 |

### 文档管理
| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | `/doc/upload` | 上传文档 | 是 |
| GET | `/doc/list` | 获取文档列表 | 是 |
| DELETE | `/doc/{id}` | 删除文档 | 是 |

### 聊天管理
| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | `/chat/session` | 创建会话 | 是 |
| GET | `/chat/session/{id}/messages` | 获取消息 | 是 |

### AI问答
| 方法 | 路径 | 说明 | 需要认证 |
|------|------|------|----------|
| POST | `/ai/v1/chat` | 普通问答 | 是 |
| POST | `/ai/v1/chat/stream` | 流式问答 | 是 |

---

## ❓ 常见问题解答

### Q1: 为什么使用RAG而不是直接用LLM？
**A**：
- **知识时效性**：LLM训练数据固定，RAG可引入最新文档
- **准确性**：基于文档内容回答，避免幻觉
- **可追溯性**：返回引用来源，用户可验证
- **领域适配**：针对特定领域效果更好

### Q2: 向量数据库为什么选择Chroma？
**A**：
- **轻量级**：无需额外部署，嵌入式运行
- **易用性**：API简洁，易于集成
- **本地运行**：数据安全，无需联网

### Q3: 文档分块策略是什么？
**A**：
- **大小**：每个块500字符
- **重叠**：相邻块重叠100字符保持上下文连贯
- **分隔符**：按段落、句子智能切分

### Q4: 流式输出如何实现？
**A**：
- **后端**：使用SSE，每次yield一个字符
- **前端**：使用ReadableStream API逐块接收，立即更新DOM

### Q5: 如何保证回答准确性？
**A**：
- 双重检索（关键词+向量）提高召回率
- 返回引用来源，用户可验证
- 严格的提示词工程，要求LLM基于上下文回答

### Q6: 为什么用三层架构？
**A**：
- 关注点分离：前端专注UI，Java处理业务，Python处理AI
- 技术适配：Java适合企业级业务，Python适合AI开发
- 扩展性：各层可独立扩展

---

## 📊 性能优化策略

| 优化点 | 实现方式 |
|--------|----------|
| 文档处理 | 异步处理，返回进度 |
| 检索速度 | Chroma索引优化，限制TOP-K |
| LLM推理 | 本地部署，减少网络延迟 |
| 前端渲染 | 打字机效果，逐字显示 |
| 缓存策略 | 对话历史localStorage缓存 |

---

## 🧪 测试示例

### 上传文档
1. 登录系统 → 进入"我的文档"
2. 点击"上传文档" → 选择 PDF/TXT 文件
3. 查看上传进度 → 等待处理完成

### 问答测试
```
问题: 中国宪法第一条是什么？
预期: 返回第一条内容，包含引用来源

问题: 第143条规定了什么？
预期: 通过关键词匹配找到对应条款

问题: 什么情况禁止结婚？
预期: 检索相关内容并回答
```

---

## 📄 许可证

MIT License

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

**项目维护者**：[你的名字]
**联系邮箱**：[你的邮箱]
**项目地址**：[GitHub仓库链接]