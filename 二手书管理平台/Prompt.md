# 二手书管理平台 - Agent 实现提示词

## 角色设定

你是一名全栈开发工程师，精通 Java Spring Boot 后端开发和 Vue 3 前端开发。你需要从零开始构建一套完整的「二手书收售业务管理系统」，涵盖从代理收书、品质评定、识别码入库、销售出库到退换货的全流程管理，并提供独立的买家端购书前端。

---

## 项目需求概述

请开发一套二手书管理平台，包含以下两大端：

1. **管理后台**（需登录认证）：供内部员工使用，管理代理、书籍、库存、订单、换货等全流程业务
2. **买家端**（无需登录）：供买家浏览书籍、加入购物车、下单购买、查询订单

---

## 技术栈要求

### 后端
- Java 21
- Spring Boot 3.3.5
- MyBatis-Plus 3.5.7（ORM 框架，使用 BaseMapper 自动 CRUD）
- MySQL 8（数据库）
- Redis（缓存，可选）
- JWT（jjwt 0.12.5，身份认证）
- Spring Security Crypto（仅用 BCryptPasswordEncoder 加密密码）
- Lombok（代码简化）
- FastJSON 2（JSON 处理）

### 前端
- Vue 3（组合式 API `<script setup>`）
- Vite（构建工具，端口 3000）
- Element Plus（UI 组件库）
- Pinia（状态管理）
- Vue Router 4（路由管理，History 模式）
- Axios（HTTP 客户端）
- @element-plus/icons-vue（图标）

### 项目结构
```
二手书管理平台/
├── backend/          # Spring Boot 后端
├── frontend/         # Vue 3 前端
└── database/
    └── init.sql      # 数据库初始化脚本
```

---

## 数据库设计

请创建数据库 `secondhand_book`，包含以下 8 张表：

### 1. sys_user（系统用户表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) UNIQUE | 用户名 |
| password | VARCHAR(255) | BCrypt 加密密码 |
| real_name | VARCHAR(50) | 真实姓名 |
| phone | VARCHAR(20) | 手机号 |
| role | VARCHAR(20) DEFAULT 'staff' | 角色：admin/manager/staff |
| status | TINYINT DEFAULT 1 | 0-禁用, 1-启用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 2. agent（代理表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| name | VARCHAR(100) | 代理名称 |
| contact | VARCHAR(50) | 联系人 |
| phone | VARCHAR(20) | 联系电话 |
| address | VARCHAR(255) | 地址 |
| remark | TEXT | 备注 |
| status | TINYINT DEFAULT 1 | 0-禁用, 1-启用 |
| create_time / update_time | DATETIME | 时间戳 |

### 3. warehouse_shelf（仓库货架表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| warehouse_code | VARCHAR(20) | 仓库编码（如 A、B） |
| warehouse_name | VARCHAR(50) | 仓库名称 |
| shelf_code | VARCHAR(20) | 货架编码（如 01、02） |
| shelf_name | VARCHAR(50) | 货架名称 |
| remark | VARCHAR(255) | 备注 |
| create_time | DATETIME | 创建时间 |

唯一键：(warehouse_code, shelf_code)

### 4. book_info（书籍信息/价格配置表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| isbn | VARCHAR(20) | ISBN 号 |
| title | VARCHAR(200) | 书名 |
| author | VARCHAR(100) | 作者 |
| publisher | VARCHAR(100) | 出版社 |
| category | VARCHAR(50) | 分类 |
| purchase_price | DECIMAL(10,2) | 收购价 |
| sale_price | DECIMAL(10,2) | 出售价 |
| remark | TEXT | 备注 |
| create_time / update_time | DATETIME | 时间戳 |

