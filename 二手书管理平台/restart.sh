#!/bin/bash
# ============================================
# 二手书管理平台 - 一键重启所有服务
# 用法: ./restart.sh
# ============================================

set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
BACKEND_DIR="$PROJECT_DIR/backend"
FRONTEND_DIR="$PROJECT_DIR/frontend"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}   二手书管理平台 - 服务重启脚本${NC}"
echo -e "${GREEN}============================================${NC}"

# ---------- 1. 关闭旧服务 ----------
echo -e "\n${YELLOW}[1/4] 正在关闭旧服务...${NC}"

# 关闭后端 (端口 8080)
BACKEND_PID=$(lsof -ti:8080 2>/dev/null || true)
if [ -n "$BACKEND_PID" ]; then
    kill $BACKEND_PID 2>/dev/null && echo "  ✓ 后端已关闭 (PID: $BACKEND_PID)" || echo "  ⚠ 后端关闭失败"
else
    echo "  - 后端未运行"
fi

# 关闭前端 (端口 3001)
FRONTEND_PID=$(lsof -ti:3001 2>/dev/null || true)
if [ -n "$FRONTEND_PID" ]; then
    kill $FRONTEND_PID 2>/dev/null && echo "  ✓ 前端已关闭 (PID: $FRONTEND_PID)" || echo "  ⚠ 前端关闭失败"
else
    echo "  - 前端未运行"
fi

sleep 2

# ---------- 2. 编译后端 ----------
echo -e "\n${YELLOW}[2/4] 正在编译后端...${NC}"
cd "$BACKEND_DIR"
if mvn compile -q 2>&1 | tail -1; then
    echo -e "  ${GREEN}✓ 后端编译成功${NC}"
else
    echo -e "  ${RED}✗ 后端编译失败，请检查错误${NC}"
    exit 1
fi

# ---------- 3. 启动后端 ----------
echo -e "\n${YELLOW}[3/4] 正在启动后端 (端口 8080)...${NC}"
cd "$BACKEND_DIR"
nohup mvn spring-boot:run > /tmp/backend.log 2>&1 &
BACKEND_NEW_PID=$!
echo "  后端 PID: $BACKEND_NEW_PID"

# 等待后端就绪
echo -n "  等待后端启动"
for i in $(seq 1 30); do
    if curl -s http://localhost:8080/api/warehouse/shelves > /dev/null 2>&1; then
        echo -e "\n  ${GREEN}✓ 后端启动完成${NC}"
        break
    fi
    echo -n "."
    sleep 2
done
if [ $i -eq 30 ]; then
    echo -e "\n  ${RED}✗ 后端启动超时，请查看 /tmp/backend.log${NC}"
fi

# ---------- 4. 启动前端 ----------
echo -e "\n${YELLOW}[4/4] 正在启动前端 (端口 3001)...${NC}"
cd "$FRONTEND_DIR"
nohup npm run dev > /tmp/frontend.log 2>&1 &
FRONTEND_NEW_PID=$!
echo "  前端 PID: $FRONTEND_NEW_PID"

# 等待前端就绪
echo -n "  等待前端启动"
for i in $(seq 1 15); do
    if curl -s http://localhost:3001 > /dev/null 2>&1; then
        echo -e "\n  ${GREEN}✓ 前端启动完成${NC}"
        break
    fi
    echo -n "."
    sleep 2
done
if [ $i -eq 15 ]; then
    echo -e "\n  ${RED}✗ 前端启动超时，请查看 /tmp/frontend.log${NC}"
fi

# ---------- 完成 ----------
echo -e "\n${GREEN}============================================${NC}"
echo -e "${GREEN}   🚀 所有服务已重启完成！${NC}"
echo -e "${GREEN}============================================${NC}"
echo -e "  后端 API:  http://localhost:8080"
echo -e "  管理端:    http://localhost:3001"
echo -e "  买家端:    http://localhost:3001/shop"
echo -e "  卖家端:    http://localhost:3001/seller"
echo -e "  仓库端:    http://localhost:3001/warehouse"
echo -e ""
echo -e "  日志文件:"
echo -e "    后端: /tmp/backend.log"
echo -e "    前端: /tmp/frontend.log"
echo -e "${GREEN}============================================${NC}"
