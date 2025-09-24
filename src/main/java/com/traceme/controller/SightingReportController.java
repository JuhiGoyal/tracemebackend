package com.traceme.controller;

import com.traceme.dto.SightingReportRequestDTO;
import com.traceme.entity.MissingReport;
import com.traceme.entity.SightingReport;
import com.traceme.service.SightingReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sightings")
public class SightingReportController {

    private final SightingReportService sightingService;

    public SightingReportController(SightingReportService sightingService) {
        this.sightingService = sightingService;
    }

    @PostMapping
    public ResponseEntity<SightingReport> create(@RequestBody SightingReportRequestDTO dto, @AuthenticationPrincipal UserDetails user) {
        SightingReport sr = SightingReport.builder()
                .traitsJson(dto.getTraitsJson())
                .photoUrl(dto.getPhotoUrl())
                .location(dto.getLocation())
                .build();
        return ResponseEntity.ok(sightingService.create(sr, user.getUsername()));
    }

    @GetMapping("/{id}/matches")
    public ResponseEntity<List<MissingReport>> matches(@PathVariable Long id) {
        return ResponseEntity.ok(sightingService.getMatches(id));
    }
}
