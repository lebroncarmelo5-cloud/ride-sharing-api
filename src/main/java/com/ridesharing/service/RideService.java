package com.ridesharing.service;

import com.ridesharing.dispatch.DispatchStrategy;
import com.ridesharing.exception.DriverNotFoundException;
import com.ridesharing.exception.RideNotFoundException;
import com.ridesharing.model.*;
import com.ridesharing.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class RideService {

    private final RideRepository rideRepository;
    private final DriverRepository driverRepository;
    private final RiderRepository riderRepository;
    private final DispatchStrategy dispatchStrategy;

    public RideService(
            RideRepository rideRepository,
            DriverRepository driverRepository,
            RiderRepository riderRepository,
            @Qualifier("nearestDriver") DispatchStrategy dispatchStrategy) {
        this.rideRepository = rideRepository;
        this.driverRepository = driverRepository;
        this.riderRepository = riderRepository;
        this.dispatchStrategy = dispatchStrategy;
    }

    @Transactional
    public Ride requestRide(Long riderId, double pickupLat, double pickupLng,
                            double dropoffLat, double dropoffLng) {

        Rider rider = riderRepository.findById(riderId)
                .orElseThrow(() -> new RuntimeException("Rider not found: " + riderId));

        Ride ride = new Ride();
        ride.setRider(rider);
        ride.setPickupLat(pickupLat);
        ride.setPickupLng(pickupLng);
        ride.setDropoffLat(dropoffLat);
        ride.setDropoffLng(dropoffLng);
        ride.setStatus(RideStatus.REQUESTED);

        Ride savedRide = rideRepository.save(ride);
        log.info("Ride {} created for rider {}", savedRide.getId(), riderId);
        return savedRide;
    }

    @Transactional
    public Ride matchDriver(Long rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException(rideId));

        List<Driver> availableDrivers = driverRepository
                .findNearbyAvailableDrivers(ride.getPickupLat(), ride.getPickupLng());

        Driver driver = dispatchStrategy.findBestDriver(ride, availableDrivers)
                .orElseThrow(() -> new DriverNotFoundException(
                        "No available drivers near ride " + rideId));

        driver.setStatus(DriverStatus.ON_TRIP);
        ride.setDriver(driver);
        ride.setStatus(RideStatus.MATCHED);

        driverRepository.save(driver);
        log.info("Driver {} matched to ride {}", driver.getId(), rideId);
        return rideRepository.save(ride);
    }

    @Transactional
    public Ride completeRide(Long rideId, double fareAmount) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException(rideId));

        ride.setStatus(RideStatus.COMPLETED);
        ride.setFareAmount(fareAmount);
        ride.setCompletedAt(LocalDateTime.now());

        if (ride.getDriver() != null) {
            ride.getDriver().setStatus(DriverStatus.AVAILABLE);
            driverRepository.save(ride.getDriver());
        }

        return rideRepository.save(ride);
    }

    public Ride getRide(Long rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException(rideId));
    }

    public List<Ride> getDriverRides(Long driverId) {
        return rideRepository.findByDriverId(driverId);
    }
}
