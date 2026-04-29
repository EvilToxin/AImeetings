# AI Meetings API

AI Meetings 是一个基于 Spring Boot 的智能会议管理系统后端服务。它集成了阿里云语音识别（Paraformer）和 DeepSeek 大模型，能够自动将会议录音转写为文字，并智能生成结构化的会议纪要。

## 📋 项目简介

本项目旨在解决传统会议记录繁琐、易遗漏痛点。通过上传会议录音，系统可自动完成：
1. **语音转写**：利用阿里云 Paraformer 模型高精度识别语音内容，支持说话人分离。
2. **纪要生成**：结合 DeepSeek 大模型，根据转写内容自动生成包含决议、待办事项、责任人的专业 Markdown 格式纪要。
3. **文件管理**：支持会议录音及附件的存储与管理（集成阿里云 OSS）。
4. **实时通知**：通过 SSE (Server-Sent Events) 向前端推送任务处理进度。

## 🛠️ 技术栈

*   **核心框架**: Spring Boot 4.0.5 (Spring Framework 7.0.6), Java 17
*   **持久层**: MyBatis-Plus 3.5.16 (`mybatis-plus-spring-boot4-starter`), MySQL 8.0
*   **安全认证**: Spring Security 7.0, JWT (jjwt 0.13.0)
*   **文档工具**: Knife4j 4.5.0 (基于 SpringDoc OpenAPI 3)
*   **AI 服务**: 
    *   阿里云 DashScope SDK (Paraformer-v2 语音识别)
    *   DeepSeek API (智能纪要生成)
*   **对象存储**: 阿里云 OSS SDK 3.17.4
*   **其他**: Lombok, Commons IO, RestTemplate, Spring AOP

## 📂 项目结构

本项目采用 Maven 多模块架构，遵循分层设计原则：

```text
api_AImeetings
├── AImeetings-common      # [通用模块] 存放跨模块复用的基础组件
│   ├── annotation         # 自定义注解（如日志、权限校验）
│   ├── constant           # 全局常量定义
│   ├── context            # 上下文工具（如 BaseContext 存储用户 ID）
│   ├── exception          # 自定义业务异常体系
│   ├── result             # 统一响应结果封装 (Result, PageResult)
│   └── utils              # 通用工具类 (JwtUtil, OssUtil)
│
├── AImeetings-pojo        # [实体模块] 存放数据交互对象
│   ├── dto                # 数据传输对象 (接收前端参数)
│   ├── entity             # 数据库实体类 (与表结构一一对应)
│   └── vo                 # 视图对象 (返回给前端的数据)
│
├── AImeetings-server      # [业务模块] 核心业务逻辑实现
│   ├── controller         # 接口层：处理 HTTP 请求与响应
│   │   ├── UserController       # 用户登录/注册
│   │   ├── MeetingController    # 会议 CRUD
│   │   ├── MeetingAudioController # 录音/附件上传与管理
│   │   ├── AudioTranscriptionController # 语音转写触发
│   │   ├── AudioMinutesController     # 纪要生成与查询
│   │   └── NotificationController     # SSE 实时进度推送
│   ├── service            # 业务逻辑层：核心算法与流程控制
│   │   ├── impl           # 业务实现类（含阿里云 AI 调用逻辑）
│   │   └── AliyunSpeechService # 阿里云语音服务接口
│   ├── mapper             # 数据访问层：MyBatis-Plus 接口
│   ├── config             # 配置中心
│   │   ├── SpringSecurityConfig # 安全过滤链配置
│   │   ├── JwtProperties        # JWT 配置映射
│   │   └── FileUploadProperties # 文件上传限制配置
│   ├── filter             # 过滤器：JWT Token 解析与校验
│   ├── handler            # 处理器：全局异常拦截、MetaObject 自动填充
│   └── aspect             # 切面：公共逻辑横切（如操作日志）
│
└── pom.xml                # [父工程] 统一管理依赖版本与模块构建
```

### 模块依赖关系
*   `AImeetings-server` 依赖 `AImeetings-pojo` 和 `AImeetings-common`
*   `AImeetings-pojo` 和 `AImeetings-common` 为独立模块，互不依赖

## 🚀 快速开始

### 1. 环境要求
*   JDK 17+
*   Maven 3.6+
*   MySQL 8.0+
*   阿里云账号（开通 OSS 和 DashScope 服务）
*   DeepSeek API Key

### 2. 数据库初始化
请在 MySQL 中创建名为 `meeting` 的数据库，并导入相应的建表脚本（参考 `AImeetings-pojo` 中的 Entity 类结构）。主要表包括：
*   `user`: 用户信息表
*   `meeting`: 会议基本信息表
*   `meeting_audio`: 会议录音表
*   `meeting_attachment`: 会议附件表
*   `audio_transcription_minutes`: 转写内容与纪要表

### 3. 配置修改
在 `AImeetings-server/src/main/resources/application-dev.yml` 中修改以下配置：

*   **数据库配置**: 修改 `datasource` 下的用户名和密码。
*   **阿里云配置**: 
    *   `aliyun.dashscope.api-key`: 你的阿里云 DashScope API Key。
    *   `aliyun.oss.*`: 你的 OSS Endpoint, AccessKey ID, Secret 和 Bucket Name。
*   **DeepSeek 配置**: 设置 `deepseek.api-key` 或在环境变量中配置 `OPENAI_API_KEY`。

### 4. 运行项目
在项目根目录下执行：
```bash
mvn clean install
cd AImeetings-server
mvn spring-boot:run
```

### 5. 访问文档
启动成功后，访问 Knife4j 接口文档：
[http://localhost:8080/doc.html](http://localhost:8080/doc.html)

## 🌟 核心功能说明

### 录音转写流程
1. 用户上传音频文件（支持 mp3, wav, m4a），系统将其存入阿里云 OSS。
2. 调用 `/meeting/{audioId}/transcription` 触发转写任务。
3. 后端异步调用阿里云 Paraformer 模型进行识别。
4. 识别完成后，通过 SSE 向客户端发送 `transcription_done` 事件。

### 纪要生成流程
1. 确保录音已完成转写。
2. 调用 `/meeting/{audioId}/minutes/generate` 触发生成任务。
3. 后端异步构建 Prompt 并调用 DeepSeek API。
4. 生成完成后，通过 SSE 向客户端发送 `minutes_done` 事件。

## ⚠️ 注意事项
*   **安全性**: 请勿将包含真实 API Key 的配置文件提交到公共代码仓库。建议使用环境变量或配置中心管理敏感信息。
*   **并发处理**: 项目中使用了 `@Async` 进行异步处理，请确保在配置类上开启了 `@EnableAsync`。
*   **文件路径**: 本地测试时请注意 `application.yml` 中 `file.upload` 的路径配置。

## 📄 License
本项目仅供学习与交流使用。
