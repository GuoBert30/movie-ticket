# 电影票务系统API接口规则文档

## 1. 接口设计规范

### 1.1 基本规范
- **接口风格**: RESTful API
- **请求方法**: GET、POST、PUT、DELETE
- **数据格式**: JSON
- **字符编码**: UTF-8
- **接口版本**: 使用路径参数进行版本控制，如 `/api/v1/users`
- **响应格式**: 统一响应格式，包含状态码、消息和数据

### 1.2 命名规范
- **路径命名**: 小写字母，单词间用连字符 `-` 分隔
- **参数命名**: 驼峰命名法
- **接口命名**: 动词+名词，如 `GET /api/v1/films` 获取影片列表

### 1.3 安全规范
- **认证方式**: JWT Token认证
- **Token传递**: 通过 `Authorization` 请求头传递，格式为 `Bearer {token}`
- **密码加密**: 客户端密码加密后传输，服务端使用BCrypt再次加密存储
- **接口限速**: 对敏感接口实施请求频率限制

### 1.4 错误处理
- **错误码**: 使用HTTP状态码+自定义错误码
- **错误响应格式**: 统一错误响应格式
- **错误日志**: 详细记录错误信息，便于排查

## 2. 统一响应格式

### 2.1 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 2.2 失败响应
```json
{
  "code": 400,
  "message": "操作失败",
  "error": "具体错误信息"
}
```

## 3. 认证模块API

### 3.1 用户注册
- **路径**: `/api/v1/auth/register`
- **方法**: POST
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `username` | String | 是 | 用户名 |
  | `password` | String | 是 | 密码 |
  | `phone` | String | 否 | 手机号 |
  | `email` | String | 否 | 邮箱 |
  | `nickname` | String | 否 | 昵称 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 用户ID |
  | `username` | String | 用户名 |
  | `nickname` | String | 昵称 |
  | `token` | String | JWT令牌 |

### 3.2 用户登录
- **路径**: `/api/v1/auth/login`
- **方法**: POST
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `username` | String | 是 | 用户名/手机号/邮箱 |
  | `password` | String | 是 | 密码 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 用户ID |
  | `username` | String | 用户名 |
  | `nickname` | String | 昵称 |
  | `token` | String | JWT令牌 |
  | `expireTime` | Long | 令牌过期时间戳 |

### 3.3 刷新令牌
- **路径**: `/api/v1/auth/refresh`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `token` | String | 新的JWT令牌 |
  | `expireTime` | Long | 新令牌过期时间戳 |

### 3.4 用户登出
- **路径**: `/api/v1/auth/logout`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **响应数据**: 无

## 4. 用户模块API

### 4.1 获取用户信息
- **路径**: `/api/v1/users/me`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 用户ID |
  | `username` | String | 用户名 |
  | `phone` | String | 手机号 |
  | `email` | String | 邮箱 |
  | `nickname` | String | 昵称 |
  | `avatar` | String | 头像URL |
  | `gender` | Integer | 性别 |
  | `birthDate` | String | 生日 |
  | `createdTime` | String | 创建时间 |

### 4.2 更新用户信息
- **路径**: `/api/v1/users/me`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `nickname` | String | 否 | 昵称 |
  | `avatar` | String | 否 | 头像URL |
  | `gender` | Integer | 否 | 性别 |
  | `birthDate` | String | 否 | 生日 |
- **响应数据**: 更新后的用户信息

### 4.3 修改密码
- **路径**: `/api/v1/users/password`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `oldPassword` | String | 是 | 旧密码 |
  | `newPassword` | String | 是 | 新密码 |
- **响应数据**: 无

## 5. 影片模块API

