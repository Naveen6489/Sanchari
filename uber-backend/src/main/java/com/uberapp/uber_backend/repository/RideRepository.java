package com.uberapp.uber_backend.repository;

import com.uberapp.uber_backend.entity.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByRiderIdOrderByRequestedAtDesc(Long riderId);

    List<Ride> findByDriverIdOrderByRequestedAtDesc(Long driverId);
    List<Ride> findByDriverIdAndStatus(Long driverId, Ride.RideStatus status);

    // 🔴 Add this method
    @Query("""
           SELECT r FROM Ride r
           WHERE r.rider.id = :riderId
           AND r.status IN ('REQUESTED','ACCEPTED','STARTED')
           """)
    Optional<Ride> findActiveRideByRiderId(Long riderId);

}