package com.uberapp.uber_backend.controller;

import com.uberapp.uber_backend.dto.RideRequestDTO;
import com.uberapp.uber_backend.dto.RideResponseDTO;
import com.uberapp.uber_backend.entity.Driver;
import com.uberapp.uber_backend.entity.User;
import com.uberapp.uber_backend.service.DriverService;
import com.uberapp.uber_backend.service.RideService;
import com.uberapp.uber_backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RideController {

    private final RideService rideService;
    private final UserService userService;
    private final DriverService driverService;

    // ================= REQUEST RIDE =================
    @PostMapping("/request")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RideResponseDTO> requestRide(
            @Valid @RequestBody RideRequestDTO request,
            Authentication authentication) {

        String email = authentication.getName();

        User rider = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        RideResponseDTO response = rideService.requestRide(
                rider,
                request.getPickupLat(),
                request.getPickupLng(),
                request.getPickupAddress(),
                request.getDropoffLat(),
                request.getDropoffLng(),
                request.getDropoffAddress()
        );

        return ResponseEntity.ok(response);
    }

    // ================= ACCEPT RIDE =================
    @PutMapping("/accept/{rideId}")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<RideResponseDTO> acceptRide(
            @PathVariable Long rideId,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Driver driver = driverService.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        RideResponseDTO response = rideService.acceptRide(rideId, driver);

        return ResponseEntity.ok(response);
    }

    // ================= START RIDE =================
    @PutMapping("/start/{rideId}")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<RideResponseDTO> startRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                rideService.startRide(rideId)
        );
    }

    // ================= COMPLETE RIDE =================
    @PutMapping("/complete/{rideId}")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<RideResponseDTO> completeRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                rideService.completeRide(rideId)
        );
    }

    // ================= CANCEL RIDE =================
    @PutMapping("/cancel/{rideId}")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<RideResponseDTO> cancelRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                rideService.cancelRide(rideId)
        );
    }

    // ================= RIDER HISTORY =================
    @GetMapping("/history/rider")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<List<RideResponseDTO>> getRiderHistory(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<RideResponseDTO> rides =
                rideService.getRiderHistory(user.getId());

        return ResponseEntity.ok(rides);
    }

    // ================= DRIVER HISTORY =================
    @GetMapping("/history/driver")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<RideResponseDTO>> getDriverHistory(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Driver driver = driverService.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        List<RideResponseDTO> rides =
                rideService.getDriverHistory(driver.getId());

        return ResponseEntity.ok(rides);
    }

    // ================= DRIVER PENDING RIDES =================
    @GetMapping("/driver/pending")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<RideResponseDTO>> getPendingRides(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Driver driver = driverService.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        List<RideResponseDTO> rides =
                rideService.getPendingRides(driver.getId());

        return ResponseEntity.ok(rides);
    }
}