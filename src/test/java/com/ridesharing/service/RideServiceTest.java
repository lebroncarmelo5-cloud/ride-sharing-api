package com.ridesharing.service;

import com.ridesharing.dispatch.DispatchStrategy;
import com.ridesharing.exception.DriverNotFoundException;
import com.ridesharing.model.*;
import com.ridesharing.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)  // Enables Mockito annotations
class RideServiceTest {

    @Mock private RideRepository rideRepository;
    @Mock private DriverRepository driverRepository;
    @Mock private RiderRepository riderRepository;
    @Mock private DispatchStrategy dispatchStrategy;

    // @InjectMocks creates RideService and injects the @Mock fields
    @InjectMocks private RideService rideService;

    private Rider testRider;
    private Driver testDriver;
    private Ride testRide;

    @BeforeEach
    void setUp() {
        testRider = new Rider();
        testRider.setId(1L); // must use reflection or setters since @MappedSuperclass

        testDriver = new Driver();
        testDriver.setStatus(DriverStatus.AVAILABLE);
        testDriver.setCurrentLat(40.7128);
        testDriver.setCurrentLng(-74.0060);

        testRide = new Ride();
        testRide.setId(1L);
        testRide.setStatus(RideStatus.REQUESTED);
        testRide.setPickupLat(40.7128);
        testRide.setPickupLng(-74.0060);
    }

    @Test
    void matchDriver_WhenDriverAvailable_ShouldMatchSuccessfully() {
        // ARRANGE — set up mocks
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));
        when(driverRepository.findNearbyAvailableDrivers(anyDouble(), anyDouble()))
                .thenReturn(List.of(testDriver));
        when(dispatchStrategy.findBestDriver(any(), any()))
                .thenReturn(Optional.of(testDriver));
        when(rideRepository.save(any())).thenReturn(testRide);
        when(driverRepository.save(any())).thenReturn(testDriver);

        // ACT
        Ride result = rideService.matchDriver(1L);

        // ASSERT
        assertNotNull(result);
        verify(rideRepository).save(any(Ride.class));
        verify(driverRepository).save(any(Driver.class));
    }

    @Test
    void matchDriver_WhenNoDriversAvailable_ShouldThrowException() {
        // ARRANGE
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));
        when(driverRepository.findNearbyAvailableDrivers(anyDouble(), anyDouble()))
                .thenReturn(Collections.emptyList());
        when(dispatchStrategy.findBestDriver(any(), any()))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(DriverNotFoundException.class, () -> rideService.matchDriver(1L));
        verify(rideRepository, never()).save(any());  // Ensure nothing was saved
    }
}

