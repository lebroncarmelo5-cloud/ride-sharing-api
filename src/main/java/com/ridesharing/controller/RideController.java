package com.ridesharing.controller;

import com.ridesharing.dispatch.DispatchCoordinator;
import com.ridesharing.dto.RideRequestDTO;
import com.ridesharing.model.Ride;
import com.ridesharing.service.AsyncDispatchService;
import com.ridesharing.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {

    private final RideService rideService;
    private final AsyncDispatchService asyncDispatchService;
    private final DispatchCoordinator dispatchCoordinator;

    // POST /api/rides/request
    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> requestRide(
            @Valid @RequestBody RideRequestDTO dto) {

        Ride ride = rideService.requestRide(
                dto.getRiderId(),
                dto.getPickupLat(), dto.getPickupLng(),
                dto.getDropoffLat(), dto.getDropoffLng()
        );

        // Submit to async dispatch — rider doesn't wait for driver match
        boolean queued = dispatchCoordinator.submitRide(ride);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "rideId", ride.getId(),
                "status", ride.getStatus(),
                "message", queued ? "Finding your driver..." : "System busy, please retry"
        ));
    }

    // GET /api/rides/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRide(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.getRide(id));
    }

    // POST /api/rides/{id}/complete
    @PostMapping("/{id}/complete")
    public ResponseEntity<Ride> completeRide(
            @PathVariable Long id,
            @RequestParam double fare) {
        return ResponseEntity.ok(rideService.completeRide(id, fare));
    }

    // Async dispatch with CompletableFuture (alternate endpoint)
    @PostMapping("/{id}/dispatch-async")
    public CompletableFuture<ResponseEntity<String>> dispatchAsync(
            @PathVariable Long id) {
        return asyncDispatchService.dispatchAndNotify(id)
                .thenApply(message -> ResponseEntity.ok(message));
    }
}
