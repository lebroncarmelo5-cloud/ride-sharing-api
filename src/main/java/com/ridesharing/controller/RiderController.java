package com.ridesharing.controller;

import com.ridesharing.model.Rider;
import com.ridesharing.repository.RiderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riders")
@RequiredArgsConstructor
public class RiderController {

    private final RiderRepository riderRepository;

    @PostMapping
    public ResponseEntity<Rider> createRider(@RequestBody Rider rider) {
        Rider saved = riderRepository.save(rider);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rider> getRider(@PathVariable Long id) {
        return riderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Rider>> getAllRiders() {
        return ResponseEntity.ok(riderRepository.findAll());
    }
}