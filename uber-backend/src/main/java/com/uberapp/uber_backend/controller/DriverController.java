package com.uberapp.uber_backend.controller;

import com.uberapp.uber_backend.entity.Driver;
import com.uberapp.uber_backend.entity.User;
import com.uberapp.uber_backend.service.DriverService;
import com.uberapp.uber_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DriverController {

    private final DriverService driverService;
    private final UserService userService;

    @PutMapping("/location")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<?> updateLocation(@RequestBody Map<String, Double> request,
                                            Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found!"));
            Driver driver = driverService.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Driver not found!"));

            Driver updated = driverService.updateLocation(
                    driver.getId(),
                    request.get("lat"),
                    request.get("lng")
            );
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/status")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<?> updateStatus(@RequestBody Map<String, String> request,
                                          Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found!"));
            Driver driver = driverService.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Driver not found!"));

            Driver updated = driverService.updateStatus(
                    driver.getId(),
                    Driver.DriverStatus.valueOf(request.get("status"))
            );
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found!"));
            Driver driver = driverService.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Driver not found!"));
            return ResponseEntity.ok(driver);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
