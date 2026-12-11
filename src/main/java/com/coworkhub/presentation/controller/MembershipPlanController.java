package com.coworkhub.presentation.controller;

import com.coworkhub.business.CatalogService;
import com.coworkhub.presentation.dto.CatalogDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Planes")
@RestController
@RequestMapping("/api/planes")
public class MembershipPlanController {
    private final CatalogService service;
    public MembershipPlanController(CatalogService service) { this.service = service; }

    @GetMapping
    public List<MembershipPlanOutput> list() { return service.listMembershipPlan(); }
    @GetMapping("/{id}")
    public MembershipPlanOutput get(@PathVariable Long id) { return service.getMembershipPlan(id); }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MembershipPlanOutput> create(@Valid @RequestBody MembershipPlanInput input) {
        return ResponseEntity.status(201).body(service.createMembershipPlan(input));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public MembershipPlanOutput update(@PathVariable Long id, @Valid @RequestBody MembershipPlanInput input) { return service.updateMembershipPlan(id,input); }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteMembershipPlan(id);
        return ResponseEntity.ok().build();
    }
}


