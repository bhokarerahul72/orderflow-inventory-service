package io.orderflow.inventory.api;

import io.orderflow.inventory.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/v1")
public class InventoryApi {
    private final ProductRepository products; private final StockRepository stocks;
    public InventoryApi(ProductRepository products,StockRepository stocks){this.products=products;this.stocks=stocks;}
    @GetMapping("/products") @Transactional(readOnly=true)
    public List<ProductView> products(){return products.activeProducts().stream().map(p->{var s=stocks.findById(p.getId()).orElseThrow();return new ProductView(p.getId(),p.getName(),s.getAvailable());}).toList();}
    @GetMapping("/inventory") @Transactional(readOnly=true)
    public List<StockView> inventory(){return stocks.orderedAll().stream().map(StockView::from).toList();}
    @PostMapping("/inventory/{productId}/adjustments") @Transactional
    public StockView replenish(@PathVariable String productId,@Valid @RequestBody Adjustment request){
        var stock=stocks.lockOne(productId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product stock not found"));
        stock.replenish(request.quantity()); return StockView.from(stock);
    }
    public record ProductView(String productId,String name,int availableQuantity){}
    public record StockView(String productId,int onHand,int reserved,int available){static StockView from(StockItemEntity s){return new StockView(s.getProductId(),s.getOnHand(),s.getReserved(),s.getAvailable());}}
    public record Adjustment(@Positive int quantity){}
}
