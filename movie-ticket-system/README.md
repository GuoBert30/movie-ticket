# 电影票务系统后端

## 项目简介

电影票务系统后端是一个基于Spring Boot + MyBatis-Plus + MySQL + Redis的电影票务管理系统，提供完整的用户购票、影院管理、影片管理等功能。

## 技术栈

- **后端框架**: Spring Boot 2.7.18
- **ORM框架**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0.33
- **缓存**: Redis
- **安全框架**: Spring Security + JWT
- **API文档**: SpringDoc OpenAPI 3
- **构建工具**: Maven

## 项目结构

```
movie-ticket-system/
├── src/main/java/com/movie/
│   ├── config/              # 配置类
│   ├── controller/           # 控制器
│   ├── dto/                 # 数据传输对象
│   ├── entity/              # 实体类
│   ├── filter/              # 过滤器
│   ├── interceptor/          # 拦截器
│   ├── mapper/              # 数据访问层
│   ├── service/             # 业务逻辑层
│   │   └── impl/          # 业务逻辑实现
│   ├── util/                # 工具类
│   ├── vo/                  # 视图对象
│   └── common/              # 公共类
└── src/main/resources/
    ├── mapper/              # MyBatis映射文件
    ├── db/                  # 数据库脚本
    └── application.yml      # 配置文件
```

## 核心功能

### 用户模块
- 用户注册、登录、登出
- JWT令牌认证
- 用户信息管理

### 影片模块
- 影片列表查询（支持分页、筛选）
- 影片详情查询
- 影片添加、修改、删除
- 影片状态管理

### 影院模块
- 影院列表查询（支持分页、筛选）
- 影院详情查询
- 影院添加、修改、删除
- 影院状态管理

### 影厅模块
- 影厅列表查询（支持分页、筛选）
- 影厅详情查询
- 影厅添加、修改、删除
- 影厅状态管理

### 座位模块
- 座位列表查询（支持分页、筛选）
- 座位详情查询
- 座位添加、修改、删除
- 座位状态管理
- 座位锁定/解锁

### 排片模块
- 排片列表查询（支持分页、筛选）
- 排片详情查询
- 排片添加、修改、删除
- 排片状态管理

### 订单模块
- 订单列表查询（支持分页、筛选）
- 订单详情查询
- 订单创建、支付、取消
- 订单状态管理

### 退票模块
- 退票申请列表查询（支持分页、筛选）
- 退票申请详情查询
- 退票申请创建、处理
- 退票申请状态管理

### 管理员模块
- 管理员列表查询（支持分页、筛选）
- 管理员详情查询
- 管理员添加、修改、删除
- 管理员登录、状态管理

### 统计模块
- 票房统计
- 上座率统计
- 用户统计

## 性能优化

### Redis缓存
- 热点数据缓存（影片列表、影片详情）
- 缓存自动过期和清理
- 缓存键管理

### 数据库索引
- 为所有表的关键字段添加索引
- 优化查询性能

### 接口监控
- 接口响应时间监控
- 慢接口告警（超过1秒）

## 安全加固

### 访问频率限制
- 基于IP的请求频率限制
- 每分钟最多100次请求

### 密码加密
- BCrypt加密（强度12）

### SQL注入防护
- MyBatis预编译语句
- 安全配置

### XSS防护
- 请求参数过滤
- 特殊字符转义

## API文档

启动项目后，访问以下地址查看API文档：
- Swagger UI: http://localhost:8080/api/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api/v3/api-docs

## 数据库初始化

1. 创建数据库：`movie_ticket_system`
2. 执行初始化脚本：`src/main/resources/db/movie_ticket_system.sql`
3. 执行索引优化脚本：`src/main/resources/db/index_optimization.sql`

## 配置说明

### application.yml
```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/movie_ticket_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver

  redis:
    host: localhost
    port: 6379
    database: 0
    timeout: 3000ms

jwt:
  secret: mySecretKeyForJwtTokenGenerationThatIsLongEnough
  expiration: 86400000
```

## 测试

### 单元测试
- 实体类映射测试
- Service层方法测试
- 工具类功能测试

### 集成测试
- API接口功能测试
- 核心业务流程测试（购票、支付、退票）
- 边界情况测试

运行测试：
```bash
mvn test
```

## 构建与运行

### 编译
```bash
mvn clean compile
```

### 运行
```bash
mvn spring-boot:run
```

### 打包
```bash
mvn clean package
```

## 开发规范

1. **严格按照MySQL设计文档**：所有实体类字段必须与数据库设计保持一致
2. **严格按照API接口规则**：所有API接口路径、请求方法、参数格式、响应格式必须与API接口规则文档保持一致
3. **代码质量要求**：
   - 遵循Java编码规范
   - 实现完整的参数验证
   - 实现统一的异常处理
   - 实现详细的日志记录
4. **安全性要求**：
   - 所有敏感数据必须加密存储
   - 所有API接口必须进行权限验证
   - 实现防止SQL注入、XSS攻击等安全措施
5. **性能要求**：
   - 实现Redis缓存机制
   - 优化数据库查询（索引、分页）
   - 实现接口响应时间监控

## 版本历史

- v1.0.0 - 初始版本，实现所有核心功能

## 作者

电影票务系统开发团队

## 许可证

MIT License
