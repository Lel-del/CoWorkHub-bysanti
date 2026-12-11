package com.coworkhub.presentation.controller;

import com.coworkhub.business.CatalogService;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Equipamiento")
@RestController
@RequestMapping("/api/equipamientos")
public class EquipmentController {
    private final CatalogService service;
    public EquipmentController(CatalogService service) { this.service = service; }

    @GetMapping
    public List<EquipmentOutput> list() { return service.listEquipment(); }
    @GetMapping("/{id}")
    public EquipmentOutput get(@PathVariable Long id) { return service.getEquipment(id); }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<EquipmentOutput> create(@Valid @RequestBody EquipmentInput input) {
        return ResponseEntity.status(201).body(service.createEquipment(input));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public EquipmentOutput update(@PathVariable Long id, @Valid @RequestBody EquipmentInput input) { return service.updateEquipment(id,input); }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteEquipment(id);
        return ResponseEntity.ok().build();
    }
}


