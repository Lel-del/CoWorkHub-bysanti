package com.coworkhub.presentation.controller;

import com.coworkhub.business.MemberService;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.presentation.dto.MemberDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import com.coworkhub.business.BookingService;
import java.time.YearMonth;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Miembros")
@RestController
@RequestMapping("/api/miembros")
public class MemberController {
    private final MemberService service;
    private final BookingService bookings;
    public MemberController(MemberService service, BookingService bookings) { this.service=service; this.bookings=bookings; }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @GetMapping public List<MemberOutput> list(@RequestParam(required=false) String nombre, @RequestParam(required=false) MemberStatus estado) {
        return service.list(nombre,estado);
    }
    @PreAuthorize("@resourceAccess.member(authentication,#id)")
    @GetMapping("/{id}") public MemberOutput get(@PathVariable Long id) { return service.get(id); }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PostMapping public ResponseEntity<MemberOutput> create(@Valid @RequestBody CreateMember input) {
        return ResponseEntity.status(201).body(service.create(input));
    }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PutMapping("/{id}") public MemberOutput update(@PathVariable Long id,@Valid @RequestBody UpdateMember input) { return service.update(id,input); }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PatchMapping("/{id}/suspender") public MemberOutput suspend(@PathVariable Long id) { return service.changeStatus(id,MemberStatus.SUSPENDED); }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @PatchMapping("/{id}/activar") public MemberOutput activate(@PathVariable Long id) { return service.changeStatus(id,MemberStatus.ACTIVE); }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { service.delete(id); return ResponseEntity.ok().build(); }

    @PreAuthorize("@resourceAccess.member(authentication,#id)")
    @GetMapping("/{id}/consumo")
    public Consumption consumption(@PathVariable Long id,@RequestParam YearMonth mes) { return bookings.consumption(id,mes); }
}

