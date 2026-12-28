package com.tabla.orders.repository;

import com.tabla.orders.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findAllByVenueIdAndTableIdOrderByCreatedAtDesc(UUID venueId, UUID tableId);

    Optional<Order> findByIdAndVenueId(UUID id, UUID venueId);
}