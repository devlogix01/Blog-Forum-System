# Blog Forum System

一个基于 Spring Boot + Vue 3 的博客论坛系统，支持用户发布博客、评论、收藏、关注等功能。

## 技术栈

### 后端
- **Spring Boot 3.5.0** - Java Web 框架
- **MyBatis Plus 3.5.9** - ORM 框架
- **MySQL** - 数据库
- **JWT** - 身份认证
- **Hutool** - Java 工具类库

### 前端
- **Vue 3** - 前端框架
- **Element Plus** - UI 组件库
- **Vite** - 构建工具
- **Axios** - HTTP 请求库
- **@wangeditor/editor** - 富文本编辑器
- **ECharts** - 数据可视化

## 功能模块

- **用户管理** - 用户注册、登录、个人信息管理
- **博客管理** - 发布、编辑、删除博客，支持富文本编辑
- **评论系统** - 博客评论、回复功能
- **收藏功能** - 收藏感兴趣的博客
- **关注功能** - 关注其他用户
- **消息通知** - 用户间消息通知
- **分类管理** - 博客分类管理
- **敏感词过滤** - 评论敏感词过滤
- **数据统计** - ECharts 数据可视化展示

## 快速开始

### 环境要求
- JDK 24+
- Node.js 18+
- MySQL 8.0+

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE pro_blog;
```

2. 导入 SQL 文件：
```bash
mysql -u root -p pro_blog < sql/pro_blog.sql
```

3. 修改数据库配置 `src/main/resources/application.yaml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pro_blog
    username: root
    password: your_password
```

### 后端启动

```bash
# 进入项目根目录
cd "Blog Forum System"

# 使用 Maven 启动
mvn spring-boot:run
```

后端服务将在 `http://localhost:9090` 启动

### 前端启动

```bash
# 进入前端目录
cd vue

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 前端打包

```bash
cd vue
npm run build
```

打包后的文件在 `vue/dist` 目录

## 项目结构

```
Blog Forum System/
├── src/                    # 后端源码
│   └── main/
│       ├── java/           # Java 源文件
│       └── resources/      # 配置文件
├── vue/                    # 前端源码
│   ├── src/                # Vue 源文件
│   └── package.json        # 前端依赖配置
├── sql/                    # 数据库脚本
├── files/                  # 文件上传目录
└── pom.xml                 # Maven 配置文件
```

## API 接口

后端提供 RESTful API，主要接口包括：

- `POST /api/user/login` - 用户登录
- `POST /api/user/register` - 用户注册
- `GET /api/blog/page` - 分页查询博客
- `POST /api/blog` - 发布博客
- `POST /api/comment` - 发表评论
- `POST /api/collect` - 收藏博客
- `POST /api/follow` - 关注用户

## 许可证

MIT License
