package com.ridesharing.model;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@Entity
@Table(name = "drivers")
public class Driver extends User {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;    // e.g. SEDAN, SUV, MOTORCYCLE

    @Column(nullable = false)
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DriverStatus status = DriverStatus.AVAILABLE;

    @Column
    private Double currentLat;

    @Column
    private Double currentLng;

    @Column(nullable = false)
    private Double rating = 5.0;

    @Override
    public Role getRole() { return Role.DRIVER; }

    @Builder
    public Driver(String name, String email, String phone,
                  VehicleType vehicleType, String licensePlate) {
        super(null, name, email, phone);
        this.vehicleType = vehicleType;
        this.licensePlate = licensePlate;
    }
}
