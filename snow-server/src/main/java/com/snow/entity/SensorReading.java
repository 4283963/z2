package com.snow.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_reading", indexes = {
    @Index(name = "idx_sensor_time", columnList = "sensorId, timestamp"),
    @Index(name = "idx_alert", columnList = "alertPressure, alertTilt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String sensorId;

    @Column(nullable = false, precision = 10, scale = 2)
    private Double pressure;

    @Column(nullable = false, precision = 6, scale = 2)
    private Double tilt;

    @Column(nullable = false)
    private Boolean alertPressure;

    @Column(nullable = false)
    private Boolean alertTilt;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}