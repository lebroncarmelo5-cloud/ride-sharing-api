package com.ridesharing.model;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor
@Entity
@Table(name = "riders")
public class Rider extends User {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;  // e.g. CREDIT_CARD, CASH

    @Column(nullable = false)
    private Double rating = 5.0;

    @Override
    public Role getRole() { return Role.RIDER; }

    @Builder
    public Rider(String name, String email, String phone, PaymentMethod paymentMethod) {
        super(null, name, email, phone);
        this.paymentMethod = paymentMethod;
    }
}
