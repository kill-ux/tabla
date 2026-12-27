package com.tabla.venuemenu.repository;

import com.tabla.venuemenu.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findAllByVenueIdOrderBySortOrderAsc(UUID venueId);
}