package com.coworkhub.presentation.controller;

import com.coworkhub.business.BookingService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.BookingDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Reservas")
@RestController
@RequestMapping("/api/reservas")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service=service; }
    @PreAuthorize("@resourceAccess.member(authentication,#input.memberId())")
    @PostMapping public ResponseEntity<BookingOutput> create(@Valid @RequestBody BookingInput input) { return ResponseEntity.status(201).body(service.create(input)); }
    @PreAuthorize("@resourceAccess.booking(authentication,#id)")
    @GetMapping("/{id}") public BookingOutput get(@PathVariable Long id) { return service.get(id); }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST') or @resourceAccess.member(authentication,#miembroId)")
    @GetMapping public List<BookingOutput> list(@RequestParam(required=false) Long miembroId,@RequestParam(required=false) Long salaId,
        @RequestParam(required=false) @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate fecha,@RequestParam(required=false) BookingStatus estado) { return service.list(miembroId,salaId,fecha,estado); }
    @PreAuthorize("@resourceAccess.booking(authentication,#id)")
    @PostMapping("/{id}/servicios") public ResponseEntity<BookingOutput> add(@PathVariable Long id,@Valid @RequestBody ServiceInput input) {
        return ResponseEntity.status(201).body(service.addService(id,input));
    }
    @PreAuthorize("@resourceAccess.booking(authentication,#id)")
    @DeleteMapping("/{id}/servicios/{servicioId}") public ResponseEntity<Void> remove(@PathVariable Long id,@PathVariable Long servicioId) {
        service.removeService(id,servicioId); return ResponseEntity.ok().build();
    }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PostMapping("/{id}/confirmar") public BookingOutput confirm(@PathVariable Long id) { return service.transition(id,BookingStatus.CONFIRMED); }
    @PreAuthorize("@resourceAccess.booking(authentication,#id)")
    @PostMapping("/{id}/cancelar") public BookingOutput cancel(@PathVariable Long id) { return service.transition(id,BookingStatus.CANCELLED); }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PostMapping("/{id}/completar") public BookingOutput complete(@PathVariable Long id) { return service.transition(id,BookingStatus.COMPLETED); }
}



