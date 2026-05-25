# 阳光房积雪监测系统

为北方老旧小区居民自建阳光房设计的冬季防积雪压塌监控系统。

## 系统架构

```
┌─────────────────────────────────────────────────────┐
│                    snow-web                         │
│              Vue3 物业看板 (端口 5173)               │
│         显示每家住户屋顶承重状态 + 红色报警          │
└─────────────────────────────────────────────────────┘
                        │
                        │ HTTP /api/sensor/*
                        ▼
┌─────────────────────────────────────────────────────┐
│                  snow-server                         │
│         Spring Boot 后端 (端口 8080)                 │
│     REST API + JPA + MySQL (snow_monitor)           │
└─────────────────────────────────────────────────────┘
                        ▲
                        │ HTTP POST /api/sensor/reading
                        │
┌─────────────────────────────────────────────────────┐
│                 snow-sensor                          │
│           Python 传感器模拟端                        │
│    20 个虚拟传感器定时上报压力值 + 倾斜角度           │
└─────────────────────────────────────────────────────┘
```

## 项目结构

```
z2/
├── snow-sensor/          # Python 传感器模拟器
│   ├── sensor.py         # 传感器主程序
│   └── requirements.txt  # Python 依赖
├── snow-server/          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/snow/
│       │   ├── SnowServerApplication.java
│       │   ├── config/WebConfig.java
│       │   ├── controller/SensorController.java
│       │   ├── entity/SensorReading.java
│       │   ├── repository/SensorReadingRepository.java
│       │   └── service/SensorReadingService.java
│       └── resources/application.properties
├── snow-web/             # Vue3 前端看板
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── App.vue
│       ├── main.js
│       ├── style.css
│       └── components/SensorCard.vue
├── start.sh              # 一键启动脚本
└── README.md
```

## 快速启动

### 前置条件

- **JDK 17+**
- **Maven 3.6+**
- **MySQL 8.0+**（默认端口 3306，用户名 root，密码 root）
- **Python 3.8+**
- **Node.js 18+**

### 1. 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS snow_monitor DEFAULT CHARACTER SET utf8mb4;
```

数据库表结构由 Spring Data JPA 自动创建（`ddl-auto=update`）。

### 2. 一键启动

```bash
chmod +x start.sh
./start.sh
```

### 3. 分别启动（推荐开发时使用）

**终端 1 - 启动后端：**
```bash
cd snow-server
mvn spring-boot:run
```

**终端 2 - 启动前端：**
```bash
cd snow-web
npm install
npm run dev
```

**终端 3 - 启动传感器模拟：**
```bash
cd snow-sensor
pip install -r requirements.txt
python sensor.py          # 默认 3 秒上报一次，可传参数：python sensor.py 5
```

### 4. 访问系统

- **物业看板**: http://localhost:5173
- **后端 API**: http://localhost:8080
- **API 文档测试**: http://localhost:8080/api/sensor/dashboard

## 报警阈值

| 指标 | 阈值 | 说明 |
|------|------|------|
| 承重压力 | ≥ 200 kg/m² | 积雪过重，有压塌风险 |
| 倾斜角度 | ≥ 15° | 结构变形，需紧急处理 |

任意一项超标，对应住户卡片会显示**红色报警**并闪烁提醒。

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/sensor/reading` | 传感器上报数据 |
| GET | `/api/sensor/latest` | 获取所有传感器最新数据 |
| GET | `/api/sensor/history/{sensorId}?limit=50` | 获取单个传感器历史数据 |
| GET | `/api/sensor/dashboard` | 看板汇总数据 |

## 技术选型

- **snow-sensor**: Python + requests（轻量级 HTTP 客户端）
- **snow-server**: Spring Boot 3.2 + Spring Data JPA + MySQL + Lombok
- **snow-web**: Vue 3 + Vite + Axios（Composition API）