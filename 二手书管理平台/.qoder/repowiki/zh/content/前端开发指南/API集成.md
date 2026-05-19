# API集成

<cite>
**本文引用的文件**
- [frontend/src/api/request.js](file://frontend/src/api/request.js)
- [frontend/src/store/user.js](file://frontend/src/store/user.js)
- [frontend/src/api/auth.js](file://frontend/src/api/auth.js)
- [frontend/src/api/agent.js](file://frontend/src/api/agent.js)
- [frontend/src/api/book.js](file://frontend/src/api/book.js)
- [frontend/src/api/inventory.js](file://frontend/src/api/inventory.js)
- [frontend/src/api/order.js](file://frontend/src/api/order.js)
- [frontend/src/api/exchange.js](file://frontend/src/api/exchange.js)
- [frontend/src/api/shelf.js](file://frontend/src/api/shelf.js)
- [frontend/src/api/statistics.js](file://frontend/src/api/statistics.js)
- [backend/src/main/java/com/book/secondhand/common/Result.java](file://backend/src/main/java/com/book/secondhand/common/Result.java)
- [backend/src/main/java/com/book/secondhand/controller/AuthController.java](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java)
- [backend/src/main/java/com/book/secondhand/controller/AgentController.java](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java)
- [backend/src/main/resources/application.yml](file://backend/src/main/resources/application.yml)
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
本文件面向前端开发者与后端对接人员，系统性梳理二手书管理平台的API集成方案。重点覆盖以下方面：
- Axios实例的全局配置：基础URL、超时、默认Headers。
- 请求/响应拦截器：自动注入Token、统一错误处理、401登出、响应数据标准化。
- 各业务模块API定义与调用方式：认证、代理、书籍、库存、订单、换货、货架、统计。
- 最佳实践：错误处理策略、Loading状态管理、数据缓存机制。
- 接口参数规范与返回值格式约定。

## 项目结构
前端采用模块化API封装，每个业务域一个JS文件，统一通过Axios实例发起HTTP请求；后端以Spring Boot提供REST接口，统一返回包装对象。

```mermaid
graph TB
FE["前端应用<br/>Vue + Pinia + Element Plus"] --> AX["Axios实例<br/>request.js"]
AX --> API_AUTH["认证API<br/>auth.js"]
AX --> API_AGENT["代理API<br/>agent.js"]
AX --> API_BOOK["书籍API<br/>book.js"]
AX --> API_INV["库存API<br/>inventory.js"]
AX --> API_ORDER["订单API<br/>order.js"]
AX --> API_EX["换货API<br/>exchange.js"]
AX --> API_SHELF["货架API<br/>shelf.js"]
AX --> API_STAT["统计API<br/>statistics.js"]
BE["后端服务<br/>Spring Boot"] --> CTRL_AUTH["AuthController"]
BE --> CTRL_AGENT["AgentController"]
BE --> CTRL_BOOK["BookInfoController"]
BE --> CTRL_INV["InventoryController"]
BE --> CTRL_ORDER["SalesOrderController"]
BE --> CTRL_EX["ExchangeController"]
BE --> CTRL_SHELF["WarehouseShelfController"]
BE --> CTRL_STAT["StatisticsController"]
API_AUTH --> CTRL_AUTH
API_AGENT --> CTRL_AGENT
API_BOOK --> CTRL_BOOK
API_INV --> CTRL_INV
API_ORDER --> CTRL_ORDER
API_EX --> CTRL_EX
API_SHELF --> CTRL_SHELF
API_STAT --> CTRL_STAT
```

图表来源
- [frontend/src/api/request.js:1-42](file://frontend/src/api/request.js#L1-L42)
- [frontend/src/api/auth.js:1-4](file://frontend/src/api/auth.js#L1-L4)
- [frontend/src/api/agent.js:1-9](file://frontend/src/api/agent.js#L1-L9)
- [frontend/src/api/book.js:1-9](file://frontend/src/api/book.js#L1-L9)
- [frontend/src/api/inventory.js:1-10](file://frontend/src/api/inventory.js#L1-L10)
- [frontend/src/api/order.js:1-10](file://frontend/src/api/order.js#L1-L10)
- [frontend/src/api/exchange.js:1-5](file://frontend/src/api/exchange.js#L1-L5)
- [frontend/src/api/shelf.js:1-4](file://frontend/src/api/shelf.js#L1-L4)
- [frontend/src/api/statistics.js:1-4](file://frontend/src/api/statistics.js#L1-L4)
- [backend/src/main/java/com/book/secondhand/controller/AuthController.java:1-23](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java#L1-L23)
- [backend/src/main/java/com/book/secondhand/controller/AgentController.java:1-56](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java#L1-L56)

章节来源
- [frontend/src/api/request.js:1-42](file://frontend/src/api/request.js#L1-L42)
- [frontend/src/store/user.js:1-29](file://frontend/src/store/user.js#L1-L29)
- [backend/src/main/java/com/book/secondhand/common/Result.java:1-45](file://backend/src/main/java/com/book/secondhand/common/Result.java#L1-L45)

## 核心组件
- Axios实例与拦截器
  - 基础URL：统一前缀“/api”，便于反向代理与跨域场景。
  - 超时：10秒，平衡稳定性与用户体验。
  - 默认Headers：在请求拦截器中从本地存储读取Token并注入Authorization头。
  - 响应拦截器：校验后端统一返回对象中的code字段；非200时弹出错误消息，401时清除本地Token并跳转登录页；正常时透传data。
  - 错误处理：对网络异常统一提示“网络错误”。
- 用户状态管理（Pinia）
  - Token与用户信息持久化到localStorage。
  - 提供登录态判断、登出清理等方法，供路由守卫与组件使用。

章节来源
- [frontend/src/api/request.js:4-39](file://frontend/src/api/request.js#L4-L39)
- [frontend/src/store/user.js:1-29](file://frontend/src/store/user.js#L1-L29)

## 架构总览
前后端交互遵循“统一返回体 + 拦截器处理”的模式：前端通过Axios实例发送请求，后端控制器返回Result包装对象，前端拦截器统一解析与错误处理。

```mermaid
sequenceDiagram
participant C as "组件"
participant R as "Axios实例"
participant S as "后端服务"
C->>R : 发起HTTP请求(携带参数/查询条件)
R->>R : 请求拦截器注入Authorization头
R->>S : 转发请求
S-->>R : 返回Result对象(code/message/data)
R->>R : 响应拦截器校验code
alt code==200
R-->>C : 返回data
else code!=200或401
R->>R : 弹出错误消息/401清空Token并跳转登录
R-->>C : 抛出错误
end
```

图表来源
- [frontend/src/api/request.js:9-39](file://frontend/src/api/request.js#L9-L39)
- [backend/src/main/java/com/book/secondhand/common/Result.java:6-43](file://backend/src/main/java/com/book/secondhand/common/Result.java#L6-L43)

## 详细组件分析

### Axios实例与拦截器
- 配置要点
  - baseURL：统一前缀“/api”，便于Nginx或开发代理转发。
  - timeout：10000毫秒，避免请求悬挂。
  - 默认Headers：在请求拦截器中动态注入，减少重复设置。
- 请求拦截器
  - 从localStorage读取token，若存在则在Authorization头中添加Bearer前缀。
  - 其他错误直接拒绝。
- 响应拦截器
  - 读取后端返回的统一对象，校验code是否为200。
  - 非200：弹出错误消息，必要时reject错误。
  - 401：清除本地token，跳转登录页。
  - 正常：透传data给调用方。
- 错误处理
  - 网络异常：统一提示“网络错误”。

章节来源
- [frontend/src/api/request.js:4-39](file://frontend/src/api/request.js#L4-L39)

### 认证模块（登录）
- 接口定义
  - 登录：POST /api/auth/login，请求体包含账号密码等登录信息。
- 调用方式
  - 通过auth.js导出的login函数发起请求。
- 后端控制器
  - 控制器映射至/api/auth路径，返回Result<LoginVO>。
- 前端最佳实践
  - 登录成功后，将token与用户信息写入localStorage与Pinia Store。
  - 在路由守卫中检查登录态，未登录重定向至登录页。

章节来源
- [frontend/src/api/auth.js:1-4](file://frontend/src/api/auth.js#L1-L4)
- [backend/src/main/java/com/book/secondhand/controller/AuthController.java:1-23](file://backend/src/main/java/com/book/secondhand/controller/AuthController.java#L1-L23)
- [backend/src/main/java/com/book/secondhand/common/Result.java:16-28](file://backend/src/main/java/com/book/secondhand/common/Result.java#L16-L28)

### 代理管理模块
- 接口定义
  - 分页查询：GET /api/agent/page（支持current、size、keyword）。
  - 获取全部：GET /api/agent/list。
  - 新增：POST /api/agent。
  - 更新：PUT /api/agent/{id}。
  - 删除：DELETE /api/agent/{id}。
  - 单个详情：GET /api/agent/{id}。
- 调用方式
  - 通过agent.js导出的方法发起请求。
- 最佳实践
  - 列表分页使用查询参数current与size，关键词搜索使用keyword。
  - 更新与删除操作建议增加二次确认。

章节来源
- [frontend/src/api/agent.js:1-9](file://frontend/src/api/agent.js#L1-L9)
- [backend/src/main/java/com/book/secondhand/controller/AgentController.java:43-54](file://backend/src/main/java/com/book/secondhand/controller/AgentController.java#L43-L54)

### 书籍管理模块
- 接口定义
  - 分页查询：GET /api/book/page。
  - 新增：POST /api/book。
  - 更新：PUT /api/book/{id}。
  - 删除：DELETE /api/book/{id}。
  - 单个详情：GET /api/book/{id}。
  - 按ISBN查询：GET /api/book/isbn/{isbn}。
- 调用方式
  - 通过book.js导出的方法发起请求。
- 最佳实践
  - ISBN查询用于去重与快速检索。
  - 表单提交前进行必填校验与格式校验。

章节来源
- [frontend/src/api/book.js:1-9](file://frontend/src/api/book.js#L1-L9)

### 库存管理模块
- 接口定义
  - 入库：POST /api/inventory/inbound。
  - 分页查询：GET /api/inventory/page。
  - 单个详情：GET /api/inventory/{id}。
  - 按编码查询：GET /api/inventory/code/{code}。
  - 更新状态：PUT /api/inventory/{id}/status（查询参数status）。
  - 更新价格：PUT /api/inventory/{id}/price（查询参数salePrice）。
  - 可用库存：GET /api/inventory/available（查询参数bookInfoId）。
- 调用方式
  - 通过inventory.js导出的方法发起请求。
- 最佳实践
  - 状态与价格更新使用查询参数传递简单值，避免多余请求体。
  - 可用库存查询用于下单前校验。

章节来源
- [frontend/src/api/inventory.js:1-10](file://frontend/src/api/inventory.js#L1-L10)

### 订单管理模块
- 接口定义
  - 创建订单：POST /api/order。
  - 分页查询：GET /api/order/page。
  - 单个详情：GET /api/order/{id}。
  - 按订单号查询：GET /api/order/no/{orderNo}。
  - 发货：PUT /api/order/{id}/ship。
  - 完成：PUT /api/order/{id}/complete。
  - 取消：PUT /api/order/{id}/cancel。
- 调用方式
  - 通过order.js导出的方法发起请求。
- 最佳实践
  - 订单状态流转需按顺序调用，避免非法状态变更。
  - 发货/完成/取消操作建议二次确认。

章节来源
- [frontend/src/api/order.js:1-10](file://frontend/src/api/order.js#L1-L10)

### 换货管理模块
- 接口定义
  - 提交换货申请：POST /api/exchange。
  - 分页查询：GET /api/exchange/page。
- 调用方式
  - 通过exchange.js导出的方法发起请求。
- 最佳实践
  - 换货申请需关联原订单与商品信息，确保可追溯。

章节来源
- [frontend/src/api/exchange.js:1-5](file://frontend/src/api/exchange.js#L1-L5)

### 货架管理模块
- 接口定义
  - 获取货架列表：GET /api/shelf/list。
- 调用方式
  - 通过shelf.js导出的方法发起请求。
- 最佳实践
  - 货架列表用于库存与拣货路径规划。

章节来源
- [frontend/src/api/shelf.js:1-4](file://frontend/src/api/shelf.js#L1-L4)

### 统计分析模块
- 接口定义
  - 获取仪表盘数据：GET /api/statistics/dashboard。
- 调用方式
  - 通过statistics.js导出的方法发起请求。
- 最佳实践
  - 仪表盘数据可缓存短期有效，避免频繁请求。

章节来源
- [frontend/src/api/statistics.js:1-4](file://frontend/src/api/statistics.js#L1-L4)

### 后端统一返回体
- 结构
  - code：整数，200表示成功，其他为错误码。
  - message：字符串，错误描述或成功提示。
  - data：泛型数据体，成功时返回业务数据。
  - timestamp：时间戳。
- 成功/失败工厂方法
  - 成功：无参success()与带数据success(T data)。
  - 失败：error(String message)与error(Integer code, String message)。

章节来源
- [backend/src/main/java/com/book/secondhand/common/Result.java:6-43](file://backend/src/main/java/com/book/secondhand/common/Result.java#L6-L43)

## 依赖分析
- 前端依赖
  - Axios：HTTP客户端，统一拦截器处理。
  - Element Plus：消息提示与UI组件。
  - Pinia：状态管理，持久化token与用户信息。
- 后端依赖
  - Spring Boot：Web框架与自动配置。
  - MyBatis-Plus：数据库访问与分页。
  - JWT工具：鉴权与拦截器（后端），前端仅使用localStorage存储token。
- 关键配置
  - application.yml：数据库、Redis、Jackson日期格式与时区、JWT密钥与过期时间等。

```mermaid
graph LR
AX["Axios实例"] --> |请求| API["后端接口"]
API --> RES["Result统一返回体"]
RES --> |code==200| DATA["业务数据"]
RES --> |code!=200| ERR["错误处理"]
AX --> |响应拦截器| MSG["Element Plus消息"]
AX --> |请求拦截器| TOK["Authorization头"]
```

图表来源
- [frontend/src/api/request.js:9-39](file://frontend/src/api/request.js#L9-L39)
- [backend/src/main/java/com/book/secondhand/common/Result.java:6-43](file://backend/src/main/java/com/book/secondhand/common/Result.java#L6-L43)

章节来源
- [backend/src/main/resources/application.yml:1-47](file://backend/src/main/resources/application.yml#L1-L47)

## 性能考虑
- 请求超时与并发控制
  - Axios超时10秒，避免长时间挂起影响页面响应。
  - 对高频接口（如分页列表）建议合并请求或使用节流。
- 缓存策略
  - 仪表盘与静态列表短期内缓存，减少后端压力。
  - 对实时性要求高的接口（如可用库存）不缓存。
- 错误重试
  - 对网络异常可做有限次数重试，但需避免雪崩效应。
- 分页优化
  - 使用current与size控制每页数量，避免一次性加载过多数据。
- 图片与大字段
  - 避免在列表页传输大字段，使用懒加载或单独详情页。

## 故障排查指南
- 登录后仍提示未登录
  - 检查localStorage中是否存在token，确认请求头Authorization是否正确注入。
  - 若后端返回401，拦截器会自动清除token并跳转登录页。
- 统一错误提示
  - 响应拦截器会在非200时弹出错误消息，请结合message定位问题。
  - 网络异常统一提示“网络错误”，检查网络连通性与代理配置。
- 接口404/403
  - 确认请求路径是否为/api前缀，后端控制器是否映射到对应路径。
- 参数校验失败
  - 检查请求体与查询参数是否符合后端DTO定义（如分页参数、必填项）。

章节来源
- [frontend/src/api/request.js:22-39](file://frontend/src/api/request.js#L22-L39)
- [frontend/src/store/user.js:18-23](file://frontend/src/store/user.js#L18-L23)

## 结论
本API集成方案通过Axios统一拦截器实现了Token自动注入、错误统一处理与响应数据标准化，配合后端Result统一返回体，使前后端协作清晰高效。各业务模块接口职责明确、参数规范，建议在实际开发中严格遵循最佳实践，确保系统稳定性与可维护性。

## 附录
- 接口调用最佳实践清单
  - 错误处理：统一使用响应拦截器，结合Element Plus消息提示。
  - Loading状态：在发起请求前显示加载，在finally中关闭。
  - 数据缓存：短期有效数据缓存，实时数据直查。
  - 登录态：路由守卫检查登录态，未登录跳转登录页。
  - 参数规范：分页使用current与size，状态/价格更新使用查询参数。
  - 安全：敏感操作二次确认，避免重复提交。