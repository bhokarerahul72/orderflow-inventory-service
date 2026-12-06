package io.orderflow.inventory.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<ProductEntity,String> {
    @Query("select p from ProductEntity p where p.active=true order by p.id") List<ProductEntity> activeProducts();
}
