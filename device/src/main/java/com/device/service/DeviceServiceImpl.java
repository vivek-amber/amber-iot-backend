package com.device.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.device.dto.DeviceResponse;
import com.device.dto.RegisterDeviceRequest;
import com.device.dto.RenameDeviceRequest;
import com.device.entity.DeviceEntity;
import com.device.entity.UserDeviceEntity;
import com.device.exception.DeviceNotFoundException;
import com.device.helper.ApiResponse;
import com.device.mapper.DeviceMapper;
import com.device.repository.DeviceRepository;
import com.device.repository.UserDeviceRepository;
import com.sucurity.context.SecurityContextUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserDeviceRepository userDeviceRepository;

    @Transactional
    @Override
    public ApiResponse<DeviceEntity> registerDevice(RegisterDeviceRequest request) {

        String userId = SecurityContextUtil.currentUserId();

        if (userId == null || userId.isBlank()) {
            throw new RuntimeException("Unauthorize");
        }

        DeviceEntity device = deviceRepository
                .findByDeviceId(request.getDeviceId())
                .orElse(null);

        if (device == null) {

            try {

                DeviceEntity d = new DeviceEntity();

                d.setDeviceId(request.getDeviceId());
                d.setDeviceName(request.getDeviceName());
                d.setModelId(request.getModelId());
                d.setCompanyId(request.getCompanyId());
                d.setDeviceType(request.getDeviceType());

                device = deviceRepository.saveAndFlush(d);

            } catch (DataIntegrityViolationException e) {

                device = deviceRepository
                        .findByDeviceId(request.getDeviceId())
                        .orElseThrow();
            }
        }

        boolean linkExists = userDeviceRepository.existsByUserIdAndDeviceId(userId, device.getId());

        if (linkExists) {
            return ApiResponse.success("Device already registered", device);
        }

        UserDeviceEntity link = new UserDeviceEntity();

        link.setUserId(userId);
        link.setDeviceId(device.getId());

        userDeviceRepository.save(link);

        return ApiResponse.success("Device registered successfully", device);
    }

    @Override
    public ApiResponse<DeviceEntity> getDevice(String deviceId) {

        DeviceEntity device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));

        return ApiResponse.success("Device fetched successfully", device);
    }

    @Override
    public ApiResponse<List<DeviceResponse>> getUserDevices() {

        String userId = SecurityContextUtil.currentUserId();
        List<DeviceEntity> devices = deviceRepository.findDevicesByUserId(userId);

        List<DeviceResponse> data = devices.stream()
                .map((d) -> DeviceMapper.toDto(d))
                .toList();

        return ApiResponse.success("Devices fetched successfully", data);
    }

    @Transactional
    @Override
    public ApiResponse<Object> removeDevice(String deviceId) {

        String userId = SecurityContextUtil.currentUserId();

        if (userId == null || userId.isBlank()) {

            throw new RuntimeException("Unauthorized.");
        }

        DeviceEntity device = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));

        long deleted = userDeviceRepository
                .deleteByUserIdAndDeviceId(userId, device.getId());

        if (deleted == 0) {
            throw new DeviceNotFoundException("Device not found");
        }

        if (!userDeviceRepository.existsByDeviceId(device.getId())) {
            deviceRepository.delete(device);
        }

        return ApiResponse.success("Device removed successfully", null);
    }

    @Override
    public ApiResponse<Map<Object, Object>> renameDevice(String deviceId, RenameDeviceRequest request) {

        String userId = SecurityContextUtil.currentUserId();

        if (userId == null || userId.isBlank()) {
            throw new RuntimeException("Unauthorized");
        }

        DeviceEntity device = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));

        boolean hasAccess = userDeviceRepository.existsByUserIdAndDeviceId(
                userId,
                device.getId());

        if (!hasAccess) {
            throw new DeviceNotFoundException("Device not found");
        }

        device.setDeviceName(request.getDeviceName().trim());

        deviceRepository.save(device);

        return ApiResponse.success(
                "Device renamed successfully",
                Collections.emptyMap());
    }
}