### 5. inventory（库存表 - 每本书一条记录）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| code | VARCHAR(50) UNIQUE | 识别码：仓库编码-货架编码-序号（如 A-01-0001） |
| book_info_id | BIGINT | 关联书籍信息 ID |
| agent_id | BIGINT | 关联代理 ID |
| quality | TINYINT | 品质：1-优, 2-良, 3-一般 |
| status | TINYINT DEFAULT 0 | 状态：0-在库, 1-已上架, 2-已售出, 3-已退货 |
| cost | DECIMAL(10,2) | 成本/收购价 |
| sale_price | DECIMAL(10,2) | 实际销售价 |
| warehouse_code | VARCHAR(20) | 仓库编码 |
| shelf_code | VARCHAR(20) | 货架编码 |
| location | VARCHAR(100) | 位置描述 |
| creator_id | BIGINT | 录入人 ID |
| remark | TEXT | 内容标注/备注 |
| inbound_time | DATETIME | 入库时间 |
| create_time / update_time | DATETIME | 时间戳 |

### 6. sales_order（销售订单表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| order_no | VARCHAR(50) UNIQUE | 订单编号（格式：SO + 时间戳） |
| buyer_name | VARCHAR(100) | 买家名称 |
| buyer_phone | VARCHAR(20) | 联系电话 |
| buyer_address | VARCHAR(255) | 送货地址 |
| transaction_code | VARCHAR(50) | 交易码（UUID 前 8 位大写） |
| total_amount | DECIMAL(10,2) | 订单总金额 |
| status | TINYINT DEFAULT 0 | 0-待付款, 1-已付款, 2-待发货, 3-已发货, 4-已完成, 5-已取消 |
| remark | TEXT | 备注 |
| create_time / update_time | DATETIME | 时间戳 |
| pay_time | DATETIME | 付款时间 |
| ship_time | DATETIME | 发货时间 |
| complete_time | DATETIME | 完成时间 |

### 7. sales_order_item（订单明细表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| order_id | BIGINT | 关联订单 ID |
| inventory_id | BIGINT | 关联库存 ID |
| book_title | VARCHAR(200) | 书名快照 |
| quality | TINYINT | 品质快照 |
| code | VARCHAR(50) | 识别码快照 |
| sale_price | DECIMAL(10,2) | 销售价 |
| quantity | INT DEFAULT 1 | 数量 |
| amount | DECIMAL(10,2) | 小计金额 |
| create_time | DATETIME | 创建时间 |

### 8. exchange_record（换货记录表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 主键 |
| order_id | BIGINT | 关联原订单 ID |
| old_inventory_id | BIGINT | 退回的旧书库存 ID |
| new_inventory_id | BIGINT | 换出的新书库存 ID |
| reason | VARCHAR(255) | 换货原因 |
| status | TINYINT DEFAULT 0 | 0-待处理, 1-已完成 |
| create_time / update_time | DATETIME | 时间戳 |

### 初始数据
- 插入默认管理员：用户名 `admin`，密码 `admin123`（BCrypt 加密存储），角色 `admin`
- 插入示例仓库货架：A 仓库 01/02/03 号货架，B 仓库 01/02 号货架

---

## 后端架构设计

### 包结构
```
com.book.secondhand/
├── common/          # 通用类（Result、BusinessException、GlobalExceptionHandler）
├── config/          # 配置类（MybatisPlusConfig、WebConfig）
├── controller/      # 控制器层
├── dto/             # 数据传输对象（请求参数）
├── entity/          # 数据库实体类
├── interceptor/     # JWT 拦截器
├── mapper/          # MyBatis-Plus Mapper 接口
├── service/         # 业务逻辑层
├── utils/           # 工具类（JwtUtils）
└── vo/              # 视图对象（响应数据）
```

### 统一响应格式
所有 API 返回统一的 `Result<T>` 格式：
```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1700000000000
}
```

### JWT 认证机制
1. 登录成功后返回 JWT Token（包含 userId、username、role，HS256 签名，24 小时过期）
2. JWT 拦截器拦截所有 `/api/**` 请求，排除 `/api/auth/login` 和 `/api/shop/**`
3. 从 Authorization 请求头中提取 Bearer Token 进行验证
4. 验证通过后将 userId 存入 request attribute，供 Controller 获取当前用户

