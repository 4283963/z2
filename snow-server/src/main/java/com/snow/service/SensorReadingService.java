package com.snow.service;

import com.snow.entity.SensorReading;
import com.snow.repository.SensorReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorReadingService {

    private final SensorReadingRepository repository;

    private static final double MIN_PRESSURE = 0.0;
    private static final double MAX_PRESSURE = 1000.0;
    private static final double MIN_TILT = -45.0;
    private static final double MAX_TILT = 45.0;
    private static final double PRESSURE_THRESHOLD = 200.0;
    private static final double TILT_THRESHOLD = 15.0;

    @Transactional
    public SensorReading save(SensorReading reading) {
        validateAndNormalize(reading);

        boolean pressureAlert = reading.getPressure() >= PRESSURE_THRESHOLD;
        boolean tiltAlert = Math.abs(reading.getTilt()) >= TILT_THRESHOLD;
        reading.setAlertPressure(pressureAlert);
        reading.setAlertTilt(tiltAlert);

        if (pressureAlert || tiltAlert) {
            log.warn("⚠ 报警! 传感器 {}: 压力={}kg/m², 倾斜={}°",
                    reading.getSensorId(), reading.getPressure(), reading.getTilt());
        }

        return repository.save(reading);
    }

    private void validateAndNormalize(SensorReading reading) {
        if (reading.getSensorId() == null || reading.getSensorId().trim().isEmpty()) {
            throw new IllegalArgumentException("传感器ID不能为空");
        }

        if (reading.getPressure() == null) {
            reading.setPressure(0.0);
        }
        if (reading.getTilt() == null) {
            reading.setTilt(0.0);
        }

        reading.setPressure(Math.max(MIN_PRESSURE, Math.min(MAX_PRESSURE, reading.getPressure())));
        reading.setTilt(Math.max(MIN_TILT, Math.min(MAX_TILT, reading.getTilt())));

        if (reading.getAlertPressure() == null) {
            reading.setAlertPressure(false);
        }
        if (reading.getAlertTilt() == null) {
            reading.setAlertTilt(false);
        }
    }

    public List<SensorReading> getLatestForAllSensors() {
        return repository.findLatestForAllSensors();
    }

    public List<SensorReading> getHistory(String sensorId, int limit) {
        List<SensorReading> all = repository.findLatestBySensorId(sensorId);
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    public Map<String, Object> getDashboardStats() {
        List<SensorReading> latest = repository.findLatestForAllSensors();
        long alertCount = latest.stream()
                .filter(r -> r.getAlertPressure() || r.getAlertTilt())
                .count();
        long normalCount = latest.size() - alertCount;

        return Map.of(
                "totalSensors", latest.size(),
                "alertCount", alertCount,
                "normalCount", normalCount,
                "readings", latest
        );
    }

    @Transactional
    public SensorReading resetSensor(String sensorId) {
        if (sensorId == null || sensorId.trim().isEmpty()) {
            throw new IllegalArgumentException("传感器ID不能为空");
        }

        log.info("🧹 积雪清空重置: 传感器 {}", sensorId);

        SensorReading resetReading = SensorReading.builder()
                .sensorId(sensorId)
                .pressure(0.0)
                .tilt(0.0)
                .alertPressure(false)
                .alertTilt(false)
                .timestamp(LocalDateTime.now())
                .build();

        return repository.save(resetReading);
    }

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanupOldData() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long deleted = repository.count();
        repository.deleteByTimestampBefore(thirtyDaysAgo);
        log.info("清理30天前的历史数据完成");
    }
}