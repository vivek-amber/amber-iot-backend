/*
 * @@file: 
 * @@brief: 
 * @@author: Vivek
 * @@date: 
 */
package com.device.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.device.entity.UserDeviceEntity;

import jakarta.transaction.Transactional;

public interface UserDeviceRepository extends JpaRepository<UserDeviceEntity, String> {

    boolean existsByUserIdAndDeviceId(
            String userId,
            String deviceId);

    Optional<UserDeviceEntity> findByUserIdAndDeviceId(
            String userId,
            String deviceId);

    boolean existsByDeviceId(String deviceId);

    @Transactional 
    long deleteByUserIdAndDeviceId(String userId,String deviceId);
}
