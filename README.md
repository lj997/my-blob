# 单用户博客系统

## 项目结构

```
my-blob/
├── backend/           # Spring Boot 后端
│   ├── src/
│   │   └── main/
│   │       ├── java/com/blog/
│   │       │   ├── config/          # 配置类
│   │       │   ├── controller/      # 控制器
│   │       │   ├── dto/             # 数据传输对象
│   │       │   ├── entity/          # 实体类
│   │       │   ├── repository/      # 数据访问层
│   │       │   └── service/         # 业务逻辑层
│   │       └── resources/
│   │           └── application.yml   # 配置文件
│   └── pom.xml
└── frontend/          # Vue 前端
    ├── public/
    │   └── index.html
    ├── src/
    │   ├── api/               # API 服务
    │   ├── router/            # 路由配置
    │   ├── store/             # Vuex 状态管理
    │   ├── views/             # 页面组件
    │   │   ├── admin/         # 管理后台组件
    │   │   ├── Home.vue       # 首页
    │   │   ├── ArticleDetail.vue  # 文章详情
    │   │   └── Login.vue      # 登录页
    │   ├── App.vue
    │   └── main.js
    ├── package.json
    └── vue.config.js
```

## 功能特性

### 后端功能
1. **博主登录**：单一管理员，内置账号 admin/admin123
2. **文章管理**：新建/编辑/删除文章（标题、正文、摘要、分类、标签，支持 Markdown）
3. **分类管理**：新建/编辑/删除分类，分类下文章计数
4. **标签管理**：新建/删除标签，文章可关联多个标签
5. **评论系统**：访客可匿名或填昵称发表评论，所有评论默认"待审核"，博主可审核通过/删除

### 前端功能
1. **前台界面**：文章列表（分页）、按分类/标签过滤、文章详情页
2. **管理后台**：登录、文章管理、分类管理、标签管理、评论管理
3. **Markdown 渲染**：前端使用 marked 库渲染 Markdown 内容

## 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Security
- Spring Data JPA
- H2 Database（内存数据库）
- Lombok

### 前端
- Vue 3
- Vue Router 4
- Vuex 4
- Axios
- marked（Markdown 渲染）

## 快速开始

### 前置要求
- JDK 1.8+
- Maven 3.6+
- Node.js 14+
- npm 或 yarn

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 启动前端

```bash
cd frontend
npm install
npm run serve
```

前端服务将在 http://localhost:3000 启动

### 访问系统

- 前台地址：http://localhost:3000
- 管理后台：http://localhost:3000/admin
- 默认账号：admin / admin123
- H2 控制台：http://localhost:8080/h2-console

## API 接口

### 公开接口（无需登录）
- `GET /api/articles` - 获取文章列表
- `GET /api/articles/{id}` - 获取文章详情
- `GET /api/categories` - 获取分类列表
- `GET /api/tags` - 获取标签列表
- `GET /api/articles/{id}/comments` - 获取文章评论
- `POST /api/articles/{id}/comments` - 发表评论
- `POST /api/login` - 登录
- `POST /api/logout` - 登出

### 管理接口（需登录）
- `GET /api/admin/articles` - 获取所有文章
- `POST /api/admin/articles` - 创建文章
- `PUT /api/admin/articles/{id}` - 更新文章
- `DELETE /api/admin/articles/{id}` - 删除文章
- `GET /api/admin/categories` - 获取所有分类
- `POST /api/admin/categories` - 创建分类
- `PUT /api/admin/categories/{id}` - 更新分类
- `DELETE /api/admin/categories/{id}` - 删除分类
- `GET /api/admin/tags` - 获取所有标签
- `POST /api/admin/tags` - 创建标签
- `DELETE /api/admin/tags/{id}` - 删除标签
- `GET /api/admin/comments` - 获取所有评论
- `POST /api/admin/comments/{id}/approve` - 审核通过评论
- `DELETE /api/admin/comments/{id}` - 删除评论
