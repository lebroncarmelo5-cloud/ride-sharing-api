package com.ridesharing.dispatch;

import com.ridesharing.model.Driver;
import com.ridesharing.model.Ride;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component("highestRatedDriver")
public class HighestRatedDriverStrategy implements DispatchStrategy {

    @Override
    public Optional<Driver> findBestDriver(Ride ride, List<Driver> availableDrivers) {
        return availableDrivers.stream()
                .max(Comparator.comparingDouble(Driver::getRating));
    }

    @Override
    public String getStrategyName() { return "HIGHEST_RATED"; }
}