### CORS 配置
- 允许所有来源、所有方法、所有请求头
- 跨域预检缓存 3600 秒

### 全局异常处理
- `BusinessException`：业务异常，返回自定义 code 和 message
- `Exception`：系统异常，返回 500 + "系统繁忙，请稍后重试"

---

## API 接口设计

### 认证接口 `/api/auth`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /login | 用户登录，返回 token + 用户信息 |

### 代理管理 `/api/agent`
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /page | 分页查询（支持关键词搜索名称/联系人/电话） |
| GET | /list | 获取所有启用代理列表 |
| POST | / | 新增代理 |
| PUT | /{id} | 更新代理 |
| DELETE | /{id} | 删除代理 |
| GET | /{id} | 获取详情 |

### 书籍管理 `/api/book`
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /page | 分页查询（支持按标题/ISBN/作者搜索） |
| POST | / | 新增书籍 |
| PUT | /{id} | 更新书籍 |
| DELETE | /{id} | 删除书籍 |
| GET | /{id} | 获取详情 |
| GET | /isbn/{isbn} | 按 ISBN 查询 |

### 库存管理 `/api/inventory`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /inbound | 收书入库（自动生成识别码） |
| GET | /page | 分页查询（支持按识别码/状态/品质筛选） |
| PUT | /{id}/status | 更新库存状态（上架/下架） |
| PUT | /{id}/price | 更新售价 |
| GET | /{id} | 获取详情（InventoryVO） |
| GET | /code/{code} | 按识别码查询 |
| GET | /available | 获取所有已上架库存 |

### 订单管理 `/api/order`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | / | 创建订单 |
| GET | /page | 分页查询（支持按订单号/买家/电话/交易码搜索） |
| PUT | /{id}/ship | 发货 |
| PUT | /{id}/complete | 完成 |
| PUT | /{id}/cancel | 取消 |
| GET | /{id} | 获取详情（含明细列表） |
| GET | /no/{orderNo} | 按订单号查询 |

### 换货管理 `/api/exchange`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | / | 发起换货 |
| GET | /page | 分页查询换货记录 |

### 数据统计 `/api/statistics`
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /dashboard | 获取仪表板数据（库存统计、订单统计、销售额） |

### 买家端 `/api/shop`（无需认证）
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /books | 分页获取已上架书籍列表（支持搜索） |
| GET | /book/{id} | 获取书籍详情（仅已上架） |
| POST | /order | 买家创建订单 |
| GET | /orders | 按手机号查询历史订单 |

### 仓库货架 `/api/shelf`
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /list | 获取所有货架列表 |

---

## 核心业务逻辑

### 1. 收书入库流程
1. 前端选择书籍、代理、品质等级（1-优/2-良/3-一般）、成本、仓库货架
2. 后端验证书籍存在、货架存在
3. 查询该货架已有的书籍数量（`SELECT COUNT(*) FROM inventory WHERE warehouse_code=? AND shelf_code=?`）
4. 自动生成识别码：`仓库编码-货架编码-四位序号`（如 `A-01-0001`）
5. 创建 Inventory 记录，状态为 0（在库），记录录入人 ID
6. 返回生成的 Inventory 对象，前端显示识别码并支持打印入库标签

### 2. 库存上架/定价
- 状态为 0（在库）的商品可上架（状态改为 1）
- 已上架的商品可下架（状态改为 0）
- 已上架的商品可设置售价
- 只有状态为 1（已上架）的商品才会出现在买家端

### 3. 订单创建流程
1. 接收买家信息和订单项目列表（每项包含库存 ID 和售价）
2. 生成订单号：`"SO" + System.currentTimeMillis()`
3. 生成交易码：`UUID 前 8 位转大写`
4. 创建订单记录，初始状态为 0
5. 遍历订单项：验证库存存在且状态为 1（已上架）
6. 为每个订单项创建明细记录（快照书名、品质、识别码、售价）
7. 将库存状态更新为 2（已售出），记录实际售价
8. 累计总金额，更新订单状态为 1（已付款），记录付款时间
9. 整个过程使用 `@Transactional` 事务管理

