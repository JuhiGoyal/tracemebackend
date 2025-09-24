package com.traceme.controller;

import com.traceme.dto.MissingReportRequestDTO;
import com.traceme.entity.MissingReport;
import com.traceme.entity.User;
import com.traceme.repository.UserRepository;
import com.traceme.service.MissingReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missing")
public class MissingReportController {

    private final MissingReportService missingService;
    private final UserRepository userRepo;

    public MissingReportController(MissingReportService missingService, UserRepository userRepo) {
        this.missingService = missingService;
        this.userRepo = userRepo;
    }

    @PostMapping
    public ResponseEntity<MissingReport> create(@RequestBody MissingReportRequestDTO dto, @AuthenticationPrincipal UserDetails user) {
        MissingReport m = MissingReport.builder()
                .name(dto.getName())
                .ageMin(dto.getAgeMin())
                .ageMax(dto.getAgeMax())
                .gender(dto.getGender() != null ? MissingReport.Gender.valueOf(dto.getGender()) : null)
                .photoUrl(dto.getPhotoUrl())
                .location(dto.getLocation())
                .build();
        return ResponseEntity.ok(missingService.create(m, user.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<MissingReport>> search(@RequestParam(required = false) String gender,
                                                      @RequestParam(required = false) Integer age) {
        MissingReport.Gender g = null;
        if (gender != null) {
            try { g = MissingReport.Gender.valueOf(gender); } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(missingService.search(g, age));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<MissingReport> updateStatus(@PathVariable Long id, @RequestParam String status) {
        MissingReport.Status s = MissingReport.Status.valueOf(status);
        return ResponseEntity.ok(missingService.updateStatus(id, s));
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<MissingReport> verify(@PathVariable Long id, @RequestParam boolean approve, @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(missingService.verify(id, user.getUsername(), approve));
    }
}
