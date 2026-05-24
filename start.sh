#!/bin/bash

echo "=========================================="
echo "  实验室配药称重管理系统 - 一键启动"
echo "=========================================="
echo ""

# 检查依赖
check_dependency() {
  if ! command -v $1 &> /dev/null; then
    echo "错误: 未找到 $1，请先安装"
    exit 1
  fi
}

echo "检查依赖..."
check_dependency node
check_dependency npm
check_dependency mvn
check_dependency java

# 安装 scale-reader 依赖
echo ""
echo "安装 scale-reader 依赖..."
cd scale-reader
npm install
cd ..

# 安装 lab-ui 依赖
echo ""
echo "安装 lab-ui 依赖..."
cd lab-ui
npm install
cd ..

# 启动服务
echo ""
echo "启动服务..."

# 启动 scale-reader (模拟模式)
echo "  [1/3] 启动串口数据采集服务 (模拟模式)..."
cd scale-reader
USE_MOCK=true npm start &
SCALE_PID=$!
cd ..

# 等待 scale-reader 启动
sleep 3

# 启动 formula-server
echo "  [2/3] 启动配方管理服务..."
cd formula-server
mvn spring-boot:run &
FORMULA_PID=$!
cd ..

# 等待 formula-server 启动
sleep 10

# 启动 lab-ui
echo "  [3/3] 启动前端界面..."
cd lab-ui
npm run dev &
UI_PID=$!
cd ..

echo ""
echo "=========================================="
echo "  所有服务已启动!"
echo "=========================================="
echo ""
echo "  前端界面:    http://localhost:5173"
echo "  配方服务:    http://localhost:8080"
echo "  称重服务:    http://localhost:3001"
echo "  H2控制台:    http://localhost:8080/h2-console"
echo ""
echo "  按 Ctrl+C 停止所有服务"
echo "=========================================="

# 等待用户中断
trap "kill $SCALE_PID $FORMULA_PID $UI_PID 2>/dev/null; echo '服务已停止'; exit" INT
wait