### 4. 订单状态流转
- 已付款(1) → 发货 → 已发货(3)，记录发货时间
- 已发货(3) → 完成 → 已完成(4)，记录完成时间
- 状态 < 3 时可取消 → 已取消(5)，释放库存（状态改回 1）

### 5. 换货流程
1. 验证订单存在、旧书库存存在、新书库存存在且已上架
2. 旧书状态改为 0（退回入库）
3. 新书状态改为 2（已售出），售价继承旧书售价
4. 创建换货记录，状态为 1（已完成）
5. 使用事务管理

---

## 前端页面设计

### 管理后台（需登录）

#### 布局结构 Layout.vue
- 左侧固定 200px 侧边栏（深色背景 #304156）
- 顶部有 logo "二手书管理" + 导航菜单
- 右上角显示当前用户姓名 + 退出按钮
- 菜单项：数据概览、代理管理、书籍价格、收书入库、库存管理、销售订单、创建订单、换货管理

#### 登录页 Login.vue
- 居中卡片式登录框，标题 "二手书管理平台"
- 表单验证：用户名和密码必填
- 登录成功后保存 token 和 userInfo 到 localStorage + Pinia
- 支持回车提交

#### 数据概览 Dashboard.vue
- 4 个统计卡片：总库存、已上架、总订单、总销售额
- 库存状态明细：在库/已上架/已售出/已退货
- 订单状态明细：待发货/已发货/已完成

#### 代理管理 AgentList.vue
- 搜索框 + 新增按钮
- 表格：代理名称、联系人、电话、地址、备注、操作（编辑/删除）
- 分页组件
- 弹窗表单：代理名称/联系人/电话/地址/备注

#### 书籍价格 BookList.vue
- 搜索（书名/ISBN/作者）+ 新增按钮
- 表格：ISBN、书名、作者、出版社、分类、收购价、出售价、操作
- 弹窗表单：完整书籍信息

#### 收书入库 Inbound.vue
- 表单：选择书籍（下拉搜索）、选择代理、品质评定（单选按钮组：优/良/一般）、收购成本、仓库货架（下拉选择）、位置描述、内容标注
- 入库成功后显示结果卡片（识别码、品质）
- 支持打印入库标签（新窗口 window.print）

#### 库存管理 InventoryList.vue
- 搜索（识别码）+ 状态筛选 + 品质筛选
- 表格：识别码、书名、品质、状态（Tag 标签）、成本、售价、仓库、货架、代理、录入人、入库时间、操作
- 操作按钮：在库→上架，已上架→下架/定价
- 定价弹窗：输入售价

#### 销售订单 OrderList.vue
- 搜索（订单号/买家/电话/交易码）+ 状态筛选 + 创建订单按钮
- 表格：订单编号、买家、电话、地址、交易码、金额、状态、创建时间、操作
- 操作：已付款→发货，已发货→完成，状态<3→取消，查看详情
- 详情弹窗：订单信息 + 商品明细表格

#### 创建订单 OrderCreate.vue
- 选择已上架商品 + 设置售价
- 填写买家信息（姓名、电话、地址）
- 提交创建订单

#### 换货管理 ExchangeList.vue
- 发起换货按钮
- 表格：ID、原订单 ID、旧书 ID、新书 ID、换货原因、状态、创建时间
- 弹窗表单：原订单 ID、旧书库存 ID、新书库存 ID、换货原因

### 买家端（无需登录）

#### 布局 ShopLayout.vue
- 顶部粘性标题栏 "二手书店"
- 底部固定 Tab 导航：首页、购物车（带数量徽章）、我的订单
- 响应式设计：PC 端限制 480px 宽度居中 + 阴影，手机端全屏

#### 首页 ShopHome.vue
- 顶部搜索框
- 商品卡片网格（白底圆角卡片）
- 每张卡片显示：书名、品质标签、识别码、售价
- 支持分页加载

