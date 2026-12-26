package dev.karavadir.ecomm;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ShopController {

    public record OrderRequest(Long productId, Integer quantity) {
    }

    private final ProductService productService;
    private final OrderService orderService;
    private final OrderRepository orders;

    public ShopController(ProductService productService, OrderService orderService, OrderRepository orders) {
        this.productService = productService;
        this.orderService = orderService;
        this.orders = orders;
    }

    @GetMapping("/products")
    public List<ProductView> products() {
        return productService.list();
    }

    @GetMapping("/products/{id}")
    public ProductView product(@PathVariable Long id) {
        return productService.get(id);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder place(@RequestBody OrderRequest request) {
        if (request.productId() == null || request.quantity() == null
                || request.quantity() < 1 || request.quantity() > 100) {
            throw new IllegalArgumentException("productId and a quantity from 1 to 100 are required");
        }
        return orderService.place(request.productId(), request.quantity());
    }

    @GetMapping("/orders")
    public List<CustomerOrder> recentOrders() {
        return orders.findTop10ByOrderByIdDesc();
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(NotFoundException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(OutOfStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> outOfStock(OutOfStockException e) {
        return Map.of("error", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException e) {
        return Map.of("error", e.getMessage());
    }
}
