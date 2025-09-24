package com.traceme.controller;

import com.traceme.entity.MissingReport;
import com.traceme.repository.MissingReportRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospital")
public class HospitalController {

    private final MissingReportRepository missingRepo;

    public HospitalController(MissingReportRepository missingRepo) {
        this.missingRepo = missingRepo;
    }

    // Report unidentified patient OR search missing reports to cross-check
    @GetMapping("/missing-search")
    public ResponseEntity<List<MissingReport>> search(@RequestParam(required = false) String gender,
                                                      @RequestParam(required = false) Integer age) {
        MissingReport.Gender g = null;
        if (gender != null) {
            try { g = MissingReport.Gender.valueOf(gender); } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(missingRepo.search(g, age));
    }
}
