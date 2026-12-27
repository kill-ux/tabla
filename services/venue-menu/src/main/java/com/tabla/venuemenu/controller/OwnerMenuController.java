package com.tabla.venuemenu.controller;

import com.tabla.venuemenu.entity.Category;
import com.tabla.venuemenu.entity.DiningTable;
import com.tabla.venuemenu.entity.Dish;
import com.tabla.venuemenu.repository.CategoryRepository;
import com.tabla.venuemenu.repository.DiningTableRepository;
import com.tabla.venuemenu.repository.DishRepository;
import com.tabla.venuemenu.service.QrCodeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/owner")
public class OwnerMenuController {

    private final DiningTableRepository tableRepo;
    private final CategoryRepository categoryRepo;
    private final DishRepository dishRepo;
    private final QrCodeService qrCodeService;

    @Value("${tabla.public-url:http://localhost:4200}")
    private String publicUrl;

    public OwnerMenuController(DiningTableRepository tableRepo,
            CategoryRepository categoryRepo,
            DishRepository dishRepo,
            QrCodeService qrCodeService) {
        this.tableRepo = tableRepo;
        this.categoryRepo = categoryRepo;
        this.dishRepo = dishRepo;
        this.qrCodeService = qrCodeService;
    }

    // --- Tables & QR ---
    @GetMapping("/tables")
    public List<DiningTable> listTables(@RequestHeader("X-Venue-Id") UUID venueId) {
        return tableRepo.findAllByVenueIdOrderByLabelAsc(venueId);
    }

    @PostMapping("/tables")
    @ResponseStatus(HttpStatus.CREATED)
    public DiningTable createTable(@RequestHeader("X-Venue-Id") UUID venueId,
            @RequestBody CreateTableRequest req) {
        String qrToken = UUID.randomUUID().toString().replace("-", "");
        DiningTable table = new DiningTable(UUID.randomUUID(), venueId, req.label(), req.seats(), qrToken);
        return tableRepo.save(table);
    }

    @GetMapping(value = "/tables/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getTableQr(@RequestHeader("X-Venue-Id") UUID venueId,
            @PathVariable UUID id,
            @RequestParam String venueSlug) {
        DiningTable table = tableRepo.findByIdAndVenueId(id, venueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Table not found"));

        String url = publicUrl + "/menu/" + venueSlug + "?table=" + table.getQrToken();
        byte[] png = qrCodeService.generatePng(url, 320);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }

    // --- Categories ---
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public Category createCategory(@RequestHeader("X-Venue-Id") UUID venueId,
            @RequestBody CreateCategoryRequest req) {
        Category cat = new Category(UUID.randomUUID(), venueId, req.nameEn(), req.nameFr(), req.nameAr(),
                req.sortOrder());
        return categoryRepo.save(cat);
    }

    // --- Dishes & Stock ---
    @PostMapping("/dishes")
    @ResponseStatus(HttpStatus.CREATED)
    public Dish createDish(@RequestHeader("X-Venue-Id") UUID venueId,
            @RequestBody CreateDishRequest req) {
        Dish dish = new Dish(
                UUID.randomUUID(), venueId, req.categoryId(),
                req.nameEn(), req.nameFr(), req.nameAr(),
                req.descriptionEn(), req.descriptionFr(), req.descriptionAr(),
                req.priceCents(), req.station(), req.allergens(), req.stockQuantity(), req.imageUrl());
        return dishRepo.save(dish);
    }

    @PatchMapping("/dishes/{id}/stock")
    public Dish updateStock(@RequestHeader("X-Venue-Id") UUID venueId,
            @PathVariable UUID id,
            @RequestBody UpdateStockRequest req) {
        Dish dish = dishRepo.findByIdAndVenueId(id, venueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dish not found"));
        dish.updateStock(req.stockQuantity());
        return dishRepo.save(dish);
    }

    public record CreateTableRequest(String label, int seats) {
    }

    public record CreateCategoryRequest(String nameEn, String nameFr, String nameAr, int sortOrder) {
    }

    public record CreateDishRequest(
            UUID categoryId, String nameEn, String nameFr, String nameAr,
            String descriptionEn, String descriptionFr, String descriptionAr,
            long priceCents, String station, String[] allergens, Integer stockQuantity, String imageUrl) {
    }

    public record UpdateStockRequest(Integer stockQuantity) {
    }
}