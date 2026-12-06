package io.orderflow.inventory.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<ReservationEntity,UUID> { boolean existsByOrderId(UUID orderId); }
