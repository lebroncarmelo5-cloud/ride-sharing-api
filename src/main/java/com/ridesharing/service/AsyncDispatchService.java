package com.ridesharing.service;

import com.ridesharing.model.Ride;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class AsyncDispatchService {

    private final RideService rideService;

    // @Async tells Spring: run this in a separate thread from the thread pool
    @Async("dispatchExecutor")
    public CompletableFuture<Ride> dispatchDriverAsync(Long rideId) {
        log.info("[Thread: {}] Starting async dispatch for ride {}"
                , Thread.currentThread().getName(), rideId);

        try {
            // Simulate real-world delay (driver search, GPS lookup)
            Thread.sleep(500);

            Ride matchedRide = rideService.matchDriver(rideId);

            log.info("[Thread: {}] Dispatch complete. Driver {} assigned to ride {}"
                    , Thread.currentThread().getName()
                    , matchedRide.getDriver().getId()
                    , rideId);

            return CompletableFuture.completedFuture(matchedRide);

        } catch (Exception e) {
            log.error("Dispatch failed for ride {}: {}", rideId, e.getMessage());
            // Return a failed future — caller can handle with .exceptionally()
            return CompletableFuture.failedFuture(e);
        }
    }

    // Chain multiple async operations — this is CompletableFuture's power
    public CompletableFuture<String> dispatchAndNotify(Long rideId) {
        return dispatchDriverAsync(rideId)
                .thenApply(ride -> {
                    // thenApply: transform the result (like map in streams)
                    return String.format("Driver %s assigned to ride %d. ETA: 5 min"
                            , ride.getDriver().getName(), ride.getId());
                })
                .exceptionally(ex -> {
                    // exceptionally: handle failure gracefully
                    return "No drivers available right now. Please try again.";
                });
    }
}
