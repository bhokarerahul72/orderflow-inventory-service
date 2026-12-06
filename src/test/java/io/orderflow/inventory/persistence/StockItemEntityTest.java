package io.orderflow.inventory.persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class StockItemEntityTest {
    @Test void reservationCannotExceedAvailableStock(){
        var stock=new StockItemEntity("PROD-1",5,2);
        assertThrows(IllegalStateException.class,()->stock.reserve(4));
        assertEquals(3,stock.getAvailable());
        stock.reserve(3);
        assertEquals(0,stock.getAvailable());
        assertEquals(5,stock.getReserved());
    }
    @Test void replenishmentIncreasesOnHandWithoutChangingReservations(){
        var stock=new StockItemEntity("PROD-1",5,2);
        stock.replenish(4);
        assertEquals(9,stock.getOnHand());
        assertEquals(2,stock.getReserved());
        assertEquals(7,stock.getAvailable());
    }
    @Test void replenishmentMustBePositive(){
        var stock=new StockItemEntity("PROD-1",5,0);
        assertThrows(IllegalArgumentException.class,()->stock.replenish(0));
    }
}
