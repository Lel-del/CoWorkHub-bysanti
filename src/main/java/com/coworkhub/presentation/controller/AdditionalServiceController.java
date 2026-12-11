package com.coworkhub.presentation.controller;

import com.coworkhub.business.CatalogService;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Servicios adicionales")
@RestController
@RequestMapping("/api/servicios-adicionales")
public class AdditionalServiceController {
    private final CatalogService service;
    public AdditionalServiceController(CatalogService service) { this.service = service; }

    @GetMapping
    public List<AdditionalServiceOutput> list() { return service.listAdditionalService(); }
    @GetMapping("/{id}")
    public AdditionalServiceOutput get(@PathVariable Long id) { return service.getAdditionalService(id); }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<AdditionalServiceOutput> create(@Valid @RequestBody AdditionalServiceInput input) {
        return ResponseEntity.status(201).body(service.createAdditionalService(input));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public AdditionalServiceOutput update(@PathVariable Long id, @Valid @RequestBody AdditionalServiceInput input) { return service.updateAdditionalService(id,input); }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAdditionalService(id);
        return ResponseEntity.ok().build();
    }
}


