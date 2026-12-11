package com.coworkhub.presentation.controller;

import com.coworkhub.business.BookingService;
import com.coworkhub.presentation.dto.CatalogDtos.RoomOutput;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Disponibilidad")
@RestController
@RequestMapping("/api/disponibilidad")
public class AvailabilityController {
    private final BookingService service;
    public AvailabilityController(BookingService service) { this.service=service; }
    @GetMapping public List<RoomOutput> available(@RequestParam Long sedeId,@RequestParam @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate fecha,
        @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.TIME) LocalTime horaInicio,@RequestParam @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.TIME) LocalTime horaFin,@RequestParam(required=false) Integer capacidadMinima,
        @RequestParam(required=false) Set<Long> equipamientoIds) {
        return service.available(sedeId,fecha,horaInicio,horaFin,capacidadMinima,equipamientoIds);
    }
}


