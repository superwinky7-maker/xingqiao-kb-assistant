# 星桥科技企业智能知识库与 AI 助手

> 个人作品集项目，模拟企业场景。所有企业制度、金额、邮箱、日期均为虚构演示资料，不代表任何真实企业政策或法律意见。

## 项目简介

面向企业内部员工的智能知识库与制度问答助手，解决员工查询制度分散、条款难找、办理流程不清的问题。项目基于 Dify Chatflow + Ollama 本地模型构建 RAG 问答链路，并提供 Vue 3 Web 端与 Spring Boot 3 后端，支持模拟身份、多轮对话、历史会话、引用来源展示、回答反馈与未覆盖问题拒答。

## 核心能力

- 五份模拟制度文档知识库：员工手册、费用报销、行政办公、IT 服务、新员工入职。
- RAG 企业制度问答：Dify 知识检索 + `qwen2.5:7b` 生成，`qwen3-embedding:0.6b` 向量化。
- 引用来源展示：展示命中文档、相似度分数与片段内容。
- 多轮对话：同一会话内支持上下文追问。
- 拒答与边界控制：资料未规定事项明确拒答，不编造金额/天数/流程。
- 模拟员工身份：按身份隔离会话历史。
- 历史会话管理：查看历史消息、新建/删除会话。
- 回答反馈：点赞/点踩并记录原因。
- 工作台首页：五大业务场景入口与常见问题快捷入口，可一键跳转问答。

## 技术栈

| 层级 | 技术 |
|---|---|
| 前端 | Vue 3 + Vite + Element Plus + Vue Router + Pinia + Axios |
| 后端 | Java 17 + Spring Boot 3 + MyBatis-Plus |
| 数据库 | MySQL 8 + Navicat |
| AI 编排 | Dify Chatflow（知识库 + 知识检索 + LLM） |
| 本地模型 | Ollama：`qwen2.5:7b`（生成）、`qwen3-embedding:0.6b`（Embedding） |

## 系统架构

```text
浏览器（Vue 3 + Element Plus）
   │ Axios JSON
   ▼
Spring Boot 3 后端（/api）
   ├─ MyBatis-Plus → MySQL（xingqiao_kb）
   └─ HTTP 调用 Dify Chatflow API
                     │
                     ▼
             Dify（知识库 + 知识检索 + LLM）
                     │
             Ollama（qwen2.5:7b / qwen3-embedding:0.6b）