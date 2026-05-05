# 健身房管理系统

## 项目介绍

基于 Spring Boot + Vue3 + Element Plus 的健身房管理系统，包含会员管理、课程管理、教练管理、器械管理、预约签到、收费管理等核心功能模块。

## 技术栈

### 后端
- Spring Boot 2.7.x
- MyBatis
- MySQL 8.0
- JWT认证

### 前端
- Vue 3
- Element Plus
- ECharts
- Axios
- Pinia

## 项目结构

```
jsf1/
├── gym-backend/          # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/gym/
│   │       └── resources/
│   └── pom.xml
├── gym-frontend/         # 前端项目
│   ├── src/
│   ├── package.json
│   └── vite.config.js
├── gym_database.sql      # 数据库脚本
└── 功能需求文档.md       # 功能需求文档
```

## 快速开始

### 1. 数据库配置

1. 安装 MySQL 8.0
2. 创建数据库并导入数据：
```sql
-- 在MySQL中执行
source gym_database.sql
```

或者使用MySQL Workbench/Navicat等工具导入 `gym_database.sql` 文件。

### 2. 后端启动

#### 方式一：使用IDE（推荐）
1. 使用 IntelliJ IDEA 打开 `gym-backend` 目录
2. 等待Maven依赖下载完成
3. 修改 `src/main/resources/application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    username: root
    password: xsb123456  # 修改为你的MySQL密码
```
4. 运行 `GymApplication.java` 主类

#### 方式二：使用命令行
```bash
cd gym-backend
mvn spring-boot:run
```

后端启动成功后访问：http://localhost:8080

### 3. 前端启动

```bash
cd gym-frontend
npm install
npm run dev
```

前端启动成功后访问：http://localhost:5174

## 默认账号

系统内置了测试账号，密码均为 `123456`：

| 用户名 | 角色 | 说明 |
|--------|------|------|
| admin | 管理员 | 系统管理员，拥有所有权限 |
| staff01 | 前台员工 | 前台操作员 |
| coach01 | 教练 | 教练账号 |
| member01 | 会员 | 会员账号 |

## 功能模块

### 管理员/前台员工功能
- 会员管理：会员信息增删改查、会员卡类型管理、续费、状态变更
- 课程管理：课程信息维护、排课管理
- 教练管理：教练信息管理
- 器械管理：器械信息管理、维修记录
- 预约管理：查看预约、签到确认
- 收费管理：收费记录管理
- 系统管理：用户管理、操作日志

### 教练功能
- 查看自己的课程安排
- 查看预约会员信息

### 会员功能
- 查看个人信息
- 预约课程
- 查看预约记录

## 文件上传配置

系统文件上传默认保存到 `D:/gym-upload/` 目录，可在 `application.yml` 中修改：

```yaml
file:
  upload-path: D:/gym-upload/
```

## 开发说明

### 后端端口
- 默认端口：8080

### 前端端口
- 默认端口：5174

### 数据库配置
- 数据库名：gym_management
- 用户名：root
- 密码：xsb123456

## 注意事项

1. 确保MySQL服务已启动
2. 确保数据库已创建并导入测试数据
3. 首次运行需要安装Maven依赖和npm依赖
4. 文件上传目录需要有写入权限

## 项目截图

登录页面和后台管理页面已实现完整的UI交互，包含：
- 专业的登录/注册页面设计
- 后台首页数据统计图表（7个图表）
- 各模块的增删改查功能
- 分页、搜索、筛选功能
- 图片上传功能
