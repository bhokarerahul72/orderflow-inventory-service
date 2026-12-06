package io.orderflow.inventory.persistence;

import jakarta.persistence.*;

@Entity
@Table(name="stock_items")
public class StockItemEntity {
    @Id @Column(name="product_id",length=100) private String productId;
    @Column(name="on_hand",nullable=false) private int onHand;
    @Column(nullable=false) private int reserved;
    @Version private long version;
    protected StockItemEntity() { }
    public StockItemEntity(String productId,int onHand,int reserved){this.productId=productId;this.onHand=onHand;this.reserved=reserved;}
    public String getProductId(){return productId;} public int getOnHand(){return onHand;} public int getReserved(){return reserved;} public int getAvailable(){return onHand-reserved;}
    public void reserve(int quantity){if(quantity<=0||getAvailable()<quantity)throw new IllegalStateException("Insufficient stock");reserved+=quantity;}
    public void replenish(int quantity){if(quantity<=0)throw new IllegalArgumentException("Quantity must be positive");onHand+=quantity;}
}
