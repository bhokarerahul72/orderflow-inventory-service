package io.orderflow.inventory.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface StockRepository extends JpaRepository<StockItemEntity,String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockItemEntity s where s.productId in :ids order by s.productId")
    List<StockItemEntity> lockAll(@Param("ids") Collection<String> ids);
    @Query("select s from StockItemEntity s order by s.productId") List<StockItemEntity> orderedAll();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockItemEntity s where s.productId=:id") Optional<StockItemEntity> lockOne(@Param("id") String id);
}
