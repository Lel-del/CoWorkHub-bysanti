package com.coworkhub.presentation.controller;

import com.coworkhub.business.CatalogService;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Sedes")
@RestController
@RequestMapping("/api/sedes")
public class LocationController {
    private final CatalogService service;
    public LocationController(CatalogService service) { this.service = service; }

    @GetMapping
    public List<LocationOutput> list() { return service.listLocation(); }
    @GetMapping("/{id}")
    public LocationOutput get(@PathVariable Long id) { return service.getLocation(id); }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<LocationOutput> create(@Valid @RequestBody LocationInput input) {
        return ResponseEntity.status(201).body(service.createLocation(input));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public LocationOutput update(@PathVariable Long id, @Valid @RequestBody LocationInput input) { return service.updateLocation(id,input); }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteLocation(id);
        return ResponseEntity.ok().build();
    }
}