### 5.1 获取影片列表
- **路径**: `/api/v1/films`
- **方法**: GET
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | Integer | 否 | 页码，默认1 |
  | `size` | Integer | 否 | 每页大小，默认10 |
  | `status` | Integer | 否 | 影片状态(0:下架,1:上映中,2:即将上映) |
  | `type` | String | 否 | 影片类型 |
  | `year` | Integer | 否 | 上映年份 |
  | `country` | String | 否 | 国家/地区 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `total` | Long | 总条数 |
  | `pages` | Integer | 总页数 |
  | `list` | Array | 影片列表 |

### 5.2 获取影片详情
- **路径**: `/api/v1/films/{id}`
- **方法**: GET
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影片ID |
- **响应数据**: 影片详情

### 5.3 创建影片
- **路径**: `/api/v1/films`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `title` | String | 是 | 影片标题 |
  | `originalTitle` | String | 否 | 原版标题 |
  | `director` | String | 否 | 导演 |
  | `actors` | String | 否 | 主演 |
  | `type` | String | 否 | 类型 |
  | `duration` | Integer | 否 | 时长(分钟) |
  | `releaseDate` | String | 否 | 上映日期 |
  | `country` | String | 否 | 国家/地区 |
  | `language` | String | 否 | 语言 |
  | `posterUrl` | String | 否 | 海报URL |
  | `coverUrl` | String | 否 | 封面URL |
  | `trailerUrl` | String | 否 | 预告片URL |
  | `description` | String | 否 | 描述 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 创建的影片信息

### 5.4 更新影片
- **路径**: `/api/v1/films/{id}`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影片ID |
- **请求参数**: 同创建影片
- **响应数据**: 更新后的影片信息

### 5.5 删除影片
- **路径**: `/api/v1/films/{id}`
- **方法**: DELETE
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影片ID |
- **响应数据**: 无

## 6. 影院模块API

### 6.1 获取影院列表
- **路径**: `/api/v1/cinemas`
- **方法**: GET
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | Integer | 否 | 页码，默认1 |
  | `size` | Integer | 否 | 每页大小，默认10 |
  | `city` | String | 否 | 城市 |
  | `district` | String | 否 | 区域 |
  | `status` | Integer | 否 | 状态(0:关闭,1:营业) |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `total` | Long | 总条数 |
  | `pages` | Integer | 总页数 |
  | `list` | Array | 影院列表 |

### 6.2 获取影院详情
- **路径**: `/api/v1/cinemas/{id}`
- **方法**: GET
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影院ID |
- **响应数据**: 影院详情

### 6.3 创建影院
- **路径**: `/api/v1/cinemas`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `name` | String | 是 | 影院名称 |
  | `address` | String | 是 | 地址 |
  | `phone` | String | 否 | 联系电话 |
  | `city` | String | 是 | 城市 |
  | `district` | String | 否 | 区域 |
  | `longitude` | BigDecimal | 否 | 经度 |
  | `latitude` | BigDecimal | 否 | 纬度 |
  | `facilities` | String | 否 | 设施信息 |
  | `description` | String | 否 | 描述 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 创建的影院信息

### 6.4 更新影院
- **路径**: `/api/v1/cinemas/{id}`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影院ID |
- **请求参数**: 同创建影院
- **响应数据**: 更新后的影院信息

### 6.5 删除影院
- **路径**: `/api/v1/cinemas/{id}`
- **方法**: DELETE
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影院ID |
- **响应数据**: 无

## 7. 影厅模块API

### 7.1 获取影厅列表
- **路径**: `/api/v1/halls`
- **方法**: GET
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `cinemaId` | Long | 否 | 影院ID |
  | `status` | Integer | 否 | 状态(0:停用,1:启用) |
- **响应数据**: 影厅列表

### 7.2 获取影厅详情
- **路径**: `/api/v1/halls/{id}`
- **方法**: GET
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影厅ID |
- **响应数据**: 影厅详情

