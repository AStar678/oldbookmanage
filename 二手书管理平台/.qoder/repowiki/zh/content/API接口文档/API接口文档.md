# API接口文档

<cite>
**本文引用的文件**
- [SecondhandBookApplication.java](file://backend/src/main/java/com/book/secondhand/SecondhandBookApplication.java)
- [application.yml](file://backend/src/main/resources/application.yml)
- [Result.java](file://backend/src/main/java/com/book/secondhand/common/Result.java)
- [GlobalExceptionHandler.java](file://backend/src/main/java/com/book/secondhand/common/GlobalExceptionHandler.java)
- [JwtUtils.java](file://backend/src/main/java/com/book/secondhand/utils/JwtUtils.java)
- [JwtInterceptor.java](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java)
- [AuthController.java](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java)
- [AgentController.java](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java)
- [BookInfoController.java](file://backend/src/main/java/com/book/secondhand/controller/BookInfoController.java)
- [InventoryController.java](file://backend/src/main/java/com/book/secondhand/controller/InventoryController.java)
- [SalesOrderController.java](file://backend/src/main/java/com/book/secondhand/controller/SalesOrderController.java)
- [ExchangeController.java](file://backend/src/main/java/com/book/secondhand/controller/ExchangeController.java)
- [StatisticsController.java](file://backend/src/main/java/com/book/secondhand/controller/StatisticsController.java)
- [WarehouseShelfController.java](file://backend/src/main/java/com/book/secondhand/controller/WarehouseShelfController.java)
- [LoginRequest.java](file://backend/src/main/java/com/book/secondhand/dto/LoginRequest.java)
- [OrderRequest.java](file://backend/src/main/java/com/book/secondhand/dto/OrderRequest.java)
- [InboundRequest.java](file://backend/src/main/java/com/book/secondhand/dto/InboundRequest.java)
- [ExchangeRequest.java](file://backend/src/main/java/com/book/secondhand/dto/ExchangeRequest.java)
- [User.java](file://backend/src/main/java/com/book/secondhand/entity/User.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本项目为“二手书管理平台”，提供从用户认证到库存、订单、换货、统计与仓库货架查询的完整后端API能力。所有接口遵循RESTful风格，统一以JSON响应，并通过JWT进行认证与鉴权。本文档面向前端开发者，提供接口清单、请求/响应格式、状态码说明、认证流程、参数校验与错误处理机制，以及集成示例。

## 项目结构
后端采用Spring Boot工程，主要模块划分如下：
- 控制器层：按功能域拆分，如认证、代理、图书、库存、订单、换货、统计、货架等
- 服务层：封装业务逻辑
- 数据访问层：MyBatis-Plus Mapper
- 实体与DTO：对应数据库表与接口入参/出参
- 公共组件：统一响应包装、全局异常处理、JWT工具与拦截器
- 配置：数据库、Redis、Jackson、MyBatis-Plus、JWT配置

```mermaid
graph TB
subgraph "应用入口"
APP["SecondhandBookApplication<br/>启动类"]
end
subgraph "Web层"
CTRL_AUTH["AuthController<br/>认证接口"]
CTRL_AGENT["AgentController<br/>代理管理"]
CTRL_BOOK["BookInfoController<br/>书籍信息"]
CTRL_INV["InventoryController<br/>库存管理"]
CTRL_ORDER["SalesOrderController<br/>销售订单"]
CTRL_EXCHANGE["ExchangeController<br/>换货管理"]
CTRL_STAT["StatisticsController<br/>统计分析"]
CTRL_SHELF["WarehouseShelfController<br/>仓库货架"]
end
subgraph "服务层"
SVC_AUTH["AuthService"]
SVC_AGENT["AgentService"]
SVC_BOOK["BookInfoService"]
SVC_INV["InventoryService"]
SVC_ORDER["SalesOrderService"]
SVC_EXCHANGE["ExchangeService"]
SVC_SHELF["WarehouseShelfService"]
end
subgraph "数据访问层"
MAPPER_USER["UserMapper"]
MAPPER_AGENT["AgentMapper"]
MAPPER_BOOK["BookInfoMapper"]
MAPPER_INV["InventoryMapper"]
MAPPER_ORDER["SalesOrderMapper"]
MAPPER_EXCHANGE["ExchangeRecordMapper"]
MAPPER_SHELF["WarehouseShelfMapper"]
end
subgraph "公共组件"
RESULT["Result<br/>统一响应"]
EX_HANDLER["GlobalExceptionHandler<br/>全局异常处理"]
JWT_UTIL["JwtUtils<br/>JWT工具"]
JWT_INT["JwtInterceptor<br/>JWT拦截器"]
end
APP --> CTRL_AUTH
APP --> CTRL_AGENT
APP --> CTRL_BOOK
APP --> CTRL_INV
APP --> CTRL_ORDER
APP --> CTRL_EXCHANGE
APP --> CTRL_STAT
APP --> CTRL_SHELF
CTRL_AUTH --> SVC_AUTH
CTRL_AGENT --> SVC_AGENT
CTRL_BOOK --> SVC_BOOK
CTRL_INV --> SVC_INV
CTRL_ORDER --> SVC_ORDER
CTRL_EXCHANGE --> SVC_EXCHANGE
CTRL_SHELF --> SVC_SHELF
SVC_AUTH --> MAPPER_USER
SVC_AGENT --> MAPPER_AGENT
SVC_BOOK --> MAPPER_BOOK
SVC_INV --> MAPPER_INV
SVC_ORDER --> MAPPER_ORDER
SVC_EXCHANGE --> MAPPER_EXCHANGE
SVC_SHELF --> MAPPER_SHELF
CTRL_AUTH --> RESULT
CTRL_AGENT --> RESULT
CTRL_BOOK --> RESULT
CTRL_INV --> RESULT
CTRL_ORDER --> RESULT
CTRL_EXCHANGE --> RESULT
CTRL_STAT --> RESULT
CTRL_SHELF --> RESULT
CTRL_AUTH --> EX_HANDLER
CTRL_AGENT --> EX_HANDLER
CTRL_BOOK --> EX_HANDLER
CTRL_INV --> EX_HANDLER
CTRL_ORDER --> EX_HANDLER
CTRL_EXCHANGE --> EX_HANDLER
CTRL_STAT --> EX_HANDLER
CTRL_SHELF --> EX_HANDLER
CTRL_AUTH --> JWT_UTIL
CTRL_AGENT --> JWT_UTIL
CTRL_BOOK --> JWT_UTIL
CTRL_INV --> JWT_UTIL
CTRL_ORDER --> JWT_UTIL
CTRL_EXCHANGE --> JWT_UTIL
CTRL_STAT --> JWT_UTIL
CTRL_SHELF --> JWT_UTIL
CTRL_AUTH --> JWT_INT
CTRL_AGENT --> JWT_INT
CTRL_BOOK --> JWT_INT
CTRL_INV --> JWT_INT
CTRL_ORDER --> JWT_INT
CTRL_EXCHANGE --> JWT_INT
CTRL_STAT --> JWT_INT
CTRL_SHELF --> JWT_INT
```

图表来源
- [SecondhandBookApplication.java:1-12](file://backend/src/main/java/com/book/secondhand/SecondhandBookApplication.java#L1-L12)
- [AuthController.java:1-23](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java#L1-L23)
- [AgentController.java:1-56](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java#L1-L56)
- [BookInfoController.java:1-54](file://backend/src/main/java/com/book/secondhand/controller/BookInfoController.java#L1-L54)
- [InventoryController.java:1-66](file://backend/src/main/java/com/book/secondhand/controller/InventoryController.java#L1-L66)
- [SalesOrderController.java:1-61](file://backend/src/main/java/com/book/secondhand/controller/SalesOrderController.java#L1-L61)
- [ExchangeController.java:1-31](file://backend/src/main/java/com/book/secondhand/controller/ExchangeController.java#L1-L31)
- [StatisticsController.java:1-74](file://backend/src/main/java/com/book/secondhand/controller/StatisticsController.java#L1-L74)
- [WarehouseShelfController.java:1-25](file://backend/src/main/java/com/book/secondhand/controller/WarehouseShelfController.java#L1-L25)
- [Result.java:1-45](file://backend/src/main/java/com/book/secondhand/common/Result.java#L1-L45)
- [GlobalExceptionHandler.java:1-23](file://backend/src/main/java/com/book/secondhand/common/GlobalExceptionHandler.java#L1-L23)
- [JwtUtils.java:1-67](file://backend/src/main/java/com/book/secondhand/utils/JwtUtils.java#L1-L67)
- [JwtInterceptor.java:1-32](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java#L1-L32)

章节来源
- [SecondhandBookApplication.java:1-12](file://backend/src/main/java/com/book/secondhand/SecondhandBookApplication.java#L1-L12)
- [application.yml:1-47](file://backend/src/main/resources/application.yml#L1-L47)

## 核心组件
- 统一响应包装：所有接口返回统一结构，包含状态码、消息、数据与时间戳
- 全局异常处理：捕获业务异常与系统异常，返回标准化错误响应
- JWT认证：生成与解析JWT，拦截器校验请求头中的Authorization
- 数据库与缓存：MySQL与Redis配置，MyBatis-Plus逻辑删除与驼峰映射

章节来源
- [Result.java:1-45](file://backend/src/main/java/com/book/secondhand/common/Result.java#L1-L45)
- [GlobalExceptionHandler.java:1-23](file://backend/src/main/java/com/book/secondhand/common/GlobalExceptionHandler.java#L1-L23)
- [JwtUtils.java:1-67](file://backend/src/main/java/com/book/secondhand/utils/JwtUtils.java#L1-L67)
- [JwtInterceptor.java:1-32](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java#L1-L32)
- [application.yml:1-47](file://backend/src/main/resources/application.yml#L1-L47)

## 架构总览
下图展示认证、拦截器、控制器与服务层的交互关系，以及统一响应与异常处理的贯穿。

```mermaid
sequenceDiagram
participant FE as "前端"
participant INT as "JwtInterceptor"
participant CTRL as "控制器"
participant SVC as "服务层"
participant MAP as "Mapper"
participant RES as "Result"
participant EX as "GlobalExceptionHandler"
FE->>INT : "携带Authorization请求"
INT->>INT : "校验token有效性"
INT-->>FE : "401 未登录/无效token"
INT->>CTRL : "放行并注入userId"
CTRL->>SVC : "调用业务方法"
SVC->>MAP : "数据库操作"
MAP-->>SVC : "返回结果"
SVC-->>CTRL : "返回领域对象"
CTRL->>RES : "封装统一响应"
RES-->>FE : "200 成功/其他业务码"
note over CTRL,EX : "异常时由全局处理器捕获并返回错误响应"
```

图表来源
- [JwtInterceptor.java:17-30](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java#L17-L30)
- [AuthController.java:18-21](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java#L18-L21)
- [Result.java:16-43](file://backend/src/main/java/com/book/secondhand/common/Result.java#L16-L43)
- [GlobalExceptionHandler.java:11-21](file://backend/src/main/java/com/book/secondhand/common/GlobalExceptionHandler.java#L11-L21)

## 详细组件分析

### 认证接口
- 登录
  - 方法与路径：POST /api/auth/login
  - 请求体：用户名与密码（必填）
  - 响应：包含登录信息的统一响应
  - 状态码：200 成功；500 系统异常
  - 参数校验：用户名与密码非空
  - 失败场景：用户名或密码错误、系统异常
  - 集成要点：登录成功后在响应中获取token，后续请求在Authorization头中携带Bearer token

章节来源
- [AuthController.java:18-21](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java#L18-L21)
- [LoginRequest.java:8-11](file://backend/src/main/java/com/book/secondhand/dto/LoginRequest.java#L8-L11)
- [Result.java:23-28](file://backend/src/main/java/com/book/secondhand/common/Result.java#L23-L28)

### 代理管理接口
- 新增代理
  - 方法与路径：POST /api/agent
  - 请求体：代理信息
  - 响应：统一响应
  - 状态码：200 成功
- 更新代理
  - 方法与路径：PUT /api/agent/{id}
  - 路径参数：id
  - 请求体：代理信息
  - 响应：统一响应
- 删除代理
  - 方法与路径：DELETE /api/agent/{id}
  - 路径参数：id
  - 响应：统一响应
- 获取代理详情
  - 方法与路径：GET /api/agent/{id}
  - 路径参数：id
  - 响应：代理详情
- 分页查询
  - 方法与路径：GET /api/agent/page
  - 查询参数：current（默认1）、size（默认10）、keyword（可选）
  - 响应：分页结果
- 获取全部
  - 方法与路径：GET /api/agent/list
  - 响应：代理列表

章节来源
- [AgentController.java:19-54](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java#L19-L54)

### 书籍信息接口
- 新增书籍
  - 方法与路径：POST /api/book
  - 请求体：书籍信息
  - 响应：统一响应
- 更新书籍
  - 方法与路径：PUT /api/book/{id}
  - 路径参数：id
  - 请求体：书籍信息
- 删除书籍
  - 方法与路径：DELETE /api/book/{id}
  - 路径参数：id
- 获取书籍详情
  - 方法与路径：GET /api/book/{id}
  - 路径参数：id
- 按ISBN查询
  - 方法与路径：GET /api/book/isbn/{isbn}
  - 路径参数：isbn
- 分页查询
  - 方法与路径：GET /api/book/page
  - 查询参数：current、size、keyword（可选）

章节来源
- [BookInfoController.java:17-52](file://backend/src/main/java/com/book/secondhand/controller/BookInfoController.java#L17-L52)

### 库存管理接口
- 入库
  - 方法与路径：POST /api/inventory/inbound
  - 请求体：入库请求（包含图书、代理、质量、成本、仓库与货架等）
  - 响应：入库后的库存信息
  - 状态码：200 成功；401 未登录/无效token；500 系统异常
  - 集成要点：该接口需要登录态，请求头携带Authorization
- 更新状态
  - 方法与路径：PUT /api/inventory/{id}/status
  - 路径参数：id
  - 查询参数：status
  - 响应：统一响应
- 更新售价
  - 方法与路径：PUT /api/inventory/{id}/price
  - 路径参数：id
  - 查询参数：salePrice
  - 响应：统一响应
- 获取库存详情
  - 方法与路径：GET /api/inventory/{id}
  - 路径参数：id
  - 响应：库存详情（含图书信息）
- 按编码查询
  - 方法与路径：GET /api/inventory/code/{code}
  - 路径参数：code
  - 响应：库存详情
- 分页查询
  - 方法与路径：GET /api/inventory/page
  - 查询参数：current、size、keyword（可选）、status（可选）、quality（可选）
  - 响应：分页结果
- 可售库存列表
  - 方法与路径：GET /api/inventory/available
  - 查询参数：bookInfoId（可选）
  - 响应：可售库存列表

章节来源
- [InventoryController.java:23-64](file://backend/src/main/java/com/book/secondhand/controller/InventoryController.java#L23-L64)
- [InboundRequest.java:8-17](file://backend/src/main/java/com/book/secondhand/dto/InboundRequest.java#L8-L17)

### 销售订单接口
- 创建订单
  - 方法与路径：POST /api/order
  - 请求体：订单请求（买家信息、备注、订单项）
  - 响应：新生成的订单
- 发货
  - 方法与路径：PUT /api/order/{id}/ship
  - 路径参数：id
  - 响应：统一响应
- 完成
  - 方法与路径：PUT /api/order/{id}/complete
  - 路径参数：id
  - 响应：统一响应
- 取消
  - 方法与路径：PUT /api/order/{id}/cancel
  - 路径参数：id
  - 响应：统一响应
- 获取订单详情
  - 方法与路径：GET /api/order/{id}
  - 路径参数：id
  - 响应：订单详情
- 按订单号查询
  - 方法与路径：GET /api/order/no/{orderNo}
  - 路径参数：orderNo
  - 响应：订单详情
- 分页查询
  - 方法与路径：GET /api/order/page
  - 查询参数：current、size、keyword（可选）、status（可选）
  - 响应：分页结果

章节来源
- [SalesOrderController.java:19-59](file://backend/src/main/java/com/book/secondhand/controller/SalesOrderController.java#L19-L59)
- [OrderRequest.java:8-14](file://backend/src/main/java/com/book/secondhand/dto/OrderRequest.java#L8-L14)

### 换货管理接口
- 提交换货申请
  - 方法与路径：POST /api/exchange
  - 请求体：换货请求（订单号、旧库存、新库存、原因）
  - 响应：统一响应
- 分页查询换货记录
  - 方法与路径：GET /api/exchange/page
  - 查询参数：current（默认1）、size（默认10）
  - 响应：分页结果

章节来源
- [ExchangeController.java:18-29](file://backend/src/main/java/com/book/secondhand/controller/ExchangeController.java#L18-L29)
- [ExchangeRequest.java:6-11](file://backend/src/main/java/com/book/secondhand/dto/ExchangeRequest.java#L6-L11)

### 仓库货架接口
- 获取全部货架
  - 方法与路径：GET /api/shelf/list
  - 响应：货架列表

章节来源
- [WarehouseShelfController.java:20-23](file://backend/src/main/java/com/book/secondhand/controller/WarehouseShelfController.java#L20-L23)

### 统计分析接口
- 仪表盘统计
  - 方法与路径：GET /api/statistics/dashboard
  - 响应：库存数量与状态分布、订单数量与状态分布、销售额汇总

章节来源
- [StatisticsController.java:27-72](file://backend/src/main/java/com/book/secondhand/controller/StatisticsController.java#L27-L72)

## 依赖分析
- 控制器依赖服务层，服务层依赖Mapper进行数据库操作
- 统一响应Result贯穿所有控制器
- 全局异常处理器捕获业务异常与系统异常
- JWT工具与拦截器确保接口安全

```mermaid
graph LR
CTRL_AUTH["AuthController"] --> SVC_AUTH["AuthService"]
CTRL_AGENT["AgentController"] --> SVC_AGENT["AgentService"]
CTRL_BOOK["BookInfoController"] --> SVC_BOOK["BookInfoService"]
CTRL_INV["InventoryController"] --> SVC_INV["InventoryService"]
CTRL_ORDER["SalesOrderController"] --> SVC_ORDER["SalesOrderService"]
CTRL_EXCHANGE["ExchangeController"] --> SVC_EXCHANGE["ExchangeService"]
CTRL_STAT["StatisticsController"] --> INV_M["InventoryMapper"]
CTRL_STAT --> ORD_M["SalesOrderMapper"]
SVC_AUTH --> MAP_USER["UserMapper"]
SVC_AGENT --> MAP_AGENT["AgentMapper"]
SVC_BOOK --> MAP_BOOK["BookInfoMapper"]
SVC_INV --> MAP_INV["InventoryMapper"]
SVC_ORDER --> MAP_ORDER["SalesOrderMapper"]
SVC_EXCHANGE --> MAP_EXCHANGE["ExchangeRecordMapper"]
CTRL_AUTH --> RESULT["Result"]
CTRL_AGENT --> RESULT
CTRL_BOOK --> RESULT
CTRL_INV --> RESULT
CTRL_ORDER --> RESULT
CTRL_EXCHANGE --> RESULT
CTRL_STAT --> RESULT
CTRL_SHELF --> RESULT
CTRL_AUTH --> EX["GlobalExceptionHandler"]
CTRL_AGENT --> EX
CTRL_BOOK --> EX
CTRL_INV --> EX
CTRL_ORDER --> EX
CTRL_EXCHANGE --> EX
CTRL_STAT --> EX
CTRL_SHELF --> EX
CTRL_AUTH --> JWT["JwtUtils"]
CTRL_AGENT --> JWT
CTRL_BOOK --> JWT
CTRL_INV --> JWT
CTRL_ORDER --> JWT
CTRL_EXCHANGE --> JWT
CTRL_STAT --> JWT
CTRL_SHELF --> JWT
CTRL_AUTH --> INT["JwtInterceptor"]
CTRL_AGENT --> INT
CTRL_BOOK --> INT
CTRL_INV --> INT
CTRL_ORDER --> INT
CTRL_EXCHANGE --> INT
CTRL_STAT --> INT
CTRL_SHELF --> INT
```

图表来源
- [AuthController.java:1-23](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java#L1-L23)
- [AgentController.java:1-56](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java#L1-L56)
- [BookInfoController.java:1-54](file://backend/src/main/java/com/book/secondhand/controller/BookInfoController.java#L1-L54)
- [InventoryController.java:1-66](file://backend/src/main/java/com/book/secondhand/controller/InventoryController.java#L1-L66)
- [SalesOrderController.java:1-61](file://backend/src/main/java/com/book/secondhand/controller/SalesOrderController.java#L1-L61)
- [ExchangeController.java:1-31](file://backend/src/main/java/com/book/secondhand/controller/ExchangeController.java#L1-L31)
- [StatisticsController.java:1-74](file://backend/src/main/java/com/book/secondhand/controller/StatisticsController.java#L1-L74)
- [WarehouseShelfController.java:1-25](file://backend/src/main/java/com/book/secondhand/controller/WarehouseShelfController.java#L1-L25)
- [Result.java:1-45](file://backend/src/main/java/com/book/secondhand/common/Result.java#L1-L45)
- [GlobalExceptionHandler.java:1-23](file://backend/src/main/java/com/book/secondhand/common/GlobalExceptionHandler.java#L1-L23)
- [JwtUtils.java:1-67](file://backend/src/main/java/com/book/secondhand/utils/JwtUtils.java#L1-L67)
- [JwtInterceptor.java:1-32](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java#L1-L32)

## 性能考虑
- 分页查询：建议前端传入合理的current与size，避免一次性加载过多数据
- 缓存策略：可结合Redis对热点数据进行缓存（如图书基础信息、货架列表），减少数据库压力
- 接口幂等：对于更新类接口，建议前端做好重复提交防护
- 数据序列化：Jackson已配置时区与日期格式，注意避免在响应中返回大对象集合导致传输开销过大

## 故障排查指南
- 401 未登录或token无效：检查Authorization头是否以Bearer开头且有效
- 401 token已过期或无效：重新登录获取新token
- 500 系统繁忙：查看后端日志，确认异常是否被全局异常处理器捕获
- 参数校验失败：检查请求体字段是否符合DTO约束（如用户名、密码非空）

章节来源
- [JwtInterceptor.java:18-26](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java#L18-L26)
- [GlobalExceptionHandler.java:11-21](file://backend/src/main/java/com/book/secondhand/common/GlobalExceptionHandler.java#L11-L21)
- [LoginRequest.java:8-11](file://backend/src/main/java/com/book/secondhand/dto/LoginRequest.java#L8-L11)

## 结论
本API文档覆盖了二手书管理平台的核心接口，提供了统一的响应格式、认证与异常处理机制。前端开发者可据此完成对接与集成，建议在开发过程中关注分页参数、认证头设置与错误码处理，确保系统的稳定性与一致性。

## 附录

### 统一响应结构
- 字段说明
  - code：整数，业务状态码，200表示成功
  - message：字符串，描述信息
  - data：对象或数组，具体业务数据
  - timestamp：长整型，毫秒级时间戳

章节来源
- [Result.java:6-14](file://backend/src/main/java/com/book/secondhand/common/Result.java#L6-L14)

### JWT认证机制
- 生成：携带用户标识、用户名与角色，设置签发时间与过期时间
- 校验：拦截器从Authorization头解析token并验证有效性
- 使用：后续请求在Authorization头中以Bearer方案携带token

章节来源
- [JwtUtils.java:27-43](file://backend/src/main/java/com/book/secondhand/utils/JwtUtils.java#L27-L43)
- [JwtInterceptor.java:18-29](file://backend/src/main/java/com/book/secondhand/interceptor/JwtInterceptor.java#L18-L29)
- [application.yml:40-42](file://backend/src/main/resources/application.yml#L40-L42)

### DTO与实体类关键字段
- 登录请求：username（必填）、password（必填）
- 订单请求：buyerName、buyerPhone、buyerAddress、remark、items（必填）
- 入库请求：bookInfoId、agentId、quality、cost、warehouseCode、shelfCode、location、remark
- 换货请求：orderId、oldInventoryId、newInventoryId、reason

章节来源
- [LoginRequest.java:8-11](file://backend/src/main/java/com/book/secondhand/dto/LoginRequest.java#L8-L11)
- [OrderRequest.java:8-14](file://backend/src/main/java/com/book/secondhand/dto/OrderRequest.java#L8-L14)
- [InboundRequest.java:8-17](file://backend/src/main/java/com/book/secondhand/dto/InboundRequest.java#L8-L17)
- [ExchangeRequest.java:6-11](file://backend/src/main/java/com/book/secondhand/dto/ExchangeRequest.java#L6-L11)

### 用户实体关键字段
- id、username、password、realName、phone、role、status、createTime、updateTime

章节来源
- [User.java:13-22](file://backend/src/main/java/com/book/secondhand/entity/User.java#L13-L22)