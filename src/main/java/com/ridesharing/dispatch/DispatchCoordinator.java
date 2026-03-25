package com.ridesharing.dispatch;

import com.ridesharing.model.Ride;
import com.ridesharing.service.RideService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@RequiredArgsConstructor
public class DispatchCoordinator {

    private final RideRequestQueue rideRequestQueue;
    private final RideService rideService;

    // Fixed thread pool: 3 workers always processing the queue
    private ExecutorService executorService;

    @PostConstruct  // Runs automatically after Spring creates this bean
    public void start() {
        executorService = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 3; i++) {
            DispatchWorker worker = new DispatchWorker(rideRequestQueue, rideService);
            executorService.submit(worker);
        }
        log.info("DispatchCoordinator started with 3 workers");
    }

    @PreDestroy  // Runs automatically before Spring shuts down this bean
    public void stop() {
        log.info("Shutting down DispatchCoordinator...");
        executorService.shutdown();
        try {
            // Give workers 10 seconds to finish current rides
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();  // Force kill if timeout
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public boolean submitRide(Ride ride) {
        return rideRequestQueue.enqueue(ride);
    }
}
