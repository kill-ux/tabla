package com.tabla.orders;

import com.tabla.orders.entity.Order;
import com.tabla.orders.entity.OrderItem;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderEntityTest {

    @Test
    void addItemUpdatesTotalCentsCorrectly() {
        UUID venueId = UUID.randomUUID();
        Order order = new Order(UUID.randomUUID(), venueId, UUID.randomUUID(), "No onions");

        OrderItem tea = new OrderItem(UUID.randomUUID(), order, venueId, UUID.randomUUID(),
                "Mint Tea", "BAR", 2, 1500);
        OrderItem tajine = new OrderItem(UUID.randomUUID(), order, venueId, UUID.randomUUID(),
                "Chicken Tajine", "KITCHEN", 1, 6500);

        order.addItem(tea);
        order.addItem(tajine);

        assertThat(order.getTotalCents()).isEqualTo(9500);
        assertThat(order.getItems()).hasSize(2);
    }
}
