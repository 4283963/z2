#!/bin/bash

echo "=============================================="
echo "  阳光房积雪监测系统 - 一键启动"
echo "=============================================="

echo ""
echo "[1/3] 启动 Spring Boot 后端 (snow-server)..."
cd snow-server
mvn spring-boot:run &
SERVER_PID=$!
echo "后端 PID: $SERVER_PID"
cd ..

echo ""
echo "[2/3] 启动 Vue3 前端 (snow-web)..."
cd snow-web
npm install
npm run dev &
WEB_PID=$!
echo "前端 PID: $WEB_PID"
cd ..

echo ""
echo "[3/3] 启动 Python 传感器模拟 (snow-sensor)..."
cd snow-sensor
pip install -r requirements.txt
python sensor.py &
SENSOR_PID=$!
echo "传感器 PID: $SENSOR_PID"
cd ..

echo ""
echo "=============================================="
echo "  所有服务已启动！"
echo "  物业看板: http://localhost:5173"
echo "  后端 API:  http://localhost:8080"
echo ""
echo "  按 Ctrl+C 停止所有服务"
echo "=============================================="

trap "kill $SERVER_PID $WEB_PID $SENSOR_PID 2>/dev/null; echo '已停止所有服务'; exit" SIGINT SIGTERM

wait