package com.ridesharing.dispatch;

import com.ridesharing.model.Driver;
import com.ridesharing.model.Ride;
import java.util.List;
import java.util.Optional;

// The Strategy interface — defines the contract
public interface DispatchStrategy {
    Optional<Driver> findBestDriver(Ride ride, List<Driver> availableDrivers);
    String getStrategyName();
}
