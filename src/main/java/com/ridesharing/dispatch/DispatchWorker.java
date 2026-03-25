package com.ridesharing.dispatch;

import com.ridesharing.model.Ride;
import com.ridesharing.service.RideService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DispatchWorker implements Runnable {

    private final RideRequestQueue rideRequestQueue;
    private final RideService rideService;

    // volatile: changes to this flag are visible across all threads immediately
    private volatile boolean running = true;

    @Override
    public void run() {
        log.info("DispatchWorker started on thread: {}", Thread.currentThread().getName());

        while (running) {
            try {
                // Block here until a ride is available
                Ride ride = rideRequestQueue.dequeue();
                log.info("Worker processing ride {}", ride.getId());

                rideService.matchDriver(ride.getId());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();  // Restore interrupted status
                log.info("Worker thread interrupted, shutting down.");
                running = false;
            } catch (Exception e) {
                // Don't let one failed ride kill the worker thread
                log.error("Failed to process ride: {}", e.getMessage());
            }
        }
    }

    public void stop() { this.running = false; }
}
