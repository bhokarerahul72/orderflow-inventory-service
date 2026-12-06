package io.orderflow.inventory.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="reservations",uniqueConstraints=@UniqueConstraint(name="uk_reservation_order",columnNames="order_id"))
public class ReservationEntity {
    @Id private UUID id;
    @Column(name="order_id",nullable=false) private UUID orderId;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected ReservationEntity() { }
    public ReservationEntity(UUID id,UUID orderId,Instant createdAt){this.id=id;this.orderId=orderId;this.createdAt=createdAt;}
}
