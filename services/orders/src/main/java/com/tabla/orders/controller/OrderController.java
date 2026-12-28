package com.tabla.orders.controller;

import com.tabla.orders.entity.Order;
import com.tabla.orders.entity.OrderItem;
import com.tabla.orders.repository.OrderItemRepository;
import com.tabla.orders.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderRepository orderRepo;
    private final OrderItemRepository itemRepo;

    public OrderController(OrderRepository orderRepo, OrderItemRepository itemRepo) {
        this.orderRepo = orderRepo;
        this.itemRepo = itemRepo;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Order placeOrder(@RequestHeader("X-Venue-Id") UUID venueId,
            @RequestBody PlaceOrderRequest req) {
        Order order = new Order(UUID.randomUUID(), venueId, req.tableId(), req.notes());
        for (OrderItemRequest itemReq : req.items()) {
            OrderItem item = new OrderItem(
                    UUID.randomUUID(), order, venueId,
                    itemReq.dishId(), itemReq.dishName(), itemReq.station(),
                    itemReq.quantity(), itemReq.unitCents());
            order.addItem(item);
        }
        return orderRepo.save(order);
    }

    @GetMapping("/tables/{tableId}/orders")
    public List<Order> getTableOrders(@RequestHeader("X-Venue-Id") UUID venueId,
            @PathVariable UUID tableId) {
        return orderRepo.findAllByVenueIdAndTableIdOrderByCreatedAtDesc(venueId, tableId);
    }

    @GetMapping("/stations/{station}/items")
    public List<OrderItem> getStationQueue(@RequestHeader("X-Venue-Id") UUID venueId,
            @PathVariable String station) {
        return itemRepo.findAllByVenueIdAndStationAndStatusNot(venueId, station.toUpperCase(), "SERVED");
    }

    @PatchMapping("/items/{itemId}/status")
    public OrderItem updateItemStatus(@RequestHeader("X-Venue-Id") UUID venueId,
            @PathVariable UUID itemId,
            @RequestBody UpdateStatusRequest req) {
        OrderItem item = itemRepo.findByIdAndVenueId(itemId, venueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order item not found"));
        item.updateStatus(req.status().toUpperCase());
        return itemRepo.save(item);
    }

    public record PlaceOrderRequest(UUID tableId, String notes, List<OrderItemRequest> items) {
    }

    public record OrderItemRequest(UUID dishId, String dishName, String station, int quantity, long unitCents) {
    }

    public record UpdateStatusRequest(String status) {
    }
}