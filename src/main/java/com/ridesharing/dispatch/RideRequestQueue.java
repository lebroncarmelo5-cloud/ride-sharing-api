package com.ridesharing.dispatch;

import com.ridesharing.model.Ride;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
@Slf4j
public class RideRequestQueue {

    // BlockingQueue is thread-safe — no synchronized needed
    // LinkedBlockingQueue with capacity 500: backpressure limit
    private final BlockingQueue<Ride> queue = new LinkedBlockingQueue<>(500);

    // Called by the HTTP thread (producer)
    public boolean enqueue(Ride ride) {
        boolean added = queue.offer(ride);  // offer() doesn't block — returns false if full
        if (added) {
            log.info("Ride {} enqueued. Queue size: {}", ride.getId(), queue.size());
        } else {
            log.warn("Queue full! Ride {} rejected.", ride.getId());
        }
        return added;
    }

    // Called by dispatch worker threads (consumer)
    public Ride dequeue() throws InterruptedException {
        // take() BLOCKS the thread until an item is available
        return queue.take();
    }

    public int size() { return queue.size(); }
}
