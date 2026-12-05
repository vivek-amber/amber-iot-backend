package com.device.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.device.entity.DeviceEntity;

public interface DeviceRepository extends JpaRepository<DeviceEntity, String> {


    Optional<DeviceEntity> findByDeviceId(String deviceId);

    @Query("""
        SELECT d
        FROM DeviceEntity d
        JOIN UserDeviceEntity ud
        ON d.id = ud.deviceId
        WHERE ud.userId = :userId
    """)
    List<DeviceEntity> findDevicesByUserId(@Param("userId") String userId);
}
