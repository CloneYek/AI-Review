# 超级复习（SuperReview）— AI 辅助复习系统

一站式智能复习平台：上传教材资料 → AI 对话答疑 → 自动出题练习 → 错题间隔复习。

## 技术栈

| 层 | 技术 |
|----|------|
| 后端 | Spring Boot 3.5.14 + Spring AI 1.0.0-M6 |
| LLM | DeepSeek（OpenAI 兼容接口） |
| 向量存储 | PostgreSQL 18 + pgvector 0.8.2（HNSW 索引） |
| 文档解析 | Apache Tika（PDF/DOC/DOCX）+ Spring AI Markdown Reader |
| 前端 | React 19 + Vite 8 + Tailwind CSS 4 + shadcn/ui |
| 语言 | Java 17 + TypeScript |

## 快速开始

### 1. 环境准备

- **JDK 17+**（IDEA 中设置项目 SDK 为 17）
- **Node.js 20+**
- **PostgreSQL 18 + pgvector**（本地安装，见 `pgsql和pgvector的windows本地安装.md`）
- **DeepSeek API Key**（复制 `application-secret.yml.example` → `application-secret.yml` 并填入密钥）

### 2. 创建数据库

```sql
CREATE DATABASE superreview;
```

### 3. 启动后端

IDEA 中打开项目，运行 `SuperReviewApplication.java`，后端启动在 `http://localhost:8080`。

或命令行：
```bash
set JAVA_HOME=<你的JDK17路径>
mvn spring-boot:run
```

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端启动在 `http://localhost:5173`，API 请求自动代理到后端 `:8080`。

### 5. 开始使用

浏览器访问 `http://localhost:5173`，立即进入首页。

---

## 功能指南

### 一、知识库管理

知识库相当于一个"虚拟课本"，用来存放某个学科的学习资料。

**创建知识库**：
1. 进入「知识库」页面，点击「新建」
2. 输入名称（如"高中生物必修一"）和描述
3. 点击「创建」

**上传资料**：
1. 进入知识库详情页
2. 点击「选择文件」，上传 PDF / DOCX / DOC / MD 格式文件
3. 系统自动解析文档、分块、向量化存入 pgvector

> 单个文件最大 50MB，支持同时上传多个文件。

### 二、AI 对话复习

基于上传的资料进行智能问答，AI 会自动检索相关内容再回答。

**操作路径**：知识库详情页 → 点击「AI 对话复习」

**使用方式**：
- 在输入框输入问题（如"光合作用分为哪两个阶段？"）
- AI 会检索知识库中相关内容，结合上下文作答
- 支持多轮对话，持续追问深入理解

> RAG 检索参数：相似度阈值 0.5，返回最相关的 5 个文档片段。

### 三、智能出题

AI 根据知识库内容自动生成练习题，支持三种题型。

**操作路径**：知识库详情页 → 点击「练习题」

**出题配置**：
| 参数 | 可选值 |
|------|--------|
| 题目数量 | 3 / 5 / 10 / 15 道 |
| 难度 | 简单 / 中等 / 困难 |
| 题型 | 单选题、多选题、简答题 |

**答题流程**：
- 选择题：点击选项即自动判定
- 简答题：输入答案后点「提交」或按回车
- 每题即时显示正误、正确答案、AI 解析
- 答错的题目**自动收录到错题本**

### 四、错题本

自动收集答错的题目，按间隔重复算法安排复习。

**复习间隔**：第 1 次 → 1 天后复习 → 3 天后 → 7 天后 → 15 天后 → 标记"已掌握"

**操作路径**：侧边栏 →「错题本」

**功能操作**：
- **统计面板**：总计 / 待复习 / 已掌握 数量一览
- **错题列表**：按下次复习时间排序，越紧急越靠前
- **复习答题**：直接在列表内作答，即时判定
- **已掌握标记**：确认掌握的题目可直接标记，不再出现在复习列表

---

## API 接口一览

