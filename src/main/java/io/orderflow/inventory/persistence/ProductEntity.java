package io.orderflow.inventory.persistence;

import jakarta.persistence.*;

@Entity
@Table(name="products")
public class ProductEntity {
    @Id @Column(length=100) private String id;
    @Column(nullable=false,length=180) private String name;
    @Column(nullable=false) private boolean active;
    protected ProductEntity() { }
    public String getId(){return id;} public String getName(){return name;} public boolean isActive(){return active;}
}
