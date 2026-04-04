package com.uberapp.uber_backend.dto;

import lombok.Data;

@Data
public class RideRequestDTO {

    private Double pickupLat;
    private Double pickupLng;
    private String pickupAddress;

    private Double dropoffLat;
    private Double dropoffLng;
    private String dropoffAddress;
}