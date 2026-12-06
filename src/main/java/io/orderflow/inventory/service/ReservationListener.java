package io.orderflow.inventory.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.orderflow.inventory.persistence.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ReservationListener {
    private final ObjectMapper mapper; private final StockRepository stocks; private final ProductRepository products;
    private final ProcessedEventRepository processed; private final ReservationRepository reservations; private final OutboxRepository outbox; private final String outcomeTopic;
    public ReservationListener(ObjectMapper mapper,StockRepository stocks,ProductRepository products,ProcessedEventRepository processed,ReservationRepository reservations,OutboxRepository outbox,
                               @Value("${orderflow.topics.inventory-events}") String outcomeTopic){this.mapper=mapper;this.stocks=stocks;this.products=products;this.processed=processed;this.reservations=reservations;this.outbox=outbox;this.outcomeTopic=outcomeTopic;}
    @KafkaListener(topics="${orderflow.topics.order-events}",groupId="inventory-service")
    @Transactional
    public void onOrderCreated(String raw) throws Exception {
        JsonNode event=mapper.readTree(raw); UUID eventId=UUID.fromString(event.path("eventId").asText());
        if(processed.existsById(eventId)) return;
        JsonNode payload=event.path("payload"); UUID orderId=UUID.fromString(payload.path("orderId").asText());
        String correlationId=event.path("correlationId").asText(orderId.toString());
        if(reservations.existsByOrderId(orderId)) { processed.save(new ProcessedEventEntity(eventId,Instant.now())); return; }
        Map<String,Integer> requested=new TreeMap<>();
        payload.path("items").forEach(i->requested.merge(i.path("productId").asText(),i.path("quantity").asInt(),Integer::sum));
        List<StockItemEntity> locked=stocks.lockAll(requested.keySet());
        Map<String,StockItemEntity> byId=locked.stream().collect(Collectors.toMap(StockItemEntity::getProductId,s->s));
        boolean allKnown=products.findAllById(requested.keySet()).stream().filter(ProductEntity::isActive).count()==requested.size();
        boolean enough=allKnown && requested.entrySet().stream().allMatch(e->byId.containsKey(e.getKey())&&byId.get(e.getKey()).getAvailable()>=e.getValue());
        Instant now=Instant.now(); UUID outcomeId=UUID.randomUUID(); String outcomeType;
        Object result;
        if(enough){
            requested.forEach((id,qty)->byId.get(id).reserve(qty));
            UUID reservationId=UUID.randomUUID(); reservations.save(new ReservationEntity(reservationId,orderId,now));
            outcomeType="InventoryReserved"; result=Map.of("orderId",orderId,"reservationId",reservationId,"items",requested.entrySet().stream().map(e->Map.of("productId",e.getKey(),"quantity",e.getValue())).toList());
        } else {
            outcomeType="InventoryRejected"; result=Map.of("orderId",orderId,"reasonCode",allKnown?"INSUFFICIENT_STOCK":"UNKNOWN_PRODUCT","affectedProductIds",requested.keySet());
        }
        Map<String,Object> envelope=new LinkedHashMap<>(); envelope.put("eventId",outcomeId); envelope.put("eventType",outcomeType); envelope.put("schemaVersion",1); envelope.put("occurredAt",now); envelope.put("correlationId",correlationId); envelope.put("aggregateId",orderId); envelope.put("payload",result);
        outbox.save(new OutboxEventEntity(outcomeId,outcomeTopic,orderId.toString(),outcomeType,correlationId,mapper.writeValueAsString(envelope),now));
        processed.save(new ProcessedEventEntity(eventId,now));
    }
}
