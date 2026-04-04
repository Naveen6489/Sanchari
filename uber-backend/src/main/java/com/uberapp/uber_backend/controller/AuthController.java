package com.uberapp.uber_backend.controller;

import com.uberapp.uber_backend.dto.AuthResponseDTO;
import com.uberapp.uber_backend.dto.LoginRequestDTO;
import com.uberapp.uber_backend.dto.RegisterRequestDTO;
import com.uberapp.uber_backend.entity.Driver;
import com.uberapp.uber_backend.entity.User;
import com.uberapp.uber_backend.security.JwtUtil;
import com.uberapp.uber_backend.service.DriverService;
import com.uberapp.uber_backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;
    private final DriverService driverService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    // ================= REGISTER RIDER =================
    @PostMapping("/register/rider")
    public ResponseEntity<AuthResponseDTO> registerRider(
            @Valid @RequestBody RegisterRequestDTO request) {

        User user = userService.registerUser(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getPhone(),
                User.Role.RIDER
        );

        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return ResponseEntity.ok(
                new AuthResponseDTO(
                        token,
                        user.getId(),
                        user.getName(),
                        user.getRole().name()
                )
        );
    }

    // ================= REGISTER DRIVER =================
    @PostMapping("/register/driver")
    public ResponseEntity<AuthResponseDTO> registerDriver(
            @Valid @RequestBody RegisterRequestDTO request) {

        User user = userService.registerUser(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getPhone(),
                User.Role.DRIVER
        );

        driverService.registerDriver(
                user,
                request.getVehicleNumber(),
                request.getVehicleType()
        );

        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return ResponseEntity.ok(
                new AuthResponseDTO(
                        token,
                        user.getId(),
                        user.getName(),
                        user.getRole().name()
                )
        );
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException("Invalid password");
        }

        // 🔥 AUTO ONLINE IF DRIVER
        if (user.getRole() == User.Role.DRIVER) {

            Driver driver = driverService.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Driver not found"));

            driverService.updateStatus(
                    driver.getId(),
                    Driver.DriverStatus.ONLINE
            );
        }

        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return ResponseEntity.ok(
                new AuthResponseDTO(
                        token,
                        user.getId(),
                        user.getName(),
                        user.getRole().name()
                )
        );
    }

    // ================= LOGOUT =================
    @PostMapping("/logout")
    public ResponseEntity<?> logout(Authentication authentication) {

        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() == User.Role.DRIVER) {

            Driver driver = driverService.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Driver not found"));

            driverService.updateStatus(
                    driver.getId(),
                    Driver.DriverStatus.OFFLINE
            );
        }

        return ResponseEntity.ok("Logged out successfully");
    }
}