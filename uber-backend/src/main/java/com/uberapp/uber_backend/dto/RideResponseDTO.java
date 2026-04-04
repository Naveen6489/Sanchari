package com.uberapp.uber_backend.dto;

import com.uberapp.uber_backend.entity.Ride;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RideResponseDTO {

    private Long id;

    private String status;

    private Double pickupLat;
    private Double pickupLng;
    private String pickupAddress;

    private Double dropoffLat;
    private Double dropoffLng;
    private String dropoffAddress;

    private UserSummaryDTO rider;
    private DriverSummaryDTO driver;

    private LocalDateTime requestedAt;
    private LocalDateTime completedAt;
}