package com.tabla.venuemenu.repository;

import com.tabla.venuemenu.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DishRepository extends JpaRepository<Dish, UUID> {
    List<Dish> findAllByVenueIdAndAvailableTrue(UUID venueId);
    Optional<Dish> findByIdAndVenueId(UUID id, UUID venueId);
}