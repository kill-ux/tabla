package com.tabla.orders.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    private UUID id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "venue_id", nullable = false)
    private UUID venueId;

    @Column(name = "dish_id", nullable = false)
    private UUID dishId;

    @Column(name = "dish_name", nullable = false, length = 120)
    private String dishName;

    @Column(nullable = false, length = 16)
    private String station = "KITCHEN";

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_cents", nullable = false)
    private long unitCents;

    @Column(nullable = false, length = 20)
    private String status = "RECEIVED";

    public OrderItem() {
    }

    public OrderItem(UUID id, Order order, UUID venueId, UUID dishId, String dishName,
            String station, int quantity, long unitCents) {
        this.id = id;
        this.order = order;
        this.venueId = venueId;
        this.dishId = dishId;
        this.dishName = dishName;
        this.station = station != null ? station : "KITCHEN";
        this.quantity = quantity;
        this.unitCents = unitCents;
        this.status = "RECEIVED";
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
    }

    public UUID getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public UUID getVenueId() {
        return venueId;
    }

    public UUID getDishId() {
        return dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public String getStation() {
        return station;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getUnitCents() {
        return unitCents;
    }

    public String getStatus() {
        return status;
    }
}