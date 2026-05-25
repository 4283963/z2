<template>
  <div class="sensor-card" :class="cardClass">
    <div class="card-header">
      <div class="sensor-id">{{ sensor.sensorId }}</div>
      <div class="sensor-status">
        <span v-if="isAlert" class="badge alert">⚠ 报警</span>
        <span v-else class="badge normal">● 正常</span>
      </div>
    </div>

    <div class="card-body">
      <div class="metric">
        <div class="metric-label">
          <span>承重压力</span>
          <span v-if="sensor.alertPressure" class="alert-tag">超阈值</span>
        </div>
        <div class="metric-value" :class="{ 'value-alert': sensor.alertPressure }">
          {{ sensor.pressure }} <span class="unit">kg/m²</span>
        </div>
        <div class="progress-bar">
          <div class="progress-fill" :class="{ 'fill-alert': sensor.alertPressure }"
               :style="{ width: pressurePercent + '%' }"></div>
        </div>
      </div>

      <div class="metric">
        <div class="metric-label">
          <span>倾斜角度</span>
          <span v-if="sensor.alertTilt" class="alert-tag">超阈值</span>
        </div>
        <div class="metric-value" :class="{ 'value-alert': sensor.alertTilt }">
          {{ sensor.tilt }} <span class="unit">°</span>
        </div>
        <div class="progress-bar">
          <div class="progress-fill tilt-fill" :class="{ 'fill-alert': sensor.alertTilt }"
               :style="{ width: tiltPercent + '%' }"></div>
        </div>
      </div>
    </div>

    <div class="card-footer">
      <span class="time">{{ formatTime(sensor.timestamp) }}</span>
      <button
        class="reset-btn"
        :class="{ 'reset-btn-active': isAlert }"
        @click="handleReset"
        :disabled="resetting"
      >
        <span v-if="resetting">重置中...</span>
        <span v-else>🧹 积雪已清空</span>
      </button>
    </div>

    <div v-if="isAlert" class="alert-glow"></div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import axios from 'axios'

const props = defineProps({
  sensor: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['reset'])

const resetting = ref(false)

const PRESSURE_THRESHOLD = 200
const TILT_THRESHOLD = 15

const isAlert = computed(() =>
  props.sensor.alertPressure || props.sensor.alertTilt
)

const cardClass = computed(() => ({
  'card-alert': isAlert.value,
  'card-normal': !isAlert.value
}))

const pressurePercent = computed(() => {
  const p = props.sensor.pressure || 0
  return Math.min(100, (p / PRESSURE_THRESHOLD) * 100)
})

const tiltPercent = computed(() => {
  const t = Math.abs(props.sensor.tilt || 0)
  return Math.min(100, (t / TILT_THRESHOLD) * 100)
})

const formatTime = (ts) => {
  if (!ts) return '--'
  try {
    const d = new Date(ts)
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
  } catch {
    return '--'
  }
}

const handleReset = async () => {
  if (resetting.value) return

  const confirmed = window.confirm(`确认已为住户 ${props.sensor.sensorId} 清空积雪？\n点击确定后该住户的报警状态将被重置。`)
  if (!confirmed) return

  resetting.value = true
  try {
    await axios.post(`/api/sensor/reset/${props.sensor.sensorId}`)
    emit('reset', props.sensor.sensorId)
  } catch (err) {
    console.error('重置失败:', err.message)
    alert('重置失败: ' + (err.response?.data?.message || err.message))
  } finally {
    resetting.value = false
  }
}
</script>

<style scoped>
.sensor-card {
  position: relative;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 12px;
  padding: 16px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.sensor-card.card-normal {
  border-color: rgba(100, 149, 237, 0.2);
}

.sensor-card.card-alert {
  background: linear-gradient(135deg, rgba(255, 77, 79, 0.15) 0%, rgba(180, 30, 30, 0.1) 100%);
  border-color: rgba(255, 77, 79, 0.6);
  box-shadow: 0 0 20px rgba(255, 77, 79, 0.3),
              inset 0 1px 0 rgba(255, 255, 255, 0.1);
  animation: cardAlertPulse 2s infinite;
}

@keyframes cardAlertPulse {
  0%, 100% { box-shadow: 0 0 20px rgba(255, 77, 79, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.1); }
  50% { box-shadow: 0 0 30px rgba(255, 77, 79, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.15); }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.sensor-id {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.badge {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 20px;
  font-weight: 600;
}

.badge.normal {
  background: rgba(76, 175, 80, 0.25);
  color: #81c784;
  border: 1px solid rgba(76, 175, 80, 0.4);
}

.badge.alert {
  background: rgba(255, 77, 79, 0.3);
  color: #ff6b6b;
  border: 1px solid rgba(255, 77, 79, 0.6);
  animation: badgeBlink 1s infinite;
}

@keyframes badgeBlink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.metric {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.metric-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #888;
}

.alert-tag {
  font-size: 11px;
  color: #ff6b6b;
  background: rgba(255, 77, 79, 0.15);
  padding: 1px 6px;
  border-radius: 4px;
}

.metric-value {
  font-size: 22px;
  font-weight: 700;
  color: #e0e0e0;
  line-height: 1.2;
}

.metric-value.value-alert {
  color: #ff5252;
  text-shadow: 0 0 10px rgba(255, 82, 82, 0.5);
}

.unit {
  font-size: 13px;
  font-weight: 400;
  color: #888;
  margin-left: 2px;
}

.progress-bar {
  height: 6px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 3px;
  overflow: hidden;
  margin-top: 2px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #4caf50, #8bc34a);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.tilt-fill {
  background: linear-gradient(90deg, #2196f3, #03a9f4);
}

.progress-fill.fill-alert {
  background: linear-gradient(90deg, #ff5252, #ff1744);
}

.card-footer {
  margin-top: 14px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: #666;
}

.reset-btn {
  padding: 5px 10px;
  font-size: 11px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 6px;
  color: #aaa;
  cursor: pointer;
  transition: all 0.2s;
}

.reset-btn:hover:not(:disabled) {
  background: rgba(100, 149, 237, 0.25);
  border-color: rgba(100, 149, 237, 0.5);
  color: #fff;
}

.reset-btn-active {
  background: rgba(76, 175, 80, 0.2);
  border-color: rgba(76, 175, 80, 0.5);
  color: #81c784;
}

.reset-btn-active:hover:not(:disabled) {
  background: rgba(76, 175, 80, 0.35);
  border-color: rgba(76, 175, 80, 0.7);
}

.reset-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.alert-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #ff5252, transparent);
  animation: glowMove 2s infinite;
}

@keyframes glowMove {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}
</style>