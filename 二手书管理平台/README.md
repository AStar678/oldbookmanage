# 二手书管理平台

一套完整的二手书收售管理系统，覆盖**卖家卖书 → 管理审核 → 仓库入库 → 买家购书 → 仓库发货 → 退换货**全流程。

## 四端功能

### 管理端 `/`
> 需登录，默认账号 `admin` / `admin123`

| 模块 | 路径 | 功能 |
|------|------|------|
| 数据概览 | `/dashboard` | 库存/订单/销售额统计，内置 **AI 数据助手**（DeepSeek 自然语言查询） |
| 代理管理 | `/agent` | 代理信息增删改查 |
| 书籍价格 | `/book` | 书籍收购价 / 出售价配置 |
| 收书入库 | `/inbound` | 品质评定、自动分配识别码入库 |
| 库存管理 | `/inventory` | 在库 / 上架 / 售出 / 退货状态管理 |
| 销售订单 | `/order` | 创建订单、审批移交仓库、查看发货状态 |
| 回收审核 | `/recycle` | 卖家卖书申请审核、付款、移交仓库 |
| 换货管理 | `/exchange` | 退换货审批、仓库处理跟踪 |
| 仓库货架 | `/shelf` | 仓库货架编码维护 |
| 课程教材 | `/course-manage` | 课程与教材关联管理 |

### 买家端 `/shop`
> 无需登录，响应式设计（PC / 手机自适应）

| 模块 | 路径 | 功能 |
|------|------|------|
| 首页 | `/shop/home` | 浏览 / 搜索已上架书籍 |
| 书籍详情 | `/shop/book/:id` | 查看品质、位置、价格 |
| 购物车 | `/shop/cart` | 多本下单、填写收货信息 |
| 我的订单 | `/shop/orders` | 按手机号查询历史订单 |
| 退换货 | `/shop/return` | 申请退换货 |

### 卖家端 `/seller`
> 无需登录，青绿色主题

| 模块 | 路径 | 功能 |
|------|------|------|
| 提交卖书 | `/seller/submit` | 填写书籍信息、提交回收申请 |
| 我的申请 | `/seller/requests` | 按手机号查看审核进度 |

### 仓库端 `/warehouse`
> 无需登录，独立操作门户

| 模块 | 路径 | 功能 |
|------|------|------|
| 入库处理 | `/warehouse/inbound` | 管理端批准后的回收入库确认 |
| 出库发货 | `/warehouse/outbound` | 管理端批准后的订单发货确认 |
| 退换处理 | `/warehouse/returns` | 管理端审批后的换货处理 |
| 历史记录 | `/warehouse/history` | 入库 / 出库历史查询 |

---

## 快速运行

### 环境要求

| 组件 | 版本 |
|------|------|
| JDK | 21+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.0+ |

### 1. 初始化数据库

```bash
# 导入建表脚本和初始数据
mysql -u root -p < database/init.sql
```

### 2. 配置数据库密码

编辑 `backend/src/main/resources/application.yml`，修改 MySQL 密码：

```yaml
spring:
  datasource:
    password: 你的MySQL密码
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动后监听 `http://localhost:8080`。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 5. 访问系统

| 入口 | 地址 | 说明 |
|------|------|------|
| 管理端 | http://localhost:3000 | 账号 `admin` / `admin123` |
| 买家端 | http://localhost:3000/shop | 无需登录 |
| 卖家端 | http://localhost:3000/seller | 无需登录 |
| 仓库端 | http://localhost:3000/warehouse | 无需登录 |

### 公网演示

> 已部署至云服务器，可直接访问体验：

| 入口 | 地址 |
|------|------|
| 管理端 | http://47.93.226.110:3000 |
| 买家端 | http://47.93.226.110:3000/shop |
| 卖家端 | http://47.93.226.110:3000/seller |
| 仓库端 | http://47.93.226.110:3000/warehouse |
