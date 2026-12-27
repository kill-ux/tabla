package com.tabla.venuemenu.repository;

import com.tabla.venuemenu.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DiningTableRepository extends JpaRepository<DiningTable, UUID> {
    List<DiningTable> findAllByVenueIdOrderByLabelAsc(UUID venueId);
    Optional<DiningTable> findByIdAndVenueId(UUID id, UUID venueId);
    Optional<DiningTable> findByQrTokenAndVenueId(String qrToken, UUID venueId);
}