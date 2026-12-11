package com.coworkhub.presentation.controller;

import com.coworkhub.business.CatalogService;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Salas")
@RestController
@RequestMapping("/api/salas")
public class RoomController {
    private final CatalogService service;
    public RoomController(CatalogService service) { this.service = service; }

    @GetMapping
    public List<RoomOutput> list(@RequestParam(required=false) Long sedeId) { return service.listRoom(sedeId); }
    @GetMapping("/{id}")
    public RoomOutput get(@PathVariable Long id) { return service.getRoom(id); }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<RoomOutput> create(@Valid @RequestBody RoomInput input) {
        return ResponseEntity.status(201).body(service.createRoom(input));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public RoomOutput update(@PathVariable Long id, @Valid @RequestBody RoomInput input) { return service.updateRoom(id,input); }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteRoom(id);
        return ResponseEntity.ok().build();
    }
}