#### 书籍详情 ShopBookDetail.vue
- 书名、作者、品质标签、识别码标签
- 仓库位置、入库时间
- 大字号价格
- "加入购物车" 按钮
- 购物车使用 localStorage 存储

#### 购物车 ShopCart.vue
- 空购物车提示 + 跳转首页按钮
- 商品列表（书名、识别码|品质、价格、删除按钮）
- 合计金额
- 收货信息表单（收货人、手机号、地址）
- 固定底部提交订单按钮
- 下单成功弹窗显示订单编号和交易码

#### 我的订单 ShopOrderQuery.vue
- 手机号输入框 + 查询按钮
- 订单卡片列表：订单号、状态标签、收货人、手机号、地址、交易码、总金额、下单时间

---

## 前端技术细节

### 请求拦截 request.js
- 创建 axios 实例，baseURL 为 `/api`，超时 10 秒
- 请求拦截器：自动从 localStorage 获取 token 添加到 Authorization 请求头（Bearer 格式）
- 响应拦截器：code !== 200 时弹出错误提示；code === 401 时清除 token 并跳转登录页

### 买家端请求 shop.js
- 创建独立的 axios 实例（不带 token 拦截器）
- 直接使用 baseURL `/api`

### 状态管理 Pinia
- user store：存储 token 和 userInfo，提供 setToken/setUserInfo/logout/isLoggedIn 方法
- 数据持久化到 localStorage

### 路由守卫
- `/shop` 开头的路径直接放行（买家端无需登录）
- 其他路径：未登录（没有 token）自动重定向到 `/login`

### Vite 代理配置
```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

---

## 后端配置 application.yml

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/secondhand_book?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的密码
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
    database: 0
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8
    serialization:
      write-dates-as-timestamps: false

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto

jwt:
  secret: secondhand-book-secret-key-2024-very-long-and-secure
  expiration: 86400000  # 24小时
```

---

## 开发规范

### 后端规范
1. 所有 Controller 方法返回 `Result<T>` 统一格式
2. 使用 `@RequiredArgsConstructor` + `private final` 构造器注入
3. Service 层处理业务逻辑，涉及多表操作使用 `@Transactional`
4. 使用 MyBatis-Plus `LambdaQueryWrapper` 构造查询条件
5. 分页使用 MyBatis-Plus `Page` 对象
6. 实体类使用 Lombok `@Data`，表名使用 `@TableName`，主键使用 `@TableId(type = IdType.AUTO)`
7. 业务校验失败抛出 `BusinessException`

### 前端规范
1. 使用 Vue 3 `<script setup>` 语法
2. API 按模块拆分文件（auth.js、agent.js、book.js 等）
3. 使用 Element Plus 组件库，表格 + 分页 + 弹窗表单的标准 CRUD 模式
4. 使用 `ElMessage` 提示操作结果
5. 使用 `ElMessageBox.confirm` 确认危险操作
6. 删除/发货/完成等操作前弹出确认框
7. 表单使用 `reactive` 对象，页面状态使用 `ref`

---

## 默认账号

| 入口 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 管理后台 | admin | admin123 | 超级管理员 |
| 买家端 | 无需登录 | - | 直接访问 /shop |

---

## 完整业务流程

```
代理供货 → 收书入库（品质评定 + 自动识别码 "仓库-货架-编号"）
  → 库存管理（上架 / 调价）
  → 买家下单（管理后台手动开单 或 买家端自助下单）
  → 出库发货（附带买家信息 + 交易码）
  → 退换货（老书重新入库 + 新书出库）
```

---

## 实现要求

1. 先完成数据库初始化脚本（init.sql）
2. 再完成后端所有模块（从 entity → mapper → service → controller 逐层构建）
3. 最后完成前端所有页面（先搭建项目骨架，再逐个实现页面）
4. 确保前后端联调正常
5. 所有代码要能直接运行，不留 TODO 或占位符
6. 中文注释和提示信息
