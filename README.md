# 实验室配药称重管理系统

一个集成电子秤数据采集、配方管理和实时称重的实验室配药系统。

## 系统架构

- **scale-reader**: Node.js 串口数据采集模块，读取电子秤重量数据
- **formula-server**: Spring Boot 配方管理后端，存储化学试剂比例要求
- **lab-ui**: Vue3 前端界面，实时显示重量和误差

## 快速启动

### 1. 启动串口数据采集服务 (模拟模式)

```bash
cd scale-reader
npm install
USE_MOCK=true npm start
```

### 2. 启动配方管理后端

```bash
cd formula-server
mvn spring-boot:run
```

### 3. 启动前端界面

```bash
cd lab-ui
npm install
npm run dev
```

访问 http://localhost:5173 即可使用系统。

## 功能特性

### 称重配药
- 实时显示电子秤重量数据
- 选择配方后逐项称量
- 实时计算与目标重量的误差
- 超重时大红字警告提醒
- 显示称量进度

### 配方管理
- 配方的增删改查
- 按分类筛选、关键词搜索
- 支持多种计量单位 (g, mg, kg, mL, %, 等)
- 设置允许误差范围
- 试剂顺序调整

### 数据采集
- 支持多种电子秤协议 (默认、耀华、梅特勒)
- WebSocket 实时推送
- 支持模拟模式方便测试
- HTTP REST API 备用接口

## 技术栈

| 模块 | 技术 |
|------|------|
| scale-reader | Node.js, SerialPort, WebSocket, Express |
| formula-server | Spring Boot 3, JPA, H2 Database, Lombok |
| lab-ui | Vue 3, Vite, Element Plus, Pinia, Vue Router |

## API 文档

### Scale Reader API (端口 3001)

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/weight` | GET | 获取当前重量 |
| `/api/ports` | GET | 列出可用串口 |
| `/api/status` | GET | 获取服务状态 |
| `/api/mock/set-weight` | POST | 设置模拟重量 (仅模拟模式) |
| `/ws` | WebSocket | 实时重量推送 |

### Formula Server API (端口 8080)

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/formulas` | GET | 获取所有配方 |
| `/api/formulas/{id}` | GET | 获取指定配方 |
| `/api/formulas/code/{code}` | GET | 按编号查询 |
| `/api/formulas/category/{category}` | GET | 按分类查询 |
| `/api/formulas/search?keyword=xxx` | GET | 搜索配方 |
| `/api/formulas` | POST | 创建配方 |
| `/api/formulas/{id}` | PUT | 更新配方 |
| `/api/formulas/{id}` | DELETE | 删除配方 |
| `/h2-console` | - | H2 数据库控制台 |

## 配置说明

### Scale Reader 环境变量

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `PORT` | 3001 | 服务端口 |
| `USE_MOCK` | false | 是否使用模拟秤 |
| `SERIAL_PORT` | /dev/tty.usbserial | 串口路径 |
| `BAUD_RATE` | 9600 | 波特率 |
| `PROTOCOL` | default | 协议类型 (default/yaohua/mettler) |

## 项目结构

```
x2/
├── scale-reader/          # 串口数据采集服务
│   ├── src/
│   │   ├── index.js       # 主入口
│   │   ├── scale-parser.js # 秤数据解析器
│   │   └── mock-scale.js  # 模拟秤
│   └── package.json
├── formula-server/        # 配方管理服务
│   └── src/main/
│       ├── java/com/lab/formulaserver/
│       │   ├── entity/    # 实体类
│       │   ├── dto/       # 数据传输对象
│       │   ├── repository/
│       │   ├── service/
│       │   ├── controller/
│       │   └── config/
│       └── resources/
└── lab-ui/                # 前端界面
    └── src/
        ├── views/         # 页面组件
        ├── router/        # 路由
        └── api/           # API 调用
```
