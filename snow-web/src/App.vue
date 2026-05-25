<template>
  <div class="app-container">
    <header class="app-header">
      <div class="header-left">
        <span class="logo">❄</span>
        <h1>阳光房积雪监测系统</h1>
      </div>
      <div class="header-right">
        <div class="stat-item" :class="{ 'alert-state': alertCount > 0 }">
          <span class="stat-icon">🚨</span>
          <span class="stat-label">报警</span>
          <span class="stat-value">{{ alertCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-icon">🏠</span>
          <span class="stat-label">住户</span>
          <span class="stat-value">{{ totalSensors }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-icon">✅</span>
          <span class="stat-label">正常</span>
          <span class="stat-value">{{ normalCount }}</span>
        </div>
        <div class="refresh-time">
          <span>更新: {{ lastUpdate }}</span>
          <button @click="fetchData" class="refresh-btn">刷新</button>
        </div>
      </div>
    </header>

    <main class="app-main">
      <div class="sensor-grid">
        <SensorCard
          v-for="sensor in sensors"
          :key="sensor.sensorId"
          :sensor="sensor"
          @reset="handleReset"
        />
      </div>
      <div v-if="sensors.length === 0" class="empty-state">
        <p>暂无传感器数据，请确认后端服务已启动</p>
      </div>
    </main>

    <footer class="app-footer">
      <p>阳光房积雪防压塌监控系统 · 物业看板 v1.0</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import SensorCard from './components/SensorCard.vue'

const sensors = ref([])
const totalSensors = ref(0)
const alertCount = ref(0)
const normalCount = ref(0)
const lastUpdate = ref('--')

let timer = null

const fetchData = async () => {
  try {
    const res = await axios.get('/api/sensor/dashboard')
    const data = res.data
    sensors.value = data.readings || []
    totalSensors.value = data.totalSensors || 0
    alertCount.value = data.alertCount || 0
    normalCount.value = data.normalCount || 0
    lastUpdate.value = new Date().toLocaleTimeString('zh-CN')
  } catch (err) {
    console.error('获取数据失败:', err.message)
  }
}

const handleReset = (sensorId) => {
  console.log(`住户 ${sensorId} 积雪已清空，刷新数据`)
  fetchData()
}

onMounted(() => {
  fetchData()
  timer = setInterval(fetchData, 3000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  font-size: 32px;
}

.app-header h1 {
  font-size: 22px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.stat-item.alert-state {
  background: rgba(255, 77, 79, 0.2);
  border-color: rgba(255, 77, 79, 0.5);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(255, 77, 79, 0.4); }
  50% { box-shadow: 0 0 0 8px rgba(255, 77, 79, 0); }
}

.stat-icon {
  font-size: 18px;
}

.stat-label {
  font-size: 13px;
  color: #aaa;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.refresh-time {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #888;
}

.refresh-btn {
  padding: 6px 14px;
  background: rgba(100, 149, 237, 0.3);
  border: 1px solid rgba(100, 149, 237, 0.5);
  border-radius: 6px;
  color: #bcd;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
}

.refresh-btn:hover {
  background: rgba(100, 149, 237, 0.5);
  color: #fff;
}

.app-main {
  flex: 1;
  padding: 24px 32px;
}

.sensor-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 16px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #666;
  font-size: 16px;
}

.app-footer {
  text-align: center;
  padding: 16px;
  font-size: 12px;
  color: #555;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}
</style>