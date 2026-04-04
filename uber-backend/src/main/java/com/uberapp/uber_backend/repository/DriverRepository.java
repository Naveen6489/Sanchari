package com.uberapp.uber_backend.repository;

import com.uberapp.uber_backend.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByUserId(Long userId);
    List<Driver> findByStatus(Driver.DriverStatus status);

    @Query(value = "SELECT * FROM drivers d WHERE d.status = 'ONLINE' " +
            "ORDER BY ( 6371 * acos( cos( radians(:lat) ) * cos( radians( d.current_lat ) ) * " +
            "cos( radians( d.current_lng ) - radians(:lng) ) + sin( radians(:lat) ) * " +
            "sin( radians( d.current_lat ) ) ) ) LIMIT :limit", nativeQuery = true)
    List<Driver> findNearbyDrivers(Double lat, Double lng, Integer limit);

}
