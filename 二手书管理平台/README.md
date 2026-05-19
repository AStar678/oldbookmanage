# 二手书管理平台

一套完整的二手书收售业务管理系统，涵盖从代理收书、品质评定、识别码入库、销售出库到退换货的全流程管理，并提供独立的买家端购书前端（支持电脑和手机访问）。

## 目录结构

```
二手书管理平台/
├── backend/              # 后端 Spring Boot 项目
├── frontend/             # 前端 Vue 3 项目（管理后台 + 买家端）
└── database/
    └── init.sql          # 数据库初始化脚本
```

## 技术栈

### 后端
- Java 21
- Spring Boot 3.3.5
- MyBatis-Plus 3.5.7
- MySQL 8
- Redis
- JWT

### 前端
- Vue 3 + Vite
- Element Plus
- Pinia
- Vue Router
- Axios

## 环境要求

| 组件 | 版本 |
|------|------|
| JDK | 21+ |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.0+ |
| Redis | 6.0+（可选，默认连接 localhost:6379） |

---

## 一、数据库初始化

### 1. 确保 MySQL 已启动

```bash
# macOS
brew services start mysql

# 检查服务状态
mysql -u root -p -e "SELECT VERSION();"
```

### 2. 导入初始化脚本

在项目根目录执行：

```bash
mysql -u root -p < database/init.sql
```

该脚本会自动完成：
- 创建数据库 `secondhand_book`
- 创建 8 张业务表（用户、代理、货架、书籍、库存、订单、订单明细、换货记录）
- 插入默认管理员（账号 `admin` / 密码 `admin123`）
- 插入示例仓库货架数据

### 3. 修改后端数据库配置

编辑 `backend/src/main/resources/application.yml`，将 `password` 替换为你本机的 MySQL root 密码：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/secondhand_book?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的MySQL密码
```

---

## 二、启动后端

### 方式一：使用 Maven 运行（推荐开发调试）

```bash
cd backend
mvn spring-boot:run
```

### 方式二：打包后运行 jar

```bash
cd backend
mvn clean package -DskipTests
java -jar target/secondhand-book-1.0.0.jar
```

后端启动成功后监听 `http://localhost:8080`，控制台会输出：

```
Tomcat started on port 8080 (http) with context path '/'
Started SecondhandBookApplication in X.XXX seconds
```

### 测试登录接口

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

返回 `code: 200` 与 token 即表示启动成功。

---

## 三、启动前端

### 1. 安装依赖

```bash
cd frontend
npm install
```

> 如遇到 `EPERM: npm cache` 权限问题，执行：
> ```bash
> npm install --cache /tmp/npm-cache
> ```

### 2. 启动开发服务器

```bash
npm run dev
```

启动成功后访问：

- **管理后台**：http://localhost:3000
- **买家端**：http://localhost:3000/shop

### 3. 生产构建

```bash
npm run build
```

产物输出至 `frontend/dist/`，可部署到 Nginx。

---

## 四、默认账号

| 入口 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 管理后台 | admin | admin123 | 超级管理员 |
| 买家端 | 无需登录 | - | 直接访问 `/shop` 购物 |

---

## 五、功能模块

### 管理后台（`/`）
| 模块 | 路径 | 功能 |
|------|------|------|
| 数据概览 | `/dashboard` | 核心指标统计 |
| 代理管理 | `/agent` | 代理信息维护 |
| 书籍价格 | `/book` | 书籍收购价 / 出售价配置 |
| 收书入库 | `/inbound` | 品质评定、自动分配识别码 |
| 库存管理 | `/inventory` | 在库 / 上架 / 售出 / 退货 |
| 销售订单 | `/order` | 订单创建、发货、打印销售单 |
| 换货管理 | `/exchange` | 退回入库 + 发新书出库 |

### 买家端（`/shop`）
| 模块 | 路径 | 功能 |
|------|------|------|
| 首页 | `/shop` | 浏览 / 搜索已上架书籍 |
| 书籍详情 | `/shop/book/:id` | 查看品质、位置、价格 |
| 购物车 | `/shop/cart` | 多本下单、填写收货信息 |
| 我的订单 | `/shop/orders` | 手机号 + 查询历史订单 |

> 买家端为响应式设计：电脑访问会自动限制为 480px 宽度居中展示，手机访问则全屏适配。

---

## 六、业务流程

```
代理供货 → 收书入库（品质评定 + 自动识别码 "仓库-货架-编号"）
  → 库存管理（上架 / 调价）
  → 买家下单（管理后台手动开单 或 买家端自助下单）
  → 出库发货（附带买家信息 + 交易码）
  → 退换货（老书重新入库 + 新书出库）
```

---

## 七、常见问题

### 1. `Public Key Retrieval is not allowed`
MySQL 8 默认使用 `caching_sha2_password` 认证，需要在 JDBC URL 添加：
```
&allowPublicKeyRetrieval=true
```
（已在默认 `application.yml` 中配置）

### 2. `Access denied for user 'root'@'localhost'`
`application.yml` 中的密码与本机 MySQL 密码不一致，请修改为实际密码。

### 3. 端口占用
```bash
# 查找并杀死占用进程
lsof -ti:8080 | xargs kill -9   # 后端
lsof -ti:3000 | xargs kill -9   # 前端
```

### 4. Lombok 报错 "找不到符号"
IDE 需安装 Lombok 插件并开启 `Enable annotation processing`。项目的 `pom.xml` 已显式配置 `annotationProcessorPaths`，Maven 构建无需额外设置。

---

## 八、完整启动流程（速查）

```bash
# 1. 初始化数据库
mysql -u root -p < database/init.sql

# 2. 修改 application.yml 中的 MySQL 密码

# 3. 启动后端
cd backend && mvn spring-boot:run

# 4. 启动前端（新开终端）
cd frontend && npm install && npm run dev

# 5. 浏览器访问
#   管理后台: http://localhost:3000
#   买家端:   http://localhost:3000/shop
```
