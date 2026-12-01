package com.civicsphere.repository;

import com.civicsphere.domain.IoTDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IoTDeviceRepository extends JpaRepository<IoTDevice, Long> {
    Optional<IoTDevice> findByDeviceKey(String deviceKey);
}
