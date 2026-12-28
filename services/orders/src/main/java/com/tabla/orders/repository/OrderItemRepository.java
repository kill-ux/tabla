package com.tabla.orders.repository;

import com.tabla.orders.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
    List<OrderItem> findAllByVenueIdAndStationAndStatusNot(UUID venueId, String station, String excludedStatus);

    Optional<OrderItem> findByIdAndVenueId(UUID id, UUID venueId);
}