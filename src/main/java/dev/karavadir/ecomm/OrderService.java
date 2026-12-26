package dev.karavadir.ecomm;

import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final ProductRepository products;
    private final OrderRepository orders;
    private final CacheManager caches;

    public OrderService(ProductRepository products, OrderRepository orders, CacheManager caches) {
        this.products = products;
        this.orders = orders;
        this.caches = caches;
    }

    /** The use case: a customer places an order. Stock and order are saved together or not at all. */
    @Transactional
    public CustomerOrder place(Long productId, int quantity) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new NotFoundException("No product " + productId));
        BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        if (products.reserve(productId, quantity) == 0) {
            throw new OutOfStockException("Not enough stock for product " + productId);
        }
        CustomerOrder order = orders.save(new CustomerOrder(productId, quantity, total));
        evictAfterCommit(productId);
        log.info("order placed id={} product={} quantity={} total={}", order.getId(), productId, quantity, total);
        return order;
    }

    // Evict only after the commit, otherwise a reader could cache the old stock again
    private void evictAfterCommit(Long productId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    Cache cache = caches.getCache("products");
                    if (cache != null) {
                        cache.evict(productId);
                    }
                } catch (RuntimeException e) {
                    log.warn("cache unavailable, could not evict product={}: {}", productId, e.getMessage());
                }
            }
        });
    }
}
