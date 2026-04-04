package com.uberapp.uber_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DriverSummaryDTO {

    private Long id;
    private String name;
    private String vehicleNumber;
    private String vehicleType;
    private Double currentLat;
    private Double currentLng;

}