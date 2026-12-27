package com.tabla.venuemenu.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "dining_tables")
public class DiningTable {

    @Id
    private UUID id;

    @Column(name = "venue_id", nullable = false)
    private UUID venueId;

    @Column(nullable = false, length = 20)
    private String label;

    @Column(nullable = false)
    private int seats = 4;

    @Column(name = "qr_token", unique = true, nullable = false, length = 64)
    private String qrToken;

    @Column(nullable = false)
    private boolean active = true;

    public DiningTable() {
    }

    public DiningTable(UUID id, UUID venueId, String label, int seats, String qrToken) {
        this.id = id;
        this.venueId = venueId;
        this.label = label;
        this.seats = seats;
        this.qrToken = qrToken;
        this.active = true;
    }

    public UUID getId() {
        return id;
    }

    public UUID getVenueId() {
        return venueId;
    }

    public String getLabel() {
        return label;
    }

    public int getSeats() {
        return seats;
    }

    public String getQrToken() {
        return qrToken;
    }

    public boolean isActive() {
        return active;
    }
}
