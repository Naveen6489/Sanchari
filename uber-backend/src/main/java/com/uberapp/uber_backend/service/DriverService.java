package com.uberapp.uber_backend.service;

import com.uberapp.uber_backend.entity.Driver;
import com.uberapp.uber_backend.entity.User;
import com.uberapp.uber_backend.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;

    public Driver registerDriver(User user, String vehicleNumber,
                                 String vehicleType) {
        Driver driver = new Driver();
        driver.setUser(user);
        driver.setVehicleNumber(vehicleNumber);
        driver.setVehicleType(vehicleType);
        driver.setStatus(Driver.DriverStatus.OFFLINE);
        return driverRepository.save(driver);
    }

    public Driver updateLocation(Long driverId,
                                 Double lat, Double lng) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found!"));
        driver.setCurrentLat(lat);
        driver.setCurrentLng(lng);
        return driverRepository.save(driver);
    }

    public Driver updateStatus(Long driverId, Driver.DriverStatus status) {

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        driver.setStatus(status);

        // If driver goes OFFLINE → clear location
        if (status == Driver.DriverStatus.OFFLINE) {
            driver.setCurrentLat(null);
            driver.setCurrentLng(null);
        }

        return driverRepository.save(driver);
    }

    public List<Driver> findNearbyDrivers(Double lat,
                                          Double lng, Integer limit) {
        return driverRepository.findNearbyDrivers(lat, lng, limit);
    }

    public Optional<Driver> findByUserId(Long userId) {
        return driverRepository.findByUserId(userId);
    }

    public Optional<Driver> findById(Long id) {
        return driverRepository.findById(id);
    }
}