### 7.3 创建影厅
- **路径**: `/api/v1/halls`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `cinemaId` | Long | 是 | 影院ID |
  | `name` | String | 是 | 影厅名称 |
  | `totalSeats` | Integer | 是 | 总座位数 |
  | `rowCount` | Integer | 是 | 行数 |
  | `colCount` | Integer | 是 | 列数 |
  | `layoutConfig` | String | 否 | 座位布局配置 |
  | `facilities` | String | 否 | 影厅设施 |
  | `type` | String | 否 | 影厅类型 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 创建的影厅信息

### 7.4 更新影厅
- **路径**: `/api/v1/halls/{id}`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影厅ID |
- **请求参数**: 同创建影厅
- **响应数据**: 更新后的影厅信息

### 7.5 删除影厅
- **路径**: `/api/v1/halls/{id}`
- **方法**: DELETE
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 影厅ID |
- **响应数据**: 无

## 8. 座位模块API

### 8.1 获取座位列表
- **路径**: `/api/v1/seats`
- **方法**: GET
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `hallId` | Long | 是 | 影厅ID |
- **响应数据**: 座位列表

### 8.2 获取座位详情
- **路径**: `/api/v1/seats/{id}`
- **方法**: GET
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 座位ID |
- **响应数据**: 座位详情

## 9. 排片模块API

### 9.1 获取排片列表
- **路径**: `/api/v1/schedules`
- **方法**: GET
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `cinemaId` | Long | 否 | 影院ID |
  | `hallId` | Long | 否 | 影厅ID |
  | `filmId` | Long | 否 | 影片ID |
  | `date` | String | 否 | 排片日期 |
  | `status` | Integer | 否 | 状态(0:取消,1:正常) |
  | `page` | Integer | 否 | 页码，默认1 |
  | `size` | Integer | 否 | 每页大小，默认10 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `total` | Long | 总条数 |
  | `pages` | Integer | 总页数 |
  | `list` | Array | 排片列表 |

### 9.2 获取排片详情
- **路径**: `/api/v1/schedules/{id}`
- **方法**: GET
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 排片ID |
- **响应数据**: 排片详情

### 9.3 创建排片
- **路径**: `/api/v1/schedules`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `cinemaId` | Long | 是 | 影院ID |
  | `hallId` | Long | 是 | 影厅ID |
  | `filmId` | Long | 是 | 影片ID |
  | `startTime` | String | 是 | 开始时间 |
  | `endTime` | String | 是 | 结束时间 |
  | `price` | BigDecimal | 是 | 票价 |
  | `remainingSeats` | Integer | 是 | 剩余座位数 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 创建的排片信息

### 9.4 更新排片
- **路径**: `/api/v1/schedules/{id}`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 排片ID |
- **请求参数**: 同创建排片
- **响应数据**: 更新后的排片信息

### 9.5 删除排片
- **路径**: `/api/v1/schedules/{id}`
- **方法**: DELETE
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 排片ID |
- **响应数据**: 无

## 10. 订单模块API

### 10.1 创建订单
- **路径**: `/api/v1/orders`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `scheduleId` | Long | 是 | 场次ID |
  | `seatIds` | Array<Long> | 是 | 座位ID列表 |
  | `paymentAmount` | BigDecimal | 是 | 实付金额 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `orderId` | Long | 订单ID |
  | `orderNo` | String | 订单号 |
  | `expireTime` | String | 过期时间 |

### 10.2 获取订单列表
- **路径**: `/api/v1/orders`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `status` | Integer | 否 | 订单状态(0:待支付,1:已支付,2:已取消,3:已退款,4:已完成) |
  | `page` | Integer | 否 | 页码，默认1 |
  | `size` | Integer | 否 | 每页大小，默认10 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `total` | Long | 总条数 |
  | `pages` | Integer | 总页数 |
  | `list` | Array | 订单列表 |

### 10.3 获取订单详情
- **路径**: `/api/v1/orders/{id}`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 订单ID |
- **响应数据**: 订单详情

### 10.4 支付订单
- **路径**: `/api/v1/orders/{id}/pay`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 订单ID |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `paymentMethod` | String | 是 | 支付方式 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `success` | Boolean | 是否支付成功 |
  | `ticketQrCode` | String | 电子票二维码 |

