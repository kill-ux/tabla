package com.tabla.venuemenu.controller;

import com.tabla.venuemenu.entity.Category;
import com.tabla.venuemenu.entity.Dish;
import com.tabla.venuemenu.entity.Venue;
import com.tabla.venuemenu.repository.CategoryRepository;
import com.tabla.venuemenu.repository.DishRepository;
import com.tabla.venuemenu.repository.VenueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/venues")
public class PublicMenuController {

    private final VenueRepository venueRepo;
    private final CategoryRepository categoryRepo;
    private final DishRepository dishRepo;

    public PublicMenuController(VenueRepository venueRepo,
            CategoryRepository categoryRepo,
            DishRepository dishRepo) {
        this.venueRepo = venueRepo;
        this.categoryRepo = categoryRepo;
        this.dishRepo = dishRepo;
    }

    @GetMapping("/{slug}/menu")
    public Map<String, Object> getMenu(@PathVariable String slug,
            @RequestParam(defaultValue = "en") String lang) {
        Venue venue = venueRepo.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venue not found"));

        List<Category> categories = categoryRepo.findAllByVenueIdOrderBySortOrderAsc(venue.getId());
        List<Dish> dishes = dishRepo.findAllByVenueIdAndAvailableTrue(venue.getId());

        return Map.of(
                "venue", venue.getName(),
                "currency", venue.getCurrency(),
                "lang", lang,
                "categories", categories,
                "dishes", dishes);
    }
}