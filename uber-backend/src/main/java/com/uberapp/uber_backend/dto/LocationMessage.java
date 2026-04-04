package com.uberapp.uber_backend.dto;

import lombok.Data;

@Data
public class LocationMessage {
    private Long driverId;
    private Double lat;
    private Double lng;
    private String status;
    private Long rideId;
}
