package com.ridesharing.model;

public enum RideStatus {
    REQUESTED,     // Rider submitted a request
    MATCHING,      // System is finding a driver
    MATCHED,       // Driver assigned, not yet picked up
    IN_PROGRESS,   // Driver picked up rider
    COMPLETED,     // Ride finished
    CANCELLED      // Cancelled for any reason
}
