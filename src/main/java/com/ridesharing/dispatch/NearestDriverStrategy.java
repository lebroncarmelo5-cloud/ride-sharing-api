package com.ridesharing.dispatch;

import com.ridesharing.model.Driver;
import com.ridesharing.model.Ride;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component("nearestDriver")
public class NearestDriverStrategy implements DispatchStrategy {

    @Override
    public Optional<Driver> findBestDriver(Ride ride, List<Driver> availableDrivers) {
        return availableDrivers.stream()
                .filter(d -> d.getCurrentLat() != null && d.getCurrentLng() != null)
                .min(Comparator.comparingDouble(d -> calculateDistance(
                        d.getCurrentLat(), d.getCurrentLng(),
                        ride.getPickupLat(), ride.getPickupLng()
                )));
    }

    @Override
    public String getStrategyName() { return "NEAREST"; }

    // Simplified Manhattan distance (good enough for interview/demo)
    private double calculateDistance(double lat1, double lng1,
                                     double lat2, double lng2) {
        return Math.abs(lat1 - lat2) + Math.abs(lng1 - lng2);
    }
}
