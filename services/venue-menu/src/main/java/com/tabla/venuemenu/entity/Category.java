package com.tabla.venuemenu.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    private UUID id;

    @Column(name = "venue_id", nullable = false)
    private UUID venueId;

    @Column(name = "name_en", nullable = false, length = 80)
    private String nameEn;

    @Column(name = "name_fr", nullable = false, length = 80)
    private String nameFr;

    @Column(name = "name_ar", nullable = false, length = 80)
    private String nameAr;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    public Category() {
    }

    public Category(UUID id, UUID venueId, String nameEn, String nameFr, String nameAr, int sortOrder) {
        this.id = id;
        this.venueId = venueId;
        this.nameEn = nameEn;
        this.nameFr = nameFr;
        this.nameAr = nameAr;
        this.sortOrder = sortOrder;
    }

    public UUID getId() {
        return id;
    }

    public UUID getVenueId() {
        return venueId;
    }

    public String getNameEn() {
        return nameEn;
    }

    public String getNameFr() {
        return nameFr;
    }

    public String getNameAr() {
        return nameAr;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}