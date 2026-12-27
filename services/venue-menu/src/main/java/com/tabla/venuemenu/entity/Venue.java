package com.tabla.venuemenu.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "venues")
public class Venue {

    @Id
    private UUID id;

    @Column(unique = true, nullable = false, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 20)
    private String plan = "FREE";

    @Column(nullable = false, length = 3)
    private String currency = "MAD";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Venue() {
    }

    public Venue(UUID id, String slug, String name, String plan, String currency) {
        this.id = id;
        this.slug = slug;
        this.name = name;
        this.plan = plan;
        this.currency = currency;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public String getPlan() {
        return plan;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}