### 知识库
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/knowledge-bases` | 获取所有知识库 |
| POST | `/api/knowledge-bases` | 创建知识库 |
| GET | `/api/knowledge-bases/{id}` | 获取知识库详情 |
| PUT | `/api/knowledge-bases/{id}` | 修改知识库 |
| DELETE | `/api/knowledge-bases/{id}` | 删除知识库及关联数据 |

### 文档上传
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/knowledge-bases/{id}/documents` | 上传文件（multipart） |
| GET | `/api/knowledge-bases/{id}/documents` | 文档列表 |
| DELETE | `/api/knowledge-bases/{id}/documents/{filename}` | 删除文档及向量 |

### RAG 对话
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/knowledge-bases/{id}/chat` | 对话 `{message}` |
| POST | `/api/knowledge-bases/{id}/chat/stream` | SSE 流式对话 |

### 出题练习
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/knowledge-bases/{id}/questions/generate` | 生成题目 `{count, types, difficulty}` |
| GET | `/api/knowledge-bases/{id}/questions` | 题目列表 |
| POST | `/api/knowledge-bases/{id}/questions/{qid}/check` | 提交答案 |

### 错题本
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/wrong-answers` | 待复习错题列表 |
| POST | `/api/wrong-answers/{id}/review` | 复习答题 |
| PUT | `/api/wrong-answers/{id}/mastered` | 标记已掌握 |
| GET | `/api/wrong-answers/stats` | 统计数据 |

---

## 项目结构

```
super-review/
├── src/main/java/com/xiaoyu/superreview/
│   ├── config/
│   │   ├── ChatClientConfig.java       # ChatClient Bean
│   │   └── WebConfig.java             # CORS 配置
│   ├── controller/
│   │   ├── KnowledgeBaseController.java
│   │   ├── DocumentController.java
│   │   ├── ChatController.java
│   │   ├── QuestionController.java
│   │   └── WrongAnswerController.java
│   ├── service/
│   │   ├── KnowledgeBaseService.java
│   │   ├── DocumentService.java        # 文件解析 + ETL
│   │   ├── ChatService.java           # RAG 对话
│   │   ├── QuestionService.java       # AI 出题 + 判题
│   │   └── WrongAnswerService.java    # 错题间隔复习
│   ├── model/                          # 实体类
│   └── repository/                     # JDBC 持久层
├── src/main/resources/
│   ├── application.yml                 # 数据库 + DeepSeek + pgvector 配置
│   ├── application-secret.yml          # API Key 等敏感信息（gitignore）
│   ├── application-secret.yml.example  # 密钥配置模板
│   └── schema.sql                      # 业务表 DDL
├── frontend/                           # React 前端项目
│   └── src/pages/
│       ├── HomePage.tsx                # 首页 Landing
│       ├── KnowledgeBaseListPage.tsx   # 知识库列表
│       ├── KnowledgeBaseDetailPage.tsx # 知识库详情 + 上传
│       ├── ChatPage.tsx                # AI 对话复习
│       ├── QuizPage.tsx                # 练习题
│       └── WrongAnswersPage.tsx        # 错题本
├── docker-compose.yml                  # PostgreSQL + pgvector（备用）
└── pom.xml                             # Maven 依赖
```

---

## 需求覆盖核对

| # | 需求 | 状态 | 实现位置 |
|---|------|------|----------|
| 1 | SpringAI 1.0.0-M6 | ✅ | `pom.xml` → `spring-ai-bom:1.0.0-M6` |
| 2 | RAG 知识库 | ✅ | `KnowledgeBaseService` + `DocumentService` + ETL pipeline |
| 3 | 文件上传（doc/docx/pdf/md） | ✅ | `DocumentController` + Tika/Markdown Reader |
| 4 | AI 出题 | ✅ | `QuestionService.generate()` — 从向量库检索 → LLM 出题 |
| 5 | 错题本管理 | ✅ | `WrongAnswerService` — 自动收录 + 间隔重复 |
| 6 | AI Chat + 上下文检索 | ✅ | `ChatService` — `QuestionAnswerAdvisor` + pgvector 检索 |
| 7 | pgvector | ✅ | `application.yml` → HNSW + COSINE_DISTANCE |
| 8 | 前端响应式 | ✅ | Tailwind CSS + 侧边栏自动折叠 + 卡片自适应布局 |
| 9 | 中文界面 | ✅ | 所有页面文案均为中文 |
| 10 | 参考 GitHub 项目 | ✅ | 参考 spring-ai-rag、OstimAILocal、AiBuddy 等项目设计 |
