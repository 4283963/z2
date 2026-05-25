package com.snow.controller;

import com.snow.entity.SensorReading;
import com.snow.service.SensorReadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sensor")
@RequiredArgsConstructor
public class SensorController {

    private final SensorReadingService service;

    @PostMapping("/reading")
    public ResponseEntity<?> receiveReading(@RequestBody SensorReading reading) {
        try {
            if (reading.getTimestamp() == null) {
                reading.setTimestamp(LocalDateTime.now());
            }
            SensorReading saved = service.save(reading);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "参数校验失败",
                    "message", e.getMessage(),
                    "timestamp", LocalDateTime.now().toString()
            ));
        }
    }

    @GetMapping("/latest")
    public ResponseEntity<List<SensorReading>> getLatestAll() {
        return ResponseEntity.ok(service.getLatestForAllSensors());
    }

    @GetMapping("/history/{sensorId}")
    public ResponseEntity<List<SensorReading>> getHistory(
            @PathVariable String sensorId,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(service.getHistory(sensorId, limit));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(service.getDashboardStats());
    }

    @PostMapping("/reset/{sensorId}")
    public ResponseEntity<?> resetSensor(@PathVariable String sensorId) {
        try {
            SensorReading reset = service.resetSensor(sensorId);
            return ResponseEntity.ok(Map.of(
                    "message", "积雪已清空，状态已重置",
                    "sensorId", sensorId,
                    "timestamp", LocalDateTime.now().toString()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "参数校验失败",
                    "message", e.getMessage(),
                    "timestamp", LocalDateTime.now().toString()
            ));
        }
    }
}