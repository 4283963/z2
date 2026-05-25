package com.snow.repository;

import com.snow.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    @Query("SELECT s FROM SensorReading s WHERE s.sensorId = :sensorId ORDER BY s.timestamp DESC")
    List<SensorReading> findLatestBySensorId(@Param("sensorId") String sensorId);

    @Query("SELECT s FROM SensorReading s WHERE s.id IN " +
           "(SELECT MAX(s2.id) FROM SensorReading s2 GROUP BY s2.sensorId)")
    List<SensorReading> findLatestForAllSensors();

    @Query("SELECT COUNT(s) FROM SensorReading s WHERE (s.alertPressure = true OR s.alertTilt = true) " +
           "AND s.timestamp > :since")
    long countAlertSince(@Param("since") LocalDateTime since);

    void deleteByTimestampBefore(LocalDateTime before);
}