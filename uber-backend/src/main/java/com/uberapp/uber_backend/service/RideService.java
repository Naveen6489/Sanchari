package com.uberapp.uber_backend.service;

import com.uberapp.uber_backend.dto.*;
import com.uberapp.uber_backend.entity.Driver;
import com.uberapp.uber_backend.entity.Ride;
import com.uberapp.uber_backend.entity.User;
import com.uberapp.uber_backend.exception.InvalidRideStateException;
import com.uberapp.uber_backend.exception.ResourceNotFoundException;
import com.uberapp.uber_backend.repository.DriverRepository;
import com.uberapp.uber_backend.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RideService {

    private final SimpMessagingTemplate messagingTemplate;
    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;

    // ================= REQUEST RIDE =================
    public RideResponseDTO requestRide(User rider,
                                       Double pickupLat,
                                       Double pickupLng,
                                       String pickupAddress,
                                       Double dropoffLat,
                                       Double dropoffLng,
                                       String dropoffAddress) {

        Optional<Ride> activeRide =
                rideRepository.findActiveRideByRiderId(rider.getId());

        if (activeRide.isPresent()) {
            throw new RuntimeException("You already have an active ride");
        }

        if (pickupLat == null || pickupLng == null ||
                dropoffLat == null || dropoffLng == null) {
            throw new IllegalArgumentException("Pickup and drop coordinates are required");
        }

        double distanceKm = calculateDistance(
                pickupLat, pickupLng,
                dropoffLat, dropoffLng
        );

        double fare = calculateFare(distanceKm);

        Ride ride = new Ride();
        ride.setRider(rider);
        ride.setPickupLat(pickupLat);
        ride.setPickupLng(pickupLng);
        ride.setPickupAddress(pickupAddress);
        ride.setDropoffLat(dropoffLat);
        ride.setDropoffLng(dropoffLng);
        ride.setDropoffAddress(dropoffAddress);
        ride.setDistanceKm(distanceKm);
        ride.setFare(fare);
        ride.setRequestedAt(LocalDateTime.now());

        // ================= DRIVER MATCHING =================
        List<Driver> availableDrivers = driverRepository
                .findByStatus(Driver.DriverStatus.ONLINE)
                .stream()
                .filter(d -> d.getCurrentLat() != null &&
                        d.getCurrentLng() != null)
                .collect(Collectors.toList());

        if (availableDrivers.isEmpty()) {
            throw new ResourceNotFoundException("No drivers available nearby");
        }

        Driver nearestDriver = availableDrivers.stream()
                .min((d1, d2) -> Double.compare(
                        calculateDistance(pickupLat, pickupLng,
                                d1.getCurrentLat(), d1.getCurrentLng()),
                        calculateDistance(pickupLat, pickupLng,
                                d2.getCurrentLat(), d2.getCurrentLng())
                ))
                .orElseThrow();

        ride.setDriver(nearestDriver);
        ride.setStatus(Ride.RideStatus.REQUESTED);

        Ride savedRide = rideRepository.save(ride);

        // 🔔 Notify drivers about new ride request
        messagingTemplate.convertAndSend("/topic/rides", mapToDTO(savedRide));

        return mapToDTO(savedRide);
    }

    // ================= ACCEPT RIDE =================
    public RideResponseDTO acceptRide(Long rideId, Driver driver) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found!"));

        if (ride.getStatus() != Ride.RideStatus.REQUESTED) {
            throw new InvalidRideStateException("Ride cannot be accepted in current state");
        }

        ride.setDriver(driver);
        ride.setStatus(Ride.RideStatus.ACCEPTED);

        driver.setStatus(Driver.DriverStatus.ON_TRIP);
        driverRepository.save(driver);

        Ride updatedRide = rideRepository.save(ride);

        // 🔔 Notify rider
        messagingTemplate.convertAndSend("/topic/rides", mapToDTO(updatedRide));

        return mapToDTO(updatedRide);
    }

    // ================= START RIDE =================
    public RideResponseDTO startRide(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found!"));

        if (ride.getStatus() != Ride.RideStatus.ACCEPTED) {
            throw new InvalidRideStateException("Ride must be ACCEPTED before starting");
        }

        ride.setStatus(Ride.RideStatus.STARTED);
        ride.setStartedAt(LocalDateTime.now());

        Ride updatedRide = rideRepository.save(ride);

        messagingTemplate.convertAndSend("/topic/rides", mapToDTO(updatedRide));

        return mapToDTO(updatedRide);
    }

    // ================= COMPLETE RIDE =================
    public RideResponseDTO completeRide(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found!"));

        if (ride.getStatus() != Ride.RideStatus.STARTED) {
            throw new InvalidRideStateException("Ride must be STARTED before completing");
        }

        ride.setStatus(Ride.RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());

        Driver driver = ride.getDriver();
        driver.setStatus(Driver.DriverStatus.ONLINE);
        driver.setTotalRides(driver.getTotalRides() + 1);

        driverRepository.save(driver);

        Ride updatedRide = rideRepository.save(ride);

        messagingTemplate.convertAndSend("/topic/rides", mapToDTO(updatedRide));

        return mapToDTO(updatedRide);
    }

    // ================= CANCEL RIDE =================
    public RideResponseDTO cancelRide(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found!"));

        if (ride.getStatus() != Ride.RideStatus.REQUESTED) {
            throw new InvalidRideStateException("Only REQUESTED rides can be cancelled");
        }

        ride.setStatus(Ride.RideStatus.CANCELLED);

        Ride updatedRide = rideRepository.save(ride);

        messagingTemplate.convertAndSend("/topic/rides", mapToDTO(updatedRide));

        return mapToDTO(updatedRide);
    }

    // ================= RIDER HISTORY =================
    public List<RideResponseDTO> getRiderHistory(Long riderId) {

        return rideRepository
                .findByRiderIdOrderByRequestedAtDesc(riderId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= DRIVER HISTORY =================
    public List<RideResponseDTO> getDriverHistory(Long driverId) {

        return rideRepository
                .findByDriverIdOrderByRequestedAtDesc(driverId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= ENTITY → DTO =================
    private RideResponseDTO mapToDTO(Ride ride) {

        UserSummaryDTO riderDTO = new UserSummaryDTO(
                ride.getRider().getId(),
                ride.getRider().getName(),
                ride.getRider().getRole().name()
        );

        DriverSummaryDTO driverDTO = null;

        if (ride.getDriver() != null) {

            Driver driver = ride.getDriver();

            driverDTO = new DriverSummaryDTO(
                    driver.getId(),
                    driver.getUser().getName(),
                    driver.getVehicleNumber(),
                    driver.getVehicleType(),
                    driver.getCurrentLat(),
                    driver.getCurrentLng()
            );
        }

        return RideResponseDTO.builder()
                .id(ride.getId())
                .status(ride.getStatus().name())
                .pickupLat(ride.getPickupLat())
                .pickupLng(ride.getPickupLng())
                .pickupAddress(ride.getPickupAddress())
                .dropoffLat(ride.getDropoffLat())
                .dropoffLng(ride.getDropoffLng())
                .dropoffAddress(ride.getDropoffAddress())
                .rider(riderDTO)
                .driver(driverDTO)
                .requestedAt(ride.getRequestedAt())
                .completedAt(ride.getCompletedAt())
                .build();
    }

    // ================= HAVERSINE =================
    private double calculateDistance(Double lat1, Double lng1,
                                     Double lat2, Double lng2) {

        final int R = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lngDistance = Math.toRadians(lng2 - lng1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lngDistance / 2)
                * Math.sin(lngDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }


    // ================= PENDING RIDES FOR DRIVER =================
    public List<RideResponseDTO> getPendingRides(Long driverId) {

        return rideRepository
                .findByDriverIdAndStatus(driverId, Ride.RideStatus.REQUESTED)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }
    // ================= FARE =================
    private double calculateFare(double distanceKm) {

        double baseFare = 50.0;
        double perKmRate = 12.0;

        return baseFare + (distanceKm * perKmRate);
    }
}