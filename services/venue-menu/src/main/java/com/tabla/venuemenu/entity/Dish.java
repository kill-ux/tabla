package com.tabla.venuemenu.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "dishes")
public class Dish {

    @Id
    private UUID id;

    @Column(name = "venue_id", nullable = false)
    private UUID venueId;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "name_en", nullable = false, length = 120)
    private String nameEn;

    @Column(name = "name_fr", nullable = false, length = 120)
    private String nameFr;

    @Column(name = "name_ar", nullable = false, length = 120)
    private String nameAr;

    @Column(name = "description_en")
    private String descriptionEn;

    @Column(name = "description_fr")
    private String descriptionFr;

    @Column(name = "description_ar")
    private String descriptionAr;

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Column(nullable = false, length = 16)
    private String station = "KITCHEN"; // KITCHEN or DRINK

    @Column(nullable = false, columnDefinition = "text[]")
    private String[] allergens = new String[0];

    @Column(name = "stock_quantity")
    private Integer stockQuantity; // null = unlimited

    @Column(nullable = false)
    private boolean available = true;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Dish() {
    }

    public Dish(UUID id, UUID venueId, UUID categoryId, String nameEn, String nameFr, String nameAr,
            String descriptionEn, String descriptionFr, String descriptionAr,
            long priceCents, String station, String[] allergens, Integer stockQuantity, String imageUrl) {
        this.id = id;
        this.venueId = venueId;
        this.categoryId = categoryId;
        this.nameEn = nameEn;
        this.nameFr = nameFr;
        this.nameAr = nameAr;
        this.descriptionEn = descriptionEn;
        this.descriptionFr = descriptionFr;
        this.descriptionAr = descriptionAr;
        this.priceCents = priceCents;
        this.station = station != null ? station : "KITCHEN";
        this.allergens = allergens != null ? allergens : new String[0];
        this.stockQuantity = stockQuantity;
        this.available = stockQuantity == null || stockQuantity > 0;
        this.imageUrl = imageUrl;
        this.createdAt = Instant.now();
    }

    public void updateStock(Integer newStock) {
        this.stockQuantity = newStock;
        this.available = newStock == null || newStock > 0;
    }

    public UUID getId() {
        return id;
    }

    public UUID getVenueId() {
        return venueId;
    }

    public UUID getCategoryId() {
        return categoryId;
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

    public String getDescriptionEn() {
        return descriptionEn;
    }

    public String getDescriptionFr() {
        return descriptionFr;
    }

    public String getDescriptionAr() {
        return descriptionAr;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public String getStation() {
        return station;
    }

    public String[] getAllergens() {
        return allergens;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}