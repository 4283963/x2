<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon :size="28"><Scale /></el-icon>
          <span class="title">实验室配药称重管理系统</span>
        </div>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          router
          class="nav-menu"
        >
          <el-menu-item index="/weighing">
            <el-icon><Balance /></el-icon>
            <span>称重配药</span>
          </el-menu-item>
          <el-menu-item index="/formulas">
            <el-icon><Collection /></el-icon>
            <span>配方管理</span>
          </el-menu-item>
        </el-menu>
        <div class="status-bar">
          <el-tag :type="scaleConnected ? 'success' : 'danger'" size="small">
            <el-icon><Connection /></el-icon>
            电子秤: {{ scaleConnected ? '已连接' : '未连接' }}
          </el-tag>
        </div>
      </div>
    </el-header>
    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const scaleConnected = ref(false)
let ws = null

const activeMenu = computed(() => route.path)

function connectWebSocket() {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.hostname
  const wsUrl = `${protocol}//${host}:3001/ws`

  try {
    ws = new WebSocket(wsUrl)

    ws.onopen = () => {
      scaleConnected.value = true
    }

    ws.onclose = () => {
      scaleConnected.value = false
      setTimeout(connectWebSocket, 3000)
    }

    ws.onerror = () => {
      ws.close()
    }
  } catch (e) {
    console.error('WebSocket连接失败:', e)
  }
}

onMounted(() => {
  connectWebSocket()
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
})
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
}

.header {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  padding: 0;
  height: 60px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
}

.title {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 1px;
}

.nav-menu {
  background: transparent;
  border-bottom: none;
  flex: 1;
  margin: 0 30px;
}

.nav-menu :deep(.el-menu-item) {
  color: white;
  font-size: 15px;
}

.nav-menu :deep(.el-menu-item:hover),
.nav-menu :deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.status-bar {
  display: flex;
  align-items: center;
}

.main-content {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}
</style>
