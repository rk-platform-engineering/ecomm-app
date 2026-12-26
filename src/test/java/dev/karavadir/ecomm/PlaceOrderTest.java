package dev.karavadir.ecomm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:shop",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.cache.type=simple"
})
class PlaceOrderTest {
    @Autowired ProductService products;
    @Autowired OrderService orders;

    @Test
    void placingAnOrderTakesStockAndRefreshesTheCache() {
        int before = products.get(1L).stock();
        CustomerOrder order = orders.place(1L, 2);
        assertThat(order.getTotal()).isEqualByComparingTo("1798.00");
        assertThat(products.get(1L).stock()).isEqualTo(before - 2);
    }

    @Test
    void cannotOrderMoreThanThereIs() {
        assertThatThrownBy(() -> orders.place(2L, 2_000_000)).isInstanceOf(OutOfStockException.class);
    }
}