### 10.5 取消订单
- **路径**: `/api/v1/orders/{id}/cancel`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 订单ID |
- **响应数据**: 无

## 11. 退票模块API

### 11.1 提交退票申请
- **路径**: `/api/v1/refunds`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `orderId` | Long | 是 | 订单ID |
  | `reason` | String | 是 | 退票原因 |
  | `refundAmount` | BigDecimal | 是 | 退款金额 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `refundId` | Long | 退票申请ID |

### 11.2 获取退票申请列表
- **路径**: `/api/v1/refunds`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `status` | Integer | 否 | 状态(0:待处理,1:已批准,2:已拒绝) |
  | `page` | Integer | 否 | 页码，默认1 |
  | `size` | Integer | 否 | 每页大小，默认10 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `total` | Long | 总条数 |
  | `pages` | Integer | 总页数 |
  | `list` | Array | 退票申请列表 |

### 11.3 处理退票申请
- **路径**: `/api/v1/refunds/{id}/process`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 退票申请ID |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `status` | Integer | 是 | 处理状态(1:已批准,2:已拒绝) |
  | `processorId` | Long | 是 | 处理人ID |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `success` | Boolean | 是否处理成功 |

## 12. 管理员模块API

### 12.1 管理员登录
- **路径**: `/api/v1/admin/login`
- **方法**: POST
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `username` | String | 是 | 用户名 |
  | `password` | String | 是 | 密码 |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `token` | String | JWT令牌 |
  | `admin` | Object | 管理员信息 |

### 12.2 获取管理员列表
- **路径**: `/api/v1/admin/administrators`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | Integer | 否 | 页码，默认1 |
  | `size` | Integer | 否 | 每页大小，默认10 |
  | `status` | Integer | 否 | 状态(0:禁用,1:启用) |
- **响应数据**:
  | 字段名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `total` | Long | 总条数 |
  | `pages` | Integer | 总页数 |
  | `list` | Array | 管理员列表 |

### 12.3 创建管理员
- **路径**: `/api/v1/admin/administrators`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `username` | String | 是 | 用户名 |
  | `password` | String | 是 | 密码 |
  | `realName` | String | 否 | 真实姓名 |
  | `phone` | String | 否 | 联系电话 |
  | `email` | String | 否 | 邮箱 |
  | `role` | String | 否 | 角色(super_admin/operator) |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 创建的管理员信息

### 12.4 更新管理员
- **路径**: `/api/v1/admin/administrators/{id}`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 管理员ID |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `realName` | String | 否 | 真实姓名 |
  | `phone` | String | 否 | 联系电话 |
  | `email` | String | 否 | 邮箱 |
  | `role` | String | 否 | 角色 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 更新后的管理员信息

### 12.5 删除管理员
- **路径**: `/api/v1/admin/administrators/{id}`
- **方法**: DELETE
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Long | 管理员ID |
- **响应数据**: 无

## 13. 系统配置模块API

### 13.1 获取系统配置
- **路径**: `/api/v1/system/configs`
- **方法**: GET
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `key` | String | 否 | 配置键 |
  | `type` | String | 否 | 配置类型 |
- **响应数据**: 配置列表

### 13.2 创建系统配置
- **路径**: `/api/v1/system/configs`
- **方法**: POST
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `key` | String | 是 | 配置键 |
  | `value` | String | 是 | 配置值 |
  | `description` | String | 否 | 配置描述 |
  | `type` | String | 否 | 配置类型 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 创建的配置信息

### 13.3 更新系统配置
- **路径**: `/api/v1/system/configs/{id}`
- **方法**: PUT
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Integer | 配置ID |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `value` | String | 是 | 配置值 |
  | `description` | String | 否 | 配置描述 |
  | `status` | Integer | 否 | 状态 |
- **响应数据**: 更新后的配置信息

