# Java 管理系统

一个基于 Spring Boot + Vue3 + TypeScript 的现代化管理系统。

## 技术栈

### 后端
- **Spring Boot 3.x** - 应用框架
- **Spring Security** - 认证与授权
- **MyBatis Plus** - 数据访问层
- **MySQL 8.0** - 数据库
- **JWT** - 无状态认证
- **Maven** - 项目管理

### 前端
- **Vue 3** - 渐进式JavaScript框架
- **TypeScript** - 类型安全的JavaScript
- **Vite** - 现代化构建工具
- **CSS3** - 样式设计

## 功能特性

### 🔐 用户认证与授权
- JWT Token 认证
- 角色权限控制（RBAC）
- 登录/登出功能

### 👥 用户管理
- 用户列表查看
- 新增/编辑/删除用户
- 用户角色分配
- 用户状态管理

### 🛡️ 角色管理
- 角色权限配置
- 角色用户关联
- 权限菜单管理

### 🎨 现代化UI
- 响应式设计
- 优雅的动画效果
- 用户友好的交互体验

## 快速开始

### 环境要求
- Java 17+
- Node.js 16+
- MySQL 8.0+
- Maven 3.6+

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE manager;
```

2. 导入初始化脚本：
```bash
mysql -u root -p manager < src/main/resources/sql/rbac.sql
```

### 后端启动

```bash
# 编译项目
mvn clean compile

# 运行项目
.\run-backend.bat
```

后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 http://localhost:3000 启动

### 一键启动

```bash
.\start-all.bat
```

## 项目结构

```
javaManager/
├── src/main/java/com/hjl/manager/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器层
│   ├── service/         # 服务层
│   ├── mapper/          # 数据访问层
│   ├── entity/          # 实体类
│   └── util/            # 工具类
├── frontend/            # 前端项目
│   ├── src/
│   │   ├── api/         # API接口
│   │   ├── components/  # 组件
│   │   ├── views/       # 页面
│   │   └── utils/       # 工具函数
└── src/main/resources/  # 资源文件
```

## API文档

### 认证相关
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/userinfo` - 获取用户信息

### 用户管理
- `GET /api/user` - 获取用户列表
- `POST /api/user` - 创建用户
- `PUT /api/user` - 更新用户
- `DELETE /api/user/{id}` - 删除用户

### 角色管理
- `GET /api/role` - 获取角色列表
- `POST /api/role` - 创建角色
- `PUT /api/role` - 更新角色
- `DELETE /api/role/{id}` - 删除角色

## 默认账户

### 管理员账户
- 用户名：admin
- 密码：admin123

### 普通用户
- 用户名：user  
- 密码：user123

## 开发说明

### 数据库设计
- 用户表（users）
- 角色表（roles）
- 用户角色关联表（user_roles）
- 菜单表（menus）
- 角色菜单关联表（role_menus）

### 安全特性
- JWT Token 认证
- BCrypt 密码加密
- 角色权限控制
- 接口权限验证

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 作者

**Lokihjl** - *初始开发* - [GitHub](https://github.com/Lokihjl)

## 更新日志

### v1.0.0 (2025-01-04)
- ✅ 初始项目创建
- ✅ 用户管理功能实现
- ✅ 角色权限系统
- ✅ JWT 认证集成
- ✅ Vue3 前端框架
- ✅ 响应式UI设计

## 致谢

感谢所有为这个项目做出贡献的开发者！

---

⭐ 如果这个项目对你有帮助，请给个 Star！