package com.ridesharing.repository;

import com.ridesharing.model.Driver;
import com.ridesharing.model.DriverStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    // Spring Data JPA generates SQL from the method name
    List<Driver> findByStatus(DriverStatus status);

    // Custom JPQL query to find nearby available drivers
    @Query("SELECT d FROM Driver d WHERE d.status = 'AVAILABLE' " +
            "AND d.currentLat IS NOT NULL " +
            "ORDER BY ABS(d.currentLat - :lat) + ABS(d.currentLng - :lng) ASC")
    List<Driver> findNearbyAvailableDrivers(
            @org.springframework.data.repository.query.Param("lat") Double lat,
            @org.springframework.data.repository.query.Param("lng") Double lng
    );
}
