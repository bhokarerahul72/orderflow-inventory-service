package io.orderflow.inventory.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="processed_events")
public class ProcessedEventEntity {
    @Id private UUID eventId;
    @Column(name="processed_at",nullable=false) private Instant processedAt;
    protected ProcessedEventEntity() { }
    public ProcessedEventEntity(UUID id,Instant at){eventId=id;processedAt=at;}
}
