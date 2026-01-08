# 产品管理系统微服务项目

基于Spring Cloud Alibaba的产品管理系统微服务项目，实现了用户认证、授权和产品管理功能。

## 项目概述

本项目是一个完整的微服务架构系统，包含以下核心功能：

- **用户认证与授权**：支持数据库认证、GitHub OAuth2和LDAP认证
- **角色权限管理**：USER、EDITOR、PRODUCT_ADMIN三种角色
- **产品管理**：产品的增删改查，支持分页、搜索和分类筛选
- **API网关**：统一的API入口，路由转发和跨域处理
- **服务注册与配置**：使用Nacos实现服务注册和配置中心

## 技术栈

### 后端技术
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Cloud 2023.0.0**
- **Spring Cloud Alibaba 2023.0.0.0**
- **Spring Security 6**
- **Spring Authorization Server 1.2.0**
- **MyBatis-Plus 3.5.5**
- **MySQL 8.0**
- **Nacos 2.2.3**
- **Flyway 10.0.1**

### 基础设施
- **Docker & Docker Compose**
- **OpenLDAP 1.5.0**

## 项目结构

```
product-management-system/
├── common/                    # 公共模块
├── gateway/                   # API网关服务
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/luban/gateway/
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── bootstrap.yml
│   └── Dockerfile
├── uaa/                       # 认证授权服务
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/luban/uaa/
│   │   │   │   ├── config/    # 配置类
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── entity/
│   │   │   │   └── dto/
│   │   │   └── resources/
│   │   │       ├── db/migration/  # Flyway数据库迁移脚本
│   │   │       ├── application.yml
│   │   │       └── bootstrap.yml
│   └── Dockerfile
├── product/                   # 产品服务
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/luban/product/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── service/
│   │   │   │   ├── repository/
│   │   │   │   ├── entity/
│   │   │   │   └── dto/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       ├── application.yml
│   │   │       └── bootstrap.yml
│   └── Dockerfile
├── docker-compose.yml         # Docker Compose配置
├── nacos_config.sql           # Nacos配置数据库初始化脚本
├── uaa.sql                    # UAA数据库初始化脚本
├── product.sql                # Product数据库初始化脚本
├── ldap-init.ldif             # LDAP初始化数据
└── pom.xml                    # 父级POM文件
```

## 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+
- Maven 3.8+
- Java 17+

### 启动项目

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd product-management-system
   ```

2. **启动所有服务**
   ```bash
   docker-compose up -d
   ```

3. **查看服务状态**
   ```bash
   docker-compose ps
   ```

4. **查看日志**
   ```bash
   docker-compose logs -f
   ```

### 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| Gateway | 7573 | API网关 |
| UAA | 8080 | 认证授权服务 |
| Product | 8081 | 产品服务 |
| MySQL | 3306 | 数据库 |
| Nacos | 8848 | 服务注册与配置中心 |
| LDAP | 389 | LDAP服务 |

## API文档

### Gateway服务

**基础URL**: `http://localhost:7573`

### UAA服务

**基础URL**: `http://localhost:7573/api/uaa`

#### 认证端点

- **POST** `/oauth2/token` - 获取访问令牌
- **GET** `/oauth2/authorize` - 授权端点
- **GET** `/.well-known/jwks.json` - JWT公钥端点

### Product服务

**基础URL**: `http://localhost:7573/api/product`

#### 产品管理API

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/products` | USER | 获取产品列表 |
| GET | `/products/{id}` | USER | 获取产品详情 |
| POST | `/products` | EDITOR/PRODUCT_ADMIN | 创建产品 |
| PUT | `/products/{id}` | EDITOR/PRODUCT_ADMIN | 更新产品 |
| DELETE | `/products/{id}` | PRODUCT_ADMIN | 删除产品 |

#### API文档

访问Swagger UI查看完整API文档：
- Gateway: `http://localhost:7573/swagger-ui.html`
- Product: `http://localhost:8081/swagger-ui.html`

## 认证方式

### 1. 数据库认证

默认管理员账号：
- 用户名: `admin`
- 密码: `admin123`

### 2. GitHub OAuth2认证

配置环境变量：
```bash
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret
```

### 3. LDAP认证

LDAP认证已配置，默认LDAP用户：
- 用户名: `user1` / 密码: `password123`
- 用户名: `editor1` / 密码: `password123`
- 用户名: `product_admin1` / 密码: `password123`

LDAP配置信息：
- 服务器: `ldap://localhost:389`
- Base DN: `dc=example,dc=com`
- 管理员: `cn=admin,dc=example,dc=com`

详细LDAP配置请查看[ldap-init.ldif](file:///c:/mycode/work/product-management-system/ldap-init.ldif)文件。

## 角色权限

| 角色 | 权限 |
|------|------|
| USER | 查看产品列表和详情 |
| EDITOR | 创建和更新产品 |
| PRODUCT_ADMIN | 删除产品，拥有所有权限 |

## 数据库设计

### UAA数据库

- `users` - 用户表
- `roles` - 角色表
- `user_roles` - 用户角色关联表

### Product数据库

- `products` - 产品表

## 配置说明

### Nacos配置中心

访问Nacos控制台：`http://localhost:8848/nacos`
- 用户名: `nacos`
- 密码: `nacos`

在Nacos中可以动态配置各服务的配置文件。

## 开发指南

### 本地开发

1. **启动MySQL和Nacos**
   ```bash
   docker-compose up -d mysql nacos
   ```

2. **启动应用服务**
   ```bash
   # 启动Gateway
   cd gateway
   mvn spring-boot:run

   # 启动UAA
   cd uaa
   mvn spring-boot:run

   # 启动Product
   cd product
   mvn spring-boot:run
   ```

### 添加新服务

1. 创建新的Maven模块
2. 添加依赖配置
3. 实现业务逻辑
4. 配置Dockerfile
5. 更新docker-compose.yml

## 常见问题

### 服务启动失败

1. 检查Docker容器状态：`docker-compose ps`
2. 查看服务日志：`docker-compose logs <service-name>`
3. 确保所有依赖服务已启动

### 数据库连接失败

1. 检查MySQL容器是否正常运行
2. 验证数据库连接配置
3. 确认数据库已创建

### Nacos连接失败

1. 检查Nacos容器状态
2. 访问Nacos控制台验证服务注册
3. 检查网络配置

## 部署说明

### 生产环境部署

1. 修改数据库密码
2. 配置HTTPS
3. 配置日志收集
4. 配置监控告警
5. 配置备份策略

### 环境变量配置

```bash
# MySQL配置
MYSQL_ROOT_PASSWORD=your-password

# GitHub OAuth2配置
GITHUB_CLIENT_ID=your-client-id
GITHUB_CLIENT_SECRET=your-client-secret

# Nacos配置
NACOS_SERVER_ADDR=nacos:8848
```

## 贡献指南

1. Fork项目
2. 创建特性分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 许可证

MIT License

## 联系方式

如有问题，请提交Issue或联系项目维护者。