### 13.4 删除系统配置
- **路径**: `/api/v1/system/configs/{id}`
- **方法**: DELETE
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **路径参数**:
  | 参数名 | 类型 | 描述 |
  | :--- | :--- | :--- |
  | `id` | Integer | 配置ID |
- **响应数据**: 无

## 14. 统计模块API

### 14.1 获取票房统计
- **路径**: `/api/v1/stats/box-office`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `startDate` | String | 是 | 开始日期 |
  | `endDate` | String | 是 | 结束日期 |
  | `filmId` | Long | 否 | 影片ID |
- **响应数据**: 票房统计数据

### 14.2 获取上座率统计
- **路径**: `/api/v1/stats/occupancy`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `cinemaId` | Long | 否 | 影院ID |
  | `startDate` | String | 是 | 开始日期 |
  | `endDate` | String | 是 | 结束日期 |
- **响应数据**: 上座率统计数据

### 14.3 获取用户统计
- **路径**: `/api/v1/stats/users`
- **方法**: GET
- **请求头**:
  | 头名称 | 值 |
  | :--- | :--- |
  | `Authorization` | `Bearer {token}` |
- **请求参数**:
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `startDate` | String | 是 | 开始日期 |
  | `endDate` | String | 是 | 结束日期 |
- **响应数据**: 用户统计数据

## 15. 响应状态码

### 15.1 成功状态码
- **200**: 请求成功
- **201**: 创建成功
- **204**: 删除成功

### 15.2 错误状态码
- **400**: 请求参数错误
- **401**: 未授权
- **403**: 禁止访问
- **404**: 资源不存在
- **405**: 请求方法错误
- **500**: 服务器内部错误
- **501**: 接口未实现

## 16. 接口版本控制

- **v1**: 初始版本

## 17. 示例请求与响应

### 17.1 示例1: 用户登录

**请求**:
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "user1",
  "password": "123456"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "user1",
    "nickname": "用户1",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expireTime": 1678901234567
  }
}
```

### 17.2 示例2: 获取影片列表

**请求**:
```http
GET /api/v1/films?page=1&size=10&status=1
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "total": 100,
    "pages": 10,
    "list": [
      {
        "id": 1,
        "title": "电影标题",
        "originalTitle": "Original Title",
        "director": "导演",
        "actors": "演员1, 演员2",
        "type": "动作, 冒险",
        "duration": 120,
        "releaseDate": "2024-01-01",
        "country": "中国",
        "language": "汉语",
        "posterUrl": "https://example.com/poster.jpg",
        "description": "电影描述",
        "rating": 9.0,
        "status": 1
      }
    ]
  }
}
```

### 17.3 示例3: 创建订单

**请求**:
```http
POST /api/v1/orders
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

{
  "scheduleId": 1,
  "seatIds": [1, 2, 3],
  "paymentAmount": 99.9
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "orderId": 1,
    "orderNo": "ORD20240101123456789",
    "expireTime": "2024-01-01T12:30:00"
  }
}
```

## 18. 接口调用注意事项

1. **认证令牌**: 所有需要认证的接口必须在请求头中携带有效的JWT令牌
2. **参数验证**: 客户端应确保传递的参数符合接口要求，避免因参数错误导致请求失败
3. **错误处理**: 客户端应根据响应的状态码和错误信息进行适当的错误处理
4. **请求频率**: 避免频繁调用接口，特别是查询类接口，应合理使用缓存
5. **数据安全**: 敏感数据如密码等应进行加密后传输
6. **接口版本**: 当接口版本更新时，应及时更新客户端调用的接口版本

## 19. 总结

本API接口规则文档定义了电影票务系统的所有接口规范和路径，为前后端开发提供了统一的标准。在实际开发过程中，应严格按照本文档的规范进行接口开发和调用，确保系统的一致性和可维护性。

如有接口变更或新增需求，应及时更新本文档，确保文档与实际实现保持一致。