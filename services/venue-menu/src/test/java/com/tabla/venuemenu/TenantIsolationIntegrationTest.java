package com.tabla.venuemenu;

import static org.assertj.core.api.Assertions.assertThat;

import com.tabla.venuemenu.entity.Category;
import com.tabla.venuemenu.entity.Dish;
import com.tabla.venuemenu.entity.Venue;
import com.tabla.venuemenu.repository.CategoryRepository;
import com.tabla.venuemenu.repository.DishRepository;
import com.tabla.venuemenu.repository.VenueRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
class TenantIsolationIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
        "postgres:16-alpine"
    );

    // @DynamicPropertySource
    // static void configureProperties(DynamicPropertyRegistry registry) {
    //     registry.add("spring.datasource.url", postgres::getJdbcUrl);
    //     registry.add("spring.datasource.username", postgres::getUsername);
    //     registry.add("spring.datasource.password", postgres::getPassword);
    //     registry.add("spring.flyway.url", postgres::getJdbcUrl);
    //     registry.add("spring.flyway.user", postgres::getUsername);
    //     registry.add("spring.flyway.password", postgres::getPassword);
    //     registry.add("spring.flyway.connect-retries", () -> 10);
    // }

    @Autowired
    VenueRepository venueRepo;

    @Autowired
    CategoryRepository categoryRepo;

    @Autowired
    DishRepository dishRepo;

    @Test
    void venueACannotReadVenueBDishes() {
        UUID venueA = UUID.randomUUID();
        UUID venueB = UUID.randomUUID();
        venueRepo.save(
            new Venue(venueA, "venue-a-" + venueA, "Venue A", "FREE", "MAD")
        );
        venueRepo.save(
            new Venue(venueB, "venue-b-" + venueB, "Venue B", "FREE", "MAD")
        );

        UUID catA = UUID.randomUUID();
        UUID catB = UUID.randomUUID();
        categoryRepo.save(
            new Category(catA, venueA, "Drinks", "Boissons", "مشروبات", 1)
        );
        categoryRepo.save(
            new Category(catB, venueB, "Drinks", "Boissons", "مشروبات", 1)
        );

        Dish dishB = new Dish(
            UUID.randomUUID(),
            venueB,
            catB,
            "Secret Dish B",
            "Plat Secret B",
            "طبق سري",
            null,
            null,
            null,
            5000,
            "KITCHEN",
            new String[] { "NUTS" },
            null,
            null
        );
        dishRepo.save(dishB);

        List<Dish> venueADishes = dishRepo.findAllByVenueIdAndAvailableTrue(
            venueA
        );
        assertThat(venueADishes).isEmpty();
        assertThat(
            dishRepo.findByIdAndVenueId(dishB.getId(), venueA)
        ).isEmpty();
    }